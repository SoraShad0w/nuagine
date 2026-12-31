#!/usr/bin/env python3
"""Grand spawn Nuagine. Genere nuagine_spawn.schem (WorldEdit/FAWE), un datapack et spawn.json (apercu).
Arrivee des joueurs : 0.5 101 12.5, regard au nord. Rejouable a l'identique (graine fixe)."""
import math, random, json, gzip, struct, os, zipfile, collections
R=random.Random(20270101); B={}
D4=[(1,0,'east'),(-1,0,'west'),(0,1,'south'),(0,-1,'north')]
def s(x,y,z,b): B[(x,y,z)]=b
def vide(x,y,z,b):
    if (x,y,z) not in B: B[(x,y,z)]=b
def boite(x0,y0,z0,x1,y1,z1,b):
    for x in range(x0,x1+1):
        for y in range(y0,y1+1):
            for z in range(z0,z1+1): s(x,y,z,b)
_n={}
def nb(i,j,k):
    if (i,j,k) not in _n: _n[(i,j,k)]=random.Random(i*73856093^j*19349663^k*83492791).random()
    return _n[(i,j,k)]
def bruit(x,z,e,g=0):
    x/=e;z/=e;i,j=math.floor(x),math.floor(z);u,v=x-i,z-j;u=u*u*(3-2*u);v=v*v*(3-2*v)
    return (nb(i,j,g)*(1-u)+nb(i+1,j,g)*u)*(1-v)+(nb(i,j+1,g)*(1-u)+nb(i+1,j+1,g)*u)*v
FEU='cherry_leaves[persistent=true]'
def lim(v,a=0,b=1): return max(a,min(b,v))
def liss(t): t=lim(t); return t*t*(3-2*t)
def degrade(l,t,x,y,z,k=1.7):
    n=(bruit(x+y*.9,z-y*.7,2.6,50)*.6+random.Random(x*911^y*3571^z*7919).random()*.4-.5)*k
    return l[int(lim(round(t*(len(l)-1)+n),0,len(l)-1))]
def seg(x,z,a,b,c,d):
    t=lim(((x-a)*(c-a)+(z-b)*(d-b))/((c-a)**2+(d-b)**2)); return math.hypot(x-a-t*(c-a),z-b-t*(d-b))
def mur(x,y,z): return degrade(['stone_bricks','stone_bricks','andesite','mossy_stone_bricks','cracked_stone_bricks'],R.random(),x,y,z)

# ---------- disposition ----------
PAV=[(-22,-15,'pink'),(22,-15,'orange'),(-22,15,'light_blue'),(22,15,'lime')]
CH=[(14,0,40,0,2.2),(-14,0,-40,0,2.2),(0,14,0,37,2.2)]+[(x*.5,z*.5,x*.75,z*.92,1.3) for x,z,_ in PAV]
TX,TZ=1,-29
def ecart(x,z):   # distance aux zones plates
    return min([math.hypot(x,z)-16.5,max(abs(x),abs(z+20)-6)-4]+[seg(x,z,*c[:4])-c[4]-1 for c in CH]+[max(abs(x-a),abs(z-b))-7 for a,b,_ in PAV]+[math.hypot(x,z-37)-5,math.hypot(x+13,z-30)-6])
SOL={}
def relief(x,z):
    b=6*liss((18-math.hypot((x-TX)*.95,z-TZ))/13)
    return max(b,liss((ecart(x,z)-.5)/9)*(bruit(x,z,10,2)*6-.6)+bruit(x,z,4,3)*.8*liss(ecart(x,z)/5))
def ile(cx,cz,ray,prof,rel,g,mini=0,maxi=999,pics=9):
    P=[(cx+math.cos(a)*q*ray,cz+math.sin(a)*q*ray,R.uniform(.16,.27)*ray,R.uniform(.35,.8)*prof) for a,q in[(R.uniform(0,6.28),R.uniform(.05,.72)) for _ in range(pics)]]+[(cx+ray*.08,cz-ray*.05,ray*.42,prof)]
    m=int(ray*1.35)+4; bas_={}
    for x in range(cx-m,cx+m+1):
        for z in range(cz-m,cz+m+1):
            dx,dz=x-cx,z-cz; d=math.hypot(dx,dz); a=math.atan2(dz,dx)
            rr=ray*(1+.07*math.sin(2*a+1+g)+.06*math.sin(3*a+g)+.035*math.sin(7*a+2))+(bruit(x,z,8,g)-.5)*9+(bruit(x,z,3,g+1)-.5)*4
            if abs(math.sin(a))<.33 and ray>20: rr=min(rr,38+bruit(x,z,3,g))
            rr=max(rr,mini+(bruit(x,z,3,g+2)-.5)*2)
            if d>rr: continue
            t=d/rr; h=100+max(0,int(round(rel(x,z)*liss((1-t)*5+.25)))) if rel else 100
            ep=4+bruit(x,z,4,g+4)*5+prof*.3*(1-t*t)
            for px,pz,pr,pp in P:
                q=math.hypot(x-px,z-pz)/pr
                if q<1.6: ep=max(ep,5+pp*max(0,1-q/1.6)**1.15+(bruit(x,z,2.4,g+6)-.4)*5)
            ep=ep*(.25+.75*liss((1-t)*7)) if t>.86 else ep
            SOL[(x,z)]=h; b0=100-max(3,int(ep)); bas_[(x,z)]=b0
            for y in range(b0,h+1):
                p=h-y
                if p==0: b='grass_block'
                elif p<=1+2*bruit(x,z,3,60): b=degrade(['dirt','dirt','rooted_dirt','coarse_dirt'],.35,x,y,z)
                else:
                    b=degrade(['stone','stone','andesite','stone','tuff','cobbled_deepslate','deepslate','deepslate'],(100-y)/(prof+6),x,y,z)
                    v=bruit(x*.6+z*.4,y*2.6+bruit(x,z,9,61)*9,3.2,62)
                    if v>.8 and y<97: b='calcite' if v>.87 else 'diorite'
                s(x,y,z,b)
    for (x,z),b0 in bas_.items():
        q=R.random()
        if q<.07: vide(x,b0-1,z,'hanging_roots')
        elif q<.1:
            L=R.randint(2,7)
            for k in range(1,L+1): vide(x,b0-k,z,'cave_vines_plant[berries=%s]'%('true' if R.random()<.4 else 'false') if k<L else 'cave_vines[berries=true]')
        elif q<.112 and b0<82:
            for k in range(1,R.randint(2,4)): vide(x,b0-k,z,'amethyst_block')
        for a,c,f in D4:        # lianes et feuillage qui retombent
            if (x+a,z+c) in SOL: continue
            m=bruit(x,z,5,g+70); h=SOL[(x,z)]
            if m>.52 and R.random()<.75:
                feu=R.choice([FEU,'azalea_leaves[persistent=true]','flowering_azalea_leaves[persistent=true]']) if m>.66 else None
                L=int((m-.45)*R.uniform(8,22))
                op={'east':'west','west':'east','north':'south','south':'north'}[f]
                for k in range(L):
                    if feu and k<L*.45: vide(x+a,h-k,z+c,feu)
                    elif (x,h-k,z) in B: vide(x+a,h-k,z+c,f'vine[{op}=true]')
