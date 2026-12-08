"""Генерация баннера Android TV 640x360 для MelTiVi.

Перезаписывает app/src/main/res/drawable/meltivi_tv_banner_1794695673965.png:
градиент #04121A -> #0A2B3A, логотип слева, надпись MelTiVi справа.
"""

import math
import os

from PIL import Image, ImageDraw, ImageFilter, ImageFont

W, H = 640, 360
ROOT = os.path.dirname(os.path.abspath(__file__))
BANNER = os.path.join(ROOT, "app/src/main/res/drawable/meltivi_tv_banner_1794695673965.png")
SPLASH_BG = os.path.join(ROOT, "app/src/main/res/drawable/splash_bg.png")
ICON = os.path.join(ROOT, "app/src/main/res/mipmap-xxxhdpi/ic_launcher.png")
FONT = os.path.join(ROOT, "app/src/main/res/font/futura_round.ttf")

BG_START = (0x04, 0x12, 0x1A)   # ObsidianBg
BG_END = (0x0A, 0x2B, 0x3A)
TEAL = (0x4F, 0xC3, 0xE0)       # WarmOrange (историческое имя, значение бирюзовое)
WHITE = (0xE6, 0xF7, 0xFA)      # TextPrimary

assert os.path.exists(ICON), "нет иконки: " + ICON
assert os.path.exists(FONT), "нет шрифта: " + FONT


def lerp(a, b, t):
    return a + (b - a) * t


def base_gradient():
    """Диагональный градиент из двух цветов."""
    img = Image.new("RGB", (W, H))
    px = img.load()
    span = (W - 1) + (H - 1)
    for y in range(H):
        for x in range(W):
            t = (x + y) / span
            px[x, y] = (
                int(lerp(BG_START[0], BG_END[0], t)),
                int(lerp(BG_START[1], BG_END[1], t)),
                int(lerp(BG_START[2], BG_END[2], t)),
            )
    return img


def add_glow(img, cx, cy, radius, color, strength):
    """Мягкое радиальное свечение поверх градиента."""
    px = img.load()
    r2 = radius * radius
    for y in range(H):
        dy = y - cy
        for x in range(W):
            dx = x - cx
            d2 = dx * dx + dy * dy
            if d2 >= r2:
                continue
            k = (1.0 - math.sqrt(d2) / radius) ** 2 * strength
            r, g, b = px[x, y]
            px[x, y] = (
                int(lerp(r, color[0], k)),
                int(lerp(g, color[1], k)),
                int(lerp(b, color[2], k)),
            )
    return img


def rounded_mask(size, radius, scale=4):
    """Маска со скруглёнными углами, отрисованная с суперсэмплингом."""
    big = Image.new("L", (size * scale, size * scale), 0)
    ImageDraw.Draw(big).rounded_rectangle(
        (0, 0, size * scale - 1, size * scale - 1), radius=radius * scale, fill=255
    )
    return big.resize((size, size), Image.LANCZOS)


def fit_font(text, max_width, max_size=96):
    size = max_size
    while size > 12:
        font = ImageFont.truetype(FONT, size)
        if font.getbbox(text)[2] - font.getbbox(text)[0] <= max_width:
            return font
        size -= 2
    return ImageFont.truetype(FONT, 12)


canvas = base_gradient()
add_glow(canvas, 170, 180, 300, TEAL, 0.22)      # свечение вокруг логотипа
add_glow(canvas, 470, 90, 320, TEAL, 0.10)       # лёгкий свет справа сверху
canvas = canvas.convert("RGBA")

# Промежуточный результат: только градиент и свечение, без иконки и текста.
# Используется как фон сплэш-экрана (SplashScreen.kt).
canvas.convert("RGB").save(SPLASH_BG, "PNG", optimize=True)

# ---------- Логотип ----------
icon_size = 200
icon_x, icon_y = 48, (H - icon_size) // 2

icon = Image.open(ICON).convert("RGBA").resize((icon_size, icon_size), Image.LANCZOS)
mask = rounded_mask(icon_size, 44)

# мягкая тень под иконкой
shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
shadow.paste(Image.new("RGBA", (icon_size, icon_size), (0, 0, 0, 140)), (icon_x, icon_y + 8), mask)
shadow = shadow.filter(ImageFilter.GaussianBlur(10))
canvas = Image.alpha_composite(canvas, shadow)

canvas.paste(icon, (icon_x, icon_y), mask)

# тонкая бирюзовая рамка поверх иконки
ring = Image.new("RGBA", (W, H), (0, 0, 0, 0))
ImageDraw.Draw(ring).rounded_rectangle(
    (icon_x, icon_y, icon_x + icon_size - 1, icon_y + icon_size - 1),
    radius=44,
    outline=(TEAL[0], TEAL[1], TEAL[2], 110),
    width=2,
)
canvas = Image.alpha_composite(canvas, ring)

# ---------- Надпись ----------
text_left = icon_x + icon_size + 32          # 280
text_right = W - 40                          # 600
head_font = fit_font("MelTiVi", text_right - text_left, max_size=92)

part_a, part_b = "Mel", "TiVi"
bbox_a = head_font.getbbox(part_a)
bbox_b = head_font.getbbox(part_b)
width_a = bbox_a[2] - bbox_a[0]
width_b = bbox_b[2] - bbox_b[0]
total_w = width_a + width_b

top = bbox_a[1]
bottom = max(bbox_a[3], bbox_b[3])
text_y = (H - (bottom - top)) // 2 - top

layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
draw = ImageDraw.Draw(layer)
x = text_left + (text_right - text_left - total_w) // 2
draw.text((x, text_y), part_a, font=head_font, fill=(WHITE[0], WHITE[1], WHITE[2], 255))
# сдвиг с учётом левого/правого бокового пробела буквы
x2 = x + width_a - (bbox_b[0] - bbox_a[0])
draw.text((x2, text_y), part_b, font=head_font, fill=(TEAL[0], TEAL[1], TEAL[2], 255))

# мягкое свечение под текстом для читаемости
glow = layer.filter(ImageFilter.GaussianBlur(6))
canvas = Image.alpha_composite(canvas, glow)
canvas = Image.alpha_composite(canvas, layer)

# ---------- Сохранение ----------
canvas.convert("RGB").save(BANNER, "PNG", optimize=True)
print("saved", BANNER, os.path.getsize(BANNER), "bytes")
print("saved", SPLASH_BG, os.path.getsize(SPLASH_BG), "bytes")
