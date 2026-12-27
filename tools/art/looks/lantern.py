"""Lantern lighting, drawn pixel by pixel at 16x16 after Jose's 4-frame reference: a dark iron lantern whose
spark grows to a flame that leaps out of the cap, then settles with a warm halo. python3 lantern.py OUT_PNG"""
import sys
from PIL import Image
LANTERN = [
    "................",
    "......####......",
    ".....#....#.....",
    ".....#....#.....",
    "......#hh#......",
    ".....#hHHh#.....",
    "....#gggggg#....",
    "....#g....g#....",
    "....#g....g#....",
    "....#g....g#....",
    "....#g....g#....",
    "....#gggggg#....",
    ".....#hHHh#.....",
    "....#hhhhhh#....",
    "................",
    "................",
]
C = {'#': (40, 34, 30, 255), 'h': (70, 60, 52, 255), 'H': (110, 96, 80, 255), 'g': (58, 50, 44, 255)}
GLASS = (7, 4, 4, 4)  #inside of the glass: rows 7-10, columns 6-9
FLAME = {
    0: {(7, 9): 'y', (8, 9): 's'},
    1: {(7, 9): 'o', (8, 9): 'o', (7, 8): 'y', (8, 8): 'Y', (8, 10): 'r', (7, 10): 'r'},
    2: {(6, 10): 'r', (7, 10): 'o', (8, 10): 'o', (9, 10): 'r', (6, 9): 'o', (7, 9): 'Y', (8, 9): 'Y', (9, 9): 'o',
        (7, 8): 'y', (8, 8): 'Y', (7, 7): 'o', (8, 7): 'y', (7, 3): 'o', (8, 2): 'y', (7, 1): 'r', (9, 3): 'o', (6, 2): 'r'},
    3: {(7, 10): 'o', (8, 10): 'o', (7, 9): 'Y', (8, 9): 'Y', (7, 8): 'y', (8, 8): 'o', (6, 9): 'r', (9, 9): 'r'},
}
F = {'s': (255, 255, 220, 255), 'y': (255, 220, 90, 255), 'Y': (255, 245, 180, 255), 'o': (255, 150, 40, 255), 'r': (210, 70, 20, 255)}
GLOW = {0: 0, 1: 45, 2: 90, 3: 60}
out = Image.new('RGBA', (64, 16), (0, 0, 0, 0))
for f in range(4):
    ox = f * 16
    #the halo first, under everything
    if GLOW[f]:
        for y in range(16):
            for x in range(16):
                d = ((x - 7.5) ** 2 + (y - 8.5) ** 2) ** 0.5
                if d < 7.5: out.putpixel((ox + x, y), (255, 170, 60, int(GLOW[f] * (1 - d / 7.5))))
    #warm glass when lit
    if f:
        for y in range(7, 11):
            for x in range(6, 10): out.putpixel((ox + x, y), (120, 70, 30, 255) if f == 1 else (170, 100, 40, 255))
    for y, row in enumerate(LANTERN):
        for x, ch in enumerate(row):
            if ch in C: out.putpixel((ox + x, y), C[ch])
    for (x, y), ch in FLAME[f].items(): out.putpixel((ox + x, y), F[ch])
out.save(sys.argv[1])
