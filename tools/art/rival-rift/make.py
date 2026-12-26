# The rival's rift (core/src/main/assets/custom/rival_rift.png): 16x16 frames, 0-7 the glow pulsing, 8 the scar
# left once the rival is beaten. python3 make.py OUT.png [PREVIEW.png]
import sys, math
from PIL import Image
out=sys.argv[1]
rows={2:(8,8),3:(7,8),4:(7,9),5:(6,8),6:(6,9),7:(7,10),8:(6,9),9:(5,8),10:(6,8),11:(6,9),12:(7,8),13:(7,8),14:(8,8)}
mask=set((x,y) for y,(a,b) in rows.items() for x in range(a,b+1))
edge=set((x,y) for (x,y) in mask if (x-1,y) not in mask or (x+1,y) not in mask or (x,y-1) not in mask or (x,y+1) not in mask)
glow=set()
for (x,y) in mask:
    for dx in (-1,0,1):
        for dy in (-1,0,1):
            p=(x+dx,y+dy)
            if p not in mask and 0<=p[0]<16 and 0<=p[1]<16: glow.add(p)
N=8
sheet=Image.new('RGBA',(16*(N+1),16),(0,0,0,0))
for f in range(N):
    k=(1-math.cos(2*math.pi*f/N))/2  # 0..1..0
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    for p in glow: im.putpixel(p,(200,16,46,int(90+110*k)))
    for p in edge: im.putpixel(p,(int(150+105*k),int(20+40*k),int(30+20*k),255))
    for p in mask-edge: im.putpixel(p,(14,4,10,255))
    # a bright fleck that runs down the core
    y=3+ (f*11)//N
    a,b=rows.get(y,(8,8)); x=(a+b)//2
    if (x,y) in mask-edge: im.putpixel((x,y),(255,90,74,255))
    sheet.paste(im,(16*f,0))
# beaten: a closed scar
im=Image.new('RGBA',(16,16),(0,0,0,0))
for y,(a,b) in rows.items():
    x=(a+b)//2
    im.putpixel((x,y),(70,30,34,255))
sheet.paste(im,(16*N,0))
sheet.save(out)
if len(sys.argv) > 2: sheet.resize((sheet.width*10,sheet.height*10),Image.NEAREST).save(sys.argv[2])
