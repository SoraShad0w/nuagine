"""Modèles de l'Arbre-cœur et de Bouton, tout dessiné par le code.
arbre.py <dossier du pack> <arbre.json> [dossier du datapack d'essai]
Écrit les modèles, la texture, et arbre.json : pour chaque pièce, l'objet de base, le centre et l'échelle, en blocs, prêts pour un item_display.
Sans le pack, chaque pièce est une bûche ou des feuilles de cerisier étirées : l'échelle est choisie pour ce cas, le modèle du pack la compense.
Repère : un cube de l'arbre = un demi-bloc ; x et z partent du tronc, y=0 est le sol."""
import json, math, os, random, sys
from PIL import Image
NS='nuagine_arbre'; T=256; PX=8
HAUTEUR=(1,2,5,7,9,12,16)               # en blocs, âges 1 à 7
BRANCHES={'zone':((-1,.75),5),'minerais':((1,-.75),5),'cultures':((.8,1),4),'equipe':((-.75,-1),4)}      # direction, niveaux
rgb=lambda h: tuple(int(h[i:i+2],16) for i in (1,3,5)); mul=lambda c,k: tuple(max(0,min(255,round(v*k))) for v in c)
# ---------- texture : quatre matières de 64 points, puis des teintes unies de 32 ----------
im=Image.new('RGBA',(T,T)); R0=random.Random(5); teintes={}
def fleurs(ox,fond,claire,coeur,n):     # pétales : taches douces et petites fleurs, sans raccord visible
    q=[[mul(rgb(R0.choice(fond)),R0.uniform(.985,1.015)) for _ in range(32)] for _ in range(32)]
    for x in range(64):
        for y in range(64): im.putpixel((ox+x,y),q[x//2][y//2]+(255,))
    for _ in range(n):
        a,b=R0.randrange(64),R0.randrange(64); c=mul(rgb(claire),R0.uniform(.95,1.02))
        for dx,dy in ((0,1),(1,0),(-1,0),(0,-1),(1,1),(-1,1)): im.putpixel((ox+(a+dx)%64,(b+dy)%64),c+(255,))
        im.putpixel((ox+a,b),rgb(coeur)+(255,))
fleurs(0,('#ffc3d8','#ffbad2','#ffcfe0'),'#fff0f5','#ffd45e',75); fleurs(64,('#ff9fc0','#fb96b9','#ffabc8'),'#ffd3e2','#f5709b',80); fleurs(128,('#e27aa4','#d96e9a','#ea86ae'),'#ff9fc0','#b84a78',60)
for x in range(64):                     # écorce : veines verticales
    t=R0.uniform(-.1,.1)
    for y in range(64):
        if R0.random()<.12: t=R0.uniform(-.12,.12)
        im.putpixel((192+x,y),mul(rgb('#6a4433'),(.72 if (x+(y//11)%2)%7==0 else 1)+t)+(255,))
MATIERE={'haut':0,'rose':64,'bas':128,'bois':192}
def zone(c,w,h,g):
    w,h=max(1,round(w*PX)),max(1,round(h*PX))
    if c in MATIERE: return MATIERE[c]+min(64-w,g%7*8),min(64-h,g*3%7*8),w,h
    if c not in teintes:
        k=len(teintes); x,y=k%8*32,64+k//8*32; assert y<T,'texture pleine'; teintes[c]=(x,y); q=rgb(c)
        for i in range(32):
            for j in range(32): im.putpixel((x+i,y+j),mul(q,(1.05-j%16*.008)*R0.uniform(.975,1.015))+(255,))
    x,y=teintes[c]; return x,y,min(w,32),min(h,32)
# ---------- formes : des cubes réguliers (v) et des petites boîtes libres (b) ----------
class Forme:
    def __init__(s): s.v={}; s.b=[]
    def boite(s,x0,y0,z0,x1,y1,z1,c,lueur=0): s.b.append(((x0,y0,z0),(x1,y1,z1),c,lueur))
def bois(f,p,q,r0,r1):
    n=int(max(abs(p[i]-q[i]) for i in range(3))*2)+1
    for k in range(n+1):
        t=k/n; x,y,z=(p[i]+(q[i]-p[i])*t for i in range(3)); r=r0+(r1-r0)*t; m=int(r+1)
        for a in range(-m,m+1):
            for b in range(-m,m+1):
                if a*a+b*b<=r*r+.25: f.v[(round(x+a),max(0,round(y)),round(z+b))]='bois'
def houppe(f,x,y,z,r,rnd,plat=.72,pend=0,long=3):
    """Un nuage de fleurs : une boule et ses bosses, claire dessus, foncée dessous, avec des grappes qui pendent."""
    L=[(x,y,z,r)]+[(x+math.cos(a)*r*.62,y+rnd.uniform(-.18,.3)*r,z+math.sin(a)*r*.62,r*rnd.uniform(.5,.66)) for a in (rnd.uniform(0,.8)+k*1.047 for k in range(6 if r>2.4 else 0))]
    P=set()
    for a,b,c,q in L:
        m=int(q+2)
        for i in range(-m,m+1):
            for j in range(-m,m+1):
                for k in range(-m,m+1):
                    X,Y,Z=round(a)+i,round(b)+j,round(c)+k
                    if (X-a)**2+((Y-b)/plat)**2+(Z-c)**2<=q*q: P.add((X,Y,Z))
    if not P: P={(round(x),round(y),round(z))}
    bas,haut=min(p[1] for p in P),max(p[1] for p in P)
    onde=lambda X,Z: math.sin(X*.9+Z*.5)*.07+math.cos(Z*.8-X*.3)*.07
    for p in P:
        h=(p[1]-bas)/max(1,haut-bas)+onde(p[0],p[2]); f.v[p]='haut' if h>.68 and (p[0],p[1]+1,p[2]) not in P or h>.86 else 'bas' if h<.3 else 'rose'
    for _ in range(pend):
        X,Z=rnd.choice(sorted({(p[0],p[2]) for p in P if (p[0]-x)**2+(p[2]-z)**2>r*r*.3} or {(p[0],p[2]) for p in P})); Y=min(p[1] for p in P if (p[0],p[2])==(X,Z))
        for k in range(1,rnd.randint(1,long)+1): f.v[(X,Y-k,Z)]='bas' if k>1 else 'rose'
    return P
def mesures(age):                       # hauteur, tronc, rayon, épaisseur ; les jeunes arbres ont un long tronc dégagé
    H=HAUTEUR[age-1]*2; t,r={3:(.62,.215),4:(.6,.22)}.get(age,(.5,.27)); return H,H*t,H*r,(0,0,0,.7,1.1,1.8,2.5,3.2)[age]
def tronc(age):
    f=Forme()
    if age==1:                          # pousse : boîtes fines, dans un petit tas de terre
        f.boite(-.9,0,-.9,.9,.25,.9,'#8a5a46'); f.boite(-.6,.25,-.6,.6,.4,.6,'#83c571'); f.boite(-.15,.4,-.15,.15,1.5,.15,'bois'); f.boite(.15,.9,-.2,.9,1.05,.2,'#8fcf7a'); f.boite(-.9,1.1,-.2,-.15,1.25,.2,'#9bd985')
        f.boite(-.35,1.4,-.35,.35,1.8,.35,'rose'); f.boite(-.2,1.8,-.2,.2,2,.2,'haut'); return f
    H,Y,R,e=mesures(age); rnd=random.Random(age)
    if age==2: f.boite(-.2,0,-.2,.2,2.4,.2,'bois'); f.boite(-.2,1.6,-.12,.8,1.85,.12,'bois'); return f
    for k in range(9):                  # tronc un peu tordu
        a,b=k/9,(k+1)/9; g=lambda t:(math.sin(t*4)*e*.35,Y*1.05*t,math.sin(t*3+1)*e*.25); bois(f,g(a),g(b),e*(1.05-.35*a),e*(1.05-.35*b))
    if age>3:
        for k in range(7): a=k*.9+.3; bois(f,(math.cos(a)*e*.8,1+e*.5,math.sin(a)*e*.8),(math.cos(a)*e*2.2,0,math.sin(a)*e*2.2),.8 if age>5 else .5,.3)
    if age>=5:                          # mousse et champignon
        for k in range(3): a=k*2.1+.8; x,z=math.cos(a)*e*1.05,math.sin(a)*e*1.05; f.boite(x-.8,e*.6+k,z-.8,x+.8,e*.6+k+.35,z+.8,'#83c571')
    return f
def coeur(age):
    H,Y,R,e=mesures(age); f=Forme()
    if age==2:
        for q in ((-1.1,2.2,-1.1,1.1,3.3,1.1,'rose'),(-.8,3.3,-.8,.8,4,.8,'haut'),(-1.6,2.5,-.6,-1.1,3.1,.6,'rose'),(1.1,2.4,-.7,1.6,3.1,.5,'rose'),(-.6,2.4,1.1,.6,3,1.5,'rose'),(-.5,2.5,-1.5,.7,3.1,-1.1,'rose'),(-.9,2,-.9,.9,2.2,.9,'bas'),(.6,1.7,-.3,1.2,2.1,.3,'rose')): f.boite(*q)
        return f
    houppe(f,0,Y+R*1.0,0,R*1.08,random.Random(age+20),.8,age if age>4 else 2,3 if age>4 else 1); return f
def bout(age,nom,n):
    H,Y,R,e=mesures(age); (dx,dz),mx=BRANCHES[nom]; t=n/mx; L=R*(.75+.55*t); return dx*L,Y+R*(.3+.35*t+(.2 if nom in ('zone','minerais') else 0)),dz*L,R*(.3+.42*t)
def branche(age,nom,n):
    H,Y,R,e=mesures(age); f=Forme(); rnd=random.Random(age*100+n*7+len(nom)); x,y,z,r=bout(age,nom,n)
    bois(f,(0,Y*.72,0),(x*.55,y-r*.5,z*.55),max(.4,e*.5),max(.3,e*.35)); bois(f,(x*.55,y-r*.5,z*.55),(x,y,z),max(.3,e*.35),.3)
    P=houppe(f,x,y+r*.3,z,max(1,r),rnd,.75,n+age//3 if age>4 else 1,3 if age>4 else 1)
    # ce que la branche porte, accroché sous les fleurs
    u=.55+age*.075; cols=sorted({(p[0],p[2]) for p in P}); pris=[]; N=n*(2 if nom=='cultures' and age>4 else 1)
    cols.sort(key=lambda c:rnd.random())
    for ec in (4,3,2,1.4):
        for X,Z in cols:
            if len(pris)>=N: break
            if all(math.hypot(X-a,Z-b)>=ec for a,b in pris) and math.hypot(X,Z)>e*1.6+1: pris.append((X,Z))
    for i,(X,Z) in enumerate(pris):
        Yb=min(p[1] for p in f.v if (p[0],p[2])==(X,Z)); l=u*(1.2+i%3*.7)*(1 if age>4 else .5)
        fil=lambda c='#7a5038',q=.09,b=0: f.boite(X-q*u,Yb-l-b,Z-q*u,X+q*u,Yb,Z+q*u,c)
        B=lambda a,b,c,d,g,h,col,lum=0,h0=0: f.boite(X+a*u,Yb-l+b*u,Z+c*u,X+d*u,Yb-l+g*u,Z+h*u,col,lum)
        if nom=='equipe':               # lanterne de papier et son ruban
            fil(); B(-.35,-.15,-.35,.35,0,.35,'#7a3246'); B(-.55,-1.25,-.55,.55,-.15,.55,'#ffe9a0',15); B(-.62,-.8,-.62,.62,-.6,.62,'#ff9fc0',4); B(-.35,-1.4,-.35,.35,-1.25,.35,'#7a3246'); B(-.08,-2,-.08,.08,-1.4,.08,'#ff7f9f')
        if nom=='cultures': fil('#83c571'); B(-.5,-1,-.5,.5,0,.5,'#ffc94a',7); B(-.35,-1.15,-.35,.35,-1,.35,'#e8a030',4); B(-.3,0,-.3,.3,.12,.3,'#83c571'); B(.1,.05,-.15,.6,.2,.15,'#9bd985')
        if nom=='minerais':             # grappe de cristaux
            c=(('#8fe0ee','#c8f4fb'),('#b58cf0','#dcc4ff'),('#ffb4d8','#ffe0ee'))[i%3]; Yb+=l+.3*u
            B(-.6,-.1,-.6,.6,.3,.6,'#a88fa8'); B(-.3,-1.7,-.3,.3,0,.3,c[0],9); B(-.18,-2,-.18,.18,-1.7,.18,c[1],12); B(.25,-1,-.1,.6,0,.25,c[1],8); B(-.6,-.8,-.25,-.25,0,.1,c[0],8); B(-.1,-.6,.25,.2,0,.55,c[1],8)
        if nom=='zone':                 # petite île suspendue par deux lianes
            l+=.8*u; w=1.25
            for q in (-.8,.8): f.boite(X+q*u-.06*u,Yb-l,Z-.06*u,X+q*u+.06*u,Yb,Z+.06*u,'#83c571')
            B(-w,-.45,-w,w,0,w,'#8fcf7a'); B(-w*.9,-.95,-w*.9,w*.9,-.45,w*.9,'#a06c54'); B(-.65,-1.4,-.6,.6,-.95,.65,'#b9a0b4'); B(-.25,-1.8,-.3,.3,-1.4,.25,'#a88fa8')
            B(-.1,0,-.1,.1,.5,.1,'bois'); B(-.45,.5,-.45,.45,1.1,.45,'rose'); B(-.25,1.1,-.25,.25,1.35,.25,'haut')
    return f
def lueurs(f,graine):                   # âge 7 : fleurs qui brillent, violettes et dorées
    r=random.Random(graine); E=sorted(p for p,c in f.v.items() if c!='bois' and (p[0],p[1]+1,p[2]) not in f.v)
    for p in r.sample(E,min(len(E),max(3,len(E)//22))): x,y,z=p; f.boite(x-.28,y+1,z-.28,x+.28,y+1.35,z+.28,r.choice(('#dcc4ff','#c79cff','#fff0a0')),13)
    return f
# ---------- Bouton : un cube = un seizième de bloc ; pièces animées ----------
def bouton(n):
    o={k:Forme() for k in ('corps','yeux','corolle','feuille_g','feuille_d')}; c=o['corps']
    for q in ((-4,1,-4,4,8,4),(-3.4,.3,-3.4,3.4,1,3.4)): c.boite(*q,'#fff0e0')
    c.boite(-4.6,2.2,-3,4.6,7,3,'#ffe8d6'); c.boite(-3,2.2,-4.6,3,7,4.6,'#fff4e8'); c.boite(-3.2,0,-3.2,3.2,1.6,3.2,'#83c571')
    for a in (-1,1): c.boite(a*3.1-.7,2.9,4.55,a*3.1+.7,3.8,4.75,'#ff9fc0'); o['yeux'].boite(a*1.9-.6,4,4.55,a*1.9+.6,5.9,4.8,'#3a2430'); o['yeux'].boite(a*1.9-.45,5.1,4.78,a*1.9+.05,5.65,4.9,'#ffffff',8)
    c.boite(-.5,3.1,4.55,.5,3.6,4.72,'#b8506e')
    for nom,s in (('feuille_g',1),('feuille_d',-1)): f=o[nom]; k=lambda a,b:(a,b) if s>0 else (-b,-a); a,b=k(4.4,6.4); f.boite(a,3.4,-1.5,b,4.1,1.5,'#8fcf7a'); a,b=k(6.4,7.8); f.boite(a,3.5,-.9,b,4.2,.9,'#9bd985')
    f=o['corolle']
    if n==1:                            # fermé
        f.boite(-4.4,7.6,-4.4,4.4,9.4,4.4,'#ff9fc0'); f.boite(-3.5,9.4,-3.5,3.5,11.2,3.5,'#ffb0cb'); f.boite(-2.2,11.2,-2.2,2.2,12.6,2.2,'#ffc3d8'); f.boite(-.6,12.6,-.6,.6,14.2,.6,'#83c571'); f.boite(.4,13.4,-.5,2.4,14,.5,'#8fcf7a')
        for x,z in ((-4.6,0),(4.6,0),(0,-4.6),(0,4.6)): f.boite(x-(.3 if x else 1.6),6.6,z-(.3 if z else 1.6),x+(.3 if x else 1.6),8.6,z+(.3 if z else 1.6),'#ff8fb4')
    else:                               # ouvert, puis en pleine fleur
        L=3.2 if n==2 else 5; f.boite(-4.2,7.7,-4.2,4.2,8.6,4.2,'#ff9fc0'); f.boite(-2,8.6,-2,2,9.6,2,'#ffd45e',9)
        for ax,s in ((0,1),(0,-1),(2,1),(2,-1)):
            for a,b,h,w,col in ((3.6,3.6+L*.45,8.3,2.6,'#ff9fc0'),(3.6+L*.45,3.6+L*.8,9.2,2.9,'#ffb0cb'),(3.6+L*.8,3.6+L,10.2,2,'#ffd3e2')):
                p,q=sorted((s*a,s*b)); f.boite(*((p,h,-w,q,h+1,w) if ax==0 else (-w,h,p,w,h+1,q)),col)
        if n==3:
            for sx in (1,-1):
                for sz in (1,-1): p,q=sorted((sx*3,sx*6)); a,b=sorted((sz*3,sz*6)); f.boite(p,8,a,q,8.9,b,'#ffc3d8'); p,q=sorted((sx*5.4,sx*7)); a,b=sorted((sz*5.4,sz*7)); f.boite(p,8.8,a,q,9.6,b,'#dcc4ff',6)
            for x,z,h in ((-1,-.6,12.6),(.8,.8,13.6),(1,-1,11.8)): f.boite(x-.5,9.6,z-.5,x+.5,h,z+.5,'#b58cf0',10); f.boite(x-.3,h,z-.3,x+.3,h+.7,z+.3,'#dcc4ff',13)
    return o
# ---------- écriture ----------
OPP=dict(south='north',north='south',east='west',west='east',up='up',down='down')
FACES=(('south',2,1,0,1),('north',2,-1,0,1),('east',0,1,2,1),('west',0,-1,2,1),('up',1,1,0,2),('down',1,-1,0,2))
def groupes(v,cache):
    vu=set()
    for k in sorted(v):
        if k in vu or all((k[0]+a,k[1]+b,k[2]+c) in cache for a,b,c in ((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1))): continue
        a,b=list(k),list(k)
        for ax in (2,0,1):
            while b[ax]-a[ax]<7:
                n=b[:]; n[ax]+=1; s=a[:]; s[ax]=n[ax]
                if any((x,y,z) in vu or v.get((x,y,z))!=v[k] for x in range(s[0],n[0]+1) for y in range(s[1],n[1]+1) for z in range(s[2],n[2]+1)): break
                b=n
        vu|={(x,y,z) for x in range(a[0],b[0]+1) for y in range(a[1],b[1]+1) for z in range(a[2],b[2]+1)}; yield v[k],a,[q+1 for q in b]
def ecrire(chemin,o): os.makedirs(os.path.dirname(chemin),exist_ok=True); json.dump(o,open(chemin,'w'),separators=(',',':'))
cas={'cherry_log':[],'cherry_leaves':[]}; stats={}; etendue={}
def modele(nom,f,base,cube,cache=(),decale=0.):
    """Un petit cube (x, y, z) occupe x-.5 à x+.5, y à y+1, z-.5 à z+.5. « decale » évite que deux pièces aient une face exactement au même endroit."""
    boites=[]
    for c,a,b in groupes(f.v,set(f.v)|set(cache)):
        F={}
        for n,ax,s,u,w in FACES:
            q=[0]*3; q[ax]=b[ax] if s>0 else a[ax]-1
            for i in range(a[u],b[u]):
                for j in range(a[w],b[w]):
                    q[u]=i; q[w]=j
                    if tuple(q) not in f.v and tuple(q) not in cache: F[n]=1
        if F: boites.append(((a[0]-.5,a[1],a[2]-.5),(b[0]-.5,b[1],b[2]-.5),c,0,F))
    boites+=[(*b,{n[0]:1 for n in FACES}) for b in f.b]
    fl=[(a,b) for a,b,c,*_ in boites if c in ('haut','rose','bas')] if base=='cherry_leaves' and nom.startswith('arbre') else []
    ref=fl or [(b[0],b[1]) for b in boites]; lo=[min(a[i] for a,_ in ref) for i in range(3)]; hi=[max(b[i] for _,b in ref) for i in range(3)]
    LO=[min(b[0][i] for b in boites) for i in range(3)]; HI=[max(b[1][i] for b in boites) for i in range(3)]
    C=[(lo[i]+hi[i])/2 for i in range(3)]; k=(.42,1,.42) if base=='cherry_log' and nom.startswith('arbre') else (.85,)*3
    S=[max((hi[i]-lo[i])*k[i],(HI[i]-C[i])/1.49,(C[i]-LO[i])/1.49) for i in range(3)]; el=[]; nf=0
    for a,b,c,lum,F in boites:
        p=lambda q,i:(q-C[i])/S[i]*16; e={'from':[round(8-p(b[0],0),3),round(8+p(a[1],1),3),round(8-p(b[2],2),3)],'to':[round(8-p(a[0],0),3),round(8+p(b[1],1),3),round(8-p(a[2],2),3)],'faces':{}}
        if lum: e['light_emission']=lum
        for n,ax,s,u,w in FACES:
            if n in F: x,y,W,H=zone(c,b[u]-a[u],b[w]-a[w],int(abs(a[0]*3+a[1]+a[2]*5))+ax); q=16/T; e['faces'][OPP[n]]={'uv':[round(t*q,4) for t in (x,y,x+W,y+H)],'texture':'#0'}
        assert all(-16<=t<=32 for t in e['from']+e['to']),nom; el.append(e); nf+=len(F)
    ecrire(f'{PACK}/assets/{NS}/models/{nom}.json',{'textures':{'0':f'{NS}:item/arbre','particle':f'{NS}:item/arbre'},'elements':el}); cas[base].append(nom); stats[nom]=(len(el),nf); etendue[nom]=max(abs(q[i]) for q in (LO,HI) for i in (0,2))
    return dict(objet=base,modele=nom,centre=[round(q*cube+decale,4) for q in C],echelle=[round(q*cube,4) for q in S])
def tout():
    o={'hauteurs':HAUTEUR,'rayons':[],'ages':{},'bouton':{}}
    for age in range(1,8):
        A=o['ages'][age]={}; t=tronc(age); A['tronc']=modele(f'arbre/{age}_tronc',t,'cherry_log' if age>1 else 'cherry_leaves',.5)
        if age<2: continue
        c=coeur(age); lueurs(c,1) if age==7 else 0; cache=set(t.v); A['coeur']=modele(f'arbre/{age}_coeur',c,'cherry_leaves',.5,cache,.004)
        if age<3: continue
        for i,(b,(_,mx)) in enumerate(BRANCHES.items()):
            for n in range(mx+1): f=branche(age,b,n); lueurs(f,n+i*9) if age==7 else 0; A[f'{b}_{n}']=modele(f'arbre/{age}_{b}_{n}',f,'cherry_leaves',.5,set(),.008+.004*i)
    # rayon de la place à garder libre, en blocs : le point le plus loin du tronc, toutes branches comprises
    for A in o['ages'].values(): o['rayons'].append(math.ceil(max(etendue[d['modele']] for d in A.values())*.5*10)/10)
    for n in (1,2,3): o['bouton'][n]={k:modele(f'bouton/{n}_{k}',f,'cherry_log' if k=='yeux' else 'cherry_leaves',1.05/16) for k,f in bouton(n).items()}
    return o
def pack():
    os.makedirs(f'{PACK}/assets/{NS}/textures/item',exist_ok=True); im.save(f'{PACK}/assets/{NS}/textures/item/arbre.png',optimize=True)
    for b,l in cas.items(): ecrire(f'{PACK}/assets/minecraft/items/{b}.json',{'model':{'type':'minecraft:select','property':'minecraft:custom_model_data','index':0,'cases':[{'when':n,'model':{'type':'minecraft:model','model':f'{NS}:{n}'}} for n in l],'fallback':{'type':'minecraft:model','model':f'minecraft:block/{b}'}}})
    ecrire(f'{PACK}/pack.mcmeta',{'pack':{'description':'Yunori, Arbre-coeur','min_format':75,'max_format':75}})
# ---------- essai : commandes qui posent les modèles ----------
nb=lambda q:'['+','.join('%.4ff'%i for i in q)+']'
def poser(d,x,y,z,tag='arbre',k=1,yaw=0): return f'summon item_display {x} {y} {z} {{Tags:["essai","{tag}"],Rotation:[{yaw}f,0f],view_range:4f,brightness:{{sky:15,block:7}},item:{{id:"minecraft:{d["objet"]}",components:{{"minecraft:custom_model_data":{{strings:["{d["modele"]}"]}}}}}},item_display:"none",transformation:{{translation:{nb([q*k for q in d["centre"]])},left_rotation:[0f,0f,0f,1f],scale:{nb([q*k for q in d["echelle"]])},right_rotation:[0f,0f,0f,1f]}}}}'
def essai(o,D):
    ecrire(f'{D}/pack.mcmeta',{'pack':{'description':'essai','min_format':94,'max_format':99}}); os.makedirs(f'{D}/data/essai/function',exist_ok=True); F={}
    def arbre(age,br,x,z): return [poser(d,x,100,z) for n,d in o['ages'][age].items() if n in ('tronc','coeur') or n in {f'{b}_{k}' for b,k in zip(BRANCHES,br)}]
    F['decor']=[*(f'fill {x} 100 -24 {x+19} 125 24 air' for x in range(-20,100,20)),'fill -20 99 -24 100 99 24 grass_block','fill -20 98 -24 100 98 24 dirt']; X=(-14,-9,-2,8,21,38,62); V=((0,)*4,(0,)*4,(1,0,1,1),(1,1,2,1),(2,2,2,2),(3,3,3,3),(5,5,4,4)); F['arbres']=['kill @e[tag=essai]']
    for i in range(7): F['arbres']+=arbre(i+1,V[i],X[i]+.5,.5)
    for i,x in enumerate((-12,-7.5,-3)): F['arbres']+=[poser(d,x,100.3,6,'bouton') for d in o['bouton'][i+1].values()]
    F['branches']=['kill @e[tag=arbre]']+[c for i,b in enumerate(((0,)*4,(5,0,0,0),(0,5,0,0),(0,0,4,0),(0,0,0,4))) for c in arbre(6,b,-10+i*22+.5,.5)]
    for n,l in F.items(): open(f'{D}/data/essai/function/{n}.mcfunction','w').write('\n'.join(l)+'\n')
if __name__=='__main__':
    PACK=sys.argv[1]; import shutil; shutil.rmtree(f'{PACK}/assets',ignore_errors=True); o=tout(); pack(); ecrire(os.path.abspath(sys.argv[2]),o)
    if len(sys.argv)>3: essai(o,sys.argv[3])
    g=lambda a,br:sum(stats[d['modele']][1] for n,d in o['ages'][a].items() if n in ('tronc','coeur') or n in br); print(len(stats),'modèles,',len(teintes),'teintes ; plus gros arbre :',g(7,('zone_5','minerais_5','cultures_4','equipe_4')),'faces ; pack',sum(os.path.getsize(os.path.join(d,f)) for d,_,fs in os.walk(PACK) for f in fs)//1024,'Ko')
