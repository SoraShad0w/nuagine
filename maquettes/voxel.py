"""Petit moteur voxel isométrique + modèles originaux (îles, objets)."""
import math, random
from PIL import Image, ImageDraw, ImageFilter, ImageChops

def rgb(h): h=h.lstrip('#'); return tuple(int(h[i:i+2],16) for i in (0,2,4))
def mul(c,k): return tuple(max(0,min(255,int(v*k))) for v in c)
def mix(a,b,t): return tuple(int(a[i]+(b[i]-a[i])*t) for i in range(3))

class Vox(dict):
    """{(x,y,z): (couleur, lumineux)} ; y vers le haut."""
    def put(s,x,y,z,c,e=False): s[(int(x),int(y),int(z))]=(rgb(c) if isinstance(c,str) else c,e)
    def box(s,x0,y0,z0,x1,y1,z1,c,e=False):
        for x in range(x0,x1+1):
            for y in range(y0,y1+1):
                for z in range(z0,z1+1): s.put(x,y,z,c,e)
    def ball(s,cx,cy,cz,r,cols,rnd,e=False,sy=1.0):
        R=int(r+1)
        for x in range(-R,R+1):
            for y in range(-R,R+1):
                for z in range(-R,R+1):
                    if x*x+(y/sy)**2+z*z<=r*r+rnd.uniform(-.8,.4)*r*.5: s.put(cx+x,cy+y,cz+z,rnd.choice(cols),e)
    def add(s,o,dx=0,dy=0,dz=0):
        for (x,y,z),v in o.items(): s[(x+dx,y+dy,z+dz)]=v
        return s

