"""Minute hand 'tock': a golden clock face drawn pixel by pixel at 16x16, after Jose's 5-frame reference:
the hand at 12, 3, 6 and 9 with a glow behind it, then the face breaks into sparks. python3 clock.py OUT_PNG"""
import sys, math, random
from PIL import Image
GOLD, LIGHT, DARK, GLOW = (255, 200, 60, 255), (255, 240, 170, 255), (190, 130, 30, 255), (255, 220, 110, 70)
out = Image.new('RGBA', (80, 16), (0, 0, 0, 0))
ring = set()
for a in range(360):
    r = math.radians(a)
    ring.add((round(7.5 + 7 * math.cos(r) - 0.5), round(7.5 + 7 * math.sin(r) - 0.5)))
ticks = [(7, 2), (8, 2), (13, 7), (13, 8), (7, 13), (8, 13), (2, 7), (2, 8)]
hands = {0: [(7, 7), (7, 6), (7, 5), (7, 4), (7, 3)], 1: [(8, 7), (9, 7), (10, 7), (11, 7), (12, 7)],
         2: [(7, 8), (7, 9), (7, 10), (7, 11), (7, 12)], 3: [(7, 7), (6, 7), (5, 7), (4, 7), (3, 7)]}
def glowfor(f):
    #the part of the face the hand has swept since 12
    g = set()
    for x in range(16):
        for y in range(16):
            dx, dy = x - 7.5, y - 7.5
            d = math.hypot(dx, dy)
            if d > 6.2 or d < 1: continue
            ang = (math.degrees(math.atan2(dx, -dy)) + 360) % 360
            if ang <= f * 90 and ang >= f * 90 - 70: g.add((x, y))
    return g
for f in range(4):
    ox = f * 16
    if f > 0:
        for p in glowfor(f): out.putpixel((ox + p[0], p[1]), GLOW)
    for p in ring: out.putpixel((ox + p[0], p[1]), GOLD if (p[0] + p[1]) % 5 else LIGHT)
    for p in ticks: out.putpixel((ox + p[0], p[1]), DARK)
    for i, p in enumerate(hands[f]): out.putpixel((ox + p[0], p[1]), LIGHT if i else GOLD)
#frame 5: the face breaks up into sparks
random.seed(7)
for p in ring:
    if random.random() < 0.45: out.putpixel((64 + p[0], p[1]), (255, 215, 90, random.choice([120, 180, 255])))
for i in range(8):
    x, y = random.randint(1, 14), random.randint(1, 14)
    out.putpixel((64 + x, y), (255, 240, 170, 200))
out.save(sys.argv[1])
