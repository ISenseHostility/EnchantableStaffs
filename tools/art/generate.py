"""Generates the Enchantable Staffs pixel art: icon (still and animated), banner, section headers, badges and
feature icons. Everything is drawn on a small canvas and scaled up with nearest-neighbour.

    python3 tools/art/generate.py            # writes docs/images/**
"""
import math
import os
import random
import sys
import zlib

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(__file__))
import pixfont  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "docs", "images")

# ----------------------------------------------------------------------------- palette
CLEAR = (0, 0, 0, 0)
NAVY = (27, 24, 54, 255)
NAVY_DEEP = (15, 12, 32, 255)
INK = (46, 36, 88, 255)
WHITE = (255, 255, 255, 255)
LAVENDER = (214, 198, 255, 255)
LILAC = (166, 140, 238, 255)
PURPLE = (124, 82, 226, 255)
PURPLE_DARK = (78, 46, 156, 255)
PLUM = (52, 30, 104, 255)
MAGENTA = (226, 84, 232, 255)
MAGENTA_DARK = (150, 40, 170, 255)
CYAN = (96, 236, 220, 255)
CYAN_LIGHT = (196, 255, 248, 255)
CYAN_DARK = (32, 156, 178, 255)
GOLD = (255, 211, 74, 255)
GOLD_LIGHT = (255, 238, 150, 255)
GOLD_DARK = (206, 140, 34, 255)
ORANGE = (255, 138, 61, 255)
RED = (234, 72, 90, 255)
RED_DARK = (160, 38, 60, 255)
GREEN = (98, 214, 104, 255)
GREEN_DARK = (46, 140, 70, 255)
BROWN = (150, 96, 52, 255)
BROWN_DARK = (96, 58, 30, 255)
PARCHMENT = (250, 234, 196, 255)
PARCHMENT_DARK = (214, 186, 136, 255)
SILVER = (206, 212, 228, 255)
SILVER_DARK = (134, 140, 166, 255)

SKY = [(16, 11, 40, 255), (30, 18, 68, 255), (50, 27, 100, 255), (80, 38, 132, 255), (118, 52, 156, 255), (160, 70, 170, 255)]

BAYER4 = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


# ----------------------------------------------------------------------------- helpers
def canvas(w, h, fill=CLEAR):
    return Image.new("RGBA", (w, h), fill)


def upscale(img, s):
    return img.resize((img.width * s, img.height * s), Image.NEAREST)


def save(img, *path):
    full = os.path.join(OUT, *path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full, optimize=True)
    return full


def save_gif(frames, path, scale, delay):
    """Saves RGBA images as an endless GIF, scaled up, in exactly the colours they have."""
    colors = sorted({c for f in frames for _, c in f.getcolors(f.width * f.height) if c[3]})
    if len(colors) > 255:
        raise ValueError(f"{len(colors)} colours do not fit in a GIF")
    # 0 is see-through: the corners, and in later frames also whatever did not change.
    index = {c: i + 1 for i, c in enumerate(colors)}
    indexed = [[index.get(p, 0) for p in zip(*[iter(f.tobytes())] * 4)] for f in frames]
    out = []
    for i, pixels in enumerate(indexed):
        if i:
            pixels = [0 if p == before else p for p, before in zip(pixels, indexed[i - 1])]
        image = Image.frombytes("P", frames[i].size, bytes(pixels))
        image.putpalette([0, 0, 0] + [v for c in colors for v in c[:3]])
        out.append(image.resize((image.width * scale, image.height * scale), Image.NEAREST))
    out[0].save(path, save_all=True, append_images=out[1:], duration=delay, loop=0, transparency=0, disposal=1,
                optimize=False)


def put(img, x, y, color):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((int(x), int(y)), color)


def opaque(img, x, y):
    return 0 <= x < img.width and 0 <= y < img.height and img.getpixel((x, y))[3] > 0


def outline(img, color=NAVY, diagonal=False):
    """Adds a 1px outline around every opaque shape (on transparent pixels only)."""
    out = img.copy()
    n = [(1, 0), (-1, 0), (0, 1), (0, -1)]
    if diagonal:
        n += [(1, 1), (-1, -1), (1, -1), (-1, 1)]
    for y in range(img.height):
        for x in range(img.width):
            if img.getpixel((x, y))[3] == 0 and any(opaque(img, x + dx, y + dy) for dx, dy in n):
                out.putpixel((x, y), color)
    return out


def pad(img, p):
    out = canvas(img.width + 2 * p, img.height + 2 * p)
    out.alpha_composite(img, (p, p))
    return out