def render(v,s,tint=(1,1,1),glow=None,seed=1,ss=4,noise=.05):
    """Rend le modèle avec des cubes de demi-largeur s px. Renvoie une image RGBA rognée."""
    rnd=random.Random(seed); S=s*ss; H=S*1.1
    P=[((x-z)*S,(x+z)*S/2-y*H) for x,y,z in v]
    x0=min(p[0] for p in P)-S; x1=max(p[0] for p in P)+S; y0=min(p[1] for p in P); y1=max(p[1] for p in P)+S+H
    pad=int(8*ss); W=int(x1-x0)+2*pad; Hh=int(y1-y0)+2*pad
    W+=-W%ss; Hh+=-Hh%ss
    im=Image.new('RGBA',(W,Hh),(0,0,0,0)); d=ImageDraw.Draw(im); gl=[]
    for (x,y,z) in sorted(v,key=lambda k:(k[0]+k[2]+k[1],k[1])):
        c,e=v[(x,y,z)]
        t=(x,y+1,z) not in v; l=(x,y,z+1) not in v; r=(x+1,y,z) not in v
        if not(t or l or r): continue
        n=1+rnd.uniform(-noise,noise); c=tuple(c[i]*tint[i]*n for i in range(3)) if not e else c
        px=(x-z)*S-x0+pad; py=(x+z)*S/2-y*H-y0+pad
        if t:
            k=1.0
            if not e:
                for q in range(1,16):
                    if (round(x-q*.45),y+q,round(z+q*.3)) in v: k=.70; break
            d.polygon([(px,py),(px+S,py+S/2),(px,py+S),(px-S,py+S/2)],fill=mul(c,k*1.08)+(255,))
        ao=.86 if (x,y-1,z+1) in v else 1
        if l: d.polygon([(px-S,py+S/2),(px,py+S),(px,py+S+H),(px-S,py+S/2+H)],fill=mul(c,.95 if e else .82*ao)+(255,))
        ao=.86 if (x+1,y-1,z) in v else 1
        if r: d.polygon([(px+S,py+S/2),(px,py+S),(px,py+S+H),(px+S,py+S/2+H)],fill=mul(c,.88 if e else .58*ao)+(255,))
        if e: gl.append((px,py+S,c))
    im=im.resize((W//ss,Hh//ss),Image.LANCZOS)
    if gl and glow!=0:
        g=Image.new('RGBA',im.size,(0,0,0,0)); gd=ImageDraw.Draw(g); R=max(2,s*(glow or 1.3))
        for x,y,c in gl:
            x/=ss;y/=ss; gd.ellipse([x-R,y-R,x+R,y+R],fill=mul(c,1)+(70,))
        g=g.filter(ImageFilter.GaussianBlur(R*.9)); 
        im=Image.alpha_composite(Image.alpha_composite(im,Image.new('RGBA',im.size,(0,0,0,0))),g) if False else Image.alpha_composite(g,im)
    return im.crop(im.getbbox())

# ---------- décor ----------
def tree(v,x,y,z,h,r,trunk,leaves,rnd,e=False):
    v.box(x,y,z,x,y+h,z,trunk); v.put(x+1,y,z,trunk); v.put(x,y,z+1,trunk)
    v.ball(x,y+h+int(r*.5),z,r,leaves,rnd,e,.8); v.ball(x+int(r*.6),y+h-1,z-int(r*.5),r*.65,leaves,rnd,e,.8)

def house(v,x,y,z,p,w=7,d=6):
    v.box(x,y,z,x+w-1,y+4,z+d-1,p['wall'])
    for cx in (x,x+w-1):
        for cz in (z,z+d-1): v.box(cx,y,cz,cx,y+4,cz,p['beam'])
    for i in range(5):                      # toit à deux pans
        for zz in (z-1+i,z+d-i):
            if zz>z+d-i and i: continue
            v.box(x-1,y+4+i,min(zz,z+d-i),x+w,y+4+i,min(zz,z+d-i),p['roof'] if i%2 else p['roof2'])
        if z+i<=z+d-1-i: v.box(x,y+4+i,z+i,x+w-1,y+4+i,z+d-1-i,p['wall'])
        if i>d//2: break
    v.box(x+w-1,y,z+2,x+w-1,y+2,z+3,p['door'])
    v.box(x+1,y+2,z+d-1,x+2,y+3,z+d-1,p['light'],True); v.box(x+w-3,y+2,z+d-1,x+w-2,y+3,z+d-1,p['light'],True)
    v.box(x+1,y+6,z+1,x+1,y+9,z+1,p['beam'])

def lantern(v,x,y,z,p): v.box(x,y,z,x,y+2,z,p['beam']); v.put(x,y+3,z,p['light'],True)

def ground(v,cx,cy,cz,R,p,rnd,depth=1.15):
    ph=[rnd.uniform(0,6.28) for _ in range(4)]; top=set()
    for x in range(-R-2,R+3):
        for z in range(-R-2,R+3):
            a=math.atan2(z,x); rr=R*(1+.10*math.sin(2*a+ph[0])+.07*math.sin(3*a+ph[1])+.05*math.sin(5*a+ph[2])); d=math.hypot(x,z)
            if d>rr: continue
            q=d/rr; dep=int(2+(1-q**1.25)*R*depth+rnd.uniform(-1.2,1.2)+1.6*math.sin(x*.8+ph[3])*math.cos(z*.9)); top.add((cx+x,cz+z))
            for y in range(0,-max(2,dep)-1,-1):
                if y==0: c=rnd.choice(p['grass'])
                elif y>-3+rnd.randint(-1,0): c=rnd.choice(p['dirt'])
                else:
                    c=rnd.choice(p['stone'])
                    if rnd.random()<.035: v.put(cx+x,cy+y,cz+z,rnd.choice(p['ore']),p.get('oreglow',False)); continue
                v.put(cx+x,cy+y,cz+z,c)
    return top

def island(p,seed=3,R=13,big=True):
    rnd=random.Random(seed); v=Vox(); top=ground(v,0,0,0,R,p,rnd)
    if big:
        house(v,-5,1,-7,p)
        tree(v,-8,1,5,6,4,p['trunk'],p['leaves'],rnd,p.get('leafglow',False)); tree(v,7,1,-8,4,3,p['trunk'],p['leaves'],rnd,p.get('leafglow',False))
        for x in range(2,14):                # bassin puis cascade
            for z in range(4,7):
                if (x,z) in top:
                    v.put(x,0,z,rnd.choice(p['water'])); v.pop((x,1,z),0)
        edge=max([x for x,z in top if z==5])
        for y in range(1,-17,-1):
            for z in range(4,7):
                if y<1 and rnd.random()<1-max(0,-y-9)*.13: v.put(edge+1,y,z,rnd.choice(p['water']+[p['foam']]))
        for x in range(2,7): v.put(x,0,-3,p['path']); v.put(x,0,-4,p['path'])
        for z in range(-3,4): v.put(6,0,z,p['path'])
        for x in range(-3,2):               # potager
            for z in range(4,9):
                if (x,z) in top:
                    v.put(x,0,z,p['soil'])
                    if z%2==0: v.put(x,1,z,rnd.choice(p['crop']))
        lantern(v,4,1,2,p); lantern(v,-2,1,2,p)
        s=ground(v,21,5,-13,5,p,rnd,1.2); tree(v,21,6,-14,3,3,p['trunk'],p['leaves'],rnd,p.get('leafglow',False))
        for i in range(9): v.box(9+i,int(1+i*.5),-10,9+i,int(1+i*.5),-9,p['path'])
    else:
        tree(v,-1,1,-1,max(2,R//2),max(2,R*.55),p['trunk'],p['leaves'],rnd,p.get('leafglow',False))
    for _ in range(R*3 if big else R):
        x,z=rnd.choice(sorted(top))
        if (x,1,z) not in v and v.get((x,0,z),((0,)))[0] in [rgb(g) for g in p['grass']]: v.put(x,1,z,rnd.choice(p['flower']))
    return v

# ---------- objets ----------
def sprite(rows,pal,th=2):
    v=Vox(); h=len(rows)
    for j,row in enumerate(rows):
        for i,ch in enumerate(row):
            if ch in pal:
                for t in range(th): v.put(i,h-1-j,t,pal[ch])
    return v
PICK=["..HHHHH.....",".HMMMMMHH...","..HHHMMMMH..",".....WHMMMH.","....WWDHMMH.","...WWD..HMMH","..WWD...HMMH",".WWD.....HMH","WWD......HMH","WD........H."]
SCROLL=[".RRRRRRRRRR.","RrrrrrrrrrrR",".PPPPPPPPPP.",".PIIIIIIPPP.",".PPPPPPPPPP.",".PIIIIPPPPP.",".PPPPPPPPPP.",".PIIIIIPGGP.",".PPPPPPPGGP.","RrrrrrrrrrrR",".RRRRRRRRRR."]
CUP=["..GGGGGGGG..","GGGYYGGGGGGG","G.GYYGGGGG.G","G.GYGGGGGG.G",".GGYGGGGGGG.","...GGGGGG...","....GGGG....",".....GG.....",".....GG.....","....BBBB....","...BBBBBB..."]
GEAR=["....GG....",".GGGGGGGG.",".GGMMMMGG.",".GMM..MMG.","GGM....MGG","GGM....MGG",".GMM..MMG.",".GGMMMMGG.",".GGGGGGGG.","....GG...."]
CROSS=["RR....RR","RRR..RRR",".RRRRRR.","..RRRR..","..RRRR..",".RRRRRR.","RRR..RRR","RR....RR"]
def pick(p): return sprite(PICK,{'H':p['metal2'],'M':p['metal'],'W':'#a8703c','D':'#6e4524'})
def scroll(p): return sprite(SCROLL,{'R':p['accent2'],'r':p['accent'],'P':'#f6e7c4','I':'#8a6a4a','G':p['pop']})
def cup(p): return sprite(CUP,{'G':'#f2b632','Y':'#fff0b0','B':'#6b4a3a'},3)
def gear(p): return sprite(GEAR,{'G':'#93a0b8','M':'#c9d2e2'},2)
def cross(p): return sprite(CROSS,{'R':'#e2505a'},2)
def stall(p):
    v=Vox(); v.box(0,0,0,12,0,8,'#8b5e36')
    v.box(1,1,5,11,4,7,'#b57a45'); v.box(1,4,5,11,4,8,'#d29a5e')
    for x in (0,12):
        for z in (0,8): v.box(x,1,z,x,10,z,'#7a4d2a')
    for x in range(-1,14):
        c=p['pop'] if (x//2)%2 else '#fff6e4'
        for i,z in enumerate(range(9,-2,-1)): v.put(x,10+min(3,(i+1)//2),z,c)
        v.put(x,9,10,c); v.put(x,10,10,c)
    for x,c in ((2,'#e8504a'),(4,'#f2b632'),(6,'#6fc24e'),(8,'#e8504a'),(10,'#f2b632')): v.box(x,5,6,x+1,5,7,c)
    return v
def coins(p):
    v=Vox()
    def pile(cx,cz,h):
        for y in range(h):
            for x in range(-3,4):
                for z in range(-3,4):
                    if x*x+z*z<=10: v.put(cx+x,y,cz+z,'#ffd04a' if y%2 else '#dc9a26')
        for x,z in ((0,0),(1,0),(-1,0),(0,1),(0,-1)): v.put(cx+x,h-1,cz+z,'#fff0a8')
    pile(0,0,13); pile(8,0,7); pile(1,8,4); return v
def gift(p):
    v=Vox(); v.box(0,0,0,9,6,9,p['pop']); v.box(-1,7,-1,10,9,10,p['pop'])
    v.box(4,0,-1,5,9,10,'#ffe08a'); v.box(-1,0,4,10,9,5,'#ffe08a')
    for a in ((2,10,4),(3,11,4),(6,11,5),(7,10,5),(2,11,4),(7,11,5),(4,10,4),(5,10,5)): v.box(a[0],a[1],a[2],a[0],a[1],a[2]+1,'#ffd04a')
    return v
def balloon(p):
    v=Vox(); R=6
    for x in range(-R,R+1):
        for y in range(-R,R+1):
            for z in range(-R,R+1):
                if x*x+y*y*.85+z*z<=R*R+2: v.put(x,y+14,z,p['pop'] if int((math.atan2(z,x)+math.pi)/(math.pi/4))%2 else '#fff3dc')
    v.box(-2,7,-2,2,8,2,p['accent2'])
    for x in (-2,2):
        for z in (-2,2): v.box(x,4,z,x,7,z,'#7a4d2a')
    v.box(-2,0,-2,2,3,2,'#b57a45'); v.box(-2,3,-2,2,3,2,'#e0b070'); return v
def team(p):
    v=Vox()
    def guy(x,z,shirt,hair):
        v.box(x,0,z,x+1,3,z+1,'#3c4a78'); v.box(x+2,0,z,x+3,3,z+1,'#34406a'); v.box(x-1,4,z,x+4,8,z+1,shirt); v.box(x,4,z,x+3,8,z+1,shirt)
        v.box(x,9,z-1,x+3,12,z+2,'#efbd92'); v.box(x,12,z-1,x+3,13,z+2,hair); v.box(x,11,z-1,x+3,13,z-1,hair)
        v.put(x+1,10,z+2,'#2a2433'); v.put(x+3,10,z+2,'#2a2433')
    guy(0,0,p['accent'],'#5a3524'); guy(7,1,p['pop'],'#e6b84e'); return v
ICONS=dict(pick=pick,scroll=scroll,cup=cup,gear=gear,cross=cross,stall=stall,coins=coins,gift=gift,balloon=balloon,team=team)
