#!/usr/bin/env python3
"""Draws the UI art for Ripple Pond into src/main/resources/ui/.

Run from the repository root:   python3 tools/art/make_art.py

Needs Pillow. The logo lettering is rendered with Erica One (SIL Open Font License);
set RIPPLE_FONT to the path of EricaOne-Regular.ttf. Only the finished PNGs are shipped,
so the font itself is not part of the game.

Everything is drawn at 4x and scaled down, so edges are smooth. The look matches the
sprites in src/main/resources/sprites: flat colours, a dark navy outline, a light
highlight on top.
"""
import math
import os
import random
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

OUT = os.path.join(os.path.dirname(__file__), "..", "..", "src", "main", "resources", "ui")
FONT = os.environ.get(
    "RIPPLE_FONT", "/mnt/skills/examples/canvas-design/canvas-fonts/EricaOne-Regular.ttf")
SS = 4  # supersampling factor

NAVY = (18, 48, 63, 255)
WHITE = (255, 255, 255, 255)


def canvas(w, h):
    return Image.new("RGBA", (w * SS, h * SS), (0, 0, 0, 0))


def finish(img, w, h, name):
    img = img.resize((w, h), Image.LANCZOS)
    os.makedirs(OUT, exist_ok=True)
    img.save(os.path.join(OUT, name))
    print("wrote", name, img.size)
    return img


def s(v):
    return int(round(v * SS))


def poly(d, pts, fill, outline=None, width=0):
    d.polygon([(s(x), s(y)) for x, y in pts], fill=fill)
    if outline:
        d.line([(s(x), s(y)) for x, y in pts + [pts[0]]], fill=outline, width=s(width), joint="curve")


def ellipse(d, box, fill, outline=None, width=0):
    x0, y0, x1, y1 = box
    d.ellipse([s(x0), s(y0), s(x1), s(y1)], fill=fill, outline=outline, width=s(width))


def gradient(w, h, top, bottom):
    g = Image.new("RGBA", (w, h))
    px = g.load()
    for y in range(h):
        t = y / max(1, h - 1)
        c = tuple(int(top[i] + (bottom[i] - top[i]) * t) for i in range(4))
        for x in range(w):
            px[x, y] = c
    return g


def shift(mask, dx, dy):
    """Moves a mask without wrapping the pixels around the edge."""
    out = Image.new(mask.mode, mask.size, 0)
    out.paste(mask, (dx, dy))
    return out


def mask_fill(shape_alpha, fill_img):
    out = Image.new("RGBA", shape_alpha.size, (0, 0, 0, 0))
    out.paste(fill_img, (0, 0), shape_alpha)
    return out


# --------------------------------------------------------------------------- logo
def make_logo():
    W, H = 1000, 380
    font_big = ImageFont.truetype(FONT, s(190))
    font_small = ImageFont.truetype(FONT, s(150))
    img = canvas(W, H)

    def text_mask(text, font, cx, cy, stroke=0):
        m = Image.new("L", img.size, 0)
        ImageDraw.Draw(m).text((s(cx), s(cy)), text, font=font, anchor="mm",
                               fill=255, stroke_width=s(stroke), stroke_fill=255)
        return m

    lines = [("RIPPLE", font_big, W / 2, 115, (255, 224, 90, 255), (247, 148, 29, 255)),
             ("POND", font_small, W / 2, 270, (150, 240, 190, 255), (36, 170, 140, 255))]

    # soft ground shadow
    shadow = Image.new("L", img.size, 0)
    for text, font, cx, cy, _, _ in lines:
        shadow = ImageChops.lighter(shadow, text_mask(text, font, cx, cy + 24, 10))
    shadow = shadow.filter(ImageFilter.GaussianBlur(s(10)))
    img.paste((8, 30, 45, 120), (0, 0), shadow)

    for text, font, cx, cy, top, bottom in lines:
        outline = text_mask(text, font, cx, cy, 9)
        # extrude: stack the outline shape downward, darker at the bottom
        for i in range(18, 0, -1):
            shifted = shift(outline, 0, s(i))
            shade = tuple(int(c * (0.35 + 0.012 * (18 - i))) for c in bottom[:3]) + (255,)
            img.paste(shade, (0, 0), shifted)
        img.paste(NAVY, (0, 0), outline)
        body = text_mask(text, font, cx, cy, 0)
        fill = gradient(img.size[0], img.size[1], top, bottom)
        # gradient only over the letters' vertical band
        band = Image.new("RGBA", img.size, (0, 0, 0, 0))
        band.paste(gradient(img.size[0], s(190), top, bottom), (0, s(cy - 95)))
        img.alpha_composite(mask_fill(body, band))
        # glossy top rim
        rim = ImageChops.subtract(body, shift(body, 0, s(5)))
        img.paste((255, 255, 255, 150), (0, 0), rim.filter(ImageFilter.GaussianBlur(s(1))))
    d = ImageDraw.Draw(img)
    # sparkles
    for x, y, r in [(150, 55, 22), (860, 80, 16), (905, 265, 20), (95, 285, 13)]:
        poly(d, [(x, y - r), (x + r * .28, y - r * .28), (x + r, y), (x + r * .28, y + r * .28),
                 (x, y + r), (x - r * .28, y + r * .28), (x - r, y), (x - r * .28, y - r * .28)],
             WHITE)
    finish(img, W, H, "logo.png")