ile(0,0,42,36,relief,0,36.5,46,11)
sat=lambda cx:(lambda x,z:max(0,(math.hypot(x-cx,z)-8.5))*.5*bruit(x,z,4,8)*2)
ile(-57,0,11.5,19,sat(-57),20,10,99,3); ile(57,0,11.5,19,sat(57),40,10,99,3)
LIBRE=set(SOL)
def degage(x,z,h=100,ht=14):
    for y in range(h+1,h+ht): B.pop((x,y,z),None)
    for y in range(SOL.get((x,z),h)-2,h): s(x,y,z,'stone')
    SOL[(x,z)]=h; LIBRE.discard((x,z))
def paver(x,z,b):
    if (x,z) in SOL: degage(x,z); s(x,100,z,b)

# ---------- place : fleur de cerisier incrustee ----------
for x in range(-16,17):
    for z in range(-16,17):
        d=math.hypot(x,z)
        if d>15.6: continue
        a=math.atan2(x,-z); pet=12.6*(.52+.48*abs(math.cos(2.5*a))**.75)-(1.7 if abs(math.cos(2.5*a))>.985 else 0)
        if d>14.5: b='polished_andesite'
        elif d>13.6: b='stripped_cherry_wood'
        elif abs(d-pet)<.62: b='stripped_cherry_wood'
        elif d<pet: b='cherry_planks' if d>6.5 and abs(math.sin(2.5*a))*d<.85 else degrade(['smooth_quartz','calcite','calcite','polished_diorite'],d/13,x,0,z)
        else: b=degrade(['polished_andesite','stone_bricks','andesite','stone_bricks'],.4,x,0,z)
        paver(x,z,b)
def chemin(x0,z0,x1,z1,w,noble):
    for x in range(-52,53):
        for z in range(-45,45):
            d=seg(x,z,x0,z0,x1,z1)+(0 if noble else (bruit(x,z,2.2,9)-.5)*1.1)
            if d>w+1 or math.hypot(x,z)<=15.6 or (x,z) not in SOL: continue
            if d<=w: paver(x,z,degrade(['calcite','polished_diorite','diorite','andesite'] if noble else ['stone_bricks','andesite','polished_andesite','gravel'],.35,x,0,z))
            elif noble: paver(x,z,degrade(['polished_andesite','stone_bricks','mossy_stone_bricks'],.3,x,0,z))
            elif R.random()<.55: paver(x,z,R.choice(['coarse_dirt','gravel','moss_block']))
for c in CH[3:]: chemin(*c,False)
for c in CH[:3]: chemin(*c,True)
s(0,100,12,'pearlescent_froglight')

# ---------- fontaine ----------
for x in range(-7,8):
    for z in range(-7,8):
        d=math.hypot(x,z)
        if d<=6.6: s(x,100,z,'polished_diorite')
        if 5.5<d<=6.6: s(x,101,z,'smooth_stone_slab[type=bottom]')
        elif 4.5<d<=5.5: s(x,101,z,'polished_diorite' if (x+z)%2 else 'smooth_quartz')
        elif d<=4.5:
            s(x,99,z,'stone'); s(x,100,z,'sea_lantern' if (abs(x),abs(z)) in((3,0),(0,3)) else degrade(['prismarine_bricks','dark_prismarine','prismarine'],.4,x,0,z)); s(x,101,z,'water')
s(0,101,0,'chiseled_quartz_block'); s(0,102,0,'chiseled_quartz_block')
def st(x,y,z,m,f,h='bottom',sh='straight'): s(x,y,z,f'{m}[facing={f},half={h},shape={sh}]')
def anneau(cx,cz,n,y,m,h='bottom'):
    mm=(lambda:R.choice(m)) if isinstance(m,list) else (lambda:m)
    for a in range(-n+1,n):
        st(cx+a,y,cz-n,mm(),'south',h); st(cx+a,y,cz+n,mm(),'north',h); st(cx-n,y,cz+a,mm(),'east',h); st(cx+n,y,cz+a,mm(),'west',h)
    st(cx-n,y,cz-n,mm(),'south',h,'outer_left'); st(cx+n,y,cz-n,mm(),'south',h,'outer_right'); st(cx+n,y,cz+n,mm(),'north',h,'outer_left'); st(cx-n,y,cz+n,mm(),'north',h,'outer_right')
anneau(0,0,1,103,'quartz_stairs','top'); s(0,103,0,'smooth_quartz')
s(0,104,0,'pearlescent_froglight')
for x,z in((2,-3),(-2,3),(-3,-1),(3,2),(-1,-3)): s(x,102,z,'lily_pad')

# ---------- arbres : tronc courbe, branches ramifiees, plateaux de feuillage ----------
def tube(pts,r0,r1,b):
    n=max(2,int(sum(math.dist(pts[i],pts[i+1]) for i in range(len(pts)-1))*2))
    for i in range(n+1):
        t=i/n; u=t*(len(pts)-1); j=min(int(u),len(pts)-2); u-=j
        p=[pts[max(0,j-1)],pts[j],pts[j+1],pts[min(len(pts)-1,j+2)]]
        c=[.5*(2*p[1][k]+(p[2][k]-p[0][k])*u+(2*p[0][k]-5*p[1][k]+4*p[2][k]-p[3][k])*u*u+(3*p[1][k]-p[0][k]-3*p[2][k]+p[3][k])*u**3) for k in range(3)]
        r=r0+(r1-r0)*t; q=math.ceil(r)
        for x in range(round(c[0])-q,round(c[0])+q+1):
            for y in range(round(c[1])-q,round(c[1])+q+1):
                for z in range(round(c[2])-q,round(c[2])+q+1):
                    if math.dist((x,y,z),c)<=max(r+(bruit(x+y*.4,z,2,80)-.5)*.5*(r>1.3),.55) and 'planks' not in B.get((x,y,z),''): s(x,y,z,b)
FEUILLES=[]
def plateau(cx,cy,cz,r,ap,feu):
    lob=[(0,0,0,r)]+[(math.cos(a)*r*.75,R.uniform(-.8,.8),math.sin(a)*r*.75,r*R.uniform(.45,.62)) for a in[R.uniform(0,6.28) for _ in range(5)]]
    for lx,ly,lz,lr in lob:
        q=math.ceil(lr)+1
        for x in range(int(cx+lx)-q,int(cx+lx)+q+1):
            for z in range(int(cz+lz)-q,int(cz+lz)+q+1):
                e=1-math.hypot(x-cx-lx,z-cz-lz)/lr+(bruit(x,z,1.9,81)-.5)*.35
                if e<=0: continue
                ht=lr*ap*math.sqrt(min(1,e*1.7)); 
                for y in range(math.floor(cy+ly-ht*.28+.5),math.floor(cy+ly+ht+.5)+1):
                    if (x,y,z) not in B: s(x,y,z,feu); FEUILLES.append((x,y,z))
