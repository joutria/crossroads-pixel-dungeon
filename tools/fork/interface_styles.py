#!/usr/bin/env python3
"""Makes the interface styles players can choose (core/src/main/assets/custom/styles/<style>/*.png).

Every style is Shattered's own interface sheets, piece by piece in the same place, with other materials:
the script reads assets/interfaces, tells frames, insides, buttons and slots apart by their colour, and
paints each with the style's colours. After Shattered changes one of those sheets, run it again:

    python3 tools/fork/interface_styles.py

Health, shield and experience bars, icons and keys are never touched: they mean the same in every style.
The colours of the bag's slots are in fork/ui/InterfaceStyle.java, not here.
Needs Pillow. The marble comes from Remixed Dungeon (chrome_marble.png, GPL-3.0).
"""
import os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'core', 'src', 'main', 'assets')
SHEETS = ['chrome', 'status_pane', 'toolbar', 'menu_button', 'menu_pane', 'boss_hp', 'talent_button']


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def ramp(*stops):
    """colours from dark to light, blended"""
    cs = [rgb(s) for s in stops]

    def at(t):
        t = min(1, max(0, t)) * (len(cs) - 1)
        i = min(int(t), len(cs) - 2)
        return tuple(round(a + (b - a) * (t - i)) for a, b in zip(cs[i], cs[i + 1]))
    return at


def flat(line, body, limit=0.8):
    """only the lit edge of the frame is left, as a line"""
    return lambda t: rgb(line) if t >= limit else rgb(body)


STYLES = {
    # frame: metal/wood of the borders. inside: background of windows and bars. slot: quickslots and toolbar.
    # accent: main buttons. stud: the four corners of windows. gem: the dot in the middle of each corner.
    'darkest': dict(frame=ramp('23262e', '4a4f5c', '7f8596', 'a3aabb'), inside=ramp('0f1014', '1b1d24'),
                    slot=ramp('2c303b', '474d5c'), accent=ramp('1b2450', '2d3b7c', '4d63b5')),
    'marble': dict(frame=ramp('6a605c', '9a8f8a', 'c8beb6', 'f4efec'), inside=ramp('26262a', '35353a'),
                   slot=ramp('57504e', '7b726e'), accent=ramp('7a1f2c', 'a62c37', 'd8564c')),
    'wood': dict(frame=ramp('2e1c10', '5a3820', '8a5a33', 'b98350'), inside=ramp('1f150e', '2e2118'),
                 slot=ramp('4a301c', '6f4a2c'), accent=ramp('34501f', '4f7a2c', '86b04a'),
                 stud=ramp('38362f', '6e6b5e', 'a29d88', 'd6d0b4'), grain=True),
    'gold': dict(frame=ramp('5a3a0c', '97661a', 'd29a2c', 'ffdf7a'), inside=ramp('101a33', '1b2847'),
                 slot=ramp('24345c', '3a4d7c'), accent=ramp('6d1526', 'a01f33', 'd9484a'), gem='e0364a'),
    'arcane': dict(frame=ramp('342a4d', '5f5088', '9080bd', 'cbbdf0'), inside=ramp('171024', '251b38'),
                   slot=ramp('392c56', '554579'), accent=ramp('0d4a56', '14707c', '36b0b0'), gem='4fe0d8'),
    'infernal': dict(frame=ramp('1c1413', '44302b', '7a4a38', 'c9713c'), inside=ramp('150b0b', '261312'),
                     slot=ramp('38211e', '573630'), accent=ramp('6e1a08', 'b33c0c', 'f0852a'), gem='ffb52e'),
    'flat': dict(frame=flat('6f7884', '1b1e23'), inside=ramp('16181c', '1b1e23'),
                 slot=ramp('262a31', '2c3139'), accent=ramp('27566e', '2f6a87', '3f86a8'), plain=True),
    'contrast': dict(frame=flat('ffffff', '000000'), inside=ramp('000000', '000000'),
                     slot=ramp('101010', '101010'), accent=ramp('00357a', '0047a3', 'ffffff'), plain=True, solid=True),
}


def lum(p):
    return (p[0] * 3 + p[1] * 6 + p[2]) / 10


