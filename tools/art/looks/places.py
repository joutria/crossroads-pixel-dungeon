"""Hero-select places for the two looks, drawn like the borrowed heroes' places (tools/art/hero-places): a 160x90
stage in the middle of a 240x135 canvas, saved at 4x, the look's own 24x32 portrait (custom/workshop/skin_portraits.png)
standing at x ~82 with feet on y 60, so a phone held upright shows it above the buttons.
Run from the repository root: python3 tools/art/looks/places.py core/src/main/assets/splashes"""
import os, sys, random, math
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'hero-places'))
from px import *
from places_common import fire
from PIL import Image


def portrait(i):
    sheet = Image.open(AV + 'custom/workshop/skin_portraits.png').convert('RGBA')
    return sheet.crop((i * 24, 0, i * 24 + 24, 32))


def stand(cv, img, cx, feet, rim, side, t=0.4):
    """The same as the borrowed heroes' place_hero, for a portrait given as a picture."""
    bb = img.split()[3].point(lambda v: 255 if v >= 128 else 0).getbbox()
    hx0, hy0 = cx - (bb[0] + bb[2]) // 2, feet - bb[3] + 1
    for x in range(hx0 + bb[0] + 1, hx0 + bb[2] + 5):
        cv.set(x, feet, mix(cv.get(x, feet), (0, 0, 0), 0.5))
        if x > hx0 + bb[0] + 4:
            cv.set(x, feet + 1, mix(cv.get(x, feet + 1), (0, 0, 0), 0.4))
    cv.sprite(img, hx0, hy0, rim=rim, rim_side=side, rim_t=t)


def snow(cv, seed, n=160, y1=Y1):
    rnd = random.Random(seed)
    for _ in range(n):
        x, y = rnd.randrange(X0, X1), rnd.randrange(Y0, y1)
        cv.set(x, y, rnd.choice(['#dfe8f4', '#b8c6da', '#ffffff']))


