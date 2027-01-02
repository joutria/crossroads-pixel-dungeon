#!/usr/bin/env python3
"""The looks of the floors' walls and borders: core/src/main/assets/custom/borders/ (docs/fork/BORDERS.md).
python3 tools/art/borders/make_borders.py MAGIC_LING_CLONE REMIXED_CLONE     (both GPL-3.0; needs Pillow)
Color rule: one dominant low-saturation hue for stone, a second for water and plants, and under about 10% of vivid pixels,
kept for hazards, items and creatures. Floors stay flat and darker than wall tops."""
import math,os,random,sys
from PIL import Image
ROOT=os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../..'))
O=ROOT+'/core/src/main/assets/'
M=sys.argv[1]+'/core/src/main/assets/environment/'
R=sys.argv[2]+'/RemixedDungeon/src/main/assets/'
OUT=O+'custom/borders/'
DONE={}   # every picture made so far, by look and by the picture of the game it stands for
op=lambda f:Image.open(f).convert('RGBA')
def cell(im,x,y): return im.crop((x*16,y*16,x*16+16,y*16+16))
def put(im,c,x,y): im.paste(c,(x*16,y*16))
def empty(c): return c.getchannel('A').getextrema()[1]==0
def save(im,name,target): DONE[name,target]=im.copy()
def got(name,target): return DONE[name,target].copy()
def fill(sheet,ours):  # cells our version uses that the older sheet does not have: keep ours
    for y in range(16):
        for x in range(16):
            if empty(cell(sheet,x,y)): put(sheet,cell(ours,x,y),x,y)
    return sheet
# name: (Magic Ling sheet, our sheet it stands in for)
DROP={'forest':('sewers','custom/tiles_region_spiders.png'),'garden':('garden','environment/tiles_sewers.png'),
 'wild':('wild','custom/tiles_region_earth.png'),'ice':('cold','custom/tiles_region_ice.png'),'tomb':('tomb','custom/tiles_region_necro.png'),
 'lava':('fire','environment/tiles_caves.png'),'snow':('prison','environment/tiles_city.png'),'flesh':('died','custom/tiles_region_guts.png')}
for n,(m,t) in DROP.items(): save(fill(op(M+f'tiles_{m}.png'),op(O+t)),n,t)

def timber():
    C=op(O+'environment/tiles_city.png'); S=C.copy(); T=op(M+'custom_tiles/main/tiles_zero.png'); Z=op(M+'custom_tiles/main/zero2.png')
    stone=cell(Z,4,4); stone2=cell(Z,3,4); mix=cell(Z,3,3); plank=cell(T,4,0)
    cols=lambda *cs:{p[:3] for c in cs for p in c.get_flattened_data() if p[3]>0}
    fl=cols(cell(C,0,0),cell(C,1,0),cell(C,6,0),cell(C,7,0),cell(C,12,0)); sp=cols(cell(C,4,0))-fl
    def under(c,base=stone):  # the thing standing on the floor stays, the floor below it changes
        c=c.copy(); p=c.load(); a=base.load(); b=plank.load()
        for y in range(16):
            for x in range(16):
                if p[x,y][3]:
                    if p[x,y][:3] in fl: p[x,y]=a[x,y]
                    elif p[x,y][:3] in sp: p[x,y]=b[x,y]
        return c
    for y in (0,1,2,4,7,8):
        for x in range(16):
            if not empty(cell(C,x,y)): put(S,under(cell(C,x,y)),x,y)
    for x,c in ((0,stone),(1,mix),(4,plank),(6,stone2),(7,cell(Z,4,3)),(10,plank),(12,stone)): put(S,c,x,0)
    S2=S.load()
    for y in range(32,48):  # water edges: purple carpet border to timber
        for x in range(256):
            r,g,b,a=S2[x,y]
            if a and (r,g,b) not in fl and r>b: S2[x,y]=(84,52,40,a)
    wall=cell(Z,5,1); brace=cell(Z,3,1); win=cell(Z,9,1); win.paste(wall.crop((0,12,16,16)),(0,12))
    door=cell(T,11,5); book=cell(T,2,3)
    for k in range(4):
        for y,w in ((5,wall),(6,brace)):
            put(S,w,k,y); put(S,win,4+k,y); put(S,door,8+k,y); put(S,book,12+k,y)
    for x,c in ((0,wall),(1,win),(2,book),(4,brace),(5,win),(6,book)): put(S,c,x,3)
    L=cell(Z,12,5).load(); W=S.load(); G=C.load()
    for row in (9,10,11):
        for k in range(16):
            for y in range(16):
                for x in range(16):
                    X,Y=k*16+x,row*16+y; on=max(G[X,Y][:3])>20
                    left=x<8; d=x if left else 15-x
                    openside=(k&12) if left else (k&3)
                    q=L[min(d,3) if on else d,y] if openside else (0,0,0,255)
                    if on and d>3: q=L[1,y]
                    if not on and d<4: q=(0,0,0,255) if not openside else L[2,0] if y==12 and d<3 else (0,0,0,255)
                    W[X,Y]=q if q[3] else (0,0,0,255)
    for k in range(12): put(S,cell(T,k,12),k,12)
    for b in (0,4):
        c=cell(T,1,12); c.paste(cell(T,2,12).crop((0,0,8,16)),(0,0)); put(S,c,b+3,12)
    for k in range(16):  # doors seen from the side: our door on a timber beam
        c=cell(S,k%4,12); d=cell(C,k,13).crop((0,0,16,8)); c.paste(d,(0,0)); put(S,c,k,13)
    for x,src in ((0,0),(1,1)): put(S,cell(T,src,7),x,7); put(S,cell(T,src,14),x,14)
    for x in (2,3):
        c=cell(T,1,7); c.paste(cell(C,x,7).crop((3,0,13,12)),(3,0)); put(S,c,x,7)
    put(S,cell(T,0,14),2,14); put(S,cell(T,4,7),4,7)
    return S
