#!/usr/bin/env python3
"""Le Grand Nuage : une île de nuage au sud du spawn, qui se réveille avec les dons des joueurs.
Chaque bloc a un « moment » d'apparition : 0 = nuage endormi, 1 à 1000 = étape 1 (jardin), 1001 à 2000 = étape 2 (moulin), etc.
Écrit plugin/src/main/resources/nuage.bin (lu par le plugin NuagineNuage). Avec un moment en argument, écrit aussi spawn/spawn.json pour l'aperçu."""
import gzip, json, math, os, random, re, struct, sys
ici=os.path.dirname(os.path.abspath(__file__)); R=random.Random(20270102)
NU={}                                  # (x,y,z) -> moment où le nuage s'y réveille
E={}                                   # (x,y,z) -> {moment: bloc}
def s(x,y,z,b,t=0):
    if '[' not in b and (b.endswith('_log') or b.endswith('_wood')): b+='[axis=y]'
    if b=='lantern': b='lantern[hanging=false]'
    if b=='grass_block': b='grass_block[snowy=false]'
    d=E.setdefault((x,y,z),{}); v=NU.pop((x,y,z),None)
    if v and v>t: d.pop(v,None)        # un décor posé remplace le nuage qui se serait réveillé après lui
    d[int(t)]=b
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
SOL=100; COEUR=(0,103,84); lim=lambda v,a=0,b=1:max(a,min(b,v))
def liss(t): t=lim(t); return t*t*(3-2*t)
def vide(x,y,z,b,t=0):                 # seulement si la place est libre
    if (x,y,z) not in E: s(x,y,z,b,t)
def ote(x,y,z): E.pop((x,y,z),None)
def reveil(x,y,z):                     # la couleur part du cœur et gagne les bords
    d=math.hypot(x-COEUR[0],(y-COEUR[1])*.9,z-COEUR[2])/37
    return int(lim(round(1000*(d*.82+.2*bruit(x+y*.8,z-y*.6,4,7))),1,1000))
# ---------- la passerelle : son tracé ----------
Z0,Z1=43,70
def trace(z):                          # décalage en x et hauteur du dessus, départ et arrivée tout droits
    u=lim((z-Z0-1)/(Z1-Z0-2)); return 4.6*math.sin(2*math.pi*u)*math.sin(math.pi*u), 101+2.5*math.sin(math.pi*u)**2
# ---------- masse du nuage : des bulles fondues ensemble ----------
B=[]                                   # bulles (x,y,z,rx,ry,rz)
def bulle(x,y,z,r,e=.86,l=1.0): B.append((x,y,z,r*l,r*e,r*l))
def touffe(x,y,z,r,n,haut=1):          # une grosse bulle et ses petites, comme un cumulus
    bulle(x,y,z,r)
    for i in range(n):
        q=i*2.399+R.uniform(-.4,.4); k=R.uniform(.25,.95); p=r*R.uniform(.42,.62)
        bulle(x+math.cos(q)*r*(1.08-k*.5),y+(k-.35)*r*haut,z+math.sin(q)*r*(1.08-k*.5),p)
for i in range(17):                    # ventre bombé
    q=i*2.399; k=math.sqrt((i+.5)/17); bulle(math.cos(q)*k*22,95.6+R.uniform(-1,1)-2.6*(1-k),88+math.sin(q)*k*15,R.uniform(5.2,7.2),.8)
# couronne : basse au nord, haute au sud
for i in range(20):
    q=(i+.5)*2*math.pi/20; sud=(math.sin(q)+1)/2; x,z=math.cos(q)*27.5,88+math.sin(q)*19.5
    if abs(x)<8 and z<80: continue
    touffe(x,98.6+sud*1.6,z,2.8+2.2*sud+R.uniform(-.4,.6),4)
for x,y,z,r,n in((-3,102,111,6.4,9),(9,101,110,5.6,8),(-14,100.5,109,5.4,8),(18,100,107,4.8,7),(-23,99.5,103,4.4,6),(2,104,113,7.2,9),(4,108.5,114,4.6,8),(-7,106.5,114,4.8,8),(13,104.5,114,4,6),(-17,104,113,3.4,6),(25,99,99,4.2,5)): touffe(x,y,z,r,n,1.15)
for i in range(18):                    # bourrelet sous le bord, pour qu'il n'y ait pas de falaise
    q=i*2*math.pi/18+R.uniform(-.1,.1); p=R.uniform(3.6,6); bulle(math.cos(q)*(28-p*.55),99.2-p*.78,88+math.sin(q)*(20.5-p*.55),p,.85,1.12)
P=[]                                   # petits nuages qui portent la passerelle
for z,c in((50,-1),(57,1),(64,-1)):
    x,h=trace(z); n=len(B); bulle(x,h-4.4,z,3.6,.72,1.15); bulle(x+c*3.4,h-3.4,z+1,2.5); bulle(x-c*3.2,h-4,z-1,2.2); bulle(x+c*1.5,h-4.2,z+2.6,2.1); P+=B[n:]
