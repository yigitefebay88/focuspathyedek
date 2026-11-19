"""Kullanicinin cektigi Top Bulmacasi ekran goruntusunu App Store olculerine getirir.

Girdi : .abacusai/temp/Ekran Resmi 2026-11-18 21.59.56.png  (630x1328, alfa var)
Cikti : ios/AppStore/screens/AppStore-6.9-1320x2868.png
        ios/AppStore/screens/AppStore-6.5-1242x2688.png

Kaynagin alt ~28 px'i yuvarlatilmis pencere kenari, kirpiliyor.
Kalan bosluk ekranin kendi zemin rengiyle (7,18,14) dolduruluyor.
"""

import os

from PIL import Image

SRC = ".abacusai/temp/Ekran Resmi 2026-11-18 21.59.56.png"
OUT_DIR = "ios/AppStore/screens"

# pencerenin yuvarlatilmis alt kenarini at
CROP_BOTTOM = 16

# bu satirin altinda oyun icerigi yok; yuvarlatilmis kose siyahlari zemine boyanir
CORNER_FROM_Y = 1200
BG = (7, 18, 14)
BLACK_LIMIT = 70

TARGETS = [
    ("AppStore-6.9-1320x2868.png", 1320, 2868),
    ("AppStore-6.5-1242x2688.png", 1242, 2688),
]


def build(src, out_path, tw, th):
    w, h = src.size
    shot = src.crop((0, 0, w, h - CROP_BOTTOM)).convert("RGB")

    # yuvarlatilmis kose kaynakli siyah pikselleri zemine cevir
    px = shot.load()
    for y in range(CORNER_FROM_Y, shot.height):
        for x in range(shot.width):
            r, g, b = px[x, y]
            if max(r, g, b) < BLACK_LIMIT:
                px[x, y] = BG

    # hedef genislige olcekle, yukseklik orantili gelsin
    scale = tw / shot.width
    new_h = round(shot.height * scale)
    shot = shot.resize((tw, new_h), Image.LANCZOS)

    if new_h > th:
        shot = shot.crop((0, 0, tw, th))
    canvas = Image.new("RGB", (tw, th), BG)
    canvas.paste(shot, (0, 0))

    canvas.save(out_path, optimize=True)
    print(f"{out_path}  {canvas.size}  mod={canvas.mode}  "
          f"doldurulan={max(th - new_h, 0)}px")


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    src = Image.open(SRC).convert("RGBA")
    print("kaynak", src.size)
    for name, tw, th in TARGETS:
        build(src, os.path.join(OUT_DIR, name), tw, th)


if __name__ == "__main__":
    main()
