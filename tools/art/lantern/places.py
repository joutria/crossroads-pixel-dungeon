"""Lantern Night's looks: their 24x32 portraits (added to custom/workshop/skin_portraits.png as 2 and 3) and their
hero-select places, drawn like tools/art/looks/places.py: a lantern street at night for the lion dancer, and a doorway
under fireworks for the new year robe.
Run from the repository root, after looks.py: python3 tools/art/lantern/places.py"""
import os, sys, random, math, colorsys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'hero-places'))
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'looks'))
from px import *
from PIL import Image

SHEET = AV + 'custom/workshop/skin_portraits.png'

def recolour_portrait(i, hair_to, body, keep_light_top=False):
    av = Image.open(AV + 'sprites/avatars.png').convert('RGBA').crop((i * 24, 0, i * 24 + 24, 32))
    out = av.copy()
    px = out.load()
    for y in range(32):
        for x in range(24):
            p = px[x, y]
            if not p[3]:
                continue
            hh, s, v = colorsys.rgb_to_hsv(p[0] / 255, p[1] / 255, p[2] / 255)
            skin = 0.03 < hh < 0.11 and 0.15 < s < 0.55 and v > 0.45
            dark = v < 0.15
            if skin or dark:
                continue
            l = (0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]) / 255
            if y < 13:
                if keep_light_top and s < 0.2:
                    continue
                if hair_to:
                    px[x, y] = hx(hair_to[(x + y) % len(hair_to)] if l > 0.35 else hair_to[-1]) + (255,)
                continue
            col = body[0] if l > 0.72 else body[1] if l > 0.5 else body[2] if l > 0.3 else body[3]
            px[x, y] = hx(col) + (255,)
    return out

def portraits():
    sheet = Image.open(SHEET).convert('RGBA')
    big = Image.new('RGBA', (96, 32), (0, 0, 0, 0))
    big.paste(sheet.crop((0, 0, 48, 32)), (0, 0))
    lion = recolour_portrait(0, ['#f2c94c', '#e8483a', '#f2c94c', '#c0302a'], ['#f2c94c', '#e8483a', '#c0302a', '#7a1a18'])
    robe = recolour_portrait(1, None, ['#f2c94c', '#d8382c', '#a82420', '#5a1210'], keep_light_top=True)
    big.paste(lion, (48, 0))
    big.paste(robe, (72, 0))
    big.save(SHEET)
    return lion, robe

def stand(cv, img, cx, feet, rim, side, t=0.4):
    bb = img.split()[3].point(lambda v: 255 if v >= 128 else 0).getbbox()
    hx0, hy0 = cx - (bb[0] + bb[2]) // 2, feet - bb[3] + 1
    for x in range(hx0 + bb[0] + 1, hx0 + bb[2] + 5):
        cv.set(x, feet, mix(cv.get(x, feet), (0, 0, 0), 0.5))
    cv.sprite(img, hx0, hy0, rim=rim, rim_side=side, rim_t=t)

def lantern(cv, x, y, lit=True):
    body = '#e8483a' if lit else '#5a1a18'
    cv.line(x, y - 9, x, y - 6, '#3a2a2a')
    cv.rect(x - 1, y - 6, x + 1, y - 6, '#f2c94c')
    cv.rect(x - 3, y - 5, x + 3, y + 1, body)
    cv.rect(x - 2, y - 6, x + 2, y + 2, body)
    if lit:
        cv.rect(x - 1, y - 3, x + 1, y - 1, '#ffd86b')
        cv.light(x, y - 2, 22, '#ff5a3a', strength=0.45, steps=3)
    cv.rect(x - 1, y + 2, x + 1, y + 2, '#f2c94c')
    cv.set(x, y + 3, '#f2c94c')

