#!/usr/bin/env python3
"""Contrôle nuage.bin : zone, sol d'arrivée et accès à pied à plusieurs moments. Avec un dossier de monde (serveur arrêté) et un moment : compare aussi les blocs."""
import gzip,json,math,os,re,struct,sys,zlib
ici=os.path.dirname(os.path.abspath(__file__)); d=gzip.decompress(open(ici+'/plugin/src/main/resources/nuage.bin','rb').read()); o=4; pal=[]
for _ in range(struct.unpack_from('>i',d)[0]): n,=struct.unpack_from('>H',d,o); pal.append(d[o+2:o+2+n].decode()[10:]); o+=2+n
n,=struct.unpack_from('>i',d,o); o+=4; E={}
for i in range(n): x,y,z,t,b=struct.unpack_from('>4hH',d,o); o+=10; E.setdefault((x,y,z),[]).append((t,pal[b]))
def a(p,t):
    v=None
    for k,b in E[p]:
        if k<=t: v=b
    return v
ok=True
def dit(nom,v):
    global ok; ok&=bool(v); print('OK ' if v else 'NON',nom)
dit('zone x -45 à 45, z 43 à 130, y 60 à 160',all(-45<x<45 and 43<=z<130 and 60<y<160 for x,y,z in E))
dit('moments 0 à 2000, dans l\'ordre',all(l==sorted(l) and 0<=l[0][0] and l[-1][0]<=2000 for l in E.values()))
libre=re.compile(r'^(air|short_|fern|pink_petals|.*tulip|allium|lily_of|oxeye|cornflower|dandelion|wheat|.*button|.*pressure_plate|ladder|water|light\[)')
def haut(b):
    if not b or libre.match(b): return 0
    if b.startswith('snow['): return (int(re.search(r'\d',b)[0])-1)/8
    if 'carpet' in b: return .06
    if b.startswith('lily_pad'): return .1
    if '_fence' in b or '_wall[' in b or '_pane' in b: return 1.5   # une vitre ne se saute pas ici : on la compte comme une barrière
    if 'type=bottom' in b or 'stairs' in b: return .5
    return 1
base={tuple(q[:3]):q[3] for q in json.load(open(ici+'/.cache/base.json'))['blocks']} if os.path.exists(ici+'/.cache/base.json') else {}
if not base: print('(belvédère absent : lancer apercu.sh une fois pour le contrôle à pied depuis le spawn)')
LIEUX={'arrivée':(0,74,0),'derrière le cœur':(0,90,0),'tableau 1':(-10,78,0),'tableau 2':(10,78,0),'jardin, bord de mare':(-18,93,1000),'kiosque':(-20,86,1000),'moulin, intérieur':(13,92,2000),'champ de blé':(19,84,2000)}
for t in(0,1,250,500,750,1000,1250,1500,1750,2000):
    W=dict(base); W.update({p:a(p,t) for p in E if a(p,t)})
    g=lambda x,y,z:W.get((x,y,z))
    def pieds(x,z,h):                  # hauteurs où l'on tient debout, à portée de saut
        for y in range(math.floor(h+1.25),math.floor(h)-4,-1):
            k=haut(g(x,y,z))
            if k and y+k<=h+1.25 and not(k==1.5):
                H=y+k
                if all(haut(g(x,q,z))==0 or q+haut(g(x,q,z))<=H for q in range(math.floor(H),math.floor(H)+3 if H%1>.2 else math.floor(H)+2)): return H
    dep=(0,41 if base else 46,101.0); vu={dep[:2]:dep[2]}; f=[dep]
    while f:
        x,z,h=f.pop()
        for i,j in((1,0),(-1,0),(0,1),(0,-1)):
            q=(x+i,z+j)
            if q in vu or not(-45<q[0]<45 and 38<q[1]<125): continue
            H=pieds(*q,h)
            if H is not None: vu[q]=H; f.append((*q,H))
    m=[n for n,(x,z,d_) in LIEUX.items() if t>=d_ and not any((x+i,z+j) in vu for i in(-1,0,1) for j in(-1,0,1))]
    dit(f'moment {t} : à pied depuis le belvédère'+(' sauf '+', '.join(m) if m else ''),not m)
    dit(f'moment {t} : arrivée dégagée et sol plein',all(haut(g(x,100,z))==1 and not haut(g(x,101,z)) and not haut(g(x,102,z)) for x in(-1,0,1) for z in(73,74,75)))
    if t==2000: print('   blocs',len(E),'dont colonnes accessibles',len(vu))