LOIN=[]                                # petits nuages détachés, à différentes hauteurs
for x,y,z,p,n in((-37,94,76,3.4,4),(-39,106,98,2.6,4),(37,92,74,3.2,4),(39,104,101,3.6,5),(-31,88,112,3.6,5),(30,112,116,2.8,4),(33,89,113,2.7,3)): n0=len(B); bulle(x,y,z,p,.6,1.5); touffe(x+p*.5,y+.5,z,p*.8,n); bulle(x-p*1.5,y-.3,z+1,p*.6,.7,1.3); LOIN+=B[n0:]; del B[n0:]
def champ(L,x,y,z,k=.4):
    t=0
    for a,b,c,rx,ry,rz in L:
        d=(1-math.sqrt(((x-a)/rx)**2+((y-b)/ry)**2+((z-c)/rz)**2))*ry
        if d>-3: t+=math.exp(d/k)
    return k*math.log(t) if t else -9
def plancher(x,y,z):                   # le grand sol plat
    d=1-math.hypot(x/28.5,(z-88)/20.5)+(bruit(x,z,8,1)-.5)*.16
    return min(d*16-max(0,100.5-y)*2.4,101-y,(y-94)*.8)
def nuage(x,y,z,f,bas):
    k=bruit(x+y*.9,z-y*.7,5,50)*.75+bruit(x-y,z+y*.5,2.3,51)*.25
    o=bas*.9+(k-.5)*.9
    s(x,y,z,'cyan_terracotta' if o>.95 else 'gray_wool' if o>.8 else 'light_gray_concrete' if o>.42 else 'light_gray_wool' if o>-.12 else 'andesite')
    s(x,y,z,'pink_wool' if o>.74 else 'cherry_planks' if o>.62 and k>.62 else 'white_wool' if o>-.05 else 'snow_block',reveil(x,y,z)); NU[(x,y,z)]=reveil(x,y,z)
PLAT=set(); NEIGE={}
def masse(L,x0,x1,z0,z1,sol):
    for x in range(x0,x1+1):
        for z in range(z0,z1+1):
            l=[b for b in L if abs(x-b[0])<b[3]+3 and abs(z-b[2])<b[5]+3]
            f=lambda y:max(champ(l,x,y,z)+(bruit(x+y*1.3,z-y*1.1,3.4,60)-.5)*.5,plancher(x,y,z) if sol else -9)
            H=[f(84+i*.5) for i in range(82)]          # tous les demi-blocs
            for y in range(85,124):
                i=(y-84)*2; c=H[i+1]
                if c>0:
                    if c<2.6: nuage(x,y,z,c,(.85 if H[i-1]<0 else .55 if H[i-3]<0 else .1) if not sol else lim((97.5-y)/8)+.35*(H[max(0,i-3)]<0)*(y<96))
                    if H[i+3]<=0:                      # dessus : on finit en couches de neige
                        if H[i+2]>0: q=.0+H[i+2]/(H[i+2]-H[i+3])*.5
                        else: q=0
                        if y==SOL and plancher(x,100.9,z)>0 and q<.15: PLAT.add((x,z))
                        elif q>.1: NEIGE[(x,y+1,z)]=round(8*q)+(1 if H[i+2]>.2 else 0)
masse(B,-42,42,62,124,True); masse(P,-12,12,45,69,False); masse(LOIN,-44,44,66,124,False)
for p,n in NEIGE.items():
    if p in E or (p[0],p[1]-1,p[2]) not in E: continue
    if n>=3: s(*p,'smooth_stone_slab[type=bottom]')
    s(*p,f'snow[layers={min(n,7)}]',reveil(*p))
def libre(x,y,z,h=3):
    for k in range(1,h+1): ote(x,y+k,z)
# ---------- la passerelle ----------
TAB={(x,z) for z in range(Z0,Z1) for x in range(-9,10) if abs(x-trace(z)[0])<=1.55}
BORD={(x+i,z+j) for x,z in TAB for i in(-1,0,1) for j in(-1,0,1)}-TAB
for x,z in TAB|BORD:
    for k in range(98,107):
        if z>=45: ote(x,k,z)
def bois(x,z): return 'stripped_cherry_wood' if z%5==0 else 'cherry_planks'
for x,z in sorted(TAB):
    h=round(trace(z)[1]*2)/2; y=math.ceil(h)-1
    if h==int(h): s(x,y,z,bois(x,z))
    else: s(x,y,z,'cherry_slab[type=bottom]')
    if z>44: s(x,y-1,z,'stripped_dark_oak_log[axis=x]' if z%4==0 else 'cherry_slab[type=top]' if h==int(h) else 'cherry_planks')
    for k in(1,2,3): s(x,y+k,z,'air')
for x,z in sorted(BORD):
    if z<Z0 or z>=Z1 or (z<45 and abs(x)<3 and z==Z0 and abs(x)<2): continue
    y=math.ceil(round(trace(z)[1]*2)/2)-1
    if z>43: s(x,y,z,'dark_oak_slab[type=top]')
    if z in(44,51,58,65) and abs(x-trace(z)[0])<2.9:
        s(x,y,z,'stripped_dark_oak_wood'); s(x,y-1,z,'dark_oak_fence'); s(x,y+1,z,'stripped_dark_oak_log' if z==44 else 'stone_brick_wall'); s(x,y+2,z,'dark_oak_fence'); s(x,y+3,z,'lantern')
    elif z<44: s(x,y+1,z,'dark_oak_fence')
    else:                              # la vitre dépasse toujours d'un bloc le tablier voisin le plus haut
        for k in range(y+1,max(math.ceil(round(trace(z+j)[1]*2)/2) for j in(-1,0,1))+1): s(x,k,z,'pink_stained_glass_pane')
