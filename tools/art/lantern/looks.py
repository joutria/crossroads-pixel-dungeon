"""Lantern Night's two hero looks, drawn from SPD's own sheets (same frames and armor rows), as tools/art/looks does:
- lion dancer (Warrior): the hair becomes a red and gold mane with two gold horns, the clothes red with gold.
- new year robe (Mage): the clothes below the neck become a red robe with gold trim; the white hair stays.
Run from the repository root: python3 tools/art/lantern/looks.py"""
import os, colorsys
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..')
A = os.path.join(ROOT, 'core', 'src', 'main', 'assets')
W, H = 12, 15
SKULLS = range(8, 13)

def hexc(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5)) + (255,)
def h(p): return '#%02x%02x%02x' % p[:3]

SKIN = {'#dcb497', '#ffdabf', '#be7f59', '#b89778', '#ffba8f', '#855938'}
BLACK = {'#000000', '#070610', '#1f2f2f', '#341c0c'}

def lum(p):
    return (0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]) / 255

def costume(src_path, out_path, hair, mane, body, horns):
    src = Image.open(src_path).convert('RGBA')
    out = src.copy()
    cols = src.width // W
    for r in range(7):
        for c in range(min(cols, 21)):
            if c in SKULLS:
                continue
            x0, y0 = c * W, r * H
            px = lambda x, y: src.getpixel((x0 + x, y0 + y))
            put = lambda x, y, col: out.putpixel((x0 + x, y0 + y), col)
            hairpx = [(x, y) for y in range(H) for x in range(W) if px(x, y)[3] and h(px(x, y)) in hair]
            if not hairpx:
                continue
            top = min(y for x, y in hairpx)
            neck = top + 7
            for y in range(H):
                for x in range(W):
                    p = px(x, y)
                    if not p[3]:
                        continue
                    k = h(p)
                    if y < neck and k in hair and mane:
                        put(x, y, hexc(mane[(x + y) % len(mane)] if lum(p) > 0.35 else mane[-1]))
                    elif y >= neck and k not in SKIN and k not in BLACK and k not in hair:
                        l = lum(p)
                        col = body[0] if l > 0.72 else body[1] if l > 0.5 else body[2] if l > 0.3 else body[3]
                        put(x, y, hexc(col))
            if horns:
                xs = [x for x, y in hairpx if y == top]
                for hx_ in (min(xs), max(xs)):
                    if top >= 1:
                        put(hx_, top - 1, hexc('#fff0a0'))
                    put(hx_, top, hexc('#f2c94c'))
    out.save(out_path)

WARRIOR_HAIR = {'#dc7937', '#c4703a', '#97310d', '#752b0e', '#ad693c', '#be390c'}
MAGE_HAIR = {'#f3f3f4', '#ced1d2', '#a6abad', '#e8e8e9', '#6d7477'}

if __name__ == '__main__':
    out = os.path.join(A, 'custom', 'lantern')
    os.makedirs(out, exist_ok=True)
    costume(os.path.join(A, 'sprites', 'warrior.png'), os.path.join(out, 'skin_liondancer.png'), WARRIOR_HAIR,
            ['#f2c94c', '#e8483a', '#f2c94c', '#c0302a'], ['#f2c94c', '#e8483a', '#c0302a', '#7a1a18'], True)
    costume(os.path.join(A, 'sprites', 'mage.png'), os.path.join(out, 'skin_newyear.png'), MAGE_HAIR,
            None, ['#f2c94c', '#d8382c', '#a82420', '#5a1210'], False)
    print('done')