def arbre(x,z,H,bois,feu,ray,nb_,ep,ap=.5,racines=0,ram=1,y0=None):
    y=(SOL[(x,z)] if y0 is None else y0); a0=R.uniform(0,6.28); L=H*.16
    def pt(t): return (x+math.sin(t*4.2)*L*math.cos(a0),y+t*H,z+math.sin(t*4.2)*L*math.sin(a0))
    tr=[pt(t/6) for t in range(7)]
    bouts=[(tr[-1],ray*1.1)]
    for i in range(nb_):
        a=a0+i*2.4+R.uniform(-.25,.25); t=.5+.45*i/max(1,nb_-1); p=pt(t); l=ray*R.uniform(1.25,1.6)*(1.15-.35*t)
        fin=(p[0]+math.cos(a)*l,p[1]+H*R.uniform(.12,.24),p[2]+math.sin(a)*l); mil=(p[0]+math.cos(a)*l*.5,p[1]+H*.04,p[2]+math.sin(a)*l*.5)
        tube([p,mil,fin],ep*.55,max(.5,ep*.25),bois); bouts.append((fin,ray*R.uniform(.72,.95)))
        if ram>1:
            for sg in(-1,1):
                b=a+sg*R.uniform(.6,.95); f2=(mil[0]+math.cos(b)*l*.65,mil[1]+H*R.uniform(.05,.2),mil[2]+math.sin(b)*l*.65); tube([mil,((mil[0]+f2[0])/2,mil[1]+.6,(mil[2]+f2[2])/2),f2],ep*.32,.5,bois); bouts.append((f2,ray*R.uniform(.55,.75)))
    tube(tr,ep*1.15,ep*.6,bois)
    for i in range(racines):
        a=i*2*math.pi/racines+.35; l=ep*R.uniform(2,3)
        pts=[(x,y+ep*1.3,z)]+[(x+math.cos(a+k*.12)*l*k/3,SOL.get((round(x+math.cos(a+k*.12)*l*k/3),round(z+math.sin(a+k*.12)*l*k/3)),y)+(1-k/3)*1.2,z+math.sin(a+k*.12)*l*k/3) for k in(1,2,3)]
        if math.sin(a)>.75: continue
        tube(pts,ep*.62,.6,bois)
    for (px,py,pz),r in bouts: plateau(px,py+.6,pz,r,ap,feu)

# ---------- escalier du grand cerisier ----------
for z in range(-25,-15):
    h=100+lim(-z-15,0,6)
    for x in range(-4,5):
        degage(x,z,h,16)
        for y in range(h-3,h): s(x,y,z,'stone')
        if abs(x)==4:
            s(x,h,z,mur(x,h,z)); s(x,h+1,z,'stone_brick_wall' if z%3 else mur(x,h+1,z))
            if z%3==0: s(x,h+2,z,'stone_brick_slab[type=bottom]')
        elif z>=-21: st(x,h,z,R.choice(['stone_brick_stairs','stone_brick_stairs','andesite_stairs','mossy_stone_brick_stairs']) if abs(x)>1 else 'polished_diorite_stairs','north')
        else: s(x,h,z,degrade(['polished_diorite','andesite','stone_bricks'],abs(x)/4,x,0,z))
# ---------- torii ----------
def torii(z,l,h):
    for e in(-l,l):
        degage(e,z)
        s(e,100,z,'polished_blackstone')
        for a in(-1,0,1):
            for b in(-1,0,1):
                if a or b: s(e+a,101,z+b,'polished_blackstone_slab[type=bottom]')
        s(e,101,z,'polished_blackstone'); s(e,102,z,'polished_blackstone')
        for y in range(103,101+h): s(e,y,z,'stripped_mangrove_log[axis=y]')
    y=98+h
    for a in range(-l-2,l+3): s(a,y,z,'stripped_mangrove_log[axis=x]')
    for a in(-l-1,-l+1,l-1,l+1): st(a,y-1 if abs(a)<l else y+1,z,'mangrove_stairs','east' if (a<-l or 0<a<l) else 'west','top' if abs(a)<l else 'bottom')
    for a in(-1,0,1): s(a,y+1,z,'stripped_dark_oak_log[axis=x]' if a else 'gold_block'); s(a,y+2,z,'stripped_dark_oak_log[axis=x]')
    for a in range(-l-4,l+5):
        k=abs(a); d=0 if k<=l-1 else 1 if k<=l+2 else 2      # demi-hauteurs : poutre incurvee
        Y=y+3+d//2
        s(a,Y,z,'stripped_mangrove_log[axis=x]')
        if d==1: s(a,Y+1,z,'deepslate_tiles')
        else: s(a,Y+1,z,'deepslate_tile_slab[type=bottom]')
        for b in(-1,1): s(a,Y+(d>=1),z+b,'deepslate_tile_slab[type=%s]'%('top' if d!=1 else 'bottom'))
    for a in(-3,3): s(a,y-1,z,'iron_chain[axis=y]'); s(a,y-2,z,'lantern[hanging=true]')
torii(-15,6,11)
arbre(TX,TZ,21,'cherry_wood',FEU,7.6,7,3,.52,9,2,SOL[(TX,TZ)])
for x,y,z in list(FEUILLES):
    if (x,y-1,z) not in B and y>112:
        q=R.random()
        if q<.055:
            for k in range(1,R.randint(2,4)): vide(x,y-k,z,FEU)
        elif q<.07 and all((x,y-k,z) not in B for k in range(1,8)):
            L=R.randint(1,4)
            for k in range(1,L+1): s(x,y-k,z,'iron_chain[axis=y]')
            s(x,y-L-1,z,'lantern[hanging=true]')

# ---------- quatre batiments ----------
TT=['deepslate_tile_stairs']*4+['deepslate_brick_stairs']
def toit(cx,cz,y,n,fin):   # n = debord ; courbe douce au bord, raide en haut
    def anneau_(k,yy,t):
        for a in range(-k,k+1):
            for b in range(-k,k+1):
                if max(abs(a),abs(b))==k: s(cx+a,yy,cz+b,f'deepslate_tile_slab[type={t}]')
    anneau_(n,y,'bottom'); anneau_(n-1,y,'top')
    for a in range(-n+2,n-1):
        for b in range(-n+2,n-1): s(cx+a,y,cz+b,'dark_oak_planks')
    yy=y+1
    for k in range(n-2,fin-1,-1):
        for a in range(-k,k+1):
            for b in range(-k,k+1): s(cx+a,yy,cz+b,'dark_oak_planks')
        if k: anneau(cx,cz,k,yy,TT)
        yy+=1
    for sx in(-1,1):           # coins releves + aretiers
        for sz in(-1,1):
            s(cx+sx*n,y,cz+sz*n,'deepslate_tiles'); s(cx+sx*n,y+1,cz+sz*n,'deepslate_tile_slab[type=bottom]')
            for a,b in((n-1,n),(n,n-1)): s(cx+sx*a,y,cz+sz*b,'deepslate_tile_slab[type=top]')
            s(cx+sx*(n-1),y,cz+sz*(n-1),'deepslate_tiles')
            s(cx+sx*n,y-1,cz+sz*n,'iron_chain[axis=y]'); s(cx+sx*n,y-2,cz+sz*n,'lantern[hanging=true]')
    return yy