# arche d'arrivée sur le nuage
for x in(-3,3):
    for y in range(99,107): s(x,y,70,'dark_oak_log')
    s(x,107,70,'dark_oak_slab[type=bottom]'); s(x,100,69,'dark_oak_slab[type=top]'); s(x,101,69,'pink_stained_glass_pane'); s(x,101,71,'polished_andesite_slab[type=bottom]')
for x in range(-5,6): s(x,106 if abs(x)<5 else 107,70,'stripped_cherry_log[axis=x]' if abs(x)<4 else 'cherry_slab[type=top]' if abs(x)<5 else 'cherry_slab[type=bottom]')
for x in range(-3,4): s(x,104,70,'dark_oak_fence' if abs(x)<3 else 'dark_oak_log')
for x in(-1,1): s(x,103,70,'lantern[hanging=true]')
s(0,105,70,'cherry_fence')
# ---------- allée et place du cœur ----------
def sol(x,z,gris,clair,t=None): s(x,SOL,z,gris); s(x,SOL,z,clair,t or reveil(x,SOL,z)); s(x,SOL-1,z,'light_gray_wool') if (x,SOL-1,z) not in E else 0; PLAT.discard((x,z)); libre(x,SOL,z,5)
for z in range(Z1,80):
    for x in range(-2,3): sol(x,z,*(('polished_andesite','cherry_planks') if abs(x)==2 else ('andesite','calcite') if (x+z)%3 else ('stone','smooth_quartz')))
for x in range(-8,9):
    for z in range(76,93):
        d=math.hypot(x,z-84); q=math.degrees(math.atan2(z-84,x))%45
        if d>7.4 or (z<80 and abs(x)<=2): continue
        sol(x,z,*(('polished_andesite','cherry_planks') if d>6.4 or 3.3<d<=4.2 else ('polished_andesite','pink_terracotta') if d>4.2 and (abs(x)==0 or z==84) else ('stone','cherry_planks') if d>4.2 and abs(x)==abs(z-84) else ('andesite','smooth_quartz' if (x+z)%2 else 'calcite')))
# le cœur : il se remplit du bas vers le haut avec les dons
for x in(-1,0,1):
    for z in(83,84,85):
        s(x,101,z,'polished_andesite' if x and z!=84 else 'andesite'); s(x,101,z,'quartz_bricks' if x and z!=84 else 'chiseled_quartz_block',60)
for x,z,f in((-2,84,'east'),(2,84,'west'),(0,82,'south'),(0,86,'north')): s(x,101,z,f'andesite_stairs[facing={f}]'); s(x,101,z,f'quartz_stairs[facing={f}]',60)
s(0,102,84,'polished_andesite'); s(0,102,84,'quartz_pillar[axis=y]',60)
for x,z in((-1,83),(1,83),(-1,85),(1,85)): s(x,102,z,'small_amethyst_bud[facing=up]',90); s(x,102,z,'amethyst_cluster[facing=up]',500)
for y,l in((103,(0,)),(104,(-1,0,1)),(105,(-2,-1,0,1,2)),(106,(-2,-1,0,1,2)),(107,(-1,1))):
    for x in l:
        for z in((83,84,85) if (y in(105,106) and abs(x)<2 and (x,y)!=(0,106)) or (x,y)==(0,104) else (84,)):
            t=round(40+(y-103)*215+(abs(x)*22)+(0 if z==84 else 12))
            bord=abs(x)==2 or y in(103,107) or (y==104 and x) or (x,y)==(0,106)
            s(x,y,z,'gray_concrete' if bord else 'gray_stained_glass' if z!=84 else 'light_gray_concrete'); s(x,y,z,'pink_concrete' if bord else 'pink_stained_glass' if z!=84 else 'pearlescent_froglight[axis=y]',t)
# quatre lampes : une par cadeau (25, 50, 75, 100 % de chaque vœu)
for i,(x,z) in enumerate(((-5,79),(5,79),(5,89),(-5,89))):
    s(x,101,z,'polished_andesite'); s(x,102,z,'stone_brick_wall'); s(x,104,z,'polished_andesite_slab[type=bottom]')
    s(x,103,z,'gray_concrete')
    for e in(0,1000): s(x,103,z,'gray_concrete',e+1); s(x,103,z,'pearlescent_froglight[axis=y]',e+250*(i+1))
# ---------- tableaux des noms : un panneau fin sous un petit toit ----------
def tableau(cx,z,t):
    for x in range(cx-4,cx+5):
        for k in range(z-1,z+2): libre(x,SOL,k,4)
        s(x,104,z,'crimson_slab[type=bottom]',t)
        if abs(x-cx)<4: s(x,SOL,z,'andesite'); s(x,SOL,z,'cherry_planks',max(t,reveil(x,SOL,z))); PLAT.discard((x,z))
    for x in(cx-3,cx+3):
        for y in(101,102,103): s(x,y,z,'cherry_fence',t)
        s(x,103,z-1,'lantern[hanging=true]',t); s(x,104,z-1,'crimson_slab[type=bottom]',t)
    for x in range(cx-2,cx+3):
        for y in(101,102,103): s(x,y,z,'spruce_trapdoor[facing=south,half=bottom,open=true]',t)
tableau(-10,80,0); tableau(10,80,1001)
def seg(x,z,L):                        # distance à une ligne brisée
    m=99
    for (a,b),(c,d) in zip(L,L[1:]):
        k=lim(((x-a)*(c-a)+(z-b)*(d-b))/((c-a)**2+(d-b)**2)); m=min(m,math.hypot(x-a-k*(c-a),z-b-k*(d-b)))
    return m