def paint(sheet, x, y, p, s, w, h):
    r, g, b, a = p
    if a == 0:
        return p
    L = lum(p)

    # what must look the same in every style
    if sheet == 'chrome':
        if (y >= 32 and x < 64) or (22 <= x < 38 and y >= 18) or (x == 45 and y == 0):
            return p                                    # story scroll, gem, tags tinted by the game, blank
        if 29 <= x < 38 and y < 9 and L > 0xC0:
            return p                                    # the paper you write on
    if sheet == 'status_pane' and (40 <= y < 64 or y >= 103):
        return p
    if sheet == 'toolbar' and x >= 155:
        return p
    if sheet == 'menu_button' and x >= 31:
        return p
    if sheet == 'boss_hp' and ((x >= 64 and y < 16) or y >= 46):
        return p

    if r > g + 40:                                      # red buttons
        lo, hi = (0x35, 0x74) if sheet == 'chrome' else (0x30, 0x6E)
        return s['accent']((L - lo) / (hi - lo)) + (a,)
    if max(r, g, b) - min(r, g, b) > 24 or L > 0xE0 or L < 0x18:
        return p                                        # drawings on the buttons, shadows

    if L < 0x43:
        if s.get('solid'):
            a = 255
        return s['inside']((L - 0x1C) / (0x41 - 0x1C)) + (a,)

    silver = sheet == 'chrome' and x >= 86
    fill = (sheet == 'toolbar' or sheet == 'menu_pane') and 0x5C <= L <= 0x7C \
        or sheet == 'chrome' and 39 <= x < 43 and 7 <= y < 11
    if fill:
        t = (L - 0x60) / (0x7C - 0x60)
        if s.get('grain'):                              # planks: a darker line every few rows
            t -= (0.45, 0, 0.12, 0, 0.3, 0.06, 0)[(y + (x // 9) * 3) % 7]
        return s['slot'](t) + (a,)
    return s['frame']((L - 0x48) / ((0xD6 if silver else 0xA3) - 0x48)) + (a,)


def corners(px, src, s, x0, y0, w, h, bottom=True):
    """the squares on the corners of a window"""
    for cx, cy in [(0, 0), (w - 5, 0)] + ([(0, h - 5), (w - 5, h - 5)] if bottom else []):
        for i in range(5):
            for j in range(5):
                x, y = x0 + cx + i, y0 + cy + j
                p = src[x, y]
                if p[3] == 0:
                    continue
                if s.get('stud'):
                    px[x, y] = s['stud']((lum(p) - 0x48) / (0xA3 - 0x48)) + (255,)
        if s.get('gem'):
            c = rgb(s['gem'])
            gx, gy = x0 + cx + 2, y0 + cy + 2
            px[gx, gy] = c + (255,)


def outline(px, src, s, x0, y0, w, h, tab=False):
    """flat styles: a line around the piece and nothing else"""
    def out(x, y):
        return not (x0 <= x < x0 + w and y0 <= y < y0 + h) or src[x, y][3] == 0
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            if src[x, y][3] == 0 or lum(src[x, y]) > 0xC0:
                continue
            open_top = tab and y == y0                  # tabs hang from their window
            edge = out(x - 1, y) or out(x + 1, y) or out(x, y + 1) or (out(x, y - 1) and not open_top)
            a = 255 if edge or s.get('solid') else min(src[x, y][3], src[x0 + w // 2, y0 + h // 2][3])
            px[x, y] = (s['frame'](1) if edge else s['inside'](1)) + (a,)


def square(px, s, x0, y0, w, h):
    """flat styles: the window, with straight corners"""
    for y in range(h):
        for x in range(w):
            d = min(x, y, w - 1 - x, h - 1 - y)
            px[x0 + x, y0 + y] = (0, 0, 0, 0) if d == 0 else (s['frame'](1) if d == 1 else s['inside'](1)) + (255,)


def main():
    marble = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'chrome_marble.png')
    for name, s in STYLES.items():
        out = os.path.join(ROOT, 'custom', 'styles', name)
        os.makedirs(out, exist_ok=True)
        for sheet in SHEETS:
            im = Image.open(os.path.join(ROOT, 'interfaces', sheet + '.png')).convert('RGBA')
            src, res = im.load(), im.copy()
            px = res.load()
            for y in range(im.height):
                for x in range(im.width):
                    px[x, y] = paint(sheet, x, y, src[x, y], s, im.width, im.height)
            if sheet == 'chrome':
                if name == 'marble':
                    m = Image.open(marble).convert('RGBA')
                    for box in ((0, 0, 20, 20), (64, 0, 84, 20)):
                        res.paste(m.crop(box), box)
                elif s.get('plain'):
                    square(px, s, 0, 0, 20, 20)
                    square(px, s, 64, 0, 20, 20)
                    square(px, s, 86, 0, 22, 22)
                    for box in ((20, 0, 9, 9), (29, 0, 9, 9), (20, 9, 9, 9), (29, 9, 9, 9), (38, 6, 6, 6)):
                        outline(px, src, s, *box)
                    outline(px, src, s, 65, 22, 8, 13, tab=True)
                    outline(px, src, s, 75, 22, 8, 13, tab=True)
                else:
                    corners(px, src, s, 0, 0, 20, 20)
                    corners(px, src, s, 64, 0, 20, 20, bottom=False)
            res.save(os.path.join(out, sheet + '.png'), optimize=True)


if __name__ == '__main__':
    main()
