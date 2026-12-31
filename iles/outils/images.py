"""Images de l'Arbre-cœur : python3 iles/outils/images.py
Dessinées par le code, avec les outils communs de la branche « interface » (récupérés dans iles/.cache)."""
import os, sys, random, math, subprocess
ICI=os.path.dirname(os.path.abspath(__file__)); CACHE=ICI+'/../.cache'; SORTIE=ICI+'/../apercus/'
if not os.path.isdir(CACHE+'/outils'):
    os.makedirs(CACHE,exist_ok=True); a=subprocess.run(['git','archive','origin/interface','outils'],cwd=ICI+'/../..',stdout=subprocess.PIPE,check=True).stdout; subprocess.run(['tar','x','-C',CACHE],input=a,check=True)
sys.path.insert(0,CACHE+'/outils')
from fonds import *
import fonds, textes
INK=rgb(P['ink']); ROSES=['#ff9fc0','#ffb4cf','#f788ae','#ffc6da']; TRONC=['#6d4630','#7a5038','#5f3c28']

# ---------- l'arbre : un petit cube = un demi-bloc ----------
TAILLE=(1,2,4,6,9,12,16)                # hauteur en blocs, âges 1 à 7
ZONE,MINE,CULT,EQUI=(-1,1),(1,-1),(1,.25),(.25,1); BRANCHES=('zone','minerais','cultures','equipe')      # direction des quatre branches
def tronc(v,x0,y0,z0,x1,y1,z1,e,rnd):
    """Trait épais de bois entre deux points."""
    n=int(max(abs(x1-x0),abs(y1-y0),abs(z1-z0),1))*2
    for k in range(n+1):
        t=k/n; x,y,z=x0+(x1-x0)*t,y0+(y1-y0)*t,z0+(z1-z0)*t; r=e[0]+(e[1]-e[0])*t; q=int(r+1)
        for a in range(-q,q+1):
            for b in range(-q,q+1):
                if a*a+b*b<=r*r+.3: v.put(round(x+a),round(y),round(z+b),rnd.choice(TRONC))
def dessous(v,x,z,bas):
    l=[y for (a,y,b) in v if a==x and b==z and y>bas]; return min(l) if l else None
def pendre(v,x,z,bas,c,e=True,long=1):
    y=dessous(v,x,z,bas)
    if y is None: return
    for k in range(1,long+1): v.put(x,y-k,z,'#7a4d2a')
    v.put(x,y-long-1,z,c,e)
def part(sep,nom,v,avant):               # range dans sep[nom] les cubes ajoutés depuis « avant »
    if sep is not None: sep.setdefault(nom,Vox()).update({k:c for k,c in v.items() if k not in avant})
    return set(v)
def arbre(age,br=None,fl=None,rnd=None,sep=None):
    """Cerisier magique. br = niveaux des branches (zone, minerais, cultures, équipe), de 0 à 5 ; None = les quatre pareilles."""
    rnd=rnd or random.Random(4); v=Vox(); H=TAILLE[age-1]*2; fl=fl or ROSES
    if age==1:
        v.box(0,1,0,0,2,0,TRONC[1]); v.put(1,2,0,'#8fcf7a'); v.put(0,2,1,'#8fcf7a'); v.put(0,3,0,'#ff9fc0'); part(sep,'tronc',v,()); return v
    if age==2:
        v.box(0,1,0,0,3,0,TRONC[1]); v.ball(0,4,0,1.6,fl,rnd,False,.8); part(sep,'tronc',v,()); return v
    e=(0,0,0,.6,1.1,1.8,2.5,3.3)[age]; T=int(H*.5); R=H*.27; b=br or (3,)*4
    tronc(v,0,1,0,0,T,0,(e+.4,e*.75),rnd)
    if age>3:
        for k in range(8): A=k*.785+.2; q=e*2.1; tronc(v,math.cos(A)*e,2+e*.6,math.sin(A)*e,math.cos(A)*q,1,math.sin(A)*q,(.7,.4),rnd)
    vu=part(sep,'tronc',v,()); v.ball(0,T+R*.9,0,R*1.12,fl,rnd,False,.8); vu=part(sep,'coeur',v,vu)
    for (dx,dz),n,nom in zip((ZONE,MINE,CULT,EQUI),b,BRANCHES):
        L=R*(.7+.12*n); r=R*(.38+.11*n); X,Z,YY=dx*L*.85,dz*L*.85,T+R*(.35+.08*n)
        tronc(v,0,T*.8,0,X,YY,Z,(max(.4,e*.5),.3),rnd); v.ball(round(X),round(YY+r*.35),round(Z),r,fl,rnd,False,.72); vu=part(sep,nom,v,vu)
    return v
