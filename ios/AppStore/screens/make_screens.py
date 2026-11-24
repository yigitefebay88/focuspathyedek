#!/usr/bin/env python3
"""FocusPath App Store ekran görüntülerini simülatör çıktısından üretir.

Kaynak: /tmp/fp_shots/*.png (1206x2622, iPhone 18 Pro Max @3x)
Çıktı: ios/AppStore/screens/AppStore-6.9-*.png (1320x2868)
       ios/AppStore/screens/AppStore-6.5-*.png (1242x2688)
"""
import glob
import os
from PIL import Image

SRC = "/tmp/fp_shots"
OUT = os.path.join(os.path.dirname(__file__))

SHOTS = [
    ("01-home", "Ana Sayfa"),
    ("02-tasks", "Görevler"),
    ("03-games", "Oyunlar"),
    ("04-timer", "Takvim ve Zamanlayıcı"),
    ("05-office", "Sanal Ofis"),
    ("06-water", "Su Hatırlatıcı"),
]

SIZES = [
    ("6.9", 1320, 2868, "cover"),
    ("6.5", 1242, 2688, "cover"),
    ("6.3", 1206, 2622, "cover"),
    ("duo-1398", 1398, 2034, "contain"),
    ("duo-2007", 2007, 2853, "contain"),
]

BG = (7, 18, 14)


def fit(img: Image.Image, w: int, h: int) -> Image.Image:
    scale = w / img.width
    new_h = round(img.height * scale)
    resized = img.resize((w, new_h), Image.LANCZOS)
    canvas = Image.new("RGB", (w, h), BG)
    canvas.paste(resized, (0, 0))
    return canvas


def fit_contain(img: Image.Image, w: int, h: int) -> Image.Image:
    scale = min(w / img.width, h / img.height)
    new_w = round(img.width * scale)
    new_h = round(img.height * scale)
    resized = img.resize((new_w, new_h), Image.LANCZOS)
    canvas = Image.new("RGB", (w, h), BG)
    canvas.paste(resized, ((w - new_w) // 2, (h - new_h) // 2))
    return canvas


def main() -> None:
    for name, _label in SHOTS:
        src_path = os.path.join(SRC, f"{name}.png")
        if not os.path.exists(src_path):
            print(f"EKSİK: {src_path}")
            continue
        img = Image.open(src_path).convert("RGB")
        for tag, w, h, mode in SIZES:
            out_path = os.path.join(OUT, f"AppStore-{tag}-{name}.png")
            render = fit_contain if mode == "contain" else fit
            render(img, w, h).save(out_path, "PNG", optimize=True)
            print(f"{out_path}  {w}x{h}")

    for path in sorted(glob.glob(os.path.join(OUT, "AppStore-13-iPad-*.png"))):
        img = Image.open(path)
        if img.mode != "RGB":
            img.convert("RGB").save(path, "PNG", optimize=True)
            print(f"{path}  -> RGB")


if __name__ == "__main__":
    main()