save(timber(),'timber','environment/tiles_city.png')

def palisade():  # the fence round Remixed Dungeon's town (Magic Ling's town_behind.png), on the forest's grass
    S=got('forest','custom/tiles_region_spiders.png'); T=op(M+'custom_tiles/town_behind.png'); C=op(O+'environment/tiles_city.png')
    side=cell(T,4,6).load(); G=C.load(); W=S.load()
    def clean(c):
        c=c.copy(); p=c.load()
        for y in range(16):
            for x in range(16):
                r,g,b,a=p[x,y]
                if b>r-10 and r>60: p[x,y]=(20,34,24,255) if y<14 else (38,62,40,255)
        return c
    plain,gap=clean(cell(T,8,1)),clean(cell(T,9,1))
    for k in range(12):
        for y in (5,6): put(S,(gap if 4<=k<8 or (y==6 and k<4) else plain),k,y)
    for x,c in ((0,plain),(1,gap),(4,gap),(5,plain)): put(S,c,x,3)
    for row in (9,10):
        for X in range(256):
            for y in range(16):
                x=X%16; d=x if x<8 else 15-x
                W[X,row*16+y]=(side[d,y] if max(G[X,row*16+y][:3])>20 else (0,0,0,255))
    for k in range(8):  # top of the fence seen from the south side of a room
        for x in range(16):
            for y in range(8,16):
                q=G[k*16+x,12*16+y]; on=max(q[:3])>20
                W[k*16+x,12*16+y]=(side[y-8 if y<12 else min(x,15-x,3),x if y<12 else y] if on else (0,0,0,255))
    for k in range(16):
        c=cell(S,k%4,12); c.paste(cell(S,k,13).crop((0,0,16,8)),(0,0)); put(S,c,k,13)
    return S
def stars():  # no wall at all: the floor ends and the starry void begins
    t='custom/mods/tiles_abyss.png'; S=op(O+t); N=op(M+'tiles_morpheus.png'); N2=Image.new('RGBA',N.size,(0,0,0,255)); N2.alpha_composite(N)
    for k in range(12):
        for y in (5,6): put(S,cell(N2,k%4,y),k,y)
    for y in (9,10):
        for k in range(16): put(S,cell(N2,k,9),k,y)
    for k in range(8): put(S,cell(N,k%4,12),k,12)
    for k in range(16):
        c=cell(N,k%4,12); c.paste(cell(S,k,13).crop((0,0,16,8)),(0,0)); put(S,c,k,13)
    for x in (0,1,4,5): put(S,cell(N2,x%4,5),x,3)
    save(S,'stars',t)
save(palisade(),'palisade','environment/tiles_caves.png'); stars()
RA='environment/raised_terrain.png'; PLANT={}
def save(im,n,t):
    if t=='environment/terrain_features.png' and im.info.get('plants'):  # the tall plants are drawn from a second sheet
        row,f=PLANT[im.info['plants']]; Q=op(O+RA); each(Q,(0,row*16,64,row*16+16),f); save(Q,n,RA)
    DONE[n,t]=im.copy()