def herbeux(x,z,t):
    s(x,SOL,z,'moss_block' if bruit(x,z,2.6,12)>.68 else 'grass_block',t); PLAT.discard((x,z))
def toit(cx,cz,y0,r,H,bloc,dalle,t,p=1.5,creux=0,pas=14):   # toit rond, courbe, au demi-bloc près
    for x in range(cx-int(r)-1,cx+int(r)+2):
        for z in range(cz-int(r)-1,cz+int(r)+2):
            d=math.hypot(x-cx,z-cz)
            if d>r: continue
            h=lambda d:round(2*(y0+H*(1-min(d,r)/r)**p))/2
            a_=h(d); b_=min(h(d+1)+0,a_-.5); y=math.floor(b_)
            while y<a_:
                if y+.5>=a_: s(x,y,z,dalle+'[type=bottom]',t+round((y-y0)*pas))
                elif y<b_: s(x,y,z,dalle+'[type=top]',t+round((y-y0)*pas))
                else: s(x,y,z,bloc,t+round((y-y0)*pas))
                y+=1
# ---------- étape 1 : le jardin (à l'ouest) ----------
ALLEE=[(-7,86),(-10,87.5),(-13,86.5),(-16,87.5),(-19,91),(-18.5,95),(-14,97.5),(-9.5,95.5),(-7,90)]
KX,KZ=-20,85                           # kiosque
ARBRES=[(-26,91,8,2.7,470,-.3),(-10,100,6,2.3,620,1.9),(-20,99,7,2.6,540,-1.2)]
herbe={(x,z) for x,z in PLAT if (((x+16)/11.5)**2+((z-91)/10.5)**2+(bruit(x,z,4,9)-.5)*.45<1 or any(math.hypot(x-q[0],z-q[1])<3.4 for q in ARBRES)) and x<-6 and z>81}
mare={(x,z) for x,z in herbe if ((x+13.6)/3.6)**2+((z-92)/3.1)**2+(bruit(x,z,2.5,14)-.5)*.5<1 and seg(x,z,ALLEE)>1.1}
rive={(x+i,z+j) for x,z in mare for i in(-1,0,1) for j in(-1,0,1)}-mare
ch={(x,z) for x,z in herbe if seg(x,z,ALLEE)<1.05 or math.hypot(x-KX,z-KZ)<4}-mare
OCC=set()                              # colonnes déjà décorées
def temps(x,z): return round(90+560*math.hypot(x+6,z-86)/20)
for x,z in sorted(herbe):
    t=temps(x,z)+round(50*R.random())
    if (x,z) in mare:
        s(x,SOL,z,'clay',t); s(x,SOL,z,'water',640); PLAT.discard((x,z)); s(x,SOL-1,z,'light_gray_wool'); s(x,SOL-1,z,'sand',t); s(x,SOL-2,z,'light_gray_wool') if (x,SOL-2,z) not in E else 0
        continue
    if (x,z) in ch: s(x,SOL,z,'cherry_planks' if R.random()<.12 else 'calcite' if R.random()<.55 else 'smooth_quartz' if R.random()<.5 else 'diorite',t); PLAT.discard((x,z)); OCC.add((x,z)); continue
    if (x,z) in rive and R.random()<.55: s(x,SOL,z,R.choice(['mossy_cobblestone','stone','andesite','mossy_stone_bricks']),t); PLAT.discard((x,z)); OCC.add((x,z)); 
    else: herbeux(x,z,t); continue
    if R.random()<.35: s(x,101,z,R.choice(['mossy_cobblestone_slab[type=bottom]','andesite_slab[type=bottom]','stone_button[face=floor,facing=north]']),t+60)
for x,z in sorted(mare):
    if R.random()<.22: s(x,101,z,'lily_pad',800+round(90*R.random()))
def cerisier(x,z,h,r,t,pen):           # tronc penché, branches, couronne en plusieurs boules
    q0=pen; pts=[]; bx,bz=float(x),float(z)
    for k in range(h):
        bx+=math.cos(q0)*.24*(k>1); bz+=math.sin(q0)*.24*(k>1); s(round(bx),101+k,round(bz),'cherry_log',t+k*14); pts.append((round(bx),101+k,round(bz)))
    for i in range(3): 
        q=q0+i*2.1; vide(x+round(math.cos(q)),101,z+round(math.sin(q)),'cherry_wood',t+8); OCC.add((x+round(math.cos(q)),z+round(math.sin(q))))
    OCC.add((x,z)); C=[(bx,101+h+.6,bz,r)]
    for i in range(4):
        q=q0+.6+i*1.57+R.uniform(-.3,.3); L=r*R.uniform(.95,1.25); y=101+h-2+i%2
        for k in range(1,int(L)+1): vide(round(bx+math.cos(q)*k),y+round(k*.45),round(bz+math.sin(q)*k),f"cherry_log[axis={'x' if abs(math.cos(q))>.7 else 'z'}]",t+h*14+k*10)
        C.append((bx+math.cos(q)*L,y+1.1+L*.3,bz+math.sin(q)*L,r*R.uniform(.66,.85)))
    for a_,b_,c_,p in C:
        for i in range(-6,7):
            for j in range(-5,6):
                for k in range(-6,7):
                    X,Y,Z=round(a_)+i,round(b_)+j,round(c_)+k; d=math.sqrt(((X-a_)/p)**2+((Y-b_)/(p*.68))**2+((Z-c_)/p)**2)+(bruit(X+Y,Z-Y,1.7,70)-.5)*.35
                    if d<1 and Y>103: vide(X,Y,Z,'cherry_leaves[persistent=true]',min(985,t+h*14+20+round(14*math.dist((X,Y,Z),(bx,99+h,bz)))))
                    if d<.92 and j<0 and R.random()<.16 and Y-1>104: vide(X,Y-1,Z,'cherry_leaves[persistent=true]',min(990,t+h*14+60+round(14*math.dist((X,Y,Z),(bx,99+h,bz)))))