# --------------------------------------------------------------------------- icons
def make_icons():
    # heart
    img = canvas(96, 96)
    d = ImageDraw.Draw(img)
    heart = [(48, 86), (10, 48), (8, 30), (18, 15), (33, 12), (48, 26), (63, 12), (78, 15), (88, 30),
             (86, 48)]
    for outline in (True, False):
        col = NAVY if outline else (236, 82, 98, 255)
        grow = 5 if outline else 0
        ellipse(d, (13 - grow, 11 - grow, 49 + grow, 47 + grow), col)
        ellipse(d, (47 - grow, 11 - grow, 83 + grow, 47 + grow), col)
        poly(d, [(13 - grow, 36), (83 + grow, 36), (48, 86 + grow)], col)
        if outline:
            poly(d, [(8, 33), (88, 33), (48, 92)], col)
    ellipse(d, (22, 20, 36, 32), (255, 255, 255, 190))
    finish(img, 96, 96, "icon_heart.png")

    # bolt
    img = canvas(96, 96)
    d = ImageDraw.Draw(img)
    bolt = [(56, 6), (20, 54), (44, 54), (34, 90), (78, 38), (54, 38), (66, 6)]
    poly(d, bolt, NAVY, NAVY, 10)
    poly(d, bolt, (255, 206, 52, 255))
    poly(d, [(56, 6), (44, 28), (58, 28), (66, 6)], (255, 240, 150, 255))
    finish(img, 96, 96, "icon_bolt.png")

    # star
    img = canvas(96, 96)
    d = ImageDraw.Draw(img)
    pts = []
    for i in range(10):
        r = 44 if i % 2 == 0 else 19
        a = -math.pi / 2 + i * math.pi / 5
        pts.append((48 + r * math.cos(a), 52 + r * math.sin(a)))
    poly(d, pts, NAVY, NAVY, 9)
    poly(d, pts, (79, 209, 179, 255))
    poly(d, [pts[0], pts[1], (48, 52), pts[9]], (160, 244, 224, 255))
    finish(img, 96, 96, "icon_star.png")

    # stopwatch (turns)
    img = canvas(96, 96)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([s(40), s(4), s(56), s(16)], radius=s(4), fill=NAVY)
    ellipse(d, (10, 14, 86, 90), NAVY)
    ellipse(d, (17, 21, 79, 83), (246, 246, 236, 255))
    ellipse(d, (17, 21, 79, 83), None, (86, 168, 214, 255), 6)
    for i in range(12):
        a = i * math.pi / 6
        d.line([(s(48 + 25 * math.sin(a)), s(52 - 25 * math.cos(a))),
                (s(48 + 29 * math.sin(a)), s(52 - 29 * math.cos(a)))], fill=NAVY, width=s(2.5))
    d.line([(s(48), s(52)), (s(48), s(34))], fill=NAVY, width=s(5))
    d.line([(s(48), s(52)), (s(62), s(58))], fill=NAVY, width=s(5))
    ellipse(d, (43, 47, 53, 57), (236, 82, 98, 255))
    finish(img, 96, 96, "icon_turn.png")