def silhouette(img, color):
    out = canvas(img.width, img.height)
    for y in range(img.height):
        for x in range(img.width):
            if img.getpixel((x, y))[3] > 0:
                out.putpixel((x, y), color)
    return out


def dither_vertical(img, box, colors):
    """Vertical gradient through `colors`, ordered-dithered between neighbouring bands."""
    x0, y0, x1, y1 = box
    h = max(1, y1 - y0)
    steps = len(colors) - 1
    for y in range(y0, y1):
        t = (y - y0) / h * steps
        i = min(int(t), steps - 1)
        frac = t - i
        for x in range(x0, x1):
            c = colors[i + 1] if frac * 16 > BAYER4[y % 4][x % 4] + 0.5 else colors[i]
            img.putpixel((x, y), c)


def dither_horizontal(img, box, colors):
    x0, y0, x1, y1 = box
    w = max(1, x1 - x0)
    steps = len(colors) - 1
    for x in range(x0, x1):
        t = (x - x0) / w * steps
        i = min(int(t), steps - 1)
        frac = t - i
        for y in range(y0, y1):
            c = colors[i + 1] if frac * 16 > BAYER4[y % 4][x % 4] + 0.5 else colors[i]
            img.putpixel((x, y), c)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


# ----------------------------------------------------------------------------- text
def text_layer(text, fill, scale=1, shade=None, bold=False):
    """Text on a transparent layer; `shade` colours the lower part of each glyph."""
    w = pixfont.text_width(text, scale, bold)
    layer = canvas(max(1, w), pixfont.HEIGHT * scale)
    for x, y in pixfont.text_pixels(text, scale, bold):
        color = fill
        if shade is not None and y >= 4 * scale:
            color = shade
        layer.putpixel((x, y), color)
    return layer


def fancy_text(text, fill, scale=1, shade=None, line=NAVY, shadow=NAVY_DEEP, depth=1, bold=False):
    """Pixel text with a 1px outline and an extruded drop shadow (canvas pixels)."""
    layer = pad(text_layer(text, fill, scale, shade, bold), 1)
    framed = outline(layer, line, diagonal=True)
    out = canvas(framed.width, framed.height + depth)
    shadow_layer = silhouette(framed, shadow)
    for d in range(depth, 0, -1):
        out.alpha_composite(shadow_layer, (0, d))
    out.alpha_composite(framed, (0, 0))
    return out


# ----------------------------------------------------------------------------- sprites
def sprite(rows, palette):
    img = canvas(len(rows[0]), len(rows))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), palette[ch])
    return img


def disc(img, cx, cy, r, color):
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                put(img, x, y, color)


def ring(img, cx, cy, r, color, thickness=1.0):
    for y in range(int(cy - r - 2), int(cy + r + 3)):
        for x in range(int(cx - r - 2), int(cx + r + 3)):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if r - thickness / 2 <= d <= r + thickness / 2:
                put(img, x, y, color)


def thick_line(img, x0, y0, x1, y1, width, color_fn):
    """Draws a line `width` pixels thick; color_fn(t, side) picks the colour along it."""
    length = max(abs(x1 - x0), abs(y1 - y0))
    nx, ny = -(y1 - y0), (x1 - x0)
    norm = math.hypot(nx, ny) or 1
    nx, ny = nx / norm, ny / norm
    for i in range(int(length * 2) + 1):
        t = i / (length * 2)
        cx, cy = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
        for k in range(width):
            side = k - (width - 1) / 2
            put(img, round(cx + nx * side * 0.75), round(cy + ny * side * 0.75), color_fn(t, k))


def orb(img, cx, cy, r, base, light, dark):
    """A shaded sphere lit from the top-left, with a small specular highlight."""
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            nx, ny = (x + 0.5 - cx) / r, (y + 0.5 - cy) / r
            if nx * nx + ny * ny > 1:
                continue
            lit = -(nx + ny) / 1.414
            put(img, x, y, light if lit > 0.5 else dark if lit < -0.3 else base)
    hx, hy = int(cx - r * 0.5), int(cy - r * 0.5)
    put(img, hx, hy, WHITE)
    if r >= 4:
        put(img, hx + 1, hy, WHITE)
        put(img, hx, hy + 1, WHITE)