# garde-corps : un joueur de 0,6 de large marche partout sur la passerelle, peut-il tomber ?
W=dict(base); W.update({p:a(p,0) for p in E if a(p,0)})
def boites(x,y,z):
    b=W.get((x,y,z))
    if not b or libre.match(b) or 'lantern' in b: return
    if '_pane' in b or '_fence' in b or '_wall[' in b:
        l,H=(.0625,1) if '_pane' in b else (.25,1.5) if '_wall[' in b else (.125,1.5); yield x+.5-l,y,z+.5-l,x+.5+l,y+H,z+.5+l
        if 'west=true' in b: yield x,y,z+.5-l,x+.5,y+H,z+.5+l
        if 'east=true' in b: yield x+.5,y,z+.5-l,x+1,y+H,z+.5+l
        if 'north=true' in b: yield x+.5-l,y,z,x+.5+l,y+H,z+.5
        if 'south=true' in b: yield x+.5-l,y,z+.5,x+.5+l,y+H,z+1
    elif 'type=top' in b: yield x,y+.5,z,x+1,y+1,z+1
    else: yield x,y,z,x+1,y+haut(b),z+1
T=[q for x in range(-12,13) for z in range(43,72) for y in range(97,109) for q in boites(x,y,z)]; C={}
for q in T:
    for i in range(math.floor(q[0])-1,math.ceil(q[3])+1):
        for k in range(math.floor(q[2])-1,math.ceil(q[5])+1): C.setdefault((i,k),[]).append(q)
def pose(X,Z,h):                       # hauteur des pieds en X,Z (dixièmes), None si bloqué, 0 si vide dessous
    x,z=X/10,Z/10; l=[q for q in C.get((math.floor(x),math.floor(z)),()) if q[0]<x+.299 and q[3]>x-.299 and q[2]<z+.299 and q[5]>z-.299]
    n=max((q[4] for q in l if q[4]<=h+.6),default=0)
    return None if any(q[4]>n and q[1]<n+1.8 for q in l) else n
vu={(5,455)}; f=__import__('collections').deque([(5,455,101)]); trous=[]
while f:
    X,Z,h=f.popleft()
    for i,j in((1,0),(-1,0),(0,1),(0,-1)):
        q=(X+i,Z+j)
        if q in vu or not 450<=q[1]<=700: continue
        n=pose(*q,h)
        if n is None: continue
        vu.add(q)
        if n<h-1.6 or (460<=q[1]<690 and re.search('wool|snow',W.get((math.floor(q[0]/10),math.ceil(n)-1,math.floor(q[1]/10)),''))): trous.append((q[0]/10,h,q[1]/10))
        else: f.append((*q,n))
dit(f'passerelle : on ne peut pas tomber en marchant ({len(vu)} positions)',not trous and any(q[1]==700 for q in vu)); print('   trous :',sorted({(math.floor(x),math.floor(z)) for x,_,z in trous})[:20]) if trous else 0
if len(sys.argv)>2:                    # comparaison avec un monde posé par le plugin
    t=int(sys.argv[2]); W={}
    def lire(b,o,t):
        def s(o): n,=struct.unpack_from('>H',b,o); return b[o+2:o+2+n].decode('utf8','replace'),o+2+n
        if t in(1,2,3,4,5,6): f='bhiqfd'[t-1]; return struct.unpack_from('>'+f,b,o)[0],o+struct.calcsize(f)
        if t==8: return s(o)
        if t in(7,11,12): n,=struct.unpack_from('>i',b,o); f={7:'b',11:'i',12:'q'}[t]; return struct.unpack_from(f'>{n}{f}',b,o+4),o+4+n*struct.calcsize(f)
        if t==9:
            k=b[o]; n,=struct.unpack_from('>i',b,o+1); o+=5; l=[]
            for _ in range(n): v,o=lire(b,o,k); l.append(v)
            return l,o
        r={}
        while b[o]: k=b[o]; n,o=s(o+1); r[n],o=lire(b,o,k)
        return r,o+1
    for f in __import__('glob').glob(sys.argv[1]+'/region/*.mca'):
        R=open(f,'rb').read()
        for i in range(1024):
            q=int.from_bytes(R[i*4:i*4+3],'big')*4096 if len(R)>=8192 else 0
            if not q: continue
            c,_=lire(zlib.decompress(R[q+5:q+4+int.from_bytes(R[q:q+4],'big')]),3,10)
            for S in c['sections']:
                if 'block_states' not in S: continue
                P=S['block_states']['palette']; D=S['block_states'].get('data'); w=max(4,(len(P)-1).bit_length()); m=64//w
                for p in range(4096):
                    x,y,z=c['xPos']*16+(p&15),S['Y']*16+(p>>8),c['zPos']*16+(p>>4&15)
                    if (x,y,z) in E: W[(x,y,z)]=P[(D[p//m]>>(p%m*w))&((1<<w)-1) if D else 0]
    faux=[]
    for p in E:
        b=a(p,t) or 'air'; n,_,r=b.partition('['); v=W.get(p,{'Name':'minecraft:air'}); pr=v.get('Properties',{})
        if v['Name']!='minecraft:'+n or any(pr.get(k.split('=')[0])!=k.split('=')[1] for k in r.rstrip(']').split(',') if k): faux.append((p,b,v['Name'][10:],pr))
    dit(f'monde au moment {t} : {len(E)-len(faux)} blocs justes sur {len(E)}',len(faux)<=len(E)*.002); print('   écarts :',faux[:8])
sys.exit(not ok)
