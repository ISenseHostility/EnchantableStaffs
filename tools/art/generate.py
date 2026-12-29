"""Generates the Enchantable Staffs pixel art: icon, banner, section headers, badges and feature icons. Everything is
drawn on a small canvas and scaled up with nearest-neighbour.

    python3 tools/art/generate.py            # writes docs/images/**
    python3 tools/art/generate.py banner     # only the files with "banner" in their path

The icon, the banner and the headers move. They are drawn frame by frame, and frame 0 is the still picture: it is the
PNG, and the first frame of the GIF. Don't delete the PNGs, older versions of the CurseForge page load them.
"""
import itertools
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

FRAME_MS = 80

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
    """Saves RGBA images as an endless GIF, scaled up. All frames share one palette, or colours would flicker."""
    seen, still = {}, 0
    for f in frames:
        for count, c in f.getcolors(f.width * f.height):
            if c[3]:
                seen[c] = seen.get(c, 0) + count
        still = still or len(seen)
    # The colours of the still picture come first, because those have to stay as they are.
    first = {c: i for i, c in enumerate(seen)}
    palette, index = shared_palette(sorted(seen, key=lambda c: (first[c] >= still, -seen[c], c)), still)
    # 0 is see-through: the corners, and in later frames also whatever did not change.
    indexed = [[index.get(p, 0) for p in zip(*[iter(f.tobytes())] * 4)] for f in frames]
    out = []
    for i, pixels in enumerate(indexed):
        if i:
            pixels = [0 if p == before else p for p, before in zip(pixels, indexed[i - 1])]
        image = Image.frombytes("P", frames[i].size, bytes(pixels))
        image.putpalette([0, 0, 0] + [v for c in palette for v in c[:3]])
        out.append(image.resize((image.width * scale, image.height * scale), Image.NEAREST))
    out[0].save(path, save_all=True, append_images=out[1:], duration=delay, loop=0, transparency=0, disposal=1,
                optimize=False)


def shared_palette(colors, still):
    """At most 255 colours, and the entry (from 1) of each of the given ones. If there are more, colours after the first
    `still` share the entry of an earlier one that looks nearly the same."""
    for apart in itertools.count(0, 2):
        same, palette = {}, []
        for i, c in enumerate(colors):
            near = min(palette, key=lambda p: math.dist(p, c)) if apart and (i >= still or still > 255) else None
            if near and math.dist(near, c) <= apart:
                same[c] = near
            else:
                same[c] = c
                palette.append(c)
        if len(palette) < 256:
            palette.sort()
            return palette, {c: palette.index(near) + 1 for c, near in same.items()}


def save_moving(draw, scale, frames, *path):
    """Saves the PNG, which is frame 0, and the GIF of the whole loop."""
    pictures = [draw(frame) for frame in range(frames)]
    save(upscale(pictures[0], scale), *path[:-1], path[-1] + ".png")
    save_gif(pictures, os.path.join(OUT, *path[:-1], path[-1] + ".gif"), scale, FRAME_MS)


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


# ----------------------------------------------------------------------------- moving icons
HEADER_FRAMES = 24


def recolored(img, change):
    """A copy where change(x, y, color) picks the colour of every opaque pixel."""
    out = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            c = img.getpixel((x, y))
            if c[3]:
                out.putpixel((x, y), change(x, y, c))
    return out


def shine(img, at):
    """A shine from the top left. `at` is where it is, counted in pixels along both sides."""
    return recolored(img, lambda x, y, c: mix(c, WHITE, (0.45, 0.8, 0.45)[at - x - y]) if c != NAVY and 0 <= at - x - y < 3 else c)


def turned_gear(turn):
    """The gear between two teeth: at turn 1 every tooth would be where the next one was."""
    img = canvas(12, 12)
    for y in range(12):
        for x in range(12):
            dx, dy = x - 5.5, y - 5.5
            tooth = abs((math.atan2(dy, dx) / math.tau * 8 - turn) % 1 - 0.5)
            if 1.6 < math.hypot(dx, dy) < (6.3 if tooth > 0.25 else 4.7):
                img.putpixel((x, y), SILVER if dx + dy < 0 else SILVER_DARK)
    return img