def street(out, portrait):
    """The lantern street at night: roofs against the sky, a string of red lanterns, stalls, the street in red light."""
    cv = Canvas()
    cv.vgrad(Y0, 40, ['#0a0820', '#1a1030', '#2a1430'])
    rnd = random.Random(8)
    for _ in range(40):
        cv.set(rnd.randrange(X0, X1), rnd.randrange(Y0, 10), rnd.choice(['#cfd6ff', '#8f98c9']))
    # houses with curved roofs on both sides
    for (x0, x1, roof) in ((-40, 30, 6), (30, 70, 14), (100, 140, 12), (140, 200, 4)):
        cv.rect(x0, roof + 6, x1, 62, '#2a1a1e')
        for x in range(x0 - 3, x1 + 4):
            curve = int(3 * ((x - (x0 + x1) / 2) / ((x1 - x0) / 2 + 3)) ** 2)
            cv.rect(x, roof - curve, x, roof + 5 - curve, '#1a1014')
            cv.set(x, roof + 5 - curve, '#5a2a22')
        for wx in range(x0 + 6, x1 - 6, 14):
            cv.rect(wx, roof + 14, wx + 6, roof + 22, '#ffb24a')
            cv.rect(wx + 3, roof + 14, wx + 3, roof + 22, '#7a3a1a')
            cv.light(wx + 3, roof + 18, 12, '#ffb24a', strength=0.3, steps=2)
    # the gate at the end of the street
    cv.rect(70, 4, 100, 62, '#140c18')
    # a tiled roof with upturned ends over a gold plaque, as on the market's arch
    for x in range(62, 109):
        lift = 3 if x in (62, 63, 107, 108) else 1 if x in (64, 65, 105, 106) else 0
        cv.rect(x, -4 - lift, x, -1 - lift, '#1a1014')
        cv.set(x, -1 - lift, '#f2c94c')
    cv.rect(66, 0, 104, 3, '#c0302a')
    cv.rect(78, 4, 92, 9, '#f2c94c'); cv.rect(80, 5, 90, 8, '#7a1a18')
    cv.rect(72, 4, 74, 62, '#c0302a'); cv.rect(96, 4, 98, 62, '#c0302a')
    # a string of lanterns across
    for i, lx in enumerate(range(-30, 200, 18)):
        sag = int(6 * math.sin((lx + 30) / 230 * math.pi))
        lantern(cv, lx, 16 + sag)
    # the street
    for y in range(62, Y1):
        for x in range(X0, X1):
            c = '#3a1e1e' if ((x // 8 + y // 4) % 2) else '#42221f'
            if (y - 62) % 4 == 0:
                c = '#2a1416'
            cv.set(x, y, c)
    cv.light(82, 70, 60, '#ff4a2a', strength=0.25, squash=0.5, steps=3)
    # firecracker paper on the ground
    for _ in range(50):
        x, y = rnd.randrange(X0, X1), rnd.randrange(64, Y1)
        cv.set(x, y, rnd.choice(['#e8483a', '#c0302a', '#f2c94c']))
    stand(cv, portrait, 82, 61, '#ff6a3a', 1, t=0.35)
    cv.save(out)

def doorway(out, portrait):
    """A doorway hung with red scrolls under the first fireworks of the year."""
    cv = Canvas()
    cv.vgrad(Y0, 62, ['#05061a', '#0e0e2a', '#1e1236'])
    rnd = random.Random(12)
    for (fx, fy, col, r) in ((10, 0, '#f2c94c', 16), (150, -8, '#e8483a', 18), (110, 14, '#7ad0ff', 12), (40, -14, '#ff9a3a', 12)):
        for a in range(0, 360, 20):
            for d in range(r // 3, r, 2):
                x = fx + int(d * math.cos(math.radians(a))); y = fy + int(d * math.sin(math.radians(a)))
                cv.set(x, y, col if d < r - 3 else mix(hx(col), (0, 0, 0), 0.4))
        cv.light(fx, fy, r + 10, col, strength=0.25, steps=2)
    # the house front: red pillars, a doorway, scrolls on both sides
    cv.rect(50, 10, 114, 62, '#3a1a1a')
    cv.rect(46, 6, 118, 10, '#1a1014'); cv.rect(44, 4, 120, 6, '#7a1a18')
    cv.rect(52, 10, 56, 62, '#c0302a'); cv.rect(108, 10, 112, 62, '#c0302a')
    cv.rect(66, 18, 98, 62, '#120a0e')
    cv.light(82, 50, 26, '#ffb24a', strength=0.35, squash=1.2, steps=3)
    for sx in (60, 102):
        cv.rect(sx - 2, 14, sx + 2, 50, '#d8382c')
        for y in range(16, 48, 5):
            cv.rect(sx - 1, y, sx + 1, y + 1, '#f2c94c')
    cv.rect(70, 12, 94, 16, '#d8382c'); cv.rect(74, 13, 90, 15, '#f2c94c')
    for lx in (40, 124):
        lantern(cv, lx, 20)
    # steps and street
    for y in range(62, Y1):
        for x in range(X0, X1):
            c = '#2e2a2e' if ((x // 9 + y // 5) % 2) else '#343038'
            if (y - 62) % 5 == 0:
                c = '#1e1a20'
            cv.set(x, y, c)
    for _ in range(40):
        x, y = rnd.randrange(X0, X1), rnd.randrange(64, Y1)
        cv.set(x, y, rnd.choice(['#e8483a', '#f2c94c']))
    stand(cv, portrait, 82, 61, '#ffb24a', -1, t=0.35)
    cv.save(out)

if __name__ == '__main__':
    lion, robe = portraits()
    d = AV + 'splashes/'
    street(d + 'fork_skin_liondancer.png', lion)
    doorway(d + 'fork_skin_newyear.png', robe)
    print('done')