def batiment(cx,cz,coul,k):
    f=-1 if cx>0 else 1; av,ar=('east','west') if f>0 else ('west','east')
    X=lambda u:cx+f*u
    DO='stripped_dark_oak_log'
    for a in range(-7,8):
        for b in range(-7,8):
            if max(abs(a),abs(b))<=6 and (cx+a,cz+b) in SOL:
                degage(cx+a,cz+b,100,34)
                if max(abs(a),abs(b))==6: s(cx+a,100,cz+b,degrade(['gravel','andesite','moss_block','coarse_dirt'],.4,cx+a,0,cz+b))
    for a in range(-5,6):
        for b in range(-5,6):
            bord=max(abs(a),abs(b))
            for y in(98,99,100): vide(cx+a,y,cz+b,'stone')
            s(cx+a,101,cz+b,mur(cx+a,101,cz+b) if bord==5 else 'dark_oak_planks' if bord==4 else 'cherry_planks' if (a+b)%2 or k!=3 else 'polished_andesite')
    for v in(-2,-1,0,1,2): st(X(6),101,cz+v,'stone_brick_stairs' if abs(v)<2 else 'stone_brick_stairs',ar); s(X(6),100,cz+v,'stone_bricks')
    # ossature
    po=[(4,-4),(4,4),(-4,-4),(-4,4),(4,-2),(4,2),(-4,0),(0,-4),(0,4)]
    for u,v in po:
        s(X(u),102,cz+v,'polished_blackstone' if abs(u)==abs(v) else f'{DO}[axis=y]')
        for y in range(103,106): s(X(u),y,cz+v,f'{DO}[axis=y]')
    pan='calcite' if k!=3 else 'stone_bricks'
    for v in range(-4,5):
        if v%4==0: continue
        s(X(-4),102,cz+v,mur(0,0,v) if k==3 else 'stripped_cherry_wood'); s(X(-4),103,cz+v,pan if abs(v)!=2 else 'white_stained_glass_pane'); s(X(-4),104,cz+v,pan if abs(v)!=2 else 'white_stained_glass_pane'); s(X(-4),105,cz+v,pan)
    for e in(-4,4):
        for u in(-3,-2,-1,1,2,3):
            if k==1 and u>0:
                s(X(u),102,cz+e,'dark_oak_fence'); continue        # marche : cotes ouverts
            s(X(u),102,cz+e,mur(u,0,e) if k==3 else 'stripped_cherry_wood')
            for y in(103,104): s(X(u),y,cz+e,'white_stained_glass_pane' if abs(u)==2 else pan)
            s(X(u),105,cz+e,pan)
            if abs(u)==2: s(X(u),102,cz+e+(1 if e>0 else -1),f"dark_oak_trapdoor[facing={'south' if e>0 else 'north'},half=top,open=false]"); s(X(u),103,cz+e+(1 if e>0 else -1),R.choice(['potted_pink_tulip','potted_allium','potted_flowering_azalea_bush']))
    for a in range(-5,6):       # poutres depassantes
        for e in(-4,4): s(cx+a,106,cz+e,f'{DO}[axis=x]')
        for e in(-4,4): 
            if abs(a)!=4: s(cx+e,106,cz+a,f'{DO}[axis=z]')
    for u,v in po:              # consoles sous l'avant-toit
        if abs(u)==4: st(X(u)+(1 if X(u)>cx else -1),105,cz+v,'dark_oak_stairs','west' if X(u)>cx else 'east','top')
        if abs(v)==4: st(X(u),105,cz+v+(1 if v>0 else -1),'dark_oak_stairs','north' if v>0 else 'south','top')
    for v in(-3,-1,0,1,3): s(X(4),105,cz+v,f'{coul}_stained_glass_pane' if v else f'{coul}_stained_glass_pane'); 
    for v in(-3,3): s(X(4),102,cz+v,'dark_oak_fence')
    # toits et etages
    etages={0:[3],1:[],2:[3,2],3:[]}[k]; y=107; m=4
    for m2 in etages+[None]:
        y=toit(cx,cz,y,m+3,(m2 if m2 else 1))
        if m2 is None: break
        for h in range(3):
            for a in range(-m2,m2+1):
                for b in range(-m2,m2+1):
                    n=max(abs(a),abs(b))
                    if n<m2: B.pop((cx+a,y+h,cz+b),None); continue
                    coin=abs(a)==abs(b)
                    s(cx+a,y+h,cz+b,f'{DO}[axis=y]' if coin or (a*b==0 and m2>2) else f'{DO}[axis={"x" if abs(b)==m2 else "z"}]' if h==2 else 'stripped_cherry_wood' if h==0 else f'{coul}_stained_glass_pane')
        s(cx,y,cz,'shroomlight')
        y+=3; m=m2
    s(cx,y,cz,'polished_blackstone'); s(cx,y+1,cz,'gold_block'); s(cx,y+2,cz,'lightning_rod[facing=up]')
    if k==3:                    # forge : cheminee
        for yy in range(101,118):
            for a in(0,1):
                for b in(0,1): s(X(-5-a+1),yy,cz-3+b,degrade(['bricks','bricks','stone_bricks','cobblestone'],.35,a,yy,b))
        for a in(0,1):
            for b in(0,1): s(X(-5-a+1),118,cz-3+b,'campfire[lit=true]'); 
        for a in range(-1,3):
            for b in range(-1,3):
                if a in(-1,2) or b in(-1,2): s(X(-5-a+1),117,cz-3+b,'stone_brick_slab[type=top]')
        s(X(-3),102,cz-2,'blast_furnace[facing=%s,lit=true]'%av)
    if k==1:                    # marche : lanterneau + auvents raye
        for v in range(-4,5): s(X(5),105,cz+v,f'{coul}_wool' if v%2 else 'white_wool')
        for sg in(-1,1):
            for u in range(-3,4): s(X(u),105,cz+sg*5,'white_wool' if u%2 else f'{coul}_wool') if u else None
    # interieur
    for v in(-2,-1,1,2): s(X(1),102,cz+v,'dark_oak_slab[type=top]')
    for v in(-3,3): s(X(1),102,cz+v,'barrel[facing=up]'); s(X(1),103,cz+v,'lantern[hanging=false]')
    m=[['barrel[facing=up]',f'chest[facing={av}]','flowering_azalea',f'chest[facing={av}]','barrel[facing=up]'],
       ['hay_block[axis=y]','composter[level=8]','melon','pumpkin','hay_block[axis=y]'],
       ['bookshelf',f'chiseled_bookshelf[facing={av}]',f'lectern[facing={av}]','cartography_table','bookshelf'],
       [None,'smithing_table','anvil[facing=north]','grindstone[face=floor,facing=east]',f'loom[facing={av}]']][k]
    for i,b in enumerate(m):
        if b: s(X(-3),102,cz+i-2,b)
        if b=='bookshelf' or b=='hay_block[axis=y]': s(X(-3),103,cz+i-2,b)
    for u,v in((0,0),(-2,-3),(-2,3)): s(X(u),106,cz+v,'iron_chain[axis=y]'); s(X(u),105,cz+v,'lantern[hanging=true]')
    # caisses dehors
    for u,v,b in((3,6,'barrel[facing=up]'),(2,6,'barrel[facing=%s]'%av),(3,-6,'composter[level=7]' if k==1 else 'flowering_azalea')): 
        if (X(u),cz+v) in SOL: s(X(u),101,cz+v,b)