def staff_sprite(size, orb_colors=(CYAN, CYAN_LIGHT, CYAN_DARK), shaft=(BROWN, (186, 124, 70, 255), BROWN_DARK),
                 metal=(GOLD, GOLD_LIGHT, GOLD_DARK), flip=False):
    """A staff lying diagonally (bottom-left to top-right) with an orb in a metal claw, unoutlined."""
    img = canvas(size, size)
    r = max(2.6, size * 0.15)
    ocx, ocy = size - r - 1.5, r + 1.5
    width = 2 if size < 20 else (3 if size < 48 else 4)
    sx0, sy0 = ocx - r * 0.8, ocy + r * 0.8
    sx1, sy1 = 1.5 + width / 2, size - 1.5 - width / 2

    def shaft_color(t, k):
        palette = metal if (t < 0.1 or 0.46 < t < 0.52 or t > 0.96) else shaft
        if k == 0:
            return palette[1]
        if k == width - 1:
            return palette[2]
        return palette[0]
    thick_line(img, sx0, sy0, sx1, sy1, width, shaft_color)
    # claw: a metal arc cradling the lower-left half of the orb
    steps = int(r * 8)
    for i in range(steps + 1):
        a = math.radians(70 + 140 * i / steps)
        put(img, round(ocx + math.cos(a) * (r + 0.8) - 0.5), round(ocy + math.sin(a) * (r + 0.8) - 0.5),
            metal[0] if i % 4 else metal[2])
    orb(img, ocx, ocy, r, *orb_colors)
    if flip:
        img = img.transpose(Image.FLIP_LEFT_RIGHT)
    return img


MAGENTA_ORB = (MAGENTA, (255, 196, 255, 255), MAGENTA_DARK)
GOLD_SHAFT = (GOLD, GOLD_LIGHT, GOLD_DARK)
CYAN_METAL = (CYAN, CYAN_LIGHT, CYAN_DARK)
SILVER_METAL = (SILVER, WHITE, SILVER_DARK)


def sparkle(img, x, y, color, big=False):
    put(img, x, y, color)
    arms = 2 if big else 1
    for d in range(1, arms + 1):
        c = color if d == 1 else mix(color, (255, 255, 255), 0.0)
        for dx, dy in ((d, 0), (-d, 0), (0, d), (0, -d)):
            put(img, x + dx, y + dy, c)
    if big:
        put(img, x, y, WHITE)


