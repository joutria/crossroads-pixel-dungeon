"""Grumbler costume for the Rogue, drawn from SPD's rogue.png (same frames and armor rows):
grey hood with two horns, blue fur, yellow eyes under a frown; with no armor, a grey hooded coat.
python3 grumbler.py ROGUE_PNG OUT_PNG"""
import sys
from PIL import Image

src = Image.open(sys.argv[1]).convert('RGBA')
out = src.copy()
W, H = 12, 15
cols = src.width // W
rows = 7

def hexc(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (255,)

HAIR = {'#85490c': '#3c3c48', '#ab5e10': '#55555f', '#623709': '#2a2a33', '#b88837': '#6a6a75', '#d19b3f': '#7c7c87'}
SKIN = {'#dcb497': '#4a72b8', '#ffdabf': '#5c88cf', '#be7f59': '#35558f', '#b89778': '#3e63a3', '#ffba8f': '#5c88cf', '#855938': '#25406f'}
EYE = '#000000'
YELLOW = hexc('#ffd23f')
BROW = hexc('#1d2f55')
HORN, HORN_TIP = hexc('#3f5d94'), hexc('#9db8e6')
#tier 0 underclothes become the coat
COAT = {'#7e7e7e': '#4a4a55', '#cccccc': '#6c6c78', '#ffffff': '#80808c', '#a3a3a3': '#5a5a66'}
COAT_SKIN = {'#dcb497': '#6c6c78', '#ffdabf': '#80808c', '#be7f59': '#4a4a55', '#b89778': '#5a5a66', '#855938': '#3c3c48', '#ffba8f': '#80808c'}
TOGGLE = hexc('#c8b070')

def h(p): return '#%02x%02x%02x' % p[:3]

skulls = range(8, 13)
for r in range(rows):
    for c in range(min(cols, 21)):
        if c in skulls: continue
        x0, y0 = c * W, r * H
        px = lambda x, y: src.getpixel((x0 + x, y0 + y))
        put = lambda x, y, col: out.putpixel((x0 + x, y0 + y), col)
        #the head: everything above the shoulders (the first row with clothes or the widest skin row)
        hair = [(x, y) for y in range(H) for x in range(W) if px(x, y)[3] and h(px(x, y)) in HAIR]
        if not hair: continue
        top = min(y for x, y in hair)
        eyes = [(x, y) for y in range(top, min(top + 7, H)) for x in range(W) if px(x, y)[3] and h(px(x, y)) == EYE]
        neck = (max(y for x, y in eyes) + 3) if eyes else top + 7
        for y in range(H):
            for x in range(W):
                p = px(x, y)
                if not p[3]: continue
                k = h(p)
                if k in HAIR and y < neck: put(x, y, hexc(HAIR[k]))
                elif k == EYE and y < neck: put(x, y, YELLOW)
                elif r == 0 and y >= neck and y < H - 2 and k in COAT_SKIN and 2 <= x <= 9: put(x, y, hexc(COAT_SKIN[k]))
                elif r == 0 and y >= neck and k in COAT: put(x, y, hexc(COAT[k]))
                elif k in SKIN: put(x, y, hexc(SKIN[k]))
        #the hood comes down both sides of the face to the chin
        HOOD_SIDE = hexc('#45454f')
        for y in range(top + 1, min(neck - 1, H)):
            row = [x for x in range(W) if px(x, y)[3]]
            if not row: continue
            for x in (min(row), max(row)):
                if h(px(x, y)) in SKIN or h(px(x, y)) in HAIR: put(x, y, HOOD_SIDE)
        #a frown just above each eye
        for x, y in eyes:
            if y - 1 >= 0 and px(x, y - 1)[3] and h(px(x, y - 1)) in SKIN: put(x, y - 1, BROW)
        #two horns out of the hood, at the ends of its top row
        xs = [x for x, y in hair if y == top]
        for hx in (min(xs), max(xs)):
            if top >= 1:
                put(hx, top - 1, HORN_TIP)
            put(hx, top, HORN)
        #tier 0: two toggles down the coat
        if r == 0:
            mid = [x for x in range(4, 8) if px(x, neck + 1)[3]]
            if mid:
                put(mid[len(mid) // 2], neck + 1, TOGGLE)
                if neck + 3 < H - 2: put(mid[len(mid) // 2], neck + 3, TOGGLE)
out.save(sys.argv[2])