def parer(v,age,br,sep=None):
    """Ce que chaque branche porte : îlots (zone), cristaux (minerais), fruits d'or (cultures), une lanterne par membre (équipe)."""
    H=TAILLE[age-1]*2; T=int(H*.5); R=H*.27; bas=T*.55; rnd=random.Random(6)
    def bout(d,n): L=R*(.7+.12*n)*.85; return d[0]*L,d[1]*L,R*(.38+.11*n)
    for d,n,k in zip((ZONE,MINE,CULT,EQUI),br,range(4)):
        if not n: continue
        X,Z,r=bout(d,n); pris=[]; vu=set(v)
        for t in range(300):
            if len(pris)>=n+(k in (1,3)): break
            A,q=rnd.uniform(0,6.28),r*rnd.uniform(.25,.85); x,z=round(X+math.cos(A)*q),round(Z+math.sin(A)*q)
            if any(abs(x-a)+abs(z-c)<4 for a,c in pris) or x+z<X+Z-1: continue
            y=dessous(v,x,z,bas)
            if y is None: continue
            pris.append((x,z)); dy=1+len(pris)%2
            if k==0: y-=5+dy; v.box(x-1,y,z-1,x+1,y,z+1,'#8fcf7a'); v.box(x-1,y-1,z-1,x+1,y-1,z+1,'#a06c54'); v.put(x,y-2,z,'#a88fa8'); v.put(x,y+1,z,'#ff9fc0')
            if k==1: v.box(x,y-3,z,x,y-1,z,('#b58cf0','#8fe0ee','#d9b8ff')[len(pris)%3],True)
            if k==2: pendre(v,x,z,bas,'#ffd45e',True,dy)
            if k==3: pendre(v,x,z,bas,'#ffe9a0',True,dy+1); y2=y-dy-2; v.put(x,y2-1,z,'#ff7f9f')
        part(sep,BRANCHES[k],v,vu)
    return v
def fleur_max(v):                       # âge 7 : lueurs violettes et dorées dans le feuillage
    rnd=random.Random(9)
    for c in [q for q in v if q[1]>18 and (q[0]+1,q[1],q[2]) not in v and rnd.random()<.035]: v.put(*c,rnd.choice(['#d9b8ff','#fff0a0']),True)
    return v
def socle(v,R,seme=5,fleurs=.05):
    rnd=random.Random(seme); s=Vox(); top=ground(s,0,0,0,R,P,rnd,.55)
    for x,z in sorted(top):
        if rnd.random()<fleurs and (x,1,z) not in v: s.put(x,1,z,rnd.choice(ROSES+['#ffffff']))
    s.update(v); return s
def bonhomme(v,x,z,c='#4f8fd0'):         # 1,8 bloc, pour donner l'échelle
    v.box(x,1,z,x,1,z,'#4a4458'); v.box(x,2,z,x,3,z,c); v.put(x,4,z,'#e8b48c'); return v
def bout_de_maison(v):
    for x in range(4,15):
        for z in range(-6,3): v.put(x,1,z,'#d29a5e')
    v.box(5,1,-5,13,7,1,'#fff3e4')
    for x in (5,13):
        for z in (-5,1): v.box(x,1,z,x,7,z,'#7a4d2a')
    for k in range(5): v.box(4,8+k,-6+k,14,8+k,2-k,('#4fa3a8','#62b6b8')[k%2])
    v.box(8,1,1,9,4,1,'#7a4d2a'); v.box(11,4,1,12,5,1,'#fff0a0',True); return v