# 16x16 feature icons (fill only; outlined automatically).
ICON_MAPS = {
    "heart": ([
        "..............",
        "..rr....rr....",
        ".rwrr..rrRr...",
        "rwrrrrrrrrRr..",
        "rrrrrrrrrrRr..",
        "rrrrrrrrrrRr..",
        ".rrrrrrrrRr...",
        "..rrrrrrRr....",
        "...rrrrRr.....",
        "....rrRr......",
        ".....rr.......",
    ], {"r": RED, "R": RED_DARK, "w": WHITE}),
    "skull": ([
        "...ssssss...",
        "..ssssssss..",
        ".ssssssssss.",
        ".ssssssssss.",
        ".sKKssssKKs.",
        ".sKKssssKKs.",
        ".ssssKKssss.",
        "..sssKKsss..",
        "..SsSsSsSs..",
        "...S.S.S....",
    ], {"s": SILVER, "S": SILVER_DARK, "K": NAVY}),
    "bolt": ([
        ".....yyyy",
        "....yyyy.",
        "...yyyy..",
        "..yyyy...",
        ".yyyyyyy.",
        "....yyy..",
        "...yyy...",
        "..yyY....",
        ".yyY.....",
        ".yY......",
        "yY.......",
    ], {"y": GOLD, "Y": GOLD_DARK}),
    "flame": ([
        "....o.....",
        "...oo.....",
        "...ooo..o.",
        "..oooo.oo.",
        ".oooyoooo.",
        ".ooyyyooo.",
        "oooyyyyooo",
        "oooywwyooo",
        "oooywwyooo",
        ".ooyyyyoo.",
        "..oooooo..",
    ], {"o": ORANGE, "y": GOLD, "w": GOLD_LIGHT}),
    "potion": ([
        "....bbbb....",
        "....bbbb....",
        ".....gg.....",
        ".....gg.....",
        "....gggg....",
        "..gmmmmmmg..",
        ".gmwmmmmmmg.",
        ".gmwmmmmmMg.",
        ".gmmmmmmmMg.",
        ".gmmmmmmMMg.",
        "..gMMMMMMg..",
        "...gggggg...",
    ], {"b": BROWN, "g": (200, 216, 255, 255), "m": MAGENTA, "M": MAGENTA_DARK, "w": WHITE}),
    "scroll": ([
        ".bBBBBBBBBb.",
        "bppppppppppb",
        ".pppppppppp.",
        ".pPPPPPPPpp.",
        ".pppppppppp.",
        ".pPPPPPPpppp",
        ".pppppppppp.",
        ".pPPPPPPPpp.",
        ".pppppppppp.",
        "bppppppppppb",
        ".bBBBBBBBBb.",
    ], {"b": BROWN, "B": BROWN_DARK, "p": PARCHMENT, "P": PARCHMENT_DARK}),
    "gem": ([
        "...cccccc...",
        "..cwccccCc..",
        ".cwccccccCc.",
        "cccccccccccC",
        ".cccccccccC.",
        "..ccccccCC..",
        "...cccCCc...",
        "....ccCc....",
        ".....cc.....",
    ], {"c": CYAN, "C": CYAN_DARK, "w": WHITE}),
    "wings": ([
        "ll..........ll",
        "lwl........lwl",
        "lwwl......lwwl",
        "lwwwl....lwwwl",
        ".lwwwl..lwwwl.",
        ".lwwwlllwwwwl.",
        "..lwwwllwwwl..",
        "..llwwllwwll..",
        "...llw..wll...",
        "....ll..ll....",
    ], {"l": LILAC, "w": WHITE}),
    "hammer": ([
        "..ssssss....",
        ".ssssssSs...",
        ".sSSSSSSs...",
        "..ssssss....",
        "....bb......",
        "....bb......",
        "....bb......",
        "....bb......",
        "....bB......",
        "....bB......",
        "....bB......",
    ], {"s": SILVER, "S": SILVER_DARK, "b": BROWN, "B": BROWN_DARK}),
    "book": ([
        ".pppppppppp.",
        "pPllllllllll",
        "pPlLLLLLLlll",
        "pPllllllllll",
        "pPlLLLLLlll.",
        "pPllllllllll",
        "pPlLLLLLLlll",
        "pPllllllllll",
        "pPPPPPPPPPPP",
        ".pppppppppp.",
    ], {"p": PURPLE, "P": PURPLE_DARK, "l": PARCHMENT, "L": PARCHMENT_DARK}),
    "gear": ([
        ".....ss.....",
        "..s..ss..s..",
        ".sssssssssS.",
        "..sssssssS..",
        "..ssS..SsS..",
        "ssssS..SSSSS",
        "ssssS..SSSSS",
        "..ssS..SSS..",
        "..ssSSSSSS..",
        ".sSSSSSSSSS.",
        "..S..SS..S..",
        ".....SS.....",
    ], {"s": SILVER, "S": SILVER_DARK}),
    "code": ([
        "llllllllllll",
        "lrlyly.....l".replace(".", "l"),
        "kkkkkkkkkkkk",
        "kkkkkkkkkkkk",
        "kgkkkkkkkkkk",
        "kkgkkkkkkkkk",
        "kkkgkkkkkkkk",
        "kkgkkkkkkkkk",
        "kgkkkggggkkk",
        "kkkkkkkkkkkk",
    ], {"l": LILAC, "r": RED, "y": GOLD, "k": INK, "g": GREEN}),
    "download": ([
        "....gggg....",
        "....gggg....",
        "....gggg....",
        "....gggg....",
        ".gggggggggg.",
        "..gggggggg..",
        "...gggggg...",
        "....gggg....",
        ".....gg.....",
        "w..........w",
        "wwwwwwwwwwww",
    ], {"g": GREEN, "w": WHITE}),
    "jar": ([
        "..yyyyyyyy..",
        "..YYYYYYYY..",
        "...gggggg...",
        ".gggggggggg.",
        "gwggggggggGg",
        "gwgmmmmmmmGg",
        "gwmmmmmmmmGg",
        "gmmpppppmmGg",
        "gmmpPPPpmmGg",
        "gmmpppppmmGg",
        "gmmmmmmmmmGg",
        ".gGGGGGGGGg.",
    ], {"y": GOLD, "Y": GOLD_DARK, "g": (206, 222, 255, 255), "G": (150, 164, 214, 255), "w": WHITE,
        "m": GREEN, "p": PARCHMENT, "P": BROWN}),
    "puzzle": ([
        "...yy.......",
        "..yyyy......",
        "yyyyyyyy....",
        "ywyyyyyy....",
        "yyyyyyyyyy..",
        "yyyyyyyyyyy.",
        "yyyyyyyyyyy.",
        "yyyyyyyyYY..",
        "yyyyyyyY....",
        "yyyyyyyY....",
        "YYYYYYYY....",
    ], {"y": GOLD, "Y": GOLD_DARK, "w": GOLD_LIGHT}),
    "cube": ([
        ".....gg.....",
        "...gggggg...",
        ".gggggggggg.",
        "ggggggggggggg"[:12],
        "bggggggggggB",
        "bbbgggggBBBB",
        "bbbbbggBBBBB",
        "bbbbbbBBBBBB",
        "bbbbbbBBBBBB",
        ".bbbbbBBBBB.",
        "...bbbBBB...",
        ".....bB.....",
    ], {"g": GREEN, "b": BROWN, "B": BROWN_DARK}),
    "star": ([
        ".....y.....",
        ".....y.....",
        "....yyy....",
        "yyyyyyyyyyy",
        ".yyyywyyyy.",
        "..yyyyyyy..",
        "..yyy.yyy..",
        ".yyY...Yyy.",
        ".yY.....Yy.",
    ], {"y": GOLD, "Y": GOLD_DARK, "w": WHITE}),
    "layers": ([
        ".....pp.....",
        "...pppppp...",
        ".pppppppppp.",
        "...pppppp...",
        ".l...pp...l.",
        ".lll....lll.",
        "...llllll...",
        ".c...ll...c.",
        ".ccc....ccc.",
        "...cccccc...",
        ".....cc.....",
    ], {"p": PURPLE, "l": LILAC, "c": CYAN}),
}


