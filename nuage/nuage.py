#!/usr/bin/env python3
"""Le Grand Nuage : une île de nuage au sud du spawn, qui se réveille avec les dons des joueurs.
Chaque bloc a un « moment » d'apparition : 0 = nuage endormi, 1 à 1000 = étape 1 (jardin), 1001 à 2000 = étape 2 (moulin), etc.
Écrit plugin/src/main/resources/nuage.bin (lu par le plugin NuagineNuage). Avec un moment en argument, écrit aussi spawn/spawn.json pour l'aperçu."""
import gzip, json, math, os, random, struct, sys
ici=os.path.dirname(os.path.abspath(__file__)); R=random.Random(20270102)
E={}                                   # (x,y,z) -> {moment: bloc}
def s(x,y,z,b,t=0):
    if '[' not in b and (b.endswith('_log') or b.endswith('_wood')): b+='[axis=y]'
    if b=='grass_block': b='grass_block[snowy=false]'
    E.setdefault((x,y,z),{})[int(t)]=b
def a(x,y,z,t=10**9):                  # bloc visible à un moment
    v=None
    for k in sorted(E.get((x,y,z),{})):
        if k<=t: v=E[(x,y,z)][k]
    return v
def boite(x0,y0,z0,x1,y1,z1,b,t=0):
    for x in range(x0,x1+1):
        for y in range(y0,y1+1):
            for z in range(z0,z1+1): s(x,y,z,b,t)
_n={}
def nb(i,j,k):
    if (i,j,k) not in _n: _n[(i,j,k)]=random.Random(i*73856093^j*19349663^k*83492791).random()
    return _n[(i,j,k)]
def bruit(x,z,e,g=0):
    x/=e;z/=e;i,j=math.floor(x),math.floor(z);u,v=x-i,z-j;u=u*u*(3-2*u);v=v*v*(3-2*v)
    return (nb(i,j,g)*(1-u)+nb(i+1,j,g)*u)*(1-v)+(nb(i,j+1,g)*(1-u)+nb(i+1,j+1,g)*u)*v
CX,CZ,SOL=0,88,100                     # centre et sol du nuage
COEUR=(0,103,84)
def reveil(x,y,z):                     # la couleur part du cœur et gagne les bords
    d=math.hypot(x-COEUR[0],(y-COEUR[1])*1.2,z-COEUR[2])/32
    return max(1,min(1000,round(1000*(d*.8+.22*bruit(x+y*.8,z-y*.6,3.2,7)))))
def nuage(x,y,z):
    k=bruit(x+y*.9,z-y*.7,5,50)*.8+R.random()*.2; bas=max(0,min(1,(100-y)/9)); sommet=max(0,(y-103)/7)
    g=k*.75+sommet*.35-bas*.35
    s(x,y,z,'gray_wool' if g<.06 else 'cyan_terracotta' if g<.12 else 'light_gray_wool')
    s(x,y,z,'pink_wool' if bas*.75+(1-k)*.45>.72 else 'snow_block' if k+sommet*.3>.55 else 'white_wool',reveil(x,y,z))
# ---------- masse du nuage ----------
RX,RZ=25,18; PLAT=set()
for x in range(-36,37):
    for z in range(56,122):
        e=1-((x-CX)/RX)**2-((z-CZ)/RZ)**2+(bruit(x,z,7,1)-.5)*.62+(bruit(x,z,3,2)-.5)*.2
        if e<=0: continue
        for y in range(SOL-round(8*math.sqrt(min(e,1))*(.35+1.1*bruit(x,z,5,3))),SOL+1): nuage(x,y,z)
        PLAT.add((x,z))
# grosses boules au bord : un cumulus haut au sud, des petites bosses vers la passerelle
def boule(cx,cy,cz,r):
    n=int(r*1.4)+2
    for dx in range(-n,n+1):
        for dy in range(-n,n+1):
            for dz in range(-n,n+1):
                p=(round(cx)+dx,round(cy)+dy,round(cz)+dz)
                if (dx/1.2)**2+(dy/.9)**2+(dz/1.05)**2<=(r+(bruit(p[0]+p[1],p[2]-p[1],2.5,31)-.5)*1.1)**2:
                    PLAT.discard((p[0],p[2]))
                    if p not in E: nuage(*p)