# ---------- l'esprit : un petit cube = un seizième de bloc ----------
def visage(v,x,y,z,ecart=4,joue='#ff9fc0'):
    for a in (x,x+ecart): v.box(a,y,z,a,y+1,z,'#3a2430')
    v.put(x-1,y-1,z,joue); v.put(x+ecart+1,y-1,z,joue); v.put(x+ecart//2,y-1,z,'#7a3246')
def esprit(k,n):
    """k : bouton, lueur, graine. n : 1 petit, 2 moyen, 3 grand."""
    v=Vox(); rnd=random.Random(3)
    if k=='bouton':                      # bourgeon de cerisier qui s'ouvre
        v.box(1,2,1,7,8,7,'#fff0dc'); v.box(2,1,2,6,1,6,'#ffdcc4'); visage(v,2,5,8)
        for x,z in ((0,4),(8,4),(4,0)): v.box(x,1,z-1,x,4,z+1,'#8fcf7a')
        v.box(2,0,3,3,0,5,'#83c571'); v.box(5,0,3,6,0,5,'#83c571')
        if n==1: v.box(1,9,1,7,10,7,'#ff9fc0'); v.box(2,11,2,6,12,6,'#ffb4cf'); v.box(4,13,4,4,14,4,'#83c571')
        else:
            v.box(1,9,1,7,9,7,'#ff9fc0'); q=2 if n==2 else 4
            for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):
                for t in range(q): X,Z=4+dx*(4+t),4+dz*(4+t); v.box(X-(2 if dz else 0),10+(t+1)//2,Z-(2 if dx else 0),X+(2 if dz else 0),10+(t+1)//2,Z+(2 if dx else 0),ROSES[t%4])
            v.box(3,10,3,5,10,5,'#ffd45e',True)
            if n==3:
                for x,z in ((3,3),(5,5),(5,3)): v.box(x,11,z,x,13,z,'#d9b8ff',True)
    if k=='lueur':                       # goutte de lumière sous un chapeau de pétale
        c=('#fff3c0','#ffe9a8','#fff6d8')
        v.box(1,2,1,7,8,7,c[0],False); v.box(2,1,2,6,1,6,c[1]); v.box(3,0,3,5,0,5,c[1]); v.put(4,-1,4,'#ffd45e',True); visage(v,2,5,8)
        v.box(0,4,3,0,6,5,c[1]); v.box(8,4,3,8,6,5,c[1])
        r=(1,2,3)[n-1]; v.box(1-r,9,1-r,7+r,9,7+r,'#f788ae'); v.box(1,10,1,7,10,7,'#ff9fc0'); v.box(2,11,2,6,11,6,'#ffb4cf'); v.box(4,12,4,4,13,4,'#83c571'); v.box(5,13,4,6,13,4,'#8fcf7a')
        if n>1:
            for x,z in ((1-r,7+r),(7+r,7+r),(7+r,1-r)): v.box(x,7,z,x,8,z,'#ffd45e',True)
        if n==3:
            for x,y,z in ((-3,2,8),(11,5,9),(11,0,3),(-2,-2,4)): v.put(x,y,z,'#d9b8ff',True)
    if k=='graine':                      # graine à deux ailes, elle tournoie
        v.box(1,1,1,7,7,7,'#d29a5e'); v.box(2,0,2,6,0,6,'#b57a45'); v.box(2,8,2,6,8,6,'#a86a3c'); v.box(1,1,8,7,5,8,'#f6dfb8'); visage(v,2,4,9)
        v.box(4,9,4,4,10,4,'#83c571'); L=(5,8,11)[n-1]
        for t in range(L):
            y=7+t//3; e=1 if t in (0,L-1) else 2
            for s in (-1,1): X=(0-t if s<0 else 8+t); v.box(X,y,4-e,X,y,4+e,('#ffc6da','#ffe3ee','#ff9fc0')[t%3] if n<3 or t<L-3 else '#d9b8ff',n==3 and t>=L-3)
        if n>1: v.box(5,10,4,6,10,4,'#8fcf7a'); v.box(2,10,4,3,10,4,'#8fcf7a')
        if n==3: v.box(3,11,3,5,11,5,'#ff9fc0'); v.put(4,12,4,'#ffd45e',True)
    return v
ESPRITS=(('bouton','Bouton','un bourgeon qui s\'ouvre'),('lueur','Lueur','une lumière sous un pétale'),('graine','Pépin','une graine qui vole'))

# ---------- planches ----------
def rendu(v,W,H,mx=9):
    a=render(v,2,ss=2,glow=0); s=min(mx,2*W/a.width,2*H/a.height); return render(v,s,ss=3,glow=0)
class Planche:
    def __init__(s,w,h,titre): s.im=grad(w,h,['#fff8ee','#ffdfd4']); s.w=w; textes.ecrire(s.im,40,62,titre,42,INK,1)
    def t(s,x,y,m,taille=24,c=INK,centre=False): textes.ecrire(s.im,x-(textes.Lettres(taille,True).getlength(m)/2 if centre else 0),y,m,taille,c,1)
    def cadre(s,x,y,w,h,ciel=True,graine=1): panel(s.im,(x,y,w,h),scene(w-4,h-4,P,graine,1.6) if ciel else '#fff8ee',P,rgb(P['edge']),8)
    def modele(s,v,x,y,w,h,mx=9): a=rendu(v,w,h,mx) if not isinstance(v,Image.Image) else v; s.im.alpha_composite(a,(int(x+(w-a.width)/2),int(y+h-a.height)))
    def puce(s,x,y,m,w=None,c='#d9604a',b='#b0403f',taille=22):
        w=w or int(textes.Lettres(taille,True).getlength(m))+32; panel(s.im,(x,y,w,40),grad(w-4,36,[c,b]),P,rgb(P['edge2']),6); s.t(x+w/2,y+28,m,taille,(255,255,255),True)
    def menu(s,titre,morceaux,x,y,n=3):
        im=fini(fonds.menu(K,titre,morceaux),n); im=im.crop((im.width*28//416,0,im.width*388//416,int(im.height*.63))); s.im.alpha_composite(im,(x,y)); return im.width,im.height
    def sauver(s,n): s.im.convert('RGB').save(SORTIE+n,optimize=True); print(n,s.im.size,os.path.getsize(SORTIE+n)//1024,'Ko')

def barre(x,y,w,part,c='#6cbf5f'):
    def f(im,p): panel(im,(x,y,w,16),'#ead0c8',p,INK,2); part and im.paste(Image.new('RGBA',(int((w-4)*part),12),rgb(c)+(255,)),(x+2,y+2))
    return f
def bulle(q,x,y,w,l,taille=22):
    h=22+len(l)*32; panel(q.im,(x,y,w,h),'#ffffff',P,rgb(P['edge']),8); [q.t(x+w/2,y+38+i*32,m,taille,INK,True) for i,m in enumerate(l)]; return h
def planche_etapes():
    q=Planche(1800,900,"L'Arbre-cœur : sept âges, et un petit esprit qui l'habite"); q.cadre(40,95,1720,620,True,5); u=7.6; bas=695
    noms=('Pousse','Tige','Arbrisseau','Jeune arbre','Bel arbre','Grand arbre','Arbre-cœur'); w=(125,130,160,210,265,350,420); jours=('dès le début','jour 1','jour 2','1 semaine','2 semaines','1 mois','7 semaines'); x=70
    q.modele(esprit(CHOIX,1),110,190,170,190,9); bulle(q,300,215,440,('« Bonjour ! Je vis dans l\'arbre.','Enfin... dans la pousse. »'),24)
    for i in range(7):
        a=i+1; n=(0,0,1,2,3,4,5)[i]; v=arbre(a); v=parer(v,a,(n,)*4) if a>2 else v
        if a==7: fleur_max(v)
        R=(4,5,6,8,10,13,15)[i]; v=socle(v,R,7+i,.05 if i else 0); bonhomme(v,R//2-2,R-2) if i else bonhomme(v,2,-3) if i in (0,3,6) else None
        m=render(v,u,ss=3,glow=0); q.im.alpha_composite(m,(int(x+(w[i]-m.width)/2),bas-m.height)); 
        q.t(x+w[i]/2,755,f'{a}. {noms[i]}',textes.tenir(f'{a}. {noms[i]}',24,w[i]-6),INK,True); q.t(x+w[i]/2,790,f'{TAILLE[i]} bloc{"s" if i else ""}',20,rgb('#a8566a'),True); q.t(x+w[i]/2,822,jours[i],19,rgb('#a8566a'),True); x+=w[i]
    q.t(40,872,'Le petit bonhomme bleu donne l\'échelle. Rythme calculé pour une personne qui joue 2 h par jour, jamais mesuré en jeu.',20); q.sauver('1-etapes.png')
def planche_esprit():
    q=Planche(1600,1150,"L'esprit de l'arbre : trois allures à choisir")
    D=(("« J'ai rêvé d'une betterave.",'Tu en aurais une ? »'),('« Tu as pris un raccourci ?','Moi aussi. Je me suis perdu. »'),('« Je suis un pépin.','Mais un gentil. »'))
    for i,(k,n,d) in enumerate(ESPRITS):
        x=40+i*513; q.cadre(x,95,494,760,True,43+i); q.t(x+247,150,n,38,INK,True); q.t(x+247,190,d,22,INK,True)
        q.modele(esprit(k,1),x+97,225,300,270,10)
        for j,(m,W) in enumerate(((2,210),(3,250))): q.modele(esprit(k,m),x+(20 if j==0 else 232),545,W,225,7)
        q.t(x+247,528,'âges 1 à 3',20,INK,True); q.t(x+125,815,'âges 4 à 6',20,INK,True); q.t(x+357,815,'âge 7',20,INK,True)
        bulle(q,x,880,494,D[i],23)
    q.t(40,1025,"Un clic sur lui ouvre le menu de l'arbre. Il dit ce qui ferait plaisir à l'arbre, il remercie, il accueille les visiteurs.",24)
    q.t(40,1062,"Ses bulles se coupent dans les réglages. Il ne fait jamais de reproche si tu t'absentes.",24)
    q.t(40,1099,'Le chef choisit son prénom dans une liste.',24); q.sauver('2-esprit.png')
METIERS=(('Mineur','Fer, or'),('Bûcheron','Bois, pommes'),('Fermier','Pain, verrues'),('Éleveur','Laine, cuir'),('Chasseur','Os, ficelle'),('Pêcheur','Poissons'))
def planche_menu():
    q=Planche(1600,900,"Le menu : l'arbre dessiné, et ses envies"); N=4
    A=(3,2,3,1); a4=fleur_max(parer(arbre(5,A),5,A))
    def dessin(im,p):
        x,y,W,H=slot(2,0,5,4); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,p,9,1),p,rgb(p['edge']),6); paste(im,rendu(socle(a4,9),W-10,H-6,6),x+W/2,y+H/2,(x+4,y+4,W-8,H-8)); paste(im,rendu(esprit(CHOIX,2),30,30,2),x+W-24,y+H-30)
    def br(c,r,n,niv,mx):
        def f(im,p):
            x,y,W,H=slot(c,r,2,2); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),6); text(im,(x+W/2,y+26),n,J(textes.tenir(n,17,W-16),True),INK); text(im,(x+W/2,y+46),f'{niv} sur {mx}',J(15),rgb('#a8566a'))
            for k in range(mx): im.paste(Image.new('RGBA',(8,8),rgb('#6cbf5f' if k<niv else '#dcbdb6')+(255,)),(int(x+W/2-mx*5+k*10),y+54))
        return f
    q.menu('Arbre-cœur',[dessin,br(0,0,'Zone',3,5),br(0,2,'Équipe',1,4),br(7,0,'Minerais',2,5),br(7,2,'Cultures',3,4),bandeau(0,4,5,'Âge 5'),barre(116,224,82,.33),bt(5,4,4,'Ses envies',True),*BAS,('gift',4,5,1,1)],40,85,N)
    q.t(400,735,'1. Clic sur l\'esprit : tout l\'arbre d\'un coup d\'œil',24,INK,True)
    def envie(i,n,s,ok):
        c,r=(i%3)*3,(i//3)*2
        def f(im,p):
            x,y,W,H=slot(c,r,3,2); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,['#eef8e4','#d4ecc4'] if ok==1 else p['card']),p,rgb('#4f9950' if ok==1 else p['edge']),6); text(im,(x+8,y+22),n,J(18,True),INK,None,'ls')
            text(im,(x+8,y+42),'Merci !' if ok==1 else s,J(textes.tenir(s,15,W-18),True),rgb('#2f7a3a') if ok==1 else rgb('#a8566a'),None,'ls'); barre(x+8,y+50,W-16,ok)(im,p)
        return f
    ok=(1,0,.4,0,0,0); q.menu('Ses envies',[envie(i,n,s,ok[i]) for i,(n,s) in enumerate(METIERS)]+[bandeau(0,4,5,'Envies : 1 sur 3'),bt(5,4,4,'4 500 pétales',True),*BAS],840,85,N)
    q.t(1200,735,'2. Trois envies au choix parmi sept suffisent pour grandir',24,INK,True)
    q.t(800,815,'Un bouton « Offrir » par envie, en plusieurs fois et à plusieurs. Les pétales comptent comme une septième envie.',24,INK,True); q.sauver('3-menu.png')