def lampe(x,z,t):
    OCC.add((x,z)); s(x,101,z,'stone_brick_wall',t); s(x,102,z,'dark_oak_fence',t+5); s(x,103,z,'dark_oak_fence',t+8); s(x,104,z,'lantern',t+12)
# pergola à l'entrée du jardin
for x in(-8,-10):
    for z in(84,89):
        OCC.add((x,z)); s(x,SOL,z,'polished_andesite',180)
        for y in range(101,104): s(x,y,z,'cherry_fence',190+(y-100)*15)
    for z in range(83,91): s(x,104,z,'cherry_slab[type=top]',250+z-83)
for x in range(-11,-6):                 # treillage fin, puis le feuillage par touffes
    for z in range(83,91):
        if z%2==0 or x in(-11,-7): s(x,105,z,f'cherry_trapdoor[facing={"north" if z%2 else "south"},half=bottom,open=false]',280+abs(x+9)*6+z-83)
        c=max(1.5-math.dist((x,z),q)*.62 for q in((-11,83),(-7,85),(-8,90),(-11,89)))+R.random()*.35
        if c>.95: s(x,105 if c<1.55 else 106,z,'cherry_leaves[persistent=true]',360+round(120*R.random()))
        if c>1.55: s(x,105,z,'cherry_leaves[persistent=true]',350)
        if c>1.05 and x in(-11,-7): vide(x,104,z,'cherry_leaves[persistent=true]',400)
        if c>1.45 and x in(-11,-7): vide(x,103,z,'cherry_leaves[persistent=true]',430)
s(-9,104,86,'lantern[hanging=true]',330)
# kiosque
for i in range(8):
    q=i*math.pi/4+math.pi/8; x,z=KX+round(3.25*math.cos(q)),KZ+round(3.25*math.sin(q)); OCC.add((x,z))
    for y in range(101,105): s(x,y,z,'cherry_fence' if y>101 else 'stripped_cherry_log',520+(y-100)*10)
KP={(KX+round(3.25*math.cos(i*math.pi/4+math.pi/8)),KZ+round(3.25*math.sin(i*math.pi/4+math.pi/8))) for i in range(8)}
for x in range(KX-3,KX+4):
    for z in range(KZ-3,KZ+4):
        d=math.hypot(x-KX,z-KZ)
        if d<=3.7: s(x,SOL,z,'cherry_planks' if d<2.6 else 'stripped_cherry_wood',480+round(d*8)); OCC.add((x,z)); PLAT.discard((x,z)); vide(x,SOL-1,z,'light_gray_wool')
        if 2.7<d<=3.7 and (x,z) not in KP and x<KX: s(x,101,z,'cherry_fence',560)
toit(KX,KZ,105,4.6,3.6,'crimson_planks','crimson_slab',600,1.35)
s(KX,108,KZ,'crimson_planks',655); s(KX,109,KZ,'crimson_fence',660); s(KX,110,KZ,'pearlescent_froglight[axis=y]',665); s(KX,104,KZ,'lantern[hanging=true]',640); s(KX,105,KZ,'crimson_planks',610); s(KX,106,KZ,'crimson_planks',612)
s(KX,101,KZ-1,'cherry_fence',650); s(KX,102,KZ-1,'cherry_pressure_plate',652)
for x,f in((KX-1,'west'),(KX+1,'east')): s(x,101,KZ-1,f'cherry_stairs[facing={f}]',655)
# arbres, lampes, bancs, ruches
for a_ in ARBRES: cerisier(*a_)
for a_ in((-12,89,360),(-17,89,470),(-16,95,600),(-9,97,640)): lampe(*a_)
for x,z,f,t in((-21,95,'west',700),(-21,96,'west',703),(-12,96,'north',720) ,(-11,85,'north',705),(-12,85,'north',708)):
    if (x,z) not in ch and (x,101,z) not in E: s(x,101,z,f'cherry_stairs[facing={f}]',t); OCC.add((x,z))
for x,z in((-15,100),(-14,101)):
    s(x,SOL,z,'grass_block',600); s(x,101,z,'oak_fence' if False else 'cherry_slab[type=top]',860); s(x,102,z,'beehive[facing=north,honey_level=5]',870); OCC.add((x,z)); libre(x,102,z,2)
