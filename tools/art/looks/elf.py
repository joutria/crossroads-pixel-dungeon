"""Workshop Elf costume for the Elf: red cap with a white band and a pom-pom, eyes and pointed ears showing;
with no armor, a green tunic with a belt, cream trousers and brown boots. Armor rows keep their green colouring
from the earlier costume. python3 elf.py ELF_PNG OLD_SKIN_PNG OUT_PNG"""
import sys
from PIL import Image
base = Image.open(sys.argv[1]).convert('RGBA')
old = Image.open(sys.argv[2]).convert('RGBA')
out = old.copy()
W, H = 12, 15
def hexc(s): return tuple(int(s[i:i+2], 16) for i in (1, 3, 5)) + (255,)
def h(p): return '#%02x%02x%02x' % p[:3]
HAIR = {'#251203', '#3b200b', '#5e3c20'}
SKIN = {'#dcb497', '#ffdabf', '#bf9373', '#b89778', '#be7f59', '#855938', '#ffba8f'}
RED, RED_HI, RED_LO = hexc('#c0392b'), hexc('#e0584a'), hexc('#8a2419')
TRIM, TRIM_LO = hexc('#f6f2e8'), hexc('#cfc8b8')
POM = hexc('#ffffff')
GREEN = {'#dcb497': '#3f9a46', '#ffdabf': '#56b85c', '#bf9373': '#357f3b', '#b89778': '#357f3b', '#be7f59': '#2b6a31', '#855938': '#24552a', '#ffba8f': '#56b85c'}
CREAM = {'#7e7e7e': '#bdb6a6', '#cccccc': '#e6e0d2', '#ffffff': '#f6f2e8', '#a3a3a3': '#d2cbbb'}
BELT, BUCKLE = hexc('#5a3a1e'), hexc('#f2c94c')
for r in range(7):
    for c in range(21):
        if 8 <= c <= 12: continue
        x0, y0 = c * W, r * H
        px = lambda x, y: base.getpixel((x0 + x, y0 + y))
        put = lambda x, y, col: out.putpixel((x0 + x, y0 + y), col)
        hair = [(x, y) for y in range(H) for x in range(W) if px(x, y)[3] and h(px(x, y)) in HAIR]
        eyes = [(x, y) for y in range(H) for x in range(W) if px(x, y)[3] and h(px(x, y)) == '#000000']
        if not hair or not eyes: continue
        top = min(y for x, y in hair)
        eye = min(y for x, y in eyes)
        neck = eye + 4
        #the head comes from the elf itself, not from the old costume
        for y in range(0, neck):
            for x in range(W):
                put(x, y, px(x, y))
        #a young elf: no beard, one pixel of mouth
        low = [(x, y) for x, y in hair if eye < y < neck]
        for x, y in low: put(x, y, hexc('#dcb497'))
        if low:
            my = min(y for x, y in low) + 1
            mx = sorted(x for x, y in low)[len(low) // 2]
            if my < neck: put(mx, my, hexc('#a8705a'))
        for y in range(top, eye - 1):
            row = [x for x in range(W) if px(x, y)[3]]
            for x in row:
                col = RED_HI if y == top else RED
                if x == max(row) or (y == eye - 2 and x >= max(row) - 1): col = RED_LO
                put(x, y, col)
        band = eye - 1
        row = [x for x in range(W) if px(x, band)[3]]
        for x in row:
            #the ear tip keeps its colour
            if x == min(row) and h(px(x, band)) in SKIN and x <= 2: continue
            put(x, band, TRIM_LO if x == max(row) else TRIM)
        #the cap's tip hangs to the back of the head with its pom-pom
        trow = [x for x in range(W) if px(x, top)[3]]
        tx = min(trow) - 1
        if tx >= 0:
            put(tx, top, RED_LO)
            if top + 1 < H: put(tx, top + 1, POM)
            if tx - 1 >= 0 and top + 1 < H: put(tx - 1, top + 1, POM)
        #no armor: the tunic
        if r == 0:
            for y in range(neck, H):
                for x in range(W):
                    p = px(x, y)
                    if not p[3]: continue
                    k = h(p)
                    if y >= H - 2:
                        if k in SKIN and y == H - 2: put(x, y, hexc('#e6e0d2'))
                        continue
                    if k in CREAM:
                        put(x, y, hexc(CREAM[k]))
                    elif k in SKIN and 2 <= x <= 9:
                        put(x, y, hexc(GREEN[k]))
            #the belt along the top of the trousers
            belt = min((y for y in range(neck, H) for x in range(W) if px(x, y)[3] and h(px(x, y)) in CREAM), default=None)
            if belt is not None and belt - 1 > neck:
                bx = [x for x in range(2, 10) if px(x, belt - 1)[3]]
                for x in bx: put(x, belt - 1, BELT)
                if bx: put(bx[len(bx) // 2], belt - 1, BUCKLE)
out.save(sys.argv[3])