for k,(x,z,c) in enumerate(PAV): batiment(x,z,c,k)

# ---------- ponts ----------
for sg in(-1,1):
    for i in range(35,50):
        x=sg*i; t=(i-35)/14; y2=round(6*math.sin(math.pi*t)); yy=100+y2//2; demi=y2%2
        for z in range(-3,4):
            degage(x,z,yy,7) if (x,z) in SOL else None; LIBRE.discard((x,z))
            if abs(z)==3:
                s(x,yy,z,'stripped_dark_oak_log[axis=x]'); s(x,yy-1,z,'dark_oak_slab[type=top]' if 36<i<48 else 'stripped_dark_oak_log[axis=x]')
                po=(i-35)%7==0
                s(x,yy+1,z,'stripped_dark_oak_log[axis=y]' if po or demi else 'dark_oak_fence')
                s(x,yy+2,z,'stripped_dark_oak_log[axis=y]' if po else 'dark_oak_fence' if demi else 'dark_oak_slab[type=bottom]')
                if po: s(x,yy+3,z,'lantern[hanging=false]')
            else:
                s(x,yy,z,'cherry_planks' if abs(z)<2 else 'stripped_cherry_log[axis=x]')
                if demi: s(x,yy+1,z,'cherry_slab[type=bottom]')
                if (i-35)%3==0: s(x,yy-1,z,'stripped_dark_oak_log[axis=z]')
    for x in range(46,68):
        for z in range(-9,10):
            d=math.hypot(x-57,z)+(bruit(x,z,2.5,11)-.5)*.8
            if (sg*x,z) in SOL and (d<=7.6 or abs(z)<=2 and 49<x<57): paver(sg*x,z,degrade(['calcite','polished_diorite','andesite','stone_bricks','mossy_stone_bricks'],d/8,x,0,z))

# ---------- ouest : porte de lune ----------
for z in range(-10,11):
    for y in range(99,118):
        d=math.hypot(z,y-108); 
        if 6<d<=8.3: s(-60,y,z,degrade(['stone_bricks','stone_bricks','mossy_stone_bricks','cracked_stone_bricks'],lim((112-y)/14),1,y,z))
        for x in(-61,-59):
            if 6.7<d<=7.9: s(x,y,z,'polished_andesite' if int((math.atan2(z,y-108)+3.15)*3.2)%2 else 'polished_diorite')
        if 5.2<d<=6: s(-60,y,z,'stripped_cherry_wood')
        elif d<=5.2: s(-60,y,z,('white' if d<1.8 else 'pink' if d<3.9 else 'magenta')+'_stained_glass_pane')
for z in range(-4,5):
    for x in(-62,-61,-60,-59,-58): 
        if (x,101,z) not in B: s(x,101,z,mur(x,1,z))
    st(-57,101,z,'stone_brick_stairs','west')
for z in(-6,-5,5,6):
    for x in(-61,-60,-59): vide(x,101,z,mur(x,1,z)); vide(x,102,z,mur(x,2,z)) if abs(z)==6 else None
for z in range(-10,-2):          # feuillage grimpant
    for y in range(101,118):
        d=math.hypot(z,y-108)
        for x in(-62,-58):
            if 6<d<8.8 and bruit(z,y,3,12)>.52: vide(x,y,z,R.choice([FEU,FEU,'flowering_azalea_leaves[persistent=true]']))
for y,z in((116,0),(108,8),(108,-8)): s(-59,y,z,'pearlescent_froglight')
# ---------- est : podium et tableau ----------
for z0,h,b in((0,3,'gold_block'),(-4,2,'iron_block'),(4,1,'waxed_copper_block')):
    for x in(56,57,58):
        for z in range(z0-1,z0+2):
            for y in range(101,101+h): s(x,y,z,'polished_diorite' if y==100+h else 'smooth_quartz' if z!=z0 else 'quartz_pillar')
    s(57,100+h,z0,b); st(55,101,z0,'polished_diorite_stairs','east') if h==1 else None
    if h>1: s(55,101+h-2,z0,'quartz_stairs[facing=east,half=top,shape=straight]'); s(55,101+h-1,z0,'lantern[hanging=false]')
for z in range(-7,8):
    po=abs(z) in(7,3)
    for y in range(101,109):
        s(62,y,z,mur(62,y,z) if y<103 else 'stripped_dark_oak_log[axis=y]' if po else 'stripped_dark_oak_log[axis=z]' if y in(103,108) else 'cherry_planks')
        if po and y<108: s(61,y,z,'stripped_dark_oak_log[axis=y]' if y>101 else 'polished_blackstone')
    st(61,108,z,'dark_oak_stairs','east','top')
for z in range(-9,10):
    e=1 if abs(z)==9 else 0
    st(60,109+e,z,TT[0],'east'); st(64,109+e,z,TT[0],'west'); s(63,109+e,z,'dark_oak_planks'); s(61,109+e,z,'dark_oak_planks'); s(62,109+e,z,'dark_oak_planks')
    st(61,110+e,z,TT[0],'east'); st(63,110+e,z,TT[0],'west'); s(62,110+e,z,'deepslate_tiles'); s(62,111+e,z,'deepslate_tile_slab[type=bottom]')
for z in(-5,0,5): s(60,108,z,'lantern[hanging=true]')

# ---------- belvedere, etang, cascade ----------
for x in range(-6,7):
    for z in range(31,45):
        d=math.hypot(x,z-38)
        if d<=5.6:
            for y in range(101,108): B.pop((x,y,z),None)
            s(x,100,z,'stripped_dark_oak_wood' if d>4.6 else 'cherry_planks' if (x+z)%4 else 'stripped_cherry_wood'); LIBRE.discard((x,z)); SOL[(x,z)]=100
            if d>4.6 and z>35: s(x,101,z,'dark_oak_fence')
            if d<4.6 and z%3==0: vide(x,99,z,'stripped_dark_oak_log[axis=x]')
for a in(-3,3):
    for k in range(5): vide(a,99-k,42-k,'stripped_dark_oak_log[axis=y]'); vide(a,98-k,42-k,'stripped_dark_oak_log[axis=y]')
eau=set()
for x in range(-23,-4):
    for z in range(22,50):
        d=math.hypot((x+13)/1.2,z-30)+(bruit(x,z,3,4)-.5)*2
        if (x,z) not in SOL or max(abs(x+22),abs(z-15))<=6 or abs(x)<5: continue
        ru=abs(x+15+math.sin(z*.6)*.8)<1.3 and z>=29
        if d<4.4 or ru: eau.add((x,z))