def icon(name, size=16):
    """A feature icon on a 16x16 canvas with a navy outline."""
    if name == "staff":
        art = staff_sprite(14)
    elif name == "staff_gold":
        art = staff_sprite(14, orb_colors=MAGENTA_ORB, shaft=GOLD_SHAFT, metal=CYAN_METAL)
    else:
        rows, palette = ICON_MAPS[name]
        art = sprite(rows, palette)
    img = canvas(size, size)
    img.alpha_composite(art, ((size - art.width) // 2, (size - art.height) // 2))
    return outline(img, NAVY)


# ----------------------------------------------------------------------------- scenery
def starfield(img, box, density, seed, colors=(WHITE, LAVENDER, LILAC)):
    rnd = random.Random(seed)
    x0, y0, x1, y1 = box
    for y in range(y0, y1):
        fade = 1.0 - (y - y0) / max(1, y1 - y0)
        for x in range(x0, x1):
            if rnd.random() < density * fade:
                img.putpixel((x, y), rnd.choice(colors))


def magic_circle(img, cx, cy, r, color, dim):
    ring(img, cx, cy, r, color, 1.2)
    ring(img, cx, cy, r - 6, color, 1.0)
    ring(img, cx, cy, r * 0.42, dim, 1.0)
    # rune ticks between the rings
    for i in range(36):
        a = i / 36 * math.tau
        rr = r - 3
        x, y = cx + math.cos(a) * rr, cy + math.sin(a) * rr
        put(img, round(x), round(y), color if i % 3 else dim)
        if i % 6 == 0:
            put(img, round(x + math.cos(a)), round(y + math.sin(a)), color)
    # two overlapping triangles
    for rot in (0, math.pi):
        pts = [(cx + math.cos(rot + k * math.tau / 3 - math.pi / 2) * (r - 6),
                cy + math.sin(rot + k * math.tau / 3 - math.pi / 2) * (r - 6)) for k in range(3)]
        for k in range(3):
            (ax, ay), (bx, by) = pts[k], pts[(k + 1) % 3]
            steps = int(max(abs(bx - ax), abs(by - ay))) + 1
            for s in range(steps + 1):
                put(img, round(ax + (bx - ax) * s / steps), round(ay + (by - ay) * s / steps), dim)


def hills(img, base, amp, freq, phase, color, top=None, seed=0):
    for x in range(img.width):
        h = base + amp * math.sin(x * freq + phase) + amp * 0.4 * math.sin(x * freq * 2.7 + phase * 1.7)
        h = int(round(h))
        for y in range(max(0, h), img.height):
            img.putpixel((x, y), color)
        if top is not None and 0 <= h < img.height:
            img.putpixel((x, h), top)


def crystal(img, x, base, height, color, light, dark):
    """An outlined crystal spike standing on `base`."""
    half = 1 if height < 8 else 2
    layer = canvas(2 * half + 5, height + 3)
    cx = half + 2
    for i in range(height):
        w = min(half, i // 2)
        for dx in range(-w, w + 1):
            c = light if dx < 0 else (dark if dx > 0 else color)
            layer.putpixel((cx + dx, 1 + i), c)
    layer.putpixel((cx, 1), WHITE)
    layer = outline(layer, NAVY)
    img.alpha_composite(layer, (x - cx, base - height - 1))


def glow(img, cx, cy, radius, color, strength=0.55):
    """Dithered halo: lightens the background towards `color` around a point."""
    for y in range(int(cy - radius), int(cy + radius) + 1):
        for x in range(int(cx - radius), int(cx + radius) + 1):
            if not (0 <= x < img.width and 0 <= y < img.height):
                continue
            d = math.hypot(x - cx, y - cy) / radius
            if d >= 1:
                continue
            t = (1 - d) ** 1.6 * strength
            if t * 16 > BAYER4[y % 4][x % 4] + 2:
                img.putpixel((x, y), mix(img.getpixel((x, y)), color, 0.35 + 0.3 * (1 - d)))


# ----------------------------------------------------------------------------- assets
ICON_FRAMES = 24
# How large a sparkle is in each frame: 0 is a single pixel, None is nothing at all.
TWINKLE = [1] * 5 + [2] * 3 + [1] * 3 + [0] * 2 + [None] * 5 + [0] * 2 + [1] * 4


def icon_sparkle(img, x, y, color, size):
    if size == 0:
        put(img, x, y, color)
    elif size:
        sparkle(img, x, y, color, size == 2)


def make_icon(frame=0):
    """The icon. Frame 0 is the still one, the others are only for icon.gif."""
    turn = frame / ICON_FRAMES * math.tau
    pulse = round(2 * (1 - math.cos(turn))) / 4  # brighter in five steps, brightest halfway
    hover = -round(1.2 * math.sin(turn))
    s = 32
    img = canvas(s, s)
    dither_vertical(img, (0, 0, s, s), [(70, 38, 132, 255), (48, 26, 98, 255), (26, 16, 60, 255)])
    sky = img.copy()
    starfield(img, (3, 3, s - 3, s - 10), 0.05, 7)
    stars = [(x, y) for y in range(s) for x in range(s) if img.getpixel((x, y)) != sky.getpixel((x, y))]
    for i, star in enumerate(stars):
        # The ones behind the orb would only peek out when the staff moves.
        behind = math.hypot(star[0] - 22, star[1] - 9) < 8
        if frame and (behind or (frame + i * 7) % ICON_FRAMES < 5):
            img.putpixel(star, sky.getpixel(star))
    ring(img, 15.5, 16.5, 11.0, mix((118, 86, 210, 255), LILAC, pulse * 0.7), 1.0)
    for i in range(16):
        a = i / 16 * math.tau + turn / 4
        put(img, round(15.5 + math.cos(a) * 8.6 - 0.5), round(16.5 + math.sin(a) * 8.6 - 0.5),
            (118, 86, 210, 255) if i % 2 else (92, 62, 176, 255))
    disc(img, 22.5, 9.5 + hover, 6.5 + pulse, (92, 64, 176, 255))
    disc(img, 22.5, 9.5 + hover, 5.5 + pulse, (112, 98, 206, 255))
    orb_colors = (mix(CYAN, CYAN_LIGHT, pulse * 0.5), CYAN_LIGHT, mix(CYAN_DARK, CYAN, pulse * 0.5))
    staff = outline(pad(staff_sprite(24, orb_colors), 1), NAVY)
    img.alpha_composite(staff, (3, 1 + hover))
    icon_sparkle(img, 7, 8, GOLD_LIGHT, TWINKLE[frame])
    icon_sparkle(img, 25, 23, CYAN_LIGHT, TWINKLE[-frame])
    # Loose magic that rises through the circle.
    for x, y, color, first in ((12, 26, LAVENDER, 8), (20, 28, LILAC, 5)):
        age = (first + frame) % ICON_FRAMES
        put(img, x + age // 6 % 2 - first // 6 % 2, y + first // 3 - age // 3, color)
    # rounded frame with a bevel
    mask = canvas(s, s)
    ImageDraw.Draw(mask).rounded_rectangle((1, 1, s - 2, s - 2), radius=5, fill=WHITE)
    framed = canvas(s, s)
    for y in range(s):
        for x in range(s):
            if mask.getpixel((x, y))[3]:
                framed.putpixel((x, y), img.getpixel((x, y)))
    framed = outline(framed, NAVY)
    for y in range(s):
        for x in range(s):
            px = framed.getpixel((x, y))
            if px[3] and px != NAVY:
                if not opaque_nonnavy(framed, x, y - 1):
                    framed.putpixel((x, y), mix(px, LILAC, 0.55))
                elif not opaque_nonnavy(framed, x, y + 1):
                    framed.putpixel((x, y), mix(px, NAVY_DEEP, 0.5))
    return framed


def opaque_nonnavy(img, x, y):
    return opaque(img, x, y) and img.getpixel((x, y)) != NAVY


def make_banner():
    w, h = 400, 130
    img = canvas(w, h)
    dither_vertical(img, (0, 0, w, h), SKY)
    starfield(img, (0, 0, w, 96), 0.018, 3)
    rnd = random.Random(11)
    for _ in range(14):
        sparkle(img, rnd.randrange(8, w - 8), rnd.randrange(4, 70), rnd.choice([WHITE, GOLD_LIGHT, CYAN_LIGHT]), rnd.random() < 0.3)
    magic_circle(img, w / 2, 58, 56, (132, 96, 222, 255), (98, 64, 178, 255))
    # back hills, front hills
    hills(img, 96, 5, 0.035, 0.6, (60, 32, 110, 255), (92, 54, 150, 255))
    hills(img, 108, 4, 0.05, 2.1, (38, 24, 78, 255), (70, 44, 130, 255))
    hills(img, 118, 3, 0.07, 4.0, NAVY, (58, 40, 112, 255))
    for x, hgt, col in ((40, 14, 0), (52, 9, 1), (342, 15, 1), (356, 9, 0), (290, 7, 0), (112, 7, 1), (200, 6, 0)):
        base = 118 + int(3 * math.sin(x * 0.07 + 4.0))
        c = (CYAN, CYAN_LIGHT, CYAN_DARK) if col == 0 else (MAGENTA, (255, 190, 255, 255), MAGENTA_DARK)
        glow(img, x, base - hgt, 7, c[0], 0.6)
        crystal(img, x, base, hgt, *c)
    # staffs on both sides
    glow(img, 68, 24, 20, CYAN, 0.8)
    left = outline(pad(staff_sprite(66), 1), NAVY)
    img.alpha_composite(left, (8, 14))
    glow(img, w - 68, 24, 20, MAGENTA, 0.8)
    right = outline(pad(staff_sprite(66, orb_colors=MAGENTA_ORB, shaft=GOLD_SHAFT, metal=CYAN_METAL, flip=True), 1), NAVY)
    img.alpha_composite(right, (w - 8 - right.width, 14))
    for x, y, c in ((84, 46, CYAN_LIGHT), (52, 12, WHITE), (88, 16, CYAN), (316, 46, (255, 200, 255, 255)),
                    (348, 12, WHITE), (312, 16, MAGENTA)):
        sparkle(img, x, y, c, True)
    # title
    line1 = fancy_text("Enchantable", WHITE, 3, shade=LAVENDER, depth=2, bold=True)
    line2 = fancy_text("Staffs", GOLD_LIGHT, 3, shade=GOLD, depth=2, bold=True)
    img.alpha_composite(line1, ((w - line1.width) // 2, 14))
    img.alpha_composite(line2, ((w - line2.width) // 2, 44))
    sub = fancy_text("spells  ·  staffs  ·  charge magic", LAVENDER, 1, depth=1, bold=True)
    img.alpha_composite(sub, ((w - sub.width) // 2, 80))
    return img


def header_width(title):
    return max(200, 25 + pixfont.text_width(title, 2, bold=True) + 44)


def make_header(title, icon_name, accent=(PURPLE_DARK, PLUM), width=None):
    w, h = width or header_width(title), 24
    img = canvas(w, h)
    body = canvas(w, h)
    d = ImageDraw.Draw(body)
    d.rounded_rectangle((1, 1, w - 2, h - 2), radius=3, fill=WHITE)
    strip = canvas(w, h)
    dither_horizontal(strip, (0, 0, w, h), [accent[0], accent[1], (30, 18, 66, 255)])
    starfield(strip, (110, 2, w - 4, h - 2), 0.05, zlib.crc32(title.encode()) & 0xFFFF)
    for y in range(h):
        for x in range(w):
            if body.getpixel((x, y))[3]:
                img.putpixel((x, y), strip.getpixel((x, y)))
    # top highlight / bottom shade
    for x in range(3, w - 3):
        put(img, x, 2, mix(img.getpixel((x, 2)), LILAC, 0.45))
        put(img, x, h - 3, mix(img.getpixel((x, h - 3)), NAVY_DEEP, 0.5))
    img = outline(img, NAVY)
    # decorative rune ring on the right
    ring(img, w - 22, h / 2, 7.5, (124, 92, 214, 255), 1.0)
    ring(img, w - 22, h / 2, 4, (96, 66, 180, 255), 1.0)
    sparkle(img, w - 22, h // 2, CYAN_LIGHT)
    ic = icon(icon_name)
    img.alpha_composite(ic, (5, 4))
    text = fancy_text(title, WHITE, 2, shade=LAVENDER, depth=1, bold=True)
    img.alpha_composite(text, (25, 3))
    return img


def make_pill(label, value, color, text_color=NAVY):
    lw = pixfont.text_width(label) + 8
    vw = pixfont.text_width(value) + 8
    w, h = lw + vw, 13
    img = canvas(w, h)
    for y in range(h):
        for x in range(w):
            img.putpixel((x, y), NAVY if x < lw else color)
    for x in range(lw, w):
        img.putpixel((x, 0), mix(color, WHITE, 0.35))
        img.putpixel((x, h - 1), mix(color, NAVY_DEEP, 0.35))
    for x in range(0, lw):
        img.putpixel((x, 0), INK)
    for (cx, cy) in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        img.putpixel((cx, cy), CLEAR)
    img = pad(img, 1)
    img = outline(img, NAVY_DEEP)
    for x, y in pixfont.text_pixels(label):
        img.putpixel((x + 5, y + 4), WHITE)
    for x, y in pixfont.text_pixels(value):
        img.putpixel((x + lw + 5, y + 4), text_color)
    return img


def make_button(label, title, icon_name, fill=(40, 32, 82, 255)):
    tw = pixfont.text_width(title, 2, bold=True)
    lw = pixfont.text_width(label)
    w = 44 + max(tw, lw) + 8
    h = 42
    img = canvas(w, h)
    ImageDraw.Draw(img).rounded_rectangle((1, 1, w - 2, h - 2), radius=5, fill=fill)
    for x in range(5, w - 5):
        put(img, x, 2, mix(fill, LILAC, 0.4))
        put(img, x, h - 3, mix(fill, NAVY_DEEP, 0.6))
    img = outline(img, NAVY_DEEP)
    ic = upscale(icon(icon_name), 2)
    img.alpha_composite(ic, (5, (h - ic.height) // 2))
    for x, y in pixfont.text_pixels(label):
        put(img, x + 43, y + 7, LILAC)
    title_layer = fancy_text(title, WHITE, 2, shade=LAVENDER, depth=0, line=NAVY_DEEP, bold=True)
    img.alpha_composite(title_layer, (42, 16))
    return img


HEADERS = {
    "about": ("About", "book"),
    "features": ("Features", "star"),
    "staffs": ("Staffs", "staff"),
    "spells": ("Spells", "scroll"),
    "charge": ("Charge", "gem"),
    "modifiers": ("Modifiers", "hammer"),
    "potions": ("Potions", "potion"),
    "config": ("Config", "gear"),
    "download": ("Download", "download"),
    "compatibility": ("Compatibility", "layers"),
}

PILLS = {
    "minecraft": ("MINECRAFT", "1.20.1 · 1.21.1 · 26.1-26.4.1", GREEN),
    "loaders": ("LOADERS", "FABRIC · FORGE · NEOFORGE", GOLD),
    "license": ("LICENSE", "MIT", (178, 140, 255, 255)),
    "side": ("SIDE", "CLIENT + SERVER", CYAN),
}

BUTTONS = {
    "requires-balm": ("REQUIRES", "Balm", "jar"),
    "requires-fabric-api": ("REQUIRES ON FABRIC", "Fabric API", "layers"),
    "source": ("SOURCE CODE", "GitHub", "code"),
    "curseforge": ("DOWNLOAD ON", "CurseForge", "download"),
}


def main():
    icon_img = make_icon()
    save(upscale(icon_img, 16), "icon.png")
    save_gif([make_icon(i) for i in range(ICON_FRAMES)], os.path.join(OUT, "icon.gif"), 16, 80)
    for version in ("1.20.1", "1.21.1"):
        path = os.path.join(ROOT, version, "common", "src", "main", "resources", "assets", "enchantable_staffs", "icon.png")
        if os.path.isdir(os.path.dirname(path)):
            upscale(icon_img, 4).save(path, optimize=True)
    save(upscale(make_banner(), 3), "banner.png")
    header_w = max(header_width(title) for title, _ in HEADERS.values())
    for key, (title, ic) in HEADERS.items():
        save(upscale(make_header(title, ic, width=header_w), 4), "headers", key + ".png")
    # Badges are saved at twice the size the pages show them (pills at 30px, buttons at 63px;
    # see tools/docs/build_docs.py), so they stay sharp on high-DPI screens.
    for key, (label, value, color) in PILLS.items():
        save(upscale(make_pill(label, value, color), 4), "badges", key + ".png")
    for key, (label, title, ic) in BUTTONS.items():
        save(upscale(make_button(label, title, ic), 3), "badges", key + ".png")
    for name in list(ICON_MAPS) + ["staff", "staff_gold"]:
        save(upscale(icon(name), 2), "icons", name + ".png")
    print("written to", OUT)


if __name__ == "__main__":
    main()
