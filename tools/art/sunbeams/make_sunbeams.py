"""Draws the sunlight (core/src/main/assets/custom/fork_sunbeams.png): three slanted shafts of different widths, 48x64 each, and the
pool of light they leave on the floor, 48x64 too (only its middle is used). White; fork/graphics/SunBeams gives them their colour.
Every shaft leans the same way, as sunlight does: SLANT pixels to the right for each pixel down.
python3 tools/art/sunbeams/make_sunbeams.py"""
import math, os
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), '../../../core/src/main/assets/custom/fork_sunbeams.png')
W, H, SLANT, FOOT = 48, 64, 0.5, 52   # FOOT: the line where the shafts touch the floor
LEVELS = 20                            # steps of light, so that it looks drawn and not smoothed


def stepped(a):
    return int(round(round(max(0, min(1, a)) * LEVELS) / LEVELS * 255))


def shaft(half):
    img = Image.new('RGBA', (W, H), (255, 255, 255, 0))
    for y in range(H):
        middle = W / 2 + (y - FOOT) * SLANT
        # thin where it comes in, a little wider at the floor; it fades in from above and ends round at the floor
        wide = half * (0.7 + 0.3 * y / FOOT)
        down = min(1, y / 36) ** 1.3 if y <= FOOT else 1 - (y - FOOT) / 5
        for x in range(W):
            d = abs(x + 0.5 - middle) / wide
            if y > FOOT:
                d = math.hypot(d, (y - FOOT) / 5)
            if d < 1 and down > 0:
                across = 1 if d < 0.55 else (1 - d) / 0.45
                img.putpixel((x, y), (255, 255, 255, stepped(across * down)))
    return img


def pool():
    img = Image.new('RGBA', (W, H), (255, 255, 255, 0))
    for y in range(H):
        for x in range(W):
            dy = (y + 0.5 - H / 2) / 13
            dx = (x + 0.5 - W / 2 - (y - H / 2) * SLANT) / 19
            d = math.hypot(dx, dy)
            if d < 1:
                img.putpixel((x, y), (255, 255, 255, stepped((1 - d) ** 0.8)))
    return img


sheet = Image.new('RGBA', (256, 64), (255, 255, 255, 0))
for i, part in enumerate([shaft(4), shaft(7), shaft(10), pool()]):
    sheet.paste(part, (i * W, 0))
sheet.save(OUT)
print('wrote', os.path.normpath(OUT))