# fleurs par massifs, chacune sa zone
for x,z in sorted(herbe-mare):
    if (x,z) in OCC or (x,101,z) in E or a(x,SOL,z) not in('grass_block[snowy=false]','moss_block'): continue
    m=bruit(x,z,3.6,33); k=R.random(); bord=any((x+i,z+j) in ch for i,j in((1,0),(-1,0),(0,1),(0,-1))); t=min(995,temps(x,z)+170+round(120*R.random()))
    if bord and k<.2: f='azalea_leaves[persistent=true]' if k<.09 else 'flowering_azalea_leaves[persistent=true]'
    elif k<.62:
        f=('pink_tulip','allium','white_tulip','lily_of_the_valley','oxeye_daisy','cornflower')[int(lim((m-.2)/.6,0,.999)*6)] if k<.38 else f'pink_petals[facing={R.choice(["north","south","east","west"])},flower_amount={R.randint(2,4)}]'
    elif k<.84: f='short_grass' if k<.78 else 'fern'
    else: continue
    s(x,101,z,f,t)
for x,z in sorted(PLAT):                # pétales tombés et bouquets de nuage autour
    if x<-5 and R.random()<.1 and (x,101,z) not in E: s(x,101,z,'pink_carpet' if R.random()<.35 else 'white_carpet',880+round(100*R.random()))
# ---------- étape 2 : le moulin (à l'est) ----------
MX,MZ=14,92; T0=1001; HT=14
def rayon(h): return 4.7-h*.1 if h>1 else 5.2-h*.25
CHM=[(7,86),(8.5,88),(8.5,91),(9,92)]; CHP=[(8,87),(13,84),(17,83.5)]
pre={(x,z) for x,z in PLAT if ((x-16)/10.5)**2+((z-91)/10)**2+(bruit(x,z,4,21)-.5)*.45<1 and x>6}
for x,z in sorted(pre):
    d=math.hypot(x-7,z-86); t=T0+5+round(6*d+20*R.random())
    if seg(x,z,CHM)<1.15 or seg(x,z,CHP)<.95: s(x,SOL,z,'cherry_planks' if R.random()<.12 else 'calcite' if R.random()<.55 else 'diorite',t); PLAT.discard((x,z)); OCC.add((x,z))
    else: herbeux(x,z,t)
for h in range(-1,HT+1):
    r=rayon(max(h,0)); t=T0+90+h*36; y=101+h
    for x in range(MX-6,MX+7):
        for z in range(MZ-6,MZ+7):
            dx,dz=x-MX,z-MZ; d=math.hypot(dx,dz)
            if d>r+.25: continue
            if h<0: s(x,y,z,'stone_bricks' if d>r-.9 else 'stripped_dark_oak_wood' if (x-MX)%3==0 else 'cherry_planks',T0+60); OCC.add((x,z)); PLAT.discard((x,z)); vide(x,y-1,z,'light_gray_wool'); continue
            if d>r-.95:
                q=math.degrees(math.atan2(dz,dx))%45; pot=abs(q-22.5)*math.pi/180*d<.52
                b=R.choice(['stone_bricks','stone_bricks','mossy_stone_bricks','andesite','cracked_stone_bricks']) if h<2 else 'stripped_dark_oak_wood' if h in(5,10,HT) else 'dark_oak_log' if pot else 'calcite' if bruit(x+z,y,2,40)+R.random()*.4>.72 else 'white_terracotta'
                s(x,y,z,b,t+round(25*R.random()))
            elif h in(5,10): s(x,y,z,'cherry_planks',t)
            else: s(x,y,z,'air',t)
# socle évasé
for x in range(MX-7,MX+8):
    for z in range(MZ-7,MZ+8):
        d=math.hypot(x-MX,z-MZ)
        if 5.2<d<=6.1 and not(x<MX and abs(z-MZ)<2) and R.random()<.6: vide(x,101,z,R.choice(['stone_brick_slab[type=bottom]','mossy_stone_brick_slab[type=bottom]','andesite_slab[type=bottom]']),T0+120); OCC.add((x,z))
def mur(dx,dz,h):                       # bloc de mur le plus dehors dans cette direction
    for k in range(7,1,-1):
        b=a(MX+dx*k,101+h,MZ+dz*k)
        if b and b!='air' and math.hypot(dx*k,dz*k)<=rayon(h)+.25: return MX+dx*k,MZ+dz*k
# porte côté cœur, avec auvent
for h in(0,1,2):
    for k in range(3,7):
        if h<2 and k>rayon(h)-.95 and k<=rayon(h)+.25: s(MX-k,101+h,MZ,'air',T0+560)
for z in(MZ-1,MZ+1):
    for h in(0,1): s(MX-5,101+h,z,'stripped_dark_oak_log',T0+170)
for z in range(MZ-2,MZ+3): s(MX-5,103,z,'crimson_slab[type=top]' if abs(z-MZ)<2 else 'crimson_slab[type=bottom]',T0+570); s(MX-6,103,z,'crimson_slab[type=bottom]',T0+574)
s(MX-6,102,MZ-2,'lantern[hanging=true]',T0+585); s(MX-6,102,MZ+2,'lantern[hanging=true]',T0+585)
# fenêtres et volets
for dx,dz,hs in((0,1,(2,3)),(1,0,(2,3)),(0,1,(12,)),(1,0,(7,8)),(-1,0,(7,8)),(-1,0,(12,)),(1,0,(12,)),(0,-1,(2,3)),(0,-1,(7,8))):
    for h in hs:
        m=mur(dx,dz,h)
        if not m: continue
        x,z=m; s(x,101+h,z,'yellow_stained_glass',T0+580)
        for k in range(1,3):
            if a(x-dx*k,101+h,z-dz*k) in('calcite','white_terracotta'): s(x-dx*k,101+h,z-dz*k,'air',T0+580)
        f='east' if dx>0 else 'west' if dx<0 else 'south' if dz>0 else 'north'
        for w in(-1,1): vide(x+dx+dz*w,101+h,z+dz+dx*w,f'dark_oak_trapdoor[facing={f},half=bottom,open=true]',T0+590)
