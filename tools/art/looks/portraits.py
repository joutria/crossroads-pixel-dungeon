"""The two looks' 24x32 portraits, made from their heroes' own (sprites/avatars.png, custom/avatars_fork.png) the way
the hero-select places use the heroes' portraits: the Grumbler (grey hood with horns, blue fur, yellow eyes, coat
with gold toggles) and the Workshop Elf (red cap with a white band and pom-pom, no beard, cream trousers).
Run from the repository root: python3 tools/art/looks/portraits.py  ->  custom/workshop/skin_portraits.png (48x32)"""
import os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', 'core', 'src', 'main', 'assets', '')


def hx(c):
    return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def h(p):
    return '#%02x%02x%02x' % p[:3]


def grumbler():
    src = Image.open(A + 'sprites/avatars.png').convert('RGBA').crop((48, 0, 72, 32))
    out = src.copy()
    HOOD = {'#be7d28': '#5a5a64', '#9f6922': '#4a4a54', '#d19b3f': '#6e6e78', '#b88837': '#5f5f69', '#80571c': '#3e3e48',
            '#9e762f': '#55555f'}
    FUR = {'#ffdabf': '#6a94d8', '#dcb497': '#4f78bd', '#b89778': '#4065a6', '#9f7858': '#33528c', '#5c4b3c': '#24375e'}
    SCARF = {'#b30068': '#6e6e78', '#54062e': '#3e3e48', '#730b48': '#4a4a54', '#800d50': '#5a5a64', '#8c0e58': '#55555f',
             '#600633': '#3e3e48'}
    for y in range(32):
        for x in range(24):
            p = src.getpixel((x, y))
            if not p[3]:
                continue
            k = h(p)
            if k in HOOD:
                out.putpixel((x, y), hx(HOOD[k]))
            elif k in FUR:
                out.putpixel((x, y), hx(FUR[k]))
            elif k in SCARF:
                #the scarf's top is his chin and a fang; the rest is the coat's collar
                if y <= 12:
                    out.putpixel((x, y), hx('#4f78bd'))
                else:
                    out.putpixel((x, y), hx(SCARF[k]))
            elif k in ('#ffffff', '#7d857d', '#5d665c'):
                out.putpixel((x, y), hx('#d8b048'))
    #yellow eyes under a frown (the 2x2 black eyes of rows 9-10)
    for x in range(9, 19):
        if h(src.getpixel((x, 9))) == '#000000' and h(src.getpixel((x, 10))) == '#000000':
            out.putpixel((x, 9), hx('#ffd23f'))
            out.putpixel((x, 8), hx('#1d2f55'))
    out.putpixel((13, 12), hx('#1d2f55')); out.putpixel((14, 12), hx('#1d2f55')); out.putpixel((15, 12), hx('#f4f4ec'))
    #two horns out of the hood
    for (x, y, c) in ((6, 0, '#9db8e6'), (6, 1, '#5b7cb8'), (7, 1, '#3f5d94'), (7, 2, '#3f5d94'), (5, 0, '#000000'), (5, 1, '#000000'),
                      (19, 0, '#9db8e6'), (19, 1, '#5b7cb8'), (18, 1, '#3f5d94'), (18, 2, '#3f5d94'), (20, 0, '#000000'), (20, 1, '#000000')):
        out.putpixel((x, y), hx(c))
    return out


def elf():
    src = Image.open(A + 'custom/avatars_fork.png').convert('RGBA').crop((72, 0, 96, 32))
    out = src.copy()
    CAP = {'#8f891d': '#e0584a', '#75820e': '#c0392b', '#60750d': '#9a2a20'}
    SIDE = {'#60750d': '#6b4a2a', '#75820e': '#7a5632', '#3f670b': '#5a3a1e', '#39631a': '#5a3a1e', '#325e2b': '#5a3a1e'}
    for y in range(32):
        for x in range(24):
            p = src.getpixel((x, y))
            if not p[3]:
                continue
            k = h(p)
            skin = k in ('#ffdabf', '#dcb497', '#b89778', '#ffd7b8', '#d5ad9b', '#dbb398', '#fed9bf', '#dab298')
            if y <= 4 and not skin:
                #the whole hood top becomes the cap, its lowest row the white band
                lum = sum(p[:3]) / 3
                if y == 4:
                    c = '#f6f2e8' if lum > 12 else '#cfc8b8'
                else:
                    c = '#e0584a' if lum > 110 else '#c0392b' if lum > 70 else '#8a2419'
                out.putpixel((x, y), hx(c))
            elif y == 5 and x >= 16 and not skin:
                out.putpixel((x, y), hx('#8a2419'))
            elif 5 <= y <= 13 and k in SIDE:
                out.putpixel((x, y), hx(SIDE[k]))
            elif 10 <= y <= 13 and k in ('#3b200b', '#5a3a1b'):
                out.putpixel((x, y), hx('#dcb497'))  #a young elf: no beard
            elif k == '#d6d6d6':
                out.putpixel((x, y), hx('#f2c94c'))  #gold buckle
            elif y >= 23 and k in ('#596331', '#39451d', '#707a40'):
                out.putpixel((x, y), hx({'#596331': '#e6e0d2', '#39451d': '#bdb6a6', '#707a40': '#f6f2e8'}[k]))
            elif y >= 27 and k == '#20250c':
                out.putpixel((x, y), hx('#5a3a1e'))
    out.putpixel((13, 11), hx('#a8705a'))
    #the cap's pom-pom, hanging at its tip
    for (x, y) in ((19, 5), (20, 5), (19, 6), (20, 6)):
        out.putpixel((x, y), hx('#ffffff'))
    return out


if __name__ == '__main__':
    sheet = Image.new('RGBA', (48, 32), (0, 0, 0, 0))
    sheet.paste(grumbler(), (0, 0))
    sheet.paste(elf(), (24, 0))
    sheet.save(A + 'custom/workshop/skin_portraits.png')