def grumbler_crypt(out):
    """A snowed-in crypt at night: stone vaults, an archway onto a moonlit wood, tombs, a lantern burning on one."""
    cv = Canvas()
    MOON = '#bcd0ff'
    # back wall of grey-blue stone
    rnd = random.Random(3)
    cv.rect(X0, Y0, X1 - 1, 62, '#14171f')
    for by in range(Y0, 63, 5):
        off = 5 if (by // 5) % 2 else 0
        for bx in range(X0 - 10, X1, 10):
            c = rnd.choice(['#232836', '#262c3a', '#2a3040', '#20242f'])
            cv.rect(bx + off + 1, by + 1, bx + off + 9, by + 4, c)
            cv.rect(bx + off + 1, by + 1, bx + off + 8, by + 1, mix(hx(c), (255, 255, 255), 0.06))
    # vaults: three dark arches with pillars
    for ax in (-30, 118, 160):
        for y in range(-10, 62):
            for x in range(ax, ax + 26):
                r = 13
                cy = -10 + r
                inside = (y >= cy and ax + 2 <= x <= ax + 23) or (x - (ax + 12.5)) ** 2 + (y - cy) ** 2 <= (r - 2) ** 2
                rim = (x - (ax + 12.5)) ** 2 + (y - cy) ** 2 <= r * r
                if inside:
                    cv.set(x, y, '#0b0d12')
                elif rim and y < cy:
                    cv.set(x, y, '#3a4152')
    # the archway behind him, open onto a moonlit wood in the snow
    ax0, ax1, atop = 58, 106, 0
    acx, ar = (ax0 + ax1) / 2, (ax1 - ax0) / 2

    def arch(x, y):
        if y < atop + ar:
            return (x - acx) ** 2 + (y - (atop + ar)) ** 2 <= ar * ar
        return ax0 <= x <= ax1 and y <= 62
    for y in range(atop - 4, 63):
        for x in range(ax0 - 5, ax1 + 6):
            if arch(x, y):
                t = (y - atop) / 62
                cv.set(x, y, cv.dither2(x, y, hx('#1c2a48'), hx('#2c3e66'), t))
            elif any(arch(x + ox, y + oy) for ox in (-4, 0, 4) for oy in (-4, 0, 4)):
                cv.set(x, y, '#465068' if (x + y) % 7 else '#3a4357')
    # moon and bare trees through the arch
    cv.disc(96, 12, 5, '#e6eeff'); cv.light(96, 12, 20, MOON, strength=0.35, steps=3, mask=arch)
    for (tx, h) in ((64, 34), (72, 28), (100, 30), (88, 22)):
        cv.line(tx, 62, tx, 62 - h, '#0e1322')
        for k in range(4):
            by = 62 - h + 4 + k * 5
            cv.line(tx, by, tx + (6 - k) * (1 if k % 2 else -1), by - 4, '#0e1322')
    # snowy ground outside, then the crypt floor of flagstones with drifts
    for y in range(48, 63):
        for x in range(ax0, ax1 + 1):
            if arch(x, y) and y > 52:
                cv.set(x, y, cv.dither2(x, y, hx('#b8c6da'), hx('#dfe8f4'), (y - 52) / 10))
    for y in range(62, Y1):
        for x in range(X0, X1):
            c = '#2e3442' if ((x // 9 + y // 5) % 2) else '#343b4a'
            if (y - 62) % 5 == 0 or (x + (y // 5) * 4) % 9 == 0:
                c = '#1d212b'
            cv.set(x, y, c)
    for (x0, x1, y0) in ((X0, 40, 62), (110, X1, 63), (52, 114, 61)):
        for x in range(x0, x1):
            hgt = 2 + int(2 * math.sin(x / 7.0) + 1.5 * math.sin(x / 3.1))
            for y in range(y0, y0 + max(1, hgt)):
                cv.set(x, y, '#dfe8f4' if y == y0 else '#b8c6da')
    # two snowy tombs, a lantern burning on the right one
    for (tx0, tx1) in ((20, 50), (112, 142)):
        cv.rect(tx0, 48, tx1, 62, '#3a4050'); cv.rect(tx0, 48, tx1, 49, '#dfe8f4'); cv.rect(tx0 + 3, 52, tx1 - 3, 58, '#2e3442')
        for x in range(tx0, tx1 + 1, 3):
            cv.set(x, 50, '#b8c6da')
    lx, ly = 122, 47
    cv.rect(lx - 2, ly - 7, lx + 2, ly, '#1c1814'); cv.rect(lx - 1, ly - 6, lx + 1, ly - 1, '#ffd86b')
    cv.set(lx, ly - 4, '#fff4c9'); cv.line(lx - 2, ly - 8, lx + 2, ly - 8, '#3a3028'); cv.set(lx, ly - 9, '#3a3028')
    cv.light(lx, ly - 4, 34, '#ffb25a', strength=0.5, squash=0.8, steps=3)
    # cold light from the arch onto him
    cv.light(82, 50, 26, MOON, strength=0.3, squash=1.4, steps=3)
    snow(cv, 11)
    stand(cv, portrait(0), 82, 60, MOON, -1, t=0.35)
    snow(cv, 12, n=30, y1=40)
    cv.save(out)


def elf_workshop(out):
    """A toy workshop on a winter night: wooden walls, a window full of snow, a fire, shelves of toys, gifts on the floor."""
    cv = Canvas()
    rnd = random.Random(5)
    # plank walls
    for x in range(X0, X1):
        plank = (x + 40) // 7
        base = ['#3a2416', '#432a19', '#4a2f1c', '#3e2717'][plank % 4]
        for y in range(Y0, 62):
            c = base if (x + 40) % 7 else '#24160d'
            if (y + plank * 11) % 37 == 0:
                c = '#2c1b10'
            cv.set(x, y, c)
    # a beam and a garland with lights along the top
    cv.rect(X0, -6, X1 - 1, -3, '#2a190e'); cv.rect(X0, -6, X1 - 1, -6, '#5a3a22')
    for x in range(X0, X1):
        y = -1 + int(2 * abs(math.sin((x + 40) / 9.0)))
        cv.set(x, y, '#2f5a2a'); cv.set(x, y + 1, '#24461f')
        if x % 9 == 0:
            cv.set(x, y + 2, ['#ff5a4a', '#ffd86b', '#7ad0ff', '#9aff8a'][(x // 9) % 4])
    # the window on the left, snow outside
    wx0, wx1, wy0, wy1 = 6, 34, 6, 34
    cv.rect(wx0 - 2, wy0 - 2, wx1 + 2, wy1 + 2, '#5a3a22')
    for y in range(wy0, wy1 + 1):
        for x in range(wx0, wx1 + 1):
            cv.set(x, y, cv.dither2(x, y, hx('#1c2a48'), hx('#2c3e66'), (y - wy0) / 28))
    cv.rect(wx0, (wy0 + wy1) // 2, wx1, (wy0 + wy1) // 2, '#5a3a22'); cv.rect((wx0 + wx1) // 2, wy0, (wx0 + wx1) // 2, wy1, '#5a3a22')
    for _ in range(40):
        cv.set(rnd.randrange(wx0, wx1 + 1), rnd.randrange(wy0, wy1 + 1), '#dfe8f4')
    cv.rect(wx0, wy1 - 2, wx1, wy1, '#dfe8f4')
    # shelves of toys on the right
    for sy in (8, 24):
        cv.rect(112, sy, 150, sy + 1, '#6b4426')
        for i, tx in enumerate(range(114, 148, 8)):
            col = ['#c0392b', '#2f7a3a', '#3a5aa8', '#d8b048', '#8a3aa0'][(i + sy) % 5]
            if i % 2:  # a toy soldier
                cv.rect(tx, sy - 6, tx + 2, sy - 1, col); cv.rect(tx, sy - 8, tx + 2, sy - 7, '#1c1814'); cv.set(tx + 1, sy - 5, '#f0d0b0')
            else:  # a wooden horse
                cv.rect(tx, sy - 3, tx + 4, sy - 2, '#a06a3a'); cv.rect(tx + 4, sy - 5, tx + 5, sy - 3, '#a06a3a')
                cv.set(tx, sy - 1, '#6b4426'); cv.set(tx + 4, sy - 1, '#6b4426')
    # the fireplace far right
    fx0, fx1 = 152, 186
    cv.rect(fx0, 22, fx1, 62, '#4a4a52'); cv.rect(fx0 - 2, 20, fx1 + 2, 22, '#5a5a64')
    cv.rect(fx0 + 6, 36, fx1 - 6, 62, '#120c08')
    fire(cv, (fx0 + fx1) // 2, 60, r=40)
    # floor boards
    for y in range(62, Y1):
        for x in range(X0, X1):
            c = '#5a3a22' if ((y - 62) // 4) % 2 else '#62402a'
            if (x + ((y - 62) // 4) * 13) % 23 == 0:
                c = '#3a2416'
            cv.set(x, y, c)
    # a workbench and candles behind him, warm light
    cv.rect(40, 44, 74, 47, '#6b4426'); cv.rect(42, 48, 44, 61, '#4a2f1c'); cv.rect(70, 48, 72, 61, '#4a2f1c')
    for x in (46, 52, 66):
        cv.rect(x, 39, x, 43, '#e8dccc'); cv.set(x, 38, '#ffd86b'); cv.set(x, 37, '#ff9a3a')
        cv.light(x, 38, 12, '#ffd86b', strength=0.35, steps=2)
    # gifts on the floor around him
    for (gx, gw, gh, col, rib) in ((54, 10, 8, '#c0392b', '#f2c94c'), (100, 12, 10, '#2f7a3a', '#f6f2e8'),
                                    (112, 8, 6, '#3a5aa8', '#f2c94c'), (20, 12, 9, '#8a3aa0', '#f2c94c'), (-20, 14, 11, '#c0392b', '#f6f2e8')):
        y1 = 63
        cv.rect(gx, y1 - gh, gx + gw, y1, col)
        cv.rect(gx + gw // 2, y1 - gh, gx + gw // 2, y1, rib); cv.rect(gx, y1 - gh // 2, gx + gw, y1 - gh // 2, rib)
        cv.set(gx + gw // 2 - 1, y1 - gh - 1, rib); cv.set(gx + gw // 2 + 1, y1 - gh - 1, rib)
    cv.light(82, 46, 30, '#ffd8a0', strength=0.3, squash=1.3, steps=3)
    stand(cv, portrait(1), 82, 61, '#ffb25a', 1, t=0.35)
    cv.save(out)


if __name__ == '__main__':
    d = sys.argv[1]
    grumbler_crypt(d + '/fork_skin_grumbler.png')
    elf_workshop(d + '/fork_skin_elf.png')
