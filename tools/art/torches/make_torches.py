"""Draws the fork's torches (core/src/main/assets/custom/fork_torches.png), 16x16 each, left to right:
a lit torch on a wall, the same gone cold, a lit standing torch, the same gone cold.
The flame itself is Shattered's flame particles; these are the iron and the wood under it.
python3 tools/art/torches/make_torches.py"""
import os, sys
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), '../../../core/src/main/assets/custom/fork_torches.png')
IRON, IRON_HI, IRON_DK = (59, 55, 53), (107, 98, 92), (38, 35, 34)
WOOD, WOOD_HI = (90, 58, 30), (126, 85, 48)
EMBER, EMBER_HI = (255, 154, 60), (255, 207, 106)
CHAR = (29, 26, 25)
OUTLINE = (20, 17, 15)

def px(img, x, y, c):
    img.putpixel((x, y), c + (255,))

def wall(img, ox, lit):
    for y in range(8, 13):                 # plate on the wall
        for x in range(6, 10): px(img, ox + x, y, IRON_DK)
        px(img, ox + 6, y, IRON)
    for x in range(5, 11): px(img, ox + x, 10, IRON)   # arm
    for y in range(5, 12):                 # handle
        px(img, ox + 7, y, WOOD_HI); px(img, ox + 8, y, WOOD)
    for x in range(6, 10): px(img, ox + x, 4, IRON); px(img, ox + x, 5, IRON_DK)   # cup
    px(img, ox + 6, 4, IRON_HI)
    top(img, ox, 3, lit)

def standing(img, ox, lit):
    for y in range(5, 15):                 # pole
        px(img, ox + 7, y, WOOD_HI); px(img, ox + 8, y, WOOD)
    for x, y in ((5, 15), (6, 14), (9, 14), (10, 15), (7, 15), (8, 15)): px(img, ox + x, y, IRON)   # feet
    for x in range(6, 10): px(img, ox + x, 3, IRON); px(img, ox + x, 4, IRON_DK)
    px(img, ox + 6, 3, IRON_HI)
    top(img, ox, 2, lit)

def top(img, ox, y, lit):
    if lit:
        px(img, ox + 7, y, EMBER_HI); px(img, ox + 8, y, EMBER); px(img, ox + 7, y - 1, EMBER)
    else:
        px(img, ox + 7, y, CHAR); px(img, ox + 8, y, CHAR)

def outline(img):
    src = img.copy()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            if src.getpixel((x, y))[3]: continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and src.getpixel((nx, ny))[3] and (nx // 16) == (x // 16):
                    px(img, x, y, OUTLINE); break

img = Image.new('RGBA', (64, 16), (0, 0, 0, 0))
wall(img, 0, True); wall(img, 16, False); standing(img, 32, True); standing(img, 48, False)
outline(img)
img.save(OUT)
print('wrote', os.path.normpath(OUT))