# galerie
for x in range(MX-7,MX+8):
    for z in range(MZ-7,MZ+8):
        d=math.hypot(x-MX,z-MZ)
        if rayon(5)+.25<d<=6.5:
            s(x,106,z,'dark_oak_slab[type=top]' if d<5.6 else 'stripped_dark_oak_wood',T0+330+round(8*d))
            if d>5.6: s(x,107,z,'dark_oak_fence',T0+400)
for i in range(8):
    q=i*math.pi/4+math.pi/8
    for k,y in((5.2,104),(5.9,105)): vide(MX+round(k*math.cos(q)),y,MZ+round(k*math.sin(q)),'dark_oak_fence' if y==104 else 'stripped_dark_oak_wood',T0+325)
for h in(6,7):
    m=mur(0,1,h); 
    if m: s(m[0],101+h,m[1],'air',T0+560)
for h in range(0,6): s(MX+3,101+h,MZ,'ladder[facing=west]',T0+300+h)
# intérieur
for x,y,z,b in((MX,101,MZ,'smooth_stone'),(MX,102,MZ,'grindstone[face=floor,facing=west]'),(MX+1,101,MZ+2,'hay_block[axis=x]'),(MX,101,MZ+3,'hay_block[axis=y]'),(MX+1,102,MZ+2,'hay_block[axis=y]'),(MX-1,101,MZ-3,'barrel[facing=up]'),(MX,101,MZ-3,'barrel[facing=south]'),(MX,102,MZ-3,'barrel[facing=up]'),(MX+2,101,MZ-2,'composter[level=7]'),(MX,105,MZ,'lantern[hanging=true]'),(MX,110,MZ,'lantern[hanging=true]'),(MX-2,107,MZ-1,'crafting_table'),(MX-2,107,MZ+1,'barrel[facing=up]')): s(x,y,z,b,T0+600)
# toit et ailes
toit(MX,MZ,115,5.4,6.4,'crimson_planks','crimson_slab',T0+640,1.25,pas=22)
s(MX,121,MZ,'crimson_planks',T0+782); s(MX,122,MZ,'gold_block',T0+790); s(MX,123,MZ,'lightning_rod[facing=up]',T0+795)
AY,AZ=113,MZ-7
for z in range(AZ+1,MZ-2): s(MX,AY,z,'stripped_dark_oak_log[axis=z]',T0+800)
s(MX,AY,AZ-1,'gold_block',T0+812)
for u in range(-11,12):
    for v in range(-11,12):
        for i in range(4):
            q=math.radians(45+90*i); k=u*math.cos(q)+v*math.sin(q); w=-u*math.sin(q)+v*math.cos(q); t=T0+816+i*36+round(max(k,0)*3)
            if 0<=k<=10.4 and abs(w)<.5: s(MX+u,AY+v,AZ,'stripped_dark_oak_wood',t); break
            if 2.6<k<=10 and .5<=w<3.7: s(MX+u,AY+v,AZ,'pink_wool' if k>8 or w>2.9 else 'white_wool',min(990+T0,t+8)); break
# champ de blé, charrette, sacs de farine
champ_={(x,z) for x in range(18,25) for z in range(80,87)}
CH={p for p in champ_ if p in pre or (p in PLAT)}
for x,z in sorted(CH):
    b=any((x+i,z+j) not in CH for i in(-1,0,1) for j in(-1,0,1)); OCC.add((x,z)); PLAT.discard((x,z)); ote(x,101,z); t=T0+640+round(6*(x-18))
    if b:
        s(x,SOL,z,'grass_block',T0+90)
        if not(x==min(p[0] for p in CH) and z in(83,84)): s(x,101,z,'dark_oak_fence',t)
    elif (x,z)==(21,83): s(x,SOL,z,'water',t); s(x,SOL-1,z,'light_gray_wool'); s(x,SOL-1,z,'dirt',T0+80); s(x,101,z,'lily_pad',t+90)
    else: s(x,SOL,z,'farmland[moisture=7]',t); s(x,101,z,'wheat[age=2]',t+40); s(x,101,z,'wheat[age=5]',t+130); s(x,101,z,'wheat[age=7]',t+230)
for x,z,b in((8,95,'hay_block[axis=x]'),(8,96,'hay_block[axis=z]'),(9,96,'hay_block[axis=x]'),(10,97,'barrel[facing=up]'),(18,98,'hay_block[axis=x]'),(19,98,'hay_block[axis=x]'),(19,97,'hay_block[axis=z]')): 
    if (x,101,z) not in E: s(x,SOL,z,'grass_block',T0+60); s(x,101,z,b,T0+610); OCC.add((x,z))
vide(8,102,96,'hay_block[axis=y]',T0+615); vide(19,102,98,'hay_block[axis=y]',T0+615)
for a_ in((9,84,T0+260),(11,97,T0+300),(16,82,T0+640)): lampe(*a_)
cerisier(22,95,6,3.3,T0+560,.2) if (22,95) in herbe|pre else None
for x,z in sorted(pre):
    if (x,z) in OCC or (x,101,z) in E or a(x,SOL,z) not in('grass_block[snowy=false]','moss_block'): continue
    k=R.random(); m=bruit(x,z,3.5,35)
    if k<.5: s(x,101,z,'short_grass' if k<.26 else ('oxeye_daisy' if m<.45 else 'dandelion' if m<.55 else 'cornflower') if k<.42 else 'pink_petals[facing=north,flower_amount=3]',T0+200+round(500*R.random()))