def grade(p,sat=1,val=1,tint=None,amt=0,mid=None,con=1):
    "sat/val multiply; tint pulls the hue at equal lightness; mid+con squeeze contrast round a value"
    r,g,b,a=p
    if not a or max(r,g,b)<8: return p
    L=.3*r+.59*g+.11*b; r,g,b=[L+(c-L)*sat for c in (r,g,b)]
    if tint:
        tl=.3*tint[0]+.59*tint[1]+.11*tint[2]; r,g,b=[c*(1-amt)+t*L/tl*amt for c,t in zip((r,g,b),tint)]
    if mid is not None:
        N=mid+(L-mid)*con; k=N/max(L,1); r,g,b=r*k,g*k,b*k
    return tuple(max(0,min(255,round(c*val))) for c in (r,g,b))+(a,)
def each(im,box,f):
    p=im.load()
    for y in range(box[1],box[3]):
        for x in range(box[0],box[2]):
            if p[x,y][3]: p[x,y]=f(p[x,y])
def floorset(im):
    return {q[:3] for x in (0,1,6,7,12) for q in cell(im,x,0).get_flattened_data() if q[3]}
def recolor(im,wall,floor,obj=None,wood=None):
    "walls (rows 5,6,9-13), floor colours and the rest, each with its own grade"
    im=im.copy(); F=floorset(im); p=im.load(); obj=obj or (lambda q:q)
    for y in range(256):
        for x in range(256):
            q=p[x,y]
            if not q[3]: continue
            r,c=y//16,x//16
            if r in (5,6) and c>=12: f=obj
            elif r in (5,6,9,10,12,13) or (r==3 and c in (0,1,4,5)): f=wall
            elif r==11: f=wood or wall
            elif r==0 and c in (4,10) and wood: f=wood
            elif q[:3] in F: f=floor
            else: f=obj
            if r==13 and y%16<5 and c>=4: f=obj
            p[x,y]=f(q)
    return im
def features(row,plants=None,doors=None,rest=None):
    "the shared sheet of plants, doors and statues: only one region's row"
    T=op(O+'environment/terrain_features.png'); y=(8+row)*16
    if plants: each(T,(0,y,96,y+16),plants); PLANT[len(PLANT)+1]=(row,plants); T.info['plants']=len(PLANT)
    if rest: each(T,(96,y,176,y+16),rest)
    if doors: each(T,(176,y,224,y+16),doors)
    return T
FE='environment/terrain_features.png'
def rim(S,f):
    F=floorset(S); each(S,(0,32,256,48),lambda q:q if q[:3] in F else f(q))
def water(src,f):
    im=op(src); each(im,(0,0,im.width,im.height),f); return im