def spread_layers(gap):
    """The three layers, with the top and the bottom one `gap` pixels away from their place."""
    img = canvas(16, 16)
    for color, top in ((CYAN, 6 + gap), (LILAC, 3), (PURPLE, -gap)):
        layer = canvas(16, 16)
        for i, half in enumerate((1, 3, 5, 3, 1)):
            for x in range(8 - half, 8 + half):
                put(layer, x, 2 + top + i, color)
        img.alpha_composite(outline(layer, NAVY))
    return img


def moving_icon(name, frame):
    """The icon of a header on this frame. Each of them moves in its own way, and starts from `icon`."""
    img = icon(name)
    beat = frame % 12

    def dot(x, y, color):
        """Something loose in front of the icon."""
        if 0 <= x < 16 and 0 <= y < 16:
            put(img, x, y, color)
    if name == "book":  # the page turns, and the lines are written again
        ink = PARCHMENT_DARK
        written = (frame - 9) * 3 if frame > 8 else 0
        fold = 14 - (frame - 2) * 2 if 2 <= frame < 8 else None
        if 2 <= frame < 22:
            def page(x, y, c):
                if x < 4 or c not in (ink, PARCHMENT):
                    return c
                if fold and fold <= x < fold + 2:
                    return WHITE
                if c == ink and (not fold or x >= fold) and x - 5 + (y - 5) // 2 * 9 >= written:
                    return PARCHMENT
                return c
            img = recolored(img, page)
    elif name == "scroll":  # the spell on it lights up, line after line
        glow_at = (frame - 2) / 2
        img = recolored(img, lambda x, y, c: mix(MAGENTA, c, min(1, abs(glow_at - y) / 4)) if frame and c == PARCHMENT_DARK else c)
    elif name == "star":
        img = shine(img, frame * 2 - 6)
        for x, y, first in ((2, 2, 5), (13, 11, 13)):
            if 0 <= frame - first < 6:
                sparkle(img, x, y, WHITE) if 2 <= frame - first < 4 else dot(x, y, GOLD_LIGHT)
    elif name == "staff":  # the orb glows, and throws sparks
        lit = (1 - math.cos(frame / HEADER_FRAMES * math.tau)) / 2
        img = recolored(img, lambda x, y, c: mix(c, CYAN_LIGHT, round(lit * 4) / 6) if c in (CYAN, CYAN_DARK) else c)
        for dx, dy, first in ((1, -1, 4), (-1, -1, 9), (1, 1, 13), (1, -1, 17)):
            age = frame - first
            if 0 <= age < 5:
                far = 4 + age // 2
                dot(11 + (dx * far if dy < 0 else 3), 5 + dy * far, CYAN_LIGHT if age < 3 else CYAN)
    elif name == "gem":  # it is used up, and fills again
        level = 13 - (frame - 6) * 0.7 if frame >= 6 else 2 + frame * 2.2
        if frame:
            img = recolored(img, lambda x, y, c: c if c == NAVY or (y >= level) else
                            WHITE if frame >= 6 and y >= level - 1 else mix(c, NAVY, 0.6))
    elif name == "hammer":  # it swings to the left, twice
        lean = (0, 0, 0, 1, 2, 3, 3, 2, 1, 0, 0, 0)[beat]
        still, img = img, canvas(16, 16)
        for y in range(16):
            row = still.crop((0, y, 16, y + 1))
            img.paste(row, (-round(lean * max(0, 13 - y) / 10), y))
        if lean == 3:
            dot(0, 9 - beat, GOLD_LIGHT)
            dot(0, 2 + beat, GOLD_LIGHT)
    elif name == "potion":  # it fizzes
        for x, first in ((7, 1), (9, 6), (6, 11), (8, 15)):
            age = frame - first
            if 0 <= age < 8:
                dot(x, 12 - age // 2, (255, 196, 255, 255))
        if 8 <= frame < 12 or 18 <= frame < 22:
            dot(8, 7, MAGENTA)
    elif name == "gear" and frame // 3:
        img = canvas(16, 16)
        img.alpha_composite(turned_gear(frame // 3 / 8), (2, 2))
        img = outline(img, NAVY)
    elif name == "download" and beat in (4, 5, 6, 7):  # the arrow drops into its tray
        rows, palette = ICON_MAPS[name]
        img = canvas(16, 16)
        img.alpha_composite(sprite(rows[-2:], palette), (2, 11))
        img.alpha_composite(sprite(rows[:-2], palette), (2, 3))
        img = outline(img, NAVY)
    elif name == "layers" and 5 <= frame < 20:
        img = spread_layers(1 if frame < 8 or frame > 16 else 2)
    return img


# ----------------------------------------------------------------------------- scenery
def blink(frame, frames, number):
    """How far out a star is: 0 is fully lit, 3 is gone. Each star goes out once per loop, never on frame 0."""
    age = frame - 1 - number * 7 % (frames - 7)
    return (1, 2, 3, 3, 2, 1)[age] if frame and 0 <= age < 6 else 0


def starfield(img, box, density, seed, colors=(WHITE, LAVENDER, LILAC), frame=0, frames=24):
    rnd = random.Random(seed)
    x0, y0, x1, y1 = box
    number = 0
    for y in range(y0, y1):
        fade = 1.0 - (y - y0) / max(1, y1 - y0)
        for x in range(x0, x1):
            if rnd.random() < density * fade:
                number += 1
                img.putpixel((x, y), mix(rnd.choice(colors), img.getpixel((x, y)), blink(frame, frames, number) / 3))


def twinkle(img, x, y, color, big, frame, frames, number):
    """A sparkle that shrinks to nothing and grows back once per loop."""
    size = (2 if big else 1) - blink(frame, frames, number)
    if size > 0:
        sparkle(img, x, y, color, size == 2)
    elif size == 0:
        put(img, x, y, color)


def magic_circle(img, cx, cy, r, color, dim, turn=0.0):
    """`turn` is in sixths of a full turn: after each of them the circle looks the same again. The runes go one way and
    the triangles the other."""
    turn *= math.tau / 6
    ring(img, cx, cy, r, color, 1.2)
    ring(img, cx, cy, r - 6, color, 1.0)
    ring(img, cx, cy, r * 0.42, dim, 1.0)
    # rune ticks between the rings
    for i in range(36):
        a = i / 36 * math.tau + turn
        rr = r - 3
        x, y = cx + math.cos(a) * rr, cy + math.sin(a) * rr
        put(img, round(x), round(y), color if i % 3 else dim)
        if i % 6 == 0:
            put(img, round(x + math.cos(a)), round(y + math.sin(a)), color)
    # two overlapping triangles
    for rot in (-turn, math.pi - turn):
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


BANNER_FRAMES = 48


def spell(img, age, path, colors):
    """A spell of a staff: magic gathers in the orb, flies to its target from age 0 on, and bursts there. `path` is the
    orb, a point that bends the way, and the target."""
    color, light, dark = colors
    for i in range(6 if -9 <= age < 0 else 0):
        a = i / 6 * math.tau + age * 0.12
        far = 10 - age * 1.1 - i % 2 * 2
        put(img, round(path[0][0] + math.cos(a) * far), round(path[0][1] + math.sin(a) * far), light if i % 2 else color)
    for tail in range(9, -1, -1):  # the last one is the head
        t = (age - tail * 0.35) / FLIGHT
        if (0.12 if tail else 0) <= t <= 1 and age <= FLIGHT:  # the tail starts outside the orb
            x, y = (round((1 - t) ** 2 * p0 + 2 * t * (1 - t) * p1 + t * t * p2) for p0, p1, p2 in zip(*path))
            if tail == 0:
                disc(img, x + 0.5, y + 0.5, 2.5, light)
                sparkle(img, x, y, WHITE)
            elif tail < 5:
                sparkle(img, x, y, color)
            else:
                put(img, x, y, color if tail < 7 else dark)
    burst = age - FLIGHT
    for i in range(8 if 0 <= burst < 7 else 0):
        a = (i + 0.5) / 8 * math.tau
        put(img, round(path[2][0] + math.cos(a) * (2 + burst * 1.3)), round(path[2][1] - 1 + math.sin(a) * (1 + burst)),
            (WHITE, light, light, color, color, dark, dark)[burst])


FLIGHT = 11
# When each staff casts a spell at the crystal below it: the x of the crystal, and the frame.
CASTS = {112: 10, 290: 27}


def make_banner(frame=0):
    """The banner. Frame 0 is the still one, the others are only for banner.gif."""
    w, h = 400, 130
    turn = frame / BANNER_FRAMES * math.tau

    def breath(phase=0.0):
        """From -1 to 1 and back, twice per loop. 0 on frame 0."""
        return (math.sin(2 * turn + phase) - math.sin(phase)) / (1 + abs(math.sin(phase)))
    img = canvas(w, h)
    dither_vertical(img, (0, 0, w, h), SKY)
    starfield(img, (0, 0, w, 96), 0.018, 3, frame=frame, frames=BANNER_FRAMES)
    rnd = random.Random(11)
    for number in range(14):
        twinkle(img, rnd.randrange(8, w - 8), rnd.randrange(4, 70), rnd.choice([WHITE, GOLD_LIGHT, CYAN_LIGHT]), rnd.random() < 0.3,
                frame, BANNER_FRAMES, number)
    magic_circle(img, w / 2, 58, 56, (132, 96, 222, 255), (98, 64, 178, 255), frame / BANNER_FRAMES)
    # back hills, front hills
    hills(img, 96, 5, 0.035, 0.6, (60, 32, 110, 255), (92, 54, 150, 255))
    hills(img, 108, 4, 0.05, 2.1, (38, 24, 78, 255), (70, 44, 130, 255))
    hills(img, 118, 3, 0.07, 4.0, NAVY, (58, 40, 112, 255))
    for x, hgt, col in ((40, 14, 0), (52, 9, 1), (342, 15, 1), (356, 9, 0), (290, 7, 0), (112, 7, 1), (200, 6, 0)):
        base = 118 + int(3 * math.sin(x * 0.07 + 4.0))
        c = (CYAN, CYAN_LIGHT, CYAN_DARK) if col == 0 else (MAGENTA, (255, 190, 255, 255), MAGENTA_DARK)
        shining = frame - CASTS.get(x, BANNER_FRAMES) - FLIGHT  # how long ago a spell hit it
        glow(img, x, base - hgt, 7 + round(1.4 * breath(x)) + (max(0, 6 - shining) if shining >= 0 else 0), c[0], 0.6)
        crystal(img, x, base, hgt, *c)
        # loose magic that rises from the larger ones
        for i in range(3 if hgt > 8 else 0):
            age = frame - 3 - i * 13 - x % 7
            if 0 <= age < 14:
                put(img, x + i * 2 - 2 + age // 4 % 2, base - hgt - 1 - age // 2, c[1] if age < 7 else c[0])
    # staffs on both sides, the right one mirrored
    hover = round(1.2 * math.sin(turn))
    for x, orb_x, target, lift, colors, art in (
            (8, 68, 112, hover, (CYAN, CYAN_LIGHT, CYAN_DARK), {}),
            (w - 76, w - 68, 290, -hover, MAGENTA_ORB, {"shaft": GOLD_SHAFT, "metal": CYAN_METAL, "flip": True})):
        age = frame - CASTS[target]
        power = max(0, 9 + age) // 3 if age <= 0 else max(0, 3 - age // 2)  # the orb gets brighter until the spell leaves it
        glow(img, orb_x, 24 + lift, 20 + round(breath()) + power, colors[0], 0.8 + power * 0.1)
        lit = (mix(colors[0], colors[1], power / 5), colors[1], mix(colors[2], colors[0], power / 5))
        staff = outline(pad(staff_sprite(66, orb_colors=lit, **art), 1), NAVY)
        img.alpha_composite(staff, (x, 14 + lift))
    for number, (x, y, c) in enumerate(((84, 46, CYAN_LIGHT), (52, 12, WHITE), (88, 16, CYAN), (316, 46, (255, 200, 255, 255)),
                                        (348, 12, WHITE), (312, 16, MAGENTA))):
        twinkle(img, x, y, c, True, frame, BANNER_FRAMES, number * 3 + 2)
    spell(img, frame - CASTS[112], ((63, 26), (78, 74), (112, 108)), (CYAN, CYAN_LIGHT, CYAN_DARK))
    spell(img, frame - CASTS[290], ((w - 64, 26), (w - 80, 74), (290, 110)), MAGENTA_ORB)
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


def make_header(title, icon_name, accent=(PURPLE_DARK, PLUM), width=None, frame=0):
    """A section header. Frame 0 is the still one, the others are only for the GIF."""
    w, h = width or header_width(title), 24
    img = canvas(w, h)
    body = canvas(w, h)
    d = ImageDraw.Draw(body)
    d.rounded_rectangle((1, 1, w - 2, h - 2), radius=3, fill=WHITE)
    strip = canvas(w, h)
    dither_horizontal(strip, (0, 0, w, h), [accent[0], accent[1], (30, 18, 66, 255)])
    starfield(strip, (110, 2, w - 4, h - 2), 0.05, zlib.crc32(title.encode()) & 0xFFFF, frame=frame, frames=HEADER_FRAMES)
    for y in range(h):
        for x in range(w):
            if body.getpixel((x, y))[3]:
                img.putpixel((x, y), strip.getpixel((x, y)))
    # top highlight / bottom shade
    for x in range(3, w - 3):
        put(img, x, 2, mix(img.getpixel((x, 2)), LILAC, 0.45))
        put(img, x, h - 3, mix(img.getpixel((x, h - 3)), NAVY_DEEP, 0.5))
    img = outline(img, NAVY)
    # decorative rune ring on the right: a light runs around it, and then the middle flares up
    ring(img, w - 22, h / 2, 7.5, (124, 92, 214, 255), 1.0)
    ring(img, w - 22, h / 2, 4, (96, 66, 180, 255), 1.0)
    for behind, c in ((3, LILAC), (2, LAVENDER), (1, CYAN_LIGHT), (0, WHITE)):
        a = (frame - 2 - behind * 0.6) / 16
        if frame and 0 <= a <= 1:
            put(img, math.floor(w - 22 + 7.5 * math.sin(a * math.tau)), math.floor(h / 2 - 7.5 * math.cos(a * math.tau)), c)
    sparkle(img, w - 22, h // 2, CYAN_LIGHT, 18 <= frame < 22)
    ic = moving_icon(icon_name, frame)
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


def main(only=""):
    """Writes the images whose path contains `only`."""
    def still(img, *path):
        if only in "/".join(path):
            save(img, *path)

    def moving(draw, scale, frames, *path):
        if only in "/".join(path):
            save_moving(draw, scale, frames, *path)

    moving(make_icon, 16, ICON_FRAMES, "icon")
    for version in ("1.20.1", "1.21.1"):
        path = os.path.join(ROOT, version, "common", "src", "main", "resources", "assets", "enchantable_staffs", "icon.png")
        if only in "icon" and os.path.isdir(os.path.dirname(path)):
            upscale(make_icon(), 4).save(path, optimize=True)
    moving(make_banner, 3, BANNER_FRAMES, "banner")
    header_w = max(header_width(title) for title, _ in HEADERS.values())
    for key, (title, ic) in HEADERS.items():
        moving(lambda frame, title=title, ic=ic: make_header(title, ic, width=header_w, frame=frame), 4, HEADER_FRAMES, "headers", key)
    # Badges are saved at twice the size the pages show them (pills at 30px, buttons at 63px;
    # see tools/docs/build_docs.py), so they stay sharp on high-DPI screens.
    for key, (label, value, color) in PILLS.items():
        still(upscale(make_pill(label, value, color), 4), "badges", key + ".png")
    for key, (label, title, ic) in BUTTONS.items():
        still(upscale(make_button(label, title, ic), 3), "badges", key + ".png")
    for name in list(ICON_MAPS) + ["staff", "staff_gold"]:
        still(upscale(icon(name), 2), "icons", name + ".png")
    print("written to", OUT)


if __name__ == "__main__":
    main(*sys.argv[1:2])