# ---------- gradins face au cœur, pour les fêtes ----------
for x in range(-14,15):
    for z in range(86,102):
        d=math.hypot(x,z-84); q=abs(math.degrees(math.atan2(x,z-84)))
        if d>13.6 or d<9.4 or q>43 or (x,z) not in PLAT: continue
        t=min(980,700+round(q*3+d*8)); m='polished_andesite' if (x+z)%5==0 else 'smooth_quartz'
        if q<6 or 11.4<=d<12.4: s(x,SOL,z,'calcite' if (x+z)%3 else 'cherry_planks',t); PLAT.discard((x,z)); continue
        PLAT.discard((x,z))
        if d>=12.4:                    # dossier fleuri
            if q>37 or q<9: s(x,101,z,'stripped_cherry_log',t+10); s(x,102,z,'lantern' if q<9 else 'cherry_slab[type=bottom]',t+14)
            else: s(x,101,z,'moss_block' if R.random()<.5 else 'grass_block',t+10); s(x,102,z,R.choice(['flowering_azalea_leaves[persistent=true]','azalea_leaves[persistent=true]','pink_tulip','pink_petals[facing=east,flower_amount=4]','short_grass','white_tulip']),t+20)
        elif 10.2<=d<11.4: s(x,SOL,z,m,t); f='south' if q<30 else 'east' if x>0 else 'west'; s(x,101,z,f'cherry_stairs[facing={f}]',t+10)
        else: s(x,SOL,z,'calcite' if (x+z)%2 else 'smooth_quartz',t)
for x,z in sorted(PLAT):                # sol moelleux : vagues de neige loin des chemins
    if (x,101,z) in E or (abs(x)<5 and z<80) or math.hypot(x,z-84)<9: continue
    n=int((bruit(x,z,5.5,80)-.42)*9+(bruit(x,z,2.2,81)-.5)*2)
    if n>0: s(x,101,z,'light_gray_carpet' if n<3 else 'smooth_stone_slab[type=bottom]'); s(x,101,z,f'snow[layers={min(n,4)}]',reveil(x,101,z))
# ---------- finitions ----------
LUM=[p for p,d in E.items() if any('lantern' in b or 'froglight' in b for b in d.values())]
for p in [p for p,d in E.items() if any(b.startswith('snow[') for b in d.values())]:   # la neige fond près des lumières
    if any(sum(abs(p[i]-q[i]) for i in range(3))<4 for q in LUM): ote(*p)
    elif (p[0],p[1]-1,p[2]) not in E or not re.search('wool|snow_block|cherry_planks|white_',a(p[0],p[1]-1,p[2]) or ''): ote(*p)
PLANTE=re.compile('air|tulip|petals|grass$|fern|allium|lily|daisy|flower|dandelion')
for (x,y,z),d in E.items():             # sous un bloc, l'herbe devient de la terre : on met de la mousse
    h=a(x,y+1,z)
    if h and not PLANTE.search(h.split('[')[0]):
        for t in d:
            if d[t].startswith('grass_block'): d[t]='moss_block'
DIR=(('east',1,0),('north',0,-1),('south',0,1),('west',-1,0))
PLEIN=re.compile('planks|_log|_wood|bricks$|calcite|terracotta|wool|snow_block|andesite$|stone$|concrete$')
for p,d in E.items():                   # barrières et murets reliés à leurs voisins
    for t,b in d.items():
        if b.endswith('_pane'):
            v={n:any(q.endswith(('_pane','_wall')) or (PLEIN.search(q) and 'leaves' not in q) for q in((E.get((p[0]+i,p[1],p[2]+j)) and max(E[(p[0]+i,p[1],p[2]+j)].items())[1].split('[')[0]) or '',)) for n,i,j in DIR}
            d[t]=b+'['+','.join(f'{n}={str(v[n]).lower()}' for n in v)+']'
        elif b.endswith('_fence') or b.endswith('_wall'):
            c={n:(E.get((p[0]+i,p[1],p[2]+j)) and max(E[(p[0]+i,p[1],p[2]+j)].items())[1].split('[')[0]) or '' for n,i,j in DIR}
            v={n:(q.endswith('_fence') and b.endswith('_fence')) or (b.endswith('_fence') and bool(PLEIN.search(q)) and 'leaves' not in q) for n,q in c.items()}
            if p[2]==43 and b.endswith('_fence'): v['west' if p[0]<0 else 'east']=False
            d[t]=b+'['+','.join(f'{n}={str(v[n]).lower()}' for n in v)+']' if b.endswith('_fence') else b+'[east=none,north=none,south=none,west=none,up=true]'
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
    B={tuple(q[:3]):q[3] for q in base['blocks'] if q[2]>8}   # le bout sud du spawn suffit
    for p in E:
        b=a(*p,t)
        if b=='air': B.pop(p,None)
        elif b: B[p]=b
    m=[min(p[i] for p in B) for i in range(3)]; M=[max(p[i] for p in B) for i in range(3)]
    json.dump({'min':m,'size':[M[i]-m[i]+1 for i in range(3)],'blocks':[[*p,b] for p,b in B.items()]},open(j,'w'))