def planche_variantes():
    q=Planche(1600,930,'Trois variantes du même arbre'); base=arbre(6); B=(5,2,4,3)
    v1=socle(arbre(6),13); v2=socle(parer(arbre(6,B),6,B),13); v3=socle(parer(arbre(6),6,(2,2,2,2)),16)
    for x,z in ((-13,4),(-13,9)): v3.box(x,1,z,x,7,z,'#d9604a')
    v3.box(-13,8,2,-13,8,11,'#b0403f'); v3.box(-13,6,4,-13,6,9,'#d9604a')                                        # portique
    for y in range(1,4): v3.box(9-1+y,y,5+y-1,14-y+1,y,11-y,'#b9a0b4')
    v3.box(11,4,8,11,6,8,'#7a4d2a'); v3.box(10,7,7,12,8,9,'#ffd45e',True)                                         # lanterne de pierre
    v3.box(1,1,12,6,1,14,'#6fd0e8')
    for i,(v,n,l) in enumerate(((v1,"1. L'arbre gourmand",('Le plus simple. Tu le nourris, il grandit,','il fait des cadeaux. Les améliorations','restent dans leur menu à part.')),(v2,'2. Les quatre branches',('Chaque amélioration est une branche','qui pousse pour de vrai.','Aucun arbre ne ressemble à un autre.')),(v3,'3. Le jardin de l\'arbre',('Les quatre branches, plus un petit','monument à bâtir à chaque âge','et un chapitre d\'histoire.')))):
        x=40+i*513; q.cadre(x,95,494,560,True,53+i); q.modele(v,x+10,110,474,530,8); q.t(x+247,712,n,32,INK,True)
        for j,m in enumerate(l): q.t(x+247,757+j*34,m,23,INK,True)
    q.puce(645,868,'Ma recommandation : la 2',310,'#4f9950','#2f7a3a',21); q.sauver('4-variantes.png')
