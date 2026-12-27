"""Guandao crescent: the reference's 4 boxes, each to 16x16 with alpha from brightness, side by side (64x16).
python3 crescent.py REF OUT_PNG"""
import sys
from PIL import Image
ref = Image.open(sys.argv[1]).convert('RGB')
boxes = [26, 272, 518, 764]
out = Image.new('RGBA', (64, 16), (0, 0, 0, 0))
for i, x in enumerate(boxes):
    fr = ref.crop((x + 4, 399, x + 230, 625)).resize((16, 16), Image.BOX)
    for yy in range(16):
        for xx in range(16):
            r, g, b = fr.getpixel((xx, yy))
            l = max(r, g, b)
            if l < 40: continue
            a = min(255, int((l - 40) * 255 / 160 * (1.8 if i == 3 else 1)))
            #a cold steel tint, brightest pixels white
            out.putpixel((i * 16 + xx, yy), (min(255, r + 20), min(255, g + 25), min(255, b + 30), a))
out.save(sys.argv[2])