for x,z in eau:
    degage(x,z); s(x,99,z,R.choice(['sand','gravel','clay','sea_lantern' if R.random()<.35 else 'sand'])); s(x,98,z,'stone'); s(x,97,z,'stone'); s(x,100,z,'water')
    for a,b,_ in D4:
        q=(x+a,z+b)
        if q in SOL and q not in eau:
            degage(*q); s(q[0],100,q[1],degrade(['mossy_cobblestone','moss_block','andesite','grass_block'],R.random(),x,0,z)); LIBRE.discard(q)
            if R.random()<.25: s(q[0],101,q[1],R.choice(['mossy_cobblestone','andesite_slab[type=bottom]','fern','flowering_azalea']))
    if R.random()<.12 and z<34: s(x,101,z,'lily_pad')
chute=[(x,z+1) for x,z in eau if (x,z+1) not in SOL and z>28]
for x,z in chute:
    for y in range(76,101): s(x,y,z,'water[level=8]')
    s(x,100,z,'water')
    for a,b,_ in D4:          # levres de pierre qui tiennent l'eau
        if (x+a,z+b) not in eau and (x+a,z+b) not in chute:
            vide(x+a,100,z+b,'mossy_cobblestone'); vide(x+a,99,z+b,'mossy_cobblestone') if R.random()<.6 else None
for x,z in chute:
    for a in range(-2,3):
        for b in range(-2,3):
            if (x+a,z+b) in chute or abs(a)<2 and abs(b)<2: s(x+a,75,z+b,'water')
if chute:
    bx=[p for p in B if p[1]==75 and B[p]=='water']
    for x,y,z in bx:
        s(x,74,z,'snow_block')
        for a,b,_ in D4: 
            if B.get((x+a,75,z+b))!='water': s(x+a,75,z+b,'white_wool')

# ---------- mobilier ----------
def toro(x,z):
    if (x,z) not in SOL: return
    y=SOL[(x,z)]; s(x,y,z,'stone_bricks'); s(x,y+1,z,'stone_brick_wall'); s(x,y+2,z,'polished_andesite_slab[type=top]'); s(x,y+3,z,'lantern[hanging=false]')
    s(x,y+4,z,'stone_brick_slab[type=bottom]'); LIBRE.discard((x,z))
def lampe(x,z):
    if (x,z) not in SOL: return
    y=SOL[(x,z)]; s(x,y,z,'polished_andesite'); s(x,y+1,z,'polished_blackstone_wall')
    for k in(2,3): s(x,y+k,z,'dark_oak_fence')
    s(x,y+4,z,'stripped_dark_oak_log[axis=y]'); 
    for a,b,f in D4: s(x+a,y+4,z+b,f"dark_oak_trapdoor[facing={f},half=top,open=false]")
    for a in(-1,1): s(x+a,y+3,z,'lantern[hanging=true]')
    s(x,y+5,z,'deepslate_tile_slab[type=bottom]'); LIBRE.discard((x,z))
for x,z in((13,5),(-13,5),(13,-5),(-13,-5),(5,13),(-5,13),(26,4),(-26,4),(26,-4),(-26,-4),(4,23),(-4,23),(4,31),(-4,31)): lampe(x,z)
for x,z in((6,-12),(-6,-12),(-51,5),(-51,-5),(51,5),(51,-5),(-9,24),(6,-24),(-6,-24)): toro(x,z)
for x,z,f in((9,10,'south'),(-9,10,'south'),(9,-10,'north'),(-9,-10,'north'),(0,41,'south')):
    for a in(-1,0,1): st(x+a,101,z,'dark_oak_stairs',f)
    for a,g in((-2,'west'),(2,'east')): s(x+a,101,z,f'dark_oak_trapdoor[facing={g},half=bottom,open=true]')

# ---------- rochers, petits arbres ----------
def loin(x,z,m): return ecart(x,z)>m and math.hypot(x-TX,z-TZ)>m+7
cand=sorted(LIBRE); R.shuffle(cand); pris=[]
for x,z in cand:
    if len(pris)>=16: break
    if not loin(x,z,1.2) or any(math.dist((x,z),p)<7 for p in pris) or abs(x)>46: continue
    r=R.uniform(1.3,2.7); y=SOL[(x,z)]; pris.append((x,z))
    for a in range(-3,4):
        for b in range(-3,4):
            for c in range(-2,4):
                if math.sqrt((a/1.2)**2+(c/.9)**2+b*b)+(bruit(x+a+c*2,z+b,1.7,13)-.5)*1.3<r and (x+a,z+b) in LIBRE: s(x+a,y+c,z+b,degrade(['stone','andesite','mossy_cobblestone','tuff','cobblestone'],R.random(),x+a,c,z+b))
arb=[]
for x,z in cand:
    if len(arb)>=17: break
    if not loin(x,z,3.2) or math.hypot(x,z)<25 or any(math.dist((x,z),p)<8 for p in arb) or any(math.dist((x,z),p)<4 for p in pris) or abs(x)>46: continue
    arb.append((x,z)); LIBRE.discard((x,z))
    if len(arb)%5==0: arbre(x,z,R.uniform(7,9),'spruce_wood','spruce_leaves[persistent=true]',2.6,4,.75,.42,3)
    else: arbre(x,z,R.uniform(6,8.5),'cherry_wood',FEU,R.uniform(2.7,3.4),R.randint(3,4),.8,.6,4)

# ---------- vegetation par massifs ----------
FL=['pink_tulip','allium','lily_of_the_valley','oxeye_daisy','white_tulip','azure_bluet','cornflower']
for x,z in sorted(LIBRE):
    y=SOL[(x,z)]
    if B.get((x,y,z))!='grass_block': continue
    if (x,y+1,z) in B: 
        if 'wood' in B[(x,y+1,z)] or 'stone' in B[(x,y+1,z)]: s(x,y,z,'dirt')
        continue
    pr=min([math.hypot(x-TX,z-TZ)/3.2]+[math.dist((x,z),p) for p in arb]); q=R.random(); m=bruit(x,z,6,30); n=bruit(x,z,5,31)
    if m>.72: s(x,y,z,'moss_block')
    if pr<5.5 and q<.62-pr*.07: s(x,y+1,z,f"pink_petals[facing={R.choice(['north','south','east','west'])},flower_amount={R.choice([2,3,4,4])}]")
    elif n>.66 and q<.5: s(x,y+1,z,FL[int(bruit(x,z,9,33)*6.99)])
    elif n<.3 and q<.55:
        if q<.12: s(x,y+1,z,'tall_grass[half=lower]'); vide(x,y+2,z,'tall_grass[half=upper]')
        else: s(x,y+1,z,'fern' if q<.25 else 'short_grass')
    elif q<.12: s(x,y+1,z,'short_grass')
    elif q<.15: s(x,y+1,z,R.choice(['flowering_azalea','azalea','moss_carpet','moss_carpet']))
for x,z in sorted(LIBRE):      # massifs d'arbustes, plus denses au bord
    y=SOL[(x,z)]
    if ecart(x,z)<1 or abs(x)<46 and math.hypot(x-TX,z-TZ)<9 or 'azalea' not in B.get((x,y+1,z),'azalea'): continue
    bord=any((x+a*2,z+b*2) not in SOL for a,b,_ in D4)
    if bruit(x,z,3.2,34)>(.6 if bord else .8):
        f=R.choice(['azalea_leaves','flowering_azalea_leaves','azalea_leaves'])+'[persistent=true]'
        s(x,y+1,z,f)
        if bruit(x,z,3.2,34)>.78 and R.random()<.6: vide(x,y+2,z,f)