for i in range(22):
    q=i*2*math.pi/22+R.uniform(-.1,.1); sud=(math.sin(q)+1)/2; r=1.9+3.6*sud**1.5*R.uniform(.7,1.2)+R.uniform(0,.8)
    x=CX+math.cos(q)*(RX-.5); z=CZ+math.sin(q)*(RZ+sud*2)
    if abs(x)<7 and z<CZ: continue
    boule(x,SOL-.8+sud*1.8,z,r)
for x,y,z,r in((-6,104,109,5.5),(3,106,111,6.5),(11,103,108,5),(-15,102,107,4.5),(20,102,103,4.5),(-24,101,98,4),(26,101,94,4)): boule(x,y,z,r)
# ---------- passerelle depuis le belvédère ----------
for z in range(43,74):
    y=SOL
    for x in range(-2,3):
        if abs(x)<2: s(x,y,z,'stripped_cherry_wood' if (z%4==0) else 'cherry_planks')
        elif z>44: s(x,y,z,'stripped_dark_oak_wood'); s(x,y+1,z,'dark_oak_fence[north=true,south=true]')
        for h in (1,2,3):
            if abs(x)<2: s(x,y+h,z,'air')
    if z%7==3 and z>45:
        for x in(-2,2): s(x,101,z,'dark_oak_log'); s(x,102,z,'dark_oak_fence'); s(x,103,z,'lantern')
        for x in(-1,0,1): s(x,99,z,'stripped_dark_oak_log[axis=x]')
for x,c in((-2,'west'),(2,'east')): s(x,101,43,f'dark_oak_fence[{c}=true,south=true]'); s(x,101,44,'dark_oak_fence[north=true,south=true]'); s(x,100,44,'stripped_dark_oak_wood')
# ---------- allée et place du cœur ----------
def sol(x,z,gris,clair,t=None): s(x,SOL,z,gris); s(x,SOL,z,clair,t or reveil(x,SOL,z)); PLAT.discard((x,z))
for z in range(70,82):
    for x in(-1,0,1): sol(x,z,'andesite' if (x+z)%3 else 'stone','calcite' if (x+z)%3 else 'cherry_planks')
for x in range(-6,7):
    for z in range(78,91):
        d=math.hypot(x,z-84)
        if d<=5.4: sol(x,z,'andesite' if d<4.4 else 'polished_andesite','cherry_planks' if d>4.4 else 'calcite' if (x+z)%2 else 'smooth_quartz')
# cœur : une géode ronde qui flotte sur un petit socle
for x in(-1,0,1):
    for z in(83,84,85): s(x,101,z,'polished_andesite'); s(x,101,z,'quartz_bricks',60)
for x in range(-2,3):
    for y in range(-2,3):
        for z in range(-2,3):
            d=math.sqrt(x*x+y*y+z*z)
            if d<=2.3: s(x,105+y,84+z,'gray_stained_glass' if d>1.5 else 'gray_concrete'); s(x,105+y,84+z,'pink_stained_glass' if d>1.5 else 'pearlescent_froglight',30+round(250*(y+2)/4+30*R.random()))
s(0,102,84,'polished_andesite_slab[type=bottom]')
for x,z in((-1,83),(1,83),(-1,85),(1,85)): s(x,102,z,'small_amethyst_bud',90); s(x,102,z,'amethyst_cluster',500)
# ---------- panneaux des noms (le texte est affiché par le plugin) ----------
def tableau(cx,z,t):
    for x in(cx-3,cx+3): boite(x,101,z,x,103,z,'dark_oak_log',t); s(x,104,z,'lantern',t)
    boite(cx-2,101,z,cx+2,103,z,'stripped_dark_oak_wood',t)
    for x in range(cx-2,cx+3): s(x,104,z,'cherry_slab[type=bottom]',t)
    for x in range(cx-3,cx+4): s(x,SOL,z,'andesite'); s(x,SOL,z,'calcite',max(t,reveil(x,SOL,z))); PLAT.discard((x,z))
tableau(-10,80,0); tableau(10,80,1001)
# ---------- étape 1 : le jardin (à l'ouest) ----------
def arbre(x,z,h,r,t):
    s(x,SOL,z,'grass_block',t)
    for y in range(h): s(x,101+y,z,'cherry_log',t+y*12)
    for dx in range(-r-1,r+2):
        for dz in range(-r-1,r+2):
            for dy in range(-1,3):
                d=math.hypot(dx,dz)+max(0,dy)*1.15+(.6 if dy<0 else 0)
                if d<=r+.3*R.random() and (x+dx,101+h+dy-1,z+dz) not in E: s(x+dx,100+h+dy,z+dz,'cherry_leaves[persistent=true]',t+h*12+10+round(d*22)+dy*8)
    s(x,100+h+2,z,'cherry_leaves[persistent=true]',t+h*12+110)
