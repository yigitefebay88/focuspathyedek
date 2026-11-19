"""FocusPath App Store baslik (header) gorseli uretir.

App Store Connect "Baslik" alani 5244x2950 veya 3840x1646 px ister.
Uygulama ikonu (1024x1024) bu alana birakilamaz.
"""

from PIL import Image, ImageDraw, ImageFilter, ImageFont

MONO = "/System/Library/Fonts/SFNSMono.ttf"
ROBOT = "ios/FocusPath/Assets.xcassets/app_robot.imageset/app_robot.png"

NAVY_TOP = (11, 28, 47)
NAVY_BOT = (4, 9, 16)
GREEN = (0, 255, 156)
WHITE = (255, 255, 255)


def font(size, weight="Heavy"):
    f = ImageFont.truetype(MONO, size)
    try:
        f.set_variation_by_name(weight)
    except Exception:
        pass
    return f


def background(w, h):
    """Dikey lacivert gradyan + ince izgara + yesil isik."""
    grad = Image.new("RGB", (1, h))
    gd = ImageDraw.Draw(grad)
    for y in range(h):
        t = y / max(h - 1, 1)
        gd.point((0, y), tuple(
            round(NAVY_TOP[i] + (NAVY_BOT[i] - NAVY_TOP[i]) * t) for i in range(3)
        ))
    img = grad.resize((w, h), Image.BILINEAR)

    # ince izgara
    grid = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    gdr = ImageDraw.Draw(grid)
    step = max(w // 42, 40)
    for x in range(0, w, step):
        gdr.line([(x, 0), (x, h)], fill=(0, 255, 156, 12), width=2)
    for y in range(0, h, step):
        gdr.line([(0, y), (w, y)], fill=(0, 255, 156, 12), width=2)
    img = Image.alpha_composite(img.convert("RGBA"), grid)

    # sol altta yesil isik
    glow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse(
        [-w * 0.25, h * 0.35, w * 0.45, h * 1.5], fill=(0, 255, 156, 46)
    )
    glow = glow.filter(ImageFilter.GaussianBlur(w // 12))
    img = Image.alpha_composite(img, glow)

    # sag ust kose karartma
    vig = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(vig).ellipse(
        [w * 0.55, -h * 0.6, w * 1.5, h * 0.9], fill=(0, 0, 0, 90)
    )
    vig = vig.filter(ImageFilter.GaussianBlur(w // 14))
    return Image.alpha_composite(img, vig)


def robot_tile(size):
    """Robot gorselini yuvarlatilmis kutucuga yerlestirir."""
    icon = Image.open(ROBOT).convert("RGBA").resize((size, size), Image.LANCZOS)
    tile = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    tile.paste(icon, (0, 0), icon)

    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        [0, 0, size * 4 - 1, size * 4 - 1], radius=int(size * 4 * 0.22), fill=255
    )
    mask = mask.resize((size, size), Image.LANCZOS)

    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(tile, (0, 0), mask)

    # yesil cerceve
    ring = Image.new("RGBA", (size * 4, size * 4), (0, 0, 0, 0))
    ImageDraw.Draw(ring).rounded_rectangle(
        [0, 0, size * 4 - 1, size * 4 - 1],
        radius=int(size * 4 * 0.22),
        outline=(0, 255, 156, 150),
        width=int(size * 4 * 0.012),
    )
    ring = ring.resize((size, size), Image.LANCZOS)
    return Image.alpha_composite(out, ring)


def build(w, h, out_path):
    img = background(w, h)
    d = ImageDraw.Draw(img)

    unit = h / 2950.0  # 5244x2950 referansina gore olcekle

    tile = int(760 * unit)
    icon = robot_tile(tile)

    # yumusak golge
    shadow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle(
        [0, 0, tile, tile], radius=int(tile * 0.22), fill=(0, 255, 156, 70)
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(int(60 * unit)))

    f_title = font(int(300 * unit), "Heavy")
    f_tag = font(int(104 * unit), "Bold")

    title = "FocusPath"
    lines = [
        ("DAHA İYİ ODAKLAN", WHITE),
        ("ZİHNİNİ GÜÇLENDİR", GREEN),
        ("BİLİNÇLİ YAŞA", WHITE),
    ]

    gap = int(150 * unit)
    line_h = int(140 * unit)
    block_w = max(
        [d.textlength(title, font=f_title)]
        + [d.textlength(t, font=f_tag) for t, _ in lines]
    )
    total_w = tile + gap + block_w
    total_h = max(tile, int(400 * unit) + line_h * len(lines))

    icon_x = int((w - total_w) / 2)
    icon_y = int((h - tile) / 2)
    img.alpha_composite(shadow, (icon_x, icon_y + int(20 * unit)))
    img.alpha_composite(icon, (icon_x, icon_y))

    text_x = icon_x + tile + gap
    text_top = int((h - total_h) / 2)

    d.text((text_x, text_top), title, font=f_title, fill=GREEN)

    ty = text_top + int(400 * unit)
    for text, color in lines:
        d.text((text_x, ty), text, font=f_tag, fill=color)
        ty += line_h

    # alt cizgi
    d.rectangle(
        [text_x, ty + int(26 * unit), text_x + int(520 * unit), ty + int(34 * unit)],
        fill=(0, 255, 156, 120),
    )

    img.convert("RGB").save(out_path, optimize=True)
    print(out_path, img.size)


build(5244, 2950, "ios/AppStore/icon/AppStore-Header-5244x2950.png")
build(3840, 1646, "ios/AppStore/icon/AppStore-Header-3840x1646.png")