# ---------- nuages, montgolfieres ----------
def nuage(cx,cy,cz,rx,rz,h):
    o=R.uniform(0,3.14); q=int(max(rx,rz)*1.4)+1; g=R.randint(0,999)
    for x in range(-q,q+1):
        for z in range(-q,q+1):
            u,v=x*math.cos(o)+z*math.sin(o),-x*math.sin(o)+z*math.cos(o)
            e=1-(u/rx)**2-(v/rz)**2+(bruit(x,z,5,g)-.5)*1.15+(bruit(x,z,2.3,g+1)-.5)*.35
            if e<=0: continue
            hh=h*math.sqrt(min(e,1.3))*(.25+1.1*bruit(x,z,3.6,g+2)); b0=-round(1.3*min(1,e)*bruit(x,z,4,g+3)*1.6)
            for y in range(b0,round(hh)+1):
                t=(y-b0)/(h+2)
                b='white_stained_glass' if e<.13 else degrade(['pink_wool','white_wool','white_wool','snow_block','white_wool'],t+.12,cx+x,y,cz+z,.8)
                vide(cx+x,cy+y,cz+z,b)
nuage(chute[0][0] if chute else -14,73,(chute[0][1] if chute else 44)+1,13,9,4)
for i in range(9):
    a=i*2*math.pi/9+.5; nuage(int(math.cos(a)*50),R.randint(70,80),int(math.sin(a)*50),R.uniform(9,14),R.uniform(6,8),R.uniform(4,6))
for x,y,z,a,b,h in((-40,122,-46,12,6,5),(36,129,-50,14,7,6),(-62,114,30,9,5,4),(60,120,-28,10,5,4),(-66,76,-6,11,7,5),(66,75,6,11,7,5)): nuage(x,y,z,a,b,h)
def ballon(cx,cy,cz,r,cs):
    H=int(r*1.55)
    prof=lambda y: math.sqrt(max(0,r*r-y*y)) if y>=0 else r*max(0,1-(-y/(H+1.5))**2.1)
    dans=lambda x,y,z: -H<=y<=r and math.hypot(x,z)<=prof(y)+.25
    q=r+1
    for x in range(-q,q+1):
        for y in range(-H,q+1):
            for z in range(-q,q+1):
                if dans(x,y,z) and not all(dans(x+a,y+b,z+c) for a,b,c in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)) if not(y==-H and b==-1)):
                    k=int((math.atan2(z,x)+math.pi+math.pi/8)/(math.pi/4))%8
                    s(cx+x,cy+y,cz+z,cs[2] if y in(-1,0) or y>=r-1 else cs[k%2])
    y=cy-H
    s(cx,y-1,cz,'shroomlight')
    for a in(-1,1):
        for b in(-1,1):
            for k in range(1,5): s(cx+a,y-k,cz+b,'iron_chain[axis=y]')
    for a in(-1,0,1):
        for b in(-1,0,1):
            s(cx+a,y-6,cz+b,'spruce_planks'); 
            if a or b: s(cx+a,y-5,cz+b,'stripped_spruce_log[axis=y]' if a and b else 'spruce_trapdoor[facing=%s,half=bottom,open=true]'%{(1,0):'west',(-1,0):'east',(0,1):'north',(0,-1):'south'}[(a,b)])
ballon(-46,128,36,8,('pink_wool','white_wool','magenta_wool')); ballon(47,136,36,6,('orange_wool','yellow_wool','white_wool')); ballon(-52,133,-30,6,('light_blue_wool','white_wool','cyan_wool'))

# ---------- mur des legendes : deux steles face a l'allee sud (sans hasard : le reste du build ne bouge pas) ----------
def stele(X,z0):
    f=1 if X<0 else -1; g,o=('east','west') if f>0 else ('west','east')
    for x in(X-1,X,X+1):
        for z in range(z0-3,z0+4):
            for y in range(101,108): B.pop((x,y,z),None)
    for z in range(z0-2,z0+3):
        b=abs(z-z0)==2; s(X,101,z,'chiseled_polished_blackstone' if b else 'polished_blackstone_bricks'); s(X,105,z,'stripped_dark_oak_log[axis=z]')
        for y in(102,103,104): s(X,y,z,'stripped_dark_oak_log[axis=y]' if b else 'polished_blackstone')
    for z in range(z0-3,z0+4):
        st(X+f,106,z,'deepslate_tile_stairs',o); st(X-f,106,z,'deepslate_tile_stairs',g); s(X,106,z,'dark_oak_planks'); s(X,107,z,'deepslate_tile_slab[type=bottom]')
    for e in(-1,1): s(X+f,105,z0+3*e,'lantern[hanging=true]');   # au bout du toit : de biais, elles ne cachent pas le titre
    for e in(-1,1): s(X+f,101,z0+2*e,'flowering_azalea'); s(X+f,101,z0+e,f'white_candle[candles={3 if e>0 else 2},lit=true]')
    s(X+f,101,z0,'pink_petals[facing=north,flower_amount=4]')
stele(-5,18); stele(5,18)

# ---------- finitions : air, clotures, lumiere ----------
for k in [k for k,b in B.items() if b=='air']: del B[k]
DEF={'grass_block':'snowy=false','cherry_wood':'axis=y','stripped_cherry_wood':'axis=y','stripped_dark_oak_wood':'axis=y','spruce_wood':'axis=y','stripped_mangrove_wood':'axis=y','quartz_pillar':'axis=y','deepslate':'axis=y','pearlescent_froglight':'axis=y'}
for k,b in list(B.items()):
    if b in DEF: B[k]=f'{b}[{DEF[b]}]'
def nom(p): return B.get(p,'air').split('[')[0]
NONPLEIN=('slab','stairs','fence','lantern','chain','petals','tulip','grass','allium','valley','daisy','azalea','rod','cluster','lily_pad','water','chest','lectern','anvil','grindstone','air','light','composter','pane','trapdoor','vine','roots','carpet','wall','campfire','potted','fern','bluet','cornflower')
def plein(p):
    n=nom(p); return n in('grass_block','sea_lantern','glowstone','shroomlight') or not(any(t in n for t in NONPLEIN) or 'leaves' in n)
def lie(p,g): n=nom(p); return plein(p) or n.endswith(g) or (g!='_fence' and (n.endswith('_pane') or n.endswith('_wall')))
for p,b in list(B.items()):
    for g in('_fence','_pane','_wall'):
        if b.endswith(g):
            x,y,z=p; c={d:lie((x+a,y,z+e),g) for a,e,d in D4}
            B[p]=b+'['+','.join(f"{d}={('low' if c[d] else 'none') if g=='_wall' else str(c[d]).lower()}" for d in sorted(c))+(',up=true' if g=='_wall' else '')+',waterlogged=false]'