def planche_place():
    q=Planche(1600,820,"Sur une île déjà construite, l'arbre n'écrase rien")
    g=socle(bout_de_maison(arbre(3)),17); h=socle(bout_de_maison(arbre(7)),17)
    pt=Vox(arbre(4)); p2=Vox(); [p2.__setitem__((x-9,y,z+6),c) for (x,y,z),c in pt.items()]; m=socle(bout_de_maison(p2),17)
    for i,(v,n,l) in enumerate(((g,"1. L'arbre est planté",('près de la maison,','là où le chef le veut')),(h,'2. Il grandit',('ses fleurs passent par-dessus le toit,','aucun bloc n\'est cassé')),(m,'3. Trop grand ? Au choix',('déplace-le gratuitement,','ou affiche-le en plus petit')))):
        x=40+i*513; q.cadre(x,95,494,540,True,63+i); q.modele(v,x+10,110,474,510,8); q.t(x+247,690,n,30,INK,True); [q.t(x+247,733+j*34,k,23,rgb('#a8566a'),True) for j,k in enumerate(l)]
    q.sauver('5-place.png')
CHOIX='bouton'
if __name__=='__main__':
    os.makedirs(SORTIE,exist_ok=True); T=dict(etapes=planche_etapes,esprit=planche_esprit,menu=planche_menu,variantes=planche_variantes,place=planche_place)
    for n in sys.argv[1:] or T: T[n]()