JX,JZ=-13,89
herbe={(x,z) for x,z in PLAT if ((x-JX)/9.5)**2+((z-JZ)/8.5)**2+(bruit(x,z,4,9)-.5)*.5<1 and x<-5}
allee={(x,z) for x,z in herbe if abs(z-88-math.sin(x*.55)*1.6)<1.1}
mare={(x,z) for x,z in herbe if ((x+17)/2.9)**2+((z-93)/2.3)**2<1}
for x,z in sorted(herbe):
    d=math.hypot(x+5,z-86)/18; t=round(120+620*d+60*R.random())
    if (x,z) in mare: s(x,SOL,z,'water',max(t,620)); s(x,SOL-1,z,'light_gray_wool'); s(x,SOL-1,z,'sand',600); continue
    if (x,z) in allee: s(x,SOL,z,'cherry_planks' if (x+z)%3 else 'calcite',t); continue
    s(x,SOL,z,'moss_block' if bruit(x,z,2.5,12)>.68 else 'grass_block',t)
    k=R.random()
    f='pink_petals[flower_amount=4]' if k<.16 else 'pink_tulip' if k<.25 else 'white_tulip' if k<.31 else 'allium' if k<.36 else 'lily_of_the_valley' if k<.42 else 'short_grass' if k<.6 else 'oxeye_daisy' if k<.65 else None
    if f: s(x,101,z,f,min(1000,t+130+round(90*R.random())))
for x,z in sorted(mare):
    if R.random()<.28: s(x,101,z,'lily_pad',820)
for x,z,h,r,t in((-10,94,5,3,520),(-20,87,6,3,640),(-12,83,4,3,760)): arbre(x,z,h,r,t)
def lampe(x,z,t):
    s(x,101,z,'dark_oak_log',t); s(x,102,z,'dark_oak_fence',t+5); s(x,103,z,'dark_oak_fence',t+8); s(x,104,z,'lantern',t+12)
lampe(-7,87,420); lampe(-15,85,560); lampe(-13,91,700)
for i,x in enumerate((-9,-10)): s(x,101,91,'cherry_stairs[facing=south]',800+i)
s(-15,101,95,'beehive[facing=north]',880); s(-16,101,96,'flowering_azalea',900); s(-14,101,96,'azalea',905)
# ---------- étape 2 : le moulin (à l'est) ----------
MX,MZ=13,91; T0=1001
def rayon(h): return 4.4-h*.13
for x in range(MX-7,MX+8):                    # tertre et chemin
    for z in range(MZ-7,MZ+7):
        d=math.hypot(x-MX,z-MZ)
        if (x,z) in PLAT or d<5: 
            if d<6.6+bruit(x,z,3,21): s(x,SOL,z,'grass_block',T0+round(60*d/7)+5)
for x in range(5,MX): 
    z=round(85+(x-5)*.35)
    for q in(z,z+1): s(x,SOL,q,'cherry_planks' if (x+q)%3 else 'calcite',T0+4+x)
H=12
for h in range(0,H+1):
    r=rayon(h); t=T0+90+h*45
    for x in range(MX-5,MX+6):
        for z in range(MZ-5,MZ+6):
            d=math.hypot(x-MX,z-MZ); y=101+h
            if d>r+.25: continue
            if d>r-.9:
                q=round(math.degrees(math.atan2(z-MZ,x-MX))/45)*45; p=math.hypot(x-MX-math.cos(math.radians(q))*r,z-MZ-math.sin(math.radians(q))*r)<.75 and q%90
                b=('stone_bricks' if R.random()<.7 else 'mossy_stone_bricks' if R.random()<.5 else 'andesite') if h<2 else 'stripped_dark_oak_wood' if h in(5,10) else 'dark_oak_log' if p else 'calcite' if R.random()<.5 else 'white_terracotta'
                s(x,y,z,b,t+round(25*R.random()))
            elif h==5 or h==0: s(x,y-1 if h==0 else y,z,'cherry_planks',t)
            else: s(x,y,z,'air',t)
def face(dx,dz): return (MX+dx,MZ+dz)
for h in(0,1): 
    for x in(MX-5,MX-4,MX-3): s(x,101+h,MZ,'air',T0+560)      # porte côté cœur