EMIT={'lantern':15,'sea_lantern':15,'glowstone':15,'shroomlight':15,'campfire':15,'pearlescent_froglight':15,'end_rod':14,'light':13}
def lumiere():
    L={};F=collections.deque()
    for p in B:
        e=EMIT.get(nom(p),0)
        if e: L[p]=e;F.append(p)
    while F:
        x,y,z=p=F.popleft();l=L[p]-1
        if l<=0: continue
        for a,b,c in((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)):
            q=(x+a,y+b,z+c)
            if (q not in B or not plein(q) ) and L.get(q,0)<l: L[q]=l;F.append(q)
    return L
def sombres(L): return [(x,y+1,z) for (x,y,z) in B if plein((x,y,z)) and L.get((x,y+1,z),0)<1 and (x,y+1,z) not in B and (x,y+2,z) not in B]
while True:
    S=sorted(sombres(lumiere()))
    if not S: break
    pris=[]
    for p in S:
        if all(math.dist(p,q)>9 for q in pris): pris.append(p); B[p]='light[level=13,waterlogged=false]'

# ---------- sorties ----------
ici=os.path.dirname(os.path.abspath(__file__))
xs,ys,zs=zip(*B); mn=(min(xs),min(ys),min(zs)); mx=(max(xs),max(ys),max(zs)); W,H,Lg=[mx[i]-mn[i]+1 for i in range(3)]
json.dump({'min':mn,'size':[W,H,Lg],'blocks':[[*p,b] for p,b in B.items()]},open(ici+'/spawn.json','w'))
def st(t): t=t.encode(); return struct.pack('>H',len(t))+t
def tag(i,n,v): return bytes([i])+st(n)+v
pal={'minecraft:air':0}; data=bytearray()
for y in range(H):
    for z in range(Lg):
        for x in range(W):
            i=pal.setdefault('minecraft:'+B.get((x+mn[0],y+mn[1],z+mn[2]),'air'),len(pal))
            while i>127: data.append(i&127|128); i>>=7
            data.append(i)
ia=lambda v: struct.pack('>i',len(v))+struct.pack(f'>{len(v)}i',*v)
corps=(tag(3,'Version',struct.pack('>i',2))+tag(3,'DataVersion',struct.pack('>i',4671))+tag(2,'Width',struct.pack('>H',W))+tag(2,'Height',struct.pack('>H',H))+tag(2,'Length',struct.pack('>H',Lg))
 +tag(11,'Offset',ia(mn))+tag(3,'PaletteMax',struct.pack('>i',len(pal)))+tag(10,'Palette',b''.join(tag(3,k,struct.pack('>i',v)) for k,v in pal.items())+b'\0')
 +tag(7,'BlockData',struct.pack('>i',len(data))+bytes(data))+tag(9,'BlockEntities',b'\x0a'+struct.pack('>i',0))
 # origine 0,0,0 : coller avec //paste depuis 0 0 0 (ou //paste -o)
 +tag(10,'Metadata',tag(3,'WEOffsetX',struct.pack('>i',mn[0]))+tag(3,'WEOffsetY',struct.pack('>i',mn[1]))+tag(3,'WEOffsetZ',struct.pack('>i',mn[2]))+b'\0'))
open(ici+'/nuagine_spawn.schem','wb').write(gzip.compress(tag(10,'Schematic',corps+b'\0'),mtime=0))
# meme contenu, format simple lu par le plugin NuagineSpawn
u=lambda t:struct.pack('>H',len(t.encode()))+t.encode()
os.makedirs(ici+'/plugin/src/main/resources',exist_ok=True)
open(ici+'/plugin/src/main/resources/spawn.bin','wb').write(gzip.compress(struct.pack('>6i',*mn,W,H,Lg)+struct.pack('>i',len(pal))+b''.join(u(k) for k in pal)+bytes(data),mtime=0))
cmd=[]
for (x,y,z) in sorted(B,key=lambda p:(p[1],p[2],p[0])):
    b=B[(x,y,z)]
    if cmd and cmd[-1][1:]==[x-1,y,z,b]: cmd[-1][1]=x
    else: cmd.append([x,x,y,z,b])
lig=[f'fill {a} {y} {z} {c} {y} {z} minecraft:{b} strict' if c>a else f'setblock {a} {y} {z} minecraft:{b} strict' for a,c,y,z,b in cmd]
T=8000; parts=[lig[i:i+T] for i in range(0,len(lig),T)]
with zipfile.ZipFile(ici+'/nuagine_spawn_datapack.zip','w',zipfile.ZIP_DEFLATED) as zf:
    zf.writestr('pack.mcmeta',json.dumps({'pack':{'description':'Grand spawn Nuagine','min_format':[94,0],'max_format':[94,1]}}))
    f=lambda n:f'data/nuagine/function/{n}.mcfunction'
    x0,z0,x1,z1=mn[0],mn[2],mx[0],mx[2]
    zf.writestr(f('construire'),f'forceload add {x0} {z0} {x1} {z1}\nschedule function nuagine:p0 5s\n')
    for i,p in enumerate(parts): zf.writestr(f(f'p{i}'),'\n'.join(p)+'\n'+(f'schedule function nuagine:p{i+1} 5t\n' if i+1<len(parts) else f'forceload remove {x0} {z0} {x1} {z1}\nsay Spawn Nuagine construit\n'))
print('blocs',len(B),'min',mn,'max',mx,'commandes',len(lig),'etats',len(pal),'arbres',len(arb),'cascade',chute)
c=collections.Counter(b.split('[')[0] for b in B.values()); print(c.most_common(12), 'light',c['light'])
for p in((0,101,12),(0,102,12)): print(p,B.get(p)); 
print('sol arrivee',B.get((0,100,12)),'centre',B.get((0,100,0)))

# ---------- controle : tout est accessible a pied depuis l'arrivee ----------
def haut(p):
    b=B.get(p); 
    if b is None: return 0
    n=nom(p)
    if any(k in n for k in('petals','tulip','grass','allium','valley','daisy','carpet','fern','bluet','cornflower','vine','roots','light','chain')) and not plein(p) and 'froglight' not in n and 'lightning' not in n: return 0
    if n=='water': return 9
    if 'type=bottom' in b: return .5
    if 'fence' in n or n.endswith('_wall'): return 1.5
    return 1
dep=(0,101,12); vu={dep}; F=collections.deque([dep])
while F:
    x,y,z=F.popleft(); hy=y+haut((x,y,z))
    for a,c,_ in D4:
        for dy in(1,0,-1,-2):
            q=(x+a,y+dy,z+c); h=haut(q)
            if h>.5 or haut((q[0],q[1]+1,q[2])) or haut((q[0],q[1]+2,q[2]))==1 and h or not(h or haut((q[0],q[1]-1,q[2])) in(1,)): continue
            if q[1]+h-hy>1.2 or q in vu: continue
            if dy<0 and haut((x+a,y+1,z+c)): continue
            vu.add(q);F.append(q)
for n,(x,z) in {'boutique':(-22,-15),'marche':(22,-15),'quetes':(-22,15),'metiers':(22,15),'porte ouest':(-55,0),'podium est':(52,0),'grand cerisier':(0,-24),'belvedere':(0,36),'etang':(-7,26)}.items():
    print('acces',n,'OK' if any(abs(p[0]-x)<=1 and abs(p[2]-z)<=1 for p in vu) else 'NON')
print('toro',[B.get((6,y,-12)) for y in range(100,106)])
