"""FocusPath App Store ekran goruntulerini susler.

Girdi : ios/AppStore/screens/raw/*.png  (simulatorden alinan ham goruntuler)
Cikti : ios/AppStore/screens/AppStore-<sira>-<ad>.png  (1206x2622, RGB, alfa yok)

Kullanim:
    python3 ios/AppStore/screens/make_screens.py
"""

import glob
import os

from PIL import Image, ImageDraw, ImageFilter, ImageFont

MONO = "/System/Library/Fonts/SFNSMono.ttf"

W, H = 1206, 2622
NAVY_TOP = (13, 32, 53)
NAVY_BOT = (3, 7, 13)
GREEN = (0, 255, 156)
WHITE = (255, 255, 255)
DIM = (150, 168, 186)

RAW_DIR = "ios/AppStore/screens/raw"
OUT_DIR = "ios/AppStore/screens"

# (dosya oneki, ust baslik, alt baslik)
CAPTIONS = [
    ("01-home", "ODAKLANMAK\nARTIK BIR OYUN", "Pomodoro, gorev ve sanal ofis bir arada"),
    ("02-timer", "SAYACI BASLAT\nZIHNINI TOPLA", "Pomodoro ve kronometre, Lo-Fi ve Zen modu"),
    ("03-tasks", "GOREVLERINI\nTAMAMLA", "Gunluk liste, aliskanlik takibi ve seri"),
    ("04-office", "OFISINI\nBUYUT", "Odaklandikca seviye atla, masa ve calisan ac"),
    ("05-games", "BEYNINI\nEGIT", "Satranc, sudoku, hafiza matrisi ve daha fazlasi"),
    ("06-social", "ARKADASLARINLA\nYARIS", "Liderlik tablosu, takimlar ve canli oturumlar"),
]


def font(size, weight="Heavy"):
    f = ImageFont.truetype(MONO, size)
    try:
        f.set_variation_by_name(weight)
    except Exception:
        pass
    return f


def background(w, h):
    grad = Image.new("RGB", (1, h))
    gd = ImageDraw.Draw(grad)
    for y in range(h):
        t = y / max(h - 1, 1)
        gd.point((0, y), tuple(
            round(NAVY_TOP[i] + (NAVY_BOT[i] - NAVY_TOP[i]) * t) for i in range(3)
        ))
    img = grad.resize((w, h), Image.BILINEAR).convert("RGBA")

    grid = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    gdr = ImageDraw.Draw(grid)
    step = 62
    for x in range(0, w, step):
        gdr.line([(x, 0), (x, h)], fill=(0, 255, 156, 14), width=2)
    for y in range(0, h, step):
        gdr.line([(0, y), (w, y)], fill=(0, 255, 156, 14), width=2)
    img = Image.alpha_composite(img, grid)

    glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse(
        [-w * 0.55, -h * 0.18, w * 0.75, h * 0.42], fill=(0, 255, 156, 52)
    )
    glow = glow.filter(ImageFilter.GaussianBlur(w // 9))
    return Image.alpha_composite(img, glow)


def device_frame(shot, width):
    """Ekran goruntusunu yuvarlatilmis cerceveye oturtur."""
    ratio = shot.height / shot.width
    height = int(width * ratio)
    shot = shot.convert("RGB").resize((width, height), Image.LANCZOS)

    radius = int(width * 0.115)
    mask = Image.new("L", (width * 4, height * 4), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        [0, 0, width * 4 - 1, height * 4 - 1], radius=radius * 4, fill=255
    )
    mask = mask.resize((width, height), Image.LANCZOS)

    out = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    out.paste(shot, (0, 0), mask)

    ring = Image.new("RGBA", (width * 4, height * 4), (0, 0, 0, 0))
    ImageDraw.Draw(ring).rounded_rectangle(
        [0, 0, width * 4 - 1, height * 4 - 1],
        radius=radius * 4,
        outline=(0, 255, 156, 120),
        width=int(width * 4 * 0.006),
    )
    ring = ring.resize((width, height), Image.LANCZOS)
    return Image.alpha_composite(out, ring)


def build(raw_path, title, subtitle, out_path):
    img = background(W, H)
    d = ImageDraw.Draw(img)

    f_title = font(96, "Heavy")
    f_sub = font(40, "Medium")

    # ust baslik
    y = 150
    for line in title.split("\n"):
        d.text((90, y), line, font=f_title, fill=WHITE)
        y += 108

    d.text((90, y + 18), subtitle, font=f_sub, fill=DIM)

    # yesil vurgu cizgisi
    d.rectangle([90, y + 96, 90 + 260, y + 104], fill=GREEN)

    # cihaz
    shot = Image.open(raw_path)
    dev_w = 900
    dev = device_frame(shot, dev_w)
    dev_x = (W - dev.width) // 2
    dev_y = y + 190

    shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle(
        [dev_x, dev_y, dev_x + dev.width, dev_y + dev.height],
        radius=int(dev_w * 0.115),
        fill=(0, 255, 156, 60),
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(48))
    img.alpha_composite(shadow)
    img.alpha_composite(dev, (dev_x, dev_y))

    img.convert("RGB").save(out_path, optimize=True)
    print(out_path, img.size)


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    raws = sorted(glob.glob(os.path.join(RAW_DIR, "*.png")))
    if not raws:
        raise SystemExit(f"Ham goruntu yok: {RAW_DIR}")

    by_prefix = {os.path.basename(p).split(".")[0]: p for p in raws}
    for prefix, title, subtitle in CAPTIONS:
        if prefix not in by_prefix:
            print("atlandi (ham goruntu yok):", prefix)
            continue
        build(by_prefix[prefix], title, subtitle,
              os.path.join(OUT_DIR, f"AppStore-{prefix}.png"))


if __name__ == "__main__":
    main()