s(MX-4,103,MZ,'stripped_dark_oak_wood',T0+560); s(MX-5,SOL,MZ,'calcite',T0+100); s(MX-6,SOL,MZ,'cherry_planks',T0+100)
for z in range(87,92): s(MX-6,SOL,z,'cherry_planks',T0+30)
for dx,dz,h in((0,4,2),(0,4,3),(4,0,2),(4,0,3),(0,3,7),(0,3,8),(3,0,7),(3,0,8),(-3,0,7),(-3,0,8)):
    for k in range(1,6):
        x=MX+(k if dx>0 else -k if dx<0 else 0); z=MZ+(k if dz>0 else 0)
        if a(x,101+h,z) in('calcite','white_terracotta','dark_oak_log[axis=y]'): s(x,101+h,z,'yellow_stained_glass',T0+580)
for x,y,z,b in((MX+2,101,MZ+1,'hay_block'),(MX+2,101,MZ,'hay_block'),(MX+2,102,MZ+1,'hay_block'),(MX,101,MZ+2,'barrel[facing=up]'),(MX+1,101,MZ+2,'barrel[facing=up]'),(MX,101,MZ,'grindstone[face=floor,facing=west]'),(MX,105,MZ,'lantern[hanging=true]'),(MX-6,101,MZ-3,'hay_block'),(MX-6,101,MZ+3,'hay_block'),(MX-5,101,MZ+4,'barrel[facing=up]')): s(x,y,z,b,T0+600)
for h in range(0,7):                           # toit pointu
    r=5.1-h*.8
    for x in range(MX-6,MX+7):
        for z in range(MZ-6,MZ+7):
            d=math.hypot(x-MX,z-MZ)
            if d<=r and (d>r-1.9 or h>4): s(x,114+h,z,'deepslate_tiles' if R.random()<.8 else 'cracked_deepslate_tiles',T0+680+h*18)
s(MX,121,MZ,'gold_block',T0+815); s(MX,122,MZ,'lightning_rod[facing=up]',T0+820)
AY,AZ=111,MZ-6                                 # ailes, face au spawn
for z in(MZ-5,MZ-4,MZ-3): s(MX,AY,z,'stripped_dark_oak_log[axis=z]',T0+830)
s(MX,AY,AZ,'gold_block',T0+835)
for i,(u,v) in enumerate(((1,0),(0,1),(-1,0),(0,-1))):
    for k in range(1,9):
        t=T0+840+i*35+k*2; s(MX+u*k,AY+v*k,AZ,f"stripped_dark_oak_log[axis={'x' if u else 'y'}]",t)
        if k>1:
            for w in(1,2): s(MX+u*k-v*w,AY+v*k+u*w,AZ,'pink_wool' if (k//2)%2 else 'white_wool',t+10)
# un moment égal au dernier état de l'étape reste inclus
for p in E: E[p]={min(t,1000) if t<=1000 else min(t,2000):b for t,b in sorted(E[p].items())}
pal={}; o=bytearray(); n=0
for p in sorted(E):
    avant=None
    for t,b in sorted(E[p].items()):
        if b==avant: continue
        avant=b; o+=struct.pack('>4hH',*p,t,pal.setdefault('minecraft:'+b,len(pal))); n+=1
u=lambda t:struct.pack('>H',len(t))+t.encode()
open(ici+'/plugin/src/main/resources/nuage.bin','wb').write(gzip.compress(struct.pack('>i',len(pal))+b''.join(map(u,pal))+struct.pack('>i',n)+bytes(o),mtime=0))
xs,ys,zs=zip(*E); print('blocs',len(E),'états',n,'x',min(xs),max(xs),'y',min(ys),max(ys),'z',min(zs),max(zs))
if len(sys.argv)>1:                            # aperçu : nuage à ce moment + grand spawn
    os.makedirs(ici+'/.cache',exist_ok=True); t=int(sys.argv[1]); j=ici+'/../spawn/spawn.json'; base=json.load(open(ici+'/.cache/base.json' if os.path.exists(ici+'/.cache/base.json') else j))
    if not os.path.exists(ici+'/.cache/base.json'): json.dump(base,open(ici+'/.cache/base.json','w'))
    B={tuple(q[:3]):q[3] for q in base['blocks']}
    for p in E:
        b=a(*p,t)
        if b=='air': B.pop(p,None)
        elif b: B[p]=b
    m=[min(p[i] for p in B) for i in range(3)]; M=[max(p[i] for p in B) for i in range(3)]
    json.dump({'min':m,'size':[M[i]-m[i]+1 for i in range(3)],'blocks':[[*p,b] for p,b in B.items()]},open(j,'w'))