# --- spider nest: our stone, roots through some stretches of wall, a tree where there was a lone pillar
t='custom/tiles_region_spiders.png'; S=op(O+t); A=op(M+'tiles_ancient.png')
S=recolor(S,lambda q:grade(q,.55,.95),lambda q:grade(q,.55,.8,mid=62,con=.75),lambda q:grade(q,.8,.95),lambda q:grade(q,.6,.85))
vines=[(x,y) for x in range(4,8) for y in (5,6)]
green=lambda q:grade(q,.6,.72,(92,104,62),.5)
for k in range(8):
    b=cell(S,k%4,6); v=cell(A,4+k%4,5+k//4); bp=b.load(); vp=v.load()
    for y in range(16):
        for x in range(16):
            r,g,bl,_=vp[x,y]
            if g>r+12: bp[x,y]=green(vp[x,y])
    put(S,b,k%4 if k<4 else k,6)
# eight different stretches of root, side by side: the same one over and over looked like wallpaper
ROOT8=[]
for k in range(8):
    b=cell(S,k%4,5); v=cell(A,4+k%4,5+k//4).transpose(Image.FLIP_LEFT_RIGHT) if k%3==1 else cell(A,4+k%4,5+k//4); bp=b.load(); vp=v.load(); thin=random.Random(k)
    cut=16 if k%3==0 else 9+thin.randrange(5)  # some hang only part of the way down
    for y in range(16):
        for x in range(16):
            X=(x+k*5)%16; r,g,bl,_=vp[X,y]
            if g>r+12 and y<cut+(X*7+k)%3-1: bp[x,y]=green(vp[X,y])
    ROOT8.append(b)
# what the nest's rooms hold (Jose, Jan 1 2027: cocoons instead of cages): all of it wrapped in the silk of Remixed's nest
N1=op(R+'tiles_spider_nest.png'); NX=op(R+'tiles_spiders_nest_x.png'); mound=cell(N1,3,2).load(); strands=cell(NX,0,5).load()
silk=lambda q,k=1:tuple(min(255,int(c*k)) for c in (q[0]*.98,q[1]*.98,q[2]*.94))+(255,)
def cocoon(hang,lean=0,cut=0):
    """a prey bound from head to feet, in the silk of the wrapped statue: shoulders, and feet drawn to a point (a round top on a flat
    foot read as a gravestone). lean: how far the head hangs to a side; cut: rows shorter"""
    c=Image.new('RGBA',(16,16)); p=c.load(); W=(1,2,2,2,3,4,4,4,4,4,3,3,3,2,2,1)  # head, neck, shoulders, feet: half widths
    if cut: W=(0,)*cut+W[:6]+W[6+cut:]
    mid=lambda y:8+round(lean*((11-y)/11 if y<11 else 0))
    if not hang:  # what holds it up and to the floor: threads to the walls of its own little web
        for (x0,y0),(x1,y1) in (((mid(cut+4),cut+4),(0,cut+1)),((mid(cut+4),cut+4),(15,cut)),((8,10),(0,15)),((8,10),(15,14)),((8,13),(2,15)),((8,13),(13,15))):
            n=max(abs(x1-x0),abs(y1-y0))
            for k in range(n+1): p[x0+round((x1-x0)*k/n),y0+round((y1-y0)*k/n)]=(150,150,142,255)
    for y,w in enumerate(W):
        m=mid(y)
        for x in range(m-w,m+w):
            if not 0<=x<16: continue
            q=mound[4+(x*3+y)%8,6+(y*5+x)%7]; L=.3*q[0]+.59*q[1]+.11*q[2]
            turn=(y*2+(x-m if (y//4)%2 else m-1-x))%6   # the thread's turns, wound one way and back
            v=182+(L-118)*.12+(40 if turn==0 else -52 if turn==3 else 0); shade=1.04-.09*max(0,x-m)
            if x in (m-w,m+w-1) or y==15: v=min(v,104); shade=1
            p[x,y]=silk((v,v*.99,v*.93),shade)
    if not hang: p[mid(cut+2)-1,cut+2]=p[mid(cut+2)+0,cut+2]=(92,86,80,255)  # where the eyes were
    return c
def web(c,k=1,keep=lambda x,y:True):
    "strands over what is there, only where there is something"
    c=c.copy(); p=c.load()
    for y in range(16):
        for x in range(16):
            q=strands[x,y]
            if p[x,y][3] and q[0]>95 and q[2]>95 and keep(x,y): p[x,y]=silk(q,k)
    return c
stand,hung=cocoon(False),cocoon(True); kinds=(stand,cocoon(False,-2,1),cocoon(False,2,2))
def raised(obj,base): c=base.copy(); c.alpha_composite(obj.crop((0,6,16,16)),(0,0)); return c
floor0,hole=cell(S,0,0),Image.new('RGBA',(16,16),cell(S,11,4).load()[0,0])
flat=floor0.copy(); flat.alpha_composite(stand); put(S,flat,10,4); flat=hole.copy(); flat.alpha_composite(hung); put(S,flat,11,4)
put(S,raised(stand,floor0),2,8); put(S,raised(hung,hole),3,8); put(S,raised(kinds[1],floor0),4,8); put(S,raised(kinds[2],floor0),5,8)
for x,o in ((2,stand),(3,hung),(4,kinds[1]),(5,kinds[2])):
    c=Image.new('RGBA',(16,16)); c.alpha_composite(o.crop((0,0,16,6)),(0,10)); q=c.load()
    if x==3:
        for y in range(10): q[7+(y//4)%2,y]=(150,150,144,255) if y%3 else (98,98,92,255)
    put(S,c,x,15)
for x,y in ((1,3),(5,3),(4,5),(5,5),(6,5),(7,5),(4,6),(5,6),(6,6),(7,6)): put(S,web(cell(S,x,y),.8,lambda X,Y:4<=X<=11 and Y>3),x,y)
for x in (12,13,14,15): put(S,web(cell(S,x,6),.72,lambda X,Y:X+Y<15 and Y>2),x,6)
for x,y in ((8,4),(9,4),(0,8),(1,8)): put(S,web(cell(S,x,y),.95,lambda X,Y:3<X<12),x,y)
big=Image.new('RGBA',(256,512)); big.paste(S,(0,0)); S=big
for k,c in enumerate(ROOT8): put(S,c,k,16)
save(S,'forest2',t)
T=features(1,lambda q:grade(q,.55,.85)); P0=T.info
for x,o in ((9,stand),(10,hung),(14,kinds[1]),(15,kinds[2])): put(T,raised(o,Image.new('RGBA',(16,16))),x,9)
put(T,web(cell(T,8,9),.95),8,9); T.info.update(P0)
save(T,'forest2',FE)
save(water(O+'custom/water_region_spiders.png',lambda q:grade(q,.55,.72)),'forest2','custom/water_region_spiders.png')

# --- city: brown timber and grey stone, canal water slate blue, red only on carpets
t='environment/tiles_city.png'; S=got('timber',t)
br=(112,88,66)
S=recolor(S,lambda q:grade(q,.8,1.05,br,.35) if q[0]<150 else grade(q,.8,1),lambda q:grade(q,.45,.92,mid=60,con=.8),lambda q:grade(q,.85),lambda q:grade(q,.6,.9,br,.5))
F=cell(S,0,0); rim(S,lambda q:grade(q,.5,.8,(84,92,100),.6))
save(S,'timber2',t)
save(water(O+'environment/water3.png',lambda q:grade(q,0,1.25,(58,84,104),1)),'timber2','environment/water3.png')

# --- earth: umber soil, ochre rock, pale fungi and dry roots instead of green bushes
t='custom/tiles_region_earth.png'; S=got('wild',t); um=(96,72,52)
S=recolor(S,lambda q:grade(q,.72,.95),lambda q:grade(q,.55,.5,um,.6,mid=130,con=.7),lambda q:grade(q,.7,.8),lambda q:grade(q,.6,.7,um,.4))
rim(S,lambda q:grade(q,.6,.55,um,.5))
save(S,'wild2',t)
fungi=lambda q:grade(q,0,.95,(186,158,122),1)
save(features(2,fungi),'wild2',FE)
for x in ((10,7),(11,7),(13,7),(14,7),(10,14),(11,14),(13,14),(14,14),(2,4),(3,4),(5,4),(6,4)): each(S,(x[0]*16,x[1]*16,x[0]*16+16,x[1]*16+16),lambda q:grade(q,.35,1.0,(186,158,122),.6))
save(S,'wild2',t)
save(water(O+'custom/water_region_earth.png',lambda q:grade(q,.6,.72)),'wild2','custom/water_region_earth.png')

# --- caves: today's caves; some stretches of rock are held by the camp's fence
t='environment/tiles_caves.png'; S=op(O+t); P=got('palisade',t); rock=cell(S,0,5)
for k in range(8):
    f=cell(P,0 if k%4 in (0,2) else 4,5); q=f.load(); r=cell(S,k%4,5).load()
    for y in range(16):
        for x in range(16):
            c=q[x,y]
            if c[1]>c[0] or max(c[:3])<30: q[x,y]=grade(r[x,y],1,.55)
            elif y<2: q[x,y]=r[x,y]
            else: q[x,y]=grade(c,.62,.9)
    put(S,f,k%4 if k<4 else k,6)
save(S,'palisade2',t)
save(features(2,lambda q:grade(q,.75,.85)),'palisade2',FE)

# --- volcanic: dark basalt and ash; lava and the cracks fed by it are the only vivid thing
S=op(O+t); ash=(92,84,84)
def ember(q):
    r,g,b,a=q
    if r>b+50: return grade((230,min(150,int(g*.62)),30,a),1,.95)
    return grade(q,.5,.62,ash,.6)
S=recolor(S,ember,lambda q:grade(q,.4,.9,(70,62,64),.7,mid=38,con=.7),lambda q:grade(q,.5,.8),lambda q:grade(q,.5,.8))
rim(S,lambda q:grade(q,0,.8,(120,66,48),.8))
L=got('lava',t)
for k in range(4):
    c=cell(S,k,5); p=c.load(); v=cell(L,k,5).load()
    for y in range(3,16):
        for x in range(16):
            r,g,b,a=v[x,y]
            if r>200 and g>70: p[x,y]=(222,104,28,255) if g>110 else (150,54,26,255)
    put(S,c,k,6)
save(S,'lava2',t); save(features(2,lambda q:grade(q,0,.55,(110,100,98),1),rest=lambda q:grade(q,.5,.8)),'lava2',FE)

# --- cold: one family of blue greys, the doors are the warm accent
t='environment/tiles_city.png'; S=got('snow',t); bl=(92,112,138)
S=recolor(S,lambda q:grade(q,.6,.92,bl,.45),lambda q:grade(q,.5,.62,bl,.7,mid=150,con=.6),lambda q:grade(q,.7,.95),lambda q:grade(q,.3,.85,bl,.55))
rim(S,lambda q:grade(q,.5,.8,bl,.7))
save(S,'snow2',t); save(water(O+'custom/water_region_ice.png',lambda q:grade(q,.2,.7,bl,.8)),'snow2','environment/water3.png')
C=op(O+'environment/custom_tiles/carpet.png'); each(C,(0,0,C.width,C.height),lambda q:grade(q,0,1.25,(66,88,124),1) if q[0]>q[1]*1.9 else grade(q,.35,.9,(150,160,172),.5)); save(C,'snow2','environment/custom_tiles/carpet.png')
save(features(3,lambda q:grade(q,.35,.95,bl,.3),rest=lambda q:grade(q,.25,1,bl,.4)),'snow2',FE)

# --- sewers: worn brick, moss only on the stretches near water (chunks), our own grey floor
t='environment/tiles_sewers.png'; S=op(O+t); G=op(M+'tiles_garden.png'); brick=(132,108,84)
moss=lambda q:grade(q,.55,.85,(96,104,62),.55)
def gw(q,green):
    r,g,b,a=q
    if g>r+6 and g>=b: return moss(q) if green else grade(q,0,.8,brick,1)
    return grade(q,.8,1.08,brick,.85)
for k in range(12):
    for y in (5,6):
        put(S,cell(G,k,5),k,y)
        each(S,(k*16,y*16,k*16+16,y*16+16),lambda q,y=y:gw(q,y==6))
for k in range(4):  # our round pipes stay, on the worn brick; a green streak under them when wet
    for y in (5,6):
        c=cell(S,0,5 if y==5 else 6); pipe=cell(op(O+t),4,5); q=pipe.load(); p=c.load()
        for yy in range(2,14):
            for x in range(3,13):
                if (x-7.5)**2+(yy-7.5)**2<27: p[x,yy]=grade(q[x,yy],.5,.85)
        if y==6:
            for yy in range(12,16):
                for x in range(6,10): p[x,yy]=(74,80,48,255) if (x+yy)%3 else (92,98,58,255)
        put(S,c,4+k,y)
for y in (9,10,12,13):
    for x in range(16):
        if y==12 and x>=8: continue
        c=cell(S,x,y); each(c,(0,5 if y==13 else 0,16,16),lambda q:grade(q,.6,.86,brick,.6) if max(q[:3])>20 else q); put(S,c,x,y)
for x in (0,1,4,5): put(S,cell(S,0 if x in (0,4) else 4,5),x,3)
save(S,'garden2',t)
save(water(O+'environment/water0.png',lambda q:grade(q,.8,.85)),'garden2','environment/water0.png')

# --- necropolis: same tomb, floor a step darker, stairs, doors and statues a step lighter and warmer
t='custom/tiles_region_necro.png'; S=got('tomb',t); bone=(178,166,140)
S=recolor(S,lambda q:grade(q,1,1.12),lambda q:grade(q,.8,.78,mid=46,con=.75),lambda q:q)
for x,y in ((0,1),(1,1),(6,1)): each(S,(x*16,y*16,x*16+16,y*16+16),lambda q:grade(q,0,1.75,bone,1))
for x in (8,9,10): each(S,(x*16,48,x*16+16,64),lambda q:grade(q,1,1.3))
for x in (0,2): each(S,(x*16,112,x*16+16,128),lambda q:grade(q,1,1.35))
wd=(150,108,66)
for k in range(4,12): each(S,(k*16,13*16,k*16+16,13*16+8),lambda q:grade(q,0,1.35,wd,1) if k<8 else grade(q,1,1.3))
each(S,(0,224,64,240),lambda q:grade(q,0,1.4,wd,1)); each(S,(64,224,96,240),lambda q:grade(q,1,1.3))
T=features(4,lambda q:grade(q,0,1,(124,150,150),1)); D=op(O+FE)
for i in range(3): # the halls' mossy door gives way to the prison's wooden one
    c=cell(D,11+i,9); each(c,(0,0,16,16),lambda q:grade(q,.95,1.12)); put(T,c,11+i,12)
save(S,'tomb2',t); save(T,'tomb2',FE)

# --- guts: the brick faces, over a quiet dark floor
t='custom/tiles_region_guts.png'; S=got('flesh',t); Q=op(O+t); N=got('tomb','custom/tiles_region_necro.png')
fb=(74,46,46)
for y in (0,2):
    for x in range(16): put(S,cell(Q,x,y),x,y)
S=recolor(S,lambda q:grade(q,.72,1.8),lambda q:grade(q,0,1,fb,1,mid=44,con=.3),lambda q:grade(q,.8,1.0),lambda q:grade(q,.0,.9,(84,54,50),1,mid=52,con=.5))
each(S,(16,0,64,16),lambda q:grade(q,.6,.8)); each(S,(112,0,160,16),lambda q:grade(q,.6,.8))
put(S,cell(S,0,0),1,0); put(S,cell(S,6,0),7,0)
rim(S,lambda q:grade(q,0,.9,(92,52,50),1))
for x,y in ((0,1),(1,1),(6,1)): each(S,(x*16,y*16,x*16+16,y*16+16),lambda q:grade(q,0,1.9,(176,150,128),1))
# Why the faces repeated (Jose, Jan 2 2027): the old sheet has no plain wall. Each of its four plain pictures is a niche, and the game
# picks among them only by which sides are open, so the middle of every wall was the same body. Here the wall itself is plain
# brick, and the niches are a list of their own that Borders.face deals out.
def bricks():
    src=cell(S,4,6); q=src.load(); door=cell(S,8,5).load(); out=[]; rnd=random.Random(3)
    fill=(4,3,2,1,0,15,15,14,13,12,11)
    for k in range(8):
        c=src.copy(); p=c.load(); shift=rnd.randrange(16)
        for y in range(3,16):
            for x in range(16):
                X=(x+shift*(y//3%2)) % 16; X=fill[X-3] if 3<=X<=13 else X
                p[x,y]=q[X,y]
                if (x//4*7+y//3*5+k*3)%11==0: p[x,y]=grade(p[x,y],1,.72)
                if (x//4*5+y//3*7+k*5)%13==0: p[x,y]=grade(p[x,y],1,1.22)
        if k in (2,5):  # a dark trickle
            x0=4+k
            for y in range(3,13 if k==2 else 9):
                for x in (x0,x0+1): p[x,y]=grade(door[8,y],.9,.8)
        out.append(c)
    return out
BR=bricks(); niche=[cell(S,x,y) for x,y in ((0,5),(3,5),(0,6),(3,6),(1,5),(2,5),(1,6),(4,5),(4,6),(5,6))]
flip=lambda c:c.transpose(Image.FLIP_LEFT_RIGHT)
niche=niche[:4]+[flip(c) for c in niche[:4]]+niche[4:7]+[niche[7],flip(niche[7]),niche[8]]
big=Image.new('RGBA',(256,512)); big.paste(S,(0,0)); S=big
for k,c in enumerate(BR): put(S,c,k,16)
for k,c in enumerate(niche): put(S,c,k,17)
for k in range(4): put(S,BR[k],k,5); put(S,BR[4+k],k,6)
put(S,BR[0],0,3); put(S,BR[1],4,3)
T=features(4,lambda q:grade(q,.45,.8)); 
for i in range(3): put(T,cell(D,11+i,9),11+i,12)
save(S,'flesh2',t); save(T,'flesh2',FE)
save(water(O+'custom/water_region_guts.png',lambda q:grade(q,.75,.62,mid=52,con=.7)),'flesh2','custom/water_region_guts.png')

# --- abyss: no walls; a noise nebula 256x256 behind everything, and a broken rim under the last tile
t='custom/mods/tiles_abyss.png'; S=got('stars',t)
for y in (9,10,12):
    for x in range(16):
        if y!=12 or x<8: put(S,Image.new('RGBA',(16,16)),x,y)
save(S,'stars2',t)
random.seed(7); n=256
def lattice(per): g=[[random.random() for _ in range(per)] for _ in range(per)]; return g
def noise(g,x,y):
    per=len(g); x*=per/n; y*=per/n; i,j=int(x),int(y); u,v=x-i,y-j; u=u*u*(3-2*u); v=v*v*(3-2*v)
    a=lambda p,q:g[q%per][p%per]; return (a(i,j)*(1-u)+a(i+1,j)*u)*(1-v)+(a(i,j+1)*(1-u)+a(i+1,j+1)*u)*v
octs=[lattice(p) for p in (4,8,16,32,64)]; W1,W2=[lattice(p) for p in (4,8)],[lattice(p) for p in (4,8)]
def fbm(x,y): return sum(noise(g,x%n,y%n)*.5**i for i,g in enumerate(octs))/1.94
ramp=[(6,6,11),(10,10,18),(16,15,27),(23,22,37),(32,30,49),(43,40,62),(56,52,76)]
V=Image.new('RGBA',(256,512)); vp=V.load(); bayer=[[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]]
for y in range(n):
    for x in range(n):
        wx=60*(noise(W1[0],x,y)+.5*noise(W1[1],x,y)-.75); wy=60*(noise(W2[0],x,y)+.5*noise(W2[1],x,y)-.75)
        f=fbm(x+wx,y+wy); f=abs(f-.5)*2; f=(1-f)**4.5  # ridges: thin smoke, like drifting veils
        k=f*6.4+(bayer[y%4][x%4]/16-.5)*.8; vp[x,y]=ramp[max(0,min(6,int(k)))]+(255,)
for _ in range(9):  # closed and half open eyes, far away, barely brighter than the smoke
    x,y=random.randrange(8,248),random.randrange(8,248)
    for dx in (-3,-2,3,2): vp[x+dx,y]=(120,92,140,255)
    vp[x-3,y-1]=vp[x+3,y-1]=(70,54,96,255)
save(V.crop((0,0,256,256)),'stars2','void')
RIM=Image.new('RGBA',(256,256)); ap=RIM.load(); R1,R2,R3=(96,92,116,255),(52,49,68,255),(28,26,40,255)
for m in range(16):  # the broken edge of the floor: +1 floor above, +2 left, +4 right, +8 below; sixteen of each, side by side
    for y in range(16):
        for x in range(256):
            xx=x%16; q=(0,0,0,255)
            if m&1:
                d=5+int(5*noise(octs[4],x,m*16+3)+3*noise(octs[3],x,5))
                if y<d: q=R2 if y<d-3 else R3
                if y==0: q=R1
            j=1+int(2*noise(octs[4],(x//16)*16+5,y*5))
            if m&2 and xx<j: q=R1 if xx==0 else R2
            if m&4 and 15-xx<j: q=R1 if xx==15 else R2
            if m&8 and y==15: q=R1
            ap[x,y+m*16]=q
save(RIM,'stars2','rim')
save(water(O+'custom/mods/water_abyss.png',lambda q:grade(q,0,1.0,(58,104,112),1)),'stars2','custom/mods/water_abyss.png')

# --- into the game: the wall sheet, the water, and one strip with the region's plants, doors and things (row 0: its row of
# terrain_features.png, row 1: its row of raised_terrain.png), which Borders puts over Shattered's own sheets
LOOKS={'sewers':('garden2','environment/tiles_sewers.png','environment/water0.png',None),
 'spiders':('forest2','custom/tiles_region_spiders.png','custom/water_region_spiders.png',1),
 'earth':('wild2','custom/tiles_region_earth.png','custom/water_region_earth.png',2),
 'caves':('palisade2','environment/tiles_caves.png',None,2),'city':('timber2','environment/tiles_city.png','environment/water3.png',None),
 'ice':('ice','custom/tiles_region_ice.png',None,None),'necro':('tomb2','custom/tiles_region_necro.png',None,4),
 'guts':('flesh2','custom/tiles_region_guts.png','custom/water_region_guts.png',4),
 'volcanic':('lava2','environment/tiles_caves.png',None,2),'cold':('snow2','environment/tiles_city.png','environment/water3.png',3),
 'abyss':('stars2','custom/mods/tiles_abyss.png','custom/mods/water_abyss.png',None)}
os.makedirs(OUT,exist_ok=True)
for n,(d,t,w,row) in LOOKS.items():
    DONE[d,t].save(OUT+n+'.png',optimize=True)
    if w: DONE[d,w].save(OUT+n+'_water.png',optimize=True)
    if row is not None:
        P=Image.new('RGBA',(256,32)); P.paste(DONE[d,FE].crop((0,(8+row)*16,256,(9+row)*16)),(0,0))
        P.paste(DONE[d,RA].crop((0,row*16,128,row*16+16)),(0,16)); P.save(OUT+n+'_things.png',optimize=True)
DONE['snow2','environment/custom_tiles/carpet.png'].save(OUT+'cold_carpet.png',optimize=True)
DONE['stars2','void'].save(OUT+'abyss_void.png',optimize=True); DONE['stars2','rim'].save(OUT+'abyss_rim.png',optimize=True)