# --------------------------------------------------------------------------- decor
def make_decor():
    # grass tuft
    img = canvas(64, 64)
    d = ImageDraw.Draw(img)
    blades = [(32, 58, 12, 14, 7, (86, 150, 60)), (32, 58, 30, 4, 8, (110, 178, 72)),
              (32, 58, 52, 16, 7, (86, 150, 60)), (32, 58, 22, 22, 6, (138, 200, 90)),
              (32, 58, 42, 22, 6, (138, 200, 90))]
    for x0, y0, x1, y1, w, c in blades:
        poly(d, [(x0 - w, y0), (x1, y1), (x0 + w, y0)], c + (255,), (44, 98, 52, 255), 2)
    finish(img, 64, 64, "grass.png")

    # flowers
    for name, petal, centre in [("flower_pink", (255, 143, 177), (255, 213, 79)),
                                ("flower_white", (255, 255, 255), (255, 183, 77)),
                                ("flower_yellow", (255, 224, 102), (230, 120, 60))]:
        img = canvas(48, 56)
        d = ImageDraw.Draw(img)
        d.line([(s(24), s(52)), (s(24), s(26))], fill=(64, 130, 70, 255), width=s(4))
        poly(d, [(24, 42), (38, 34), (30, 46)], (92, 168, 84, 255), (44, 98, 52, 255), 1.5)
        for i in range(5):
            a = -math.pi / 2 + i * 2 * math.pi / 5
            cx, cy = 24 + 10 * math.cos(a), 22 + 10 * math.sin(a)
            ellipse(d, (cx - 8.5, cy - 8.5, cx + 8.5, cy + 8.5), petal + (255,), NAVY, 1.8)
        ellipse(d, (17, 15, 31, 29), centre + (255,), NAVY, 1.8)
        finish(img, 48, 56, name + ".png")

    # rock
    img = canvas(72, 56)
    d = ImageDraw.Draw(img)
    rock = [(6, 46), (10, 26), (24, 12), (46, 10), (62, 24), (66, 46), (50, 52), (20, 52)]
    poly(d, rock, (150, 160, 168, 255), NAVY, 3)
    poly(d, [(10, 26), (24, 12), (46, 10), (40, 24), (20, 30)], (196, 205, 212, 255))
    poly(d, [(66, 46), (62, 24), (50, 28), (48, 50)], (112, 124, 134, 255))
    finish(img, 72, 56, "rock.png")

    # bush
    img = canvas(96, 90)
    d = ImageDraw.Draw(img)
    for x, y, r in [(26, 48, 22), (70, 48, 22), (48, 34, 28), (48, 56, 24)]:
        ellipse(d, (x - r - 3, y - r - 3, x + r + 3, y + r + 3), NAVY)
    for x, y, r, c in [(26, 48, 22, (84, 156, 66)), (70, 48, 22, (84, 156, 66)),
                       (48, 34, 28, (102, 176, 80)), (48, 56, 24, (92, 164, 72))]:
        ellipse(d, (x - r, y - r, x + r, y + r), c + (255,))
    for x, y in [(36, 24), (58, 30), (46, 18)]:
        ellipse(d, (x - 6, y - 4, x + 6, y + 2), (166, 220, 120, 255))
    for x, y in [(30, 52), (62, 56), (48, 44)]:
        ellipse(d, (x - 4, y - 4, x + 4, y + 4), (232, 72, 90, 255), NAVY, 1.2)
    finish(img, 96, 90, "bush.png")

    # bubble
    img = canvas(48, 48)
    d = ImageDraw.Draw(img)
    ellipse(d, (4, 4, 44, 44), (220, 245, 255, 70), (235, 250, 255, 220), 3)
    ellipse(d, (12, 11, 22, 19), (255, 255, 255, 230))
    finish(img, 48, 48, "bubble.png")

    # sparkle
    img = canvas(48, 48)
    d = ImageDraw.Draw(img)
    r = 22
    poly(d, [(24, 24 - r), (24 + 5, 24 - 5), (24 + r, 24), (24 + 5, 24 + 5), (24, 24 + r),
             (24 - 5, 24 + 5), (24 - r, 24), (24 - 5, 24 - 5)], (255, 244, 170, 255))
    ellipse(d, (18, 18, 30, 30), WHITE)
    finish(img, 48, 48, "sparkle.png")

    # floating leaf
    img = canvas(64, 40)
    d = ImageDraw.Draw(img)
    leaf = [(4, 20), (18, 7), (40, 5), (60, 18), (42, 33), (18, 33)]
    poly(d, leaf, (126, 200, 90, 255), NAVY, 2.5)
    poly(d, [(4, 20), (18, 7), (40, 5), (60, 18), (30, 16)], (170, 226, 120, 255))
    d.line([(s(6), s(20)), (s(54), s(18))], fill=(60, 120, 60, 255), width=s(2.5))
    finish(img, 64, 40, "leaf.png")

    # cloud-ish light blob for water glints
    img = canvas(96, 48)
    d = ImageDraw.Draw(img)
    ellipse(d, (6, 10, 90, 38), (255, 255, 255, 60))
    ellipse(d, (22, 16, 74, 32), (255, 255, 255, 70))
    finish(img.filter(ImageFilter.GaussianBlur(s(3))), 96, 48, "glint.png")


# --------------------------------------------------------------------------- app icon
def make_app_icon():
    frog_path = os.path.join(OUT, "..", "sprites", "frog.png")
    size = 256
    img = canvas(size, size)
    d = ImageDraw.Draw(img)
    ellipse(d, (6, 6, 250, 250), NAVY)
    ellipse(d, (14, 14, 242, 242), (42, 122, 153, 255))
    ellipse(d, (30, 140, 226, 236), (36, 106, 136, 255))
    img = img.resize((size, size), Image.LANCZOS)
    pad_cx = None
    # lily pad
    pad = Image.open(os.path.join(OUT, "..", "sprites", "lilypad.png")).resize((190, 190), Image.LANCZOS)
    img.alpha_composite(pad, (33, 52))
    frog = Image.open(frog_path).resize((150, 150), Image.LANCZOS)
    img.alpha_composite(frog, (53, 48))
    # round the corners with a circle mask
    m = Image.new("L", (size, size), 0)
    ImageDraw.Draw(m).ellipse([0, 0, size - 1, size - 1], fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(img, (0, 0), m)
    os.makedirs(OUT, exist_ok=True)
    out.save(os.path.join(OUT, "app_icon.png"))
    print("wrote app_icon.png", out.size)


if __name__ == "__main__":
    if not os.path.exists(FONT):
        sys.exit("font not found: " + FONT + " (set RIPPLE_FONT)")
    make_logo()
    make_icons()
    make_decor()
    make_app_icon()
