"""A skin's hero-select picture from a reference painting: 240x135 pixel art, each pixel 4x4 (ForkUi.SPLASH_PIXEL),
960x540 like the borrowed heroes' places. python3 splash.py REF OUT_PNG [colors] [focus]"""
import sys
from PIL import Image, ImageEnhance
ref = Image.open(sys.argv[1]).convert('RGB')
colors = int(sys.argv[3]) if len(sys.argv) > 3 else 64
#where the hero stands, as a part of the width: the cut is 16:9 and has the hero in its middle,
#so that a phone held upright (which shows only the middle) still shows the hero
focus = float(sys.argv[4]) if len(sys.argv) > 4 else 0.5
w, h = ref.size
fx = focus * w
half = min(fx, w - fx, h * 16 / 9 / 2)
tw = int(half * 2); th = tw * 9 // 16
x0 = int(fx - half); y0 = (h - th) // 2
ref = ref.crop((x0, y0, x0 + tw, y0 + th))
small = ref.resize((240, 135), Image.LANCZOS)
small = ImageEnhance.Contrast(small).enhance(1.08)
small = small.quantize(colors=colors, method=Image.MEDIANCUT, dither=Image.NONE).convert('RGB')
small.resize((960, 540), Image.NEAREST).save(sys.argv[2])
