"""Tout pour dessiner les fonds de menus et fabriquer le pack.zip d'un plugin Nuagine.
Un plugin a son fichier fonds.py : il décrit ses menus et appelle ecrire(). Exemple : metiers/fonds.py."""
import json, io, zipfile, os, sys, random
from dessin import *
import dessin, textes
P=TH['nuagine']; K='nuagine'; N,LIG,COL=6,6,5      # N : points par pixel d'interface

# ---------- nouveaux objets ----------
UP=["....GG....","...GGGG...","..GGGGGG..",".GGGGGGGG.","GGGGGGGGGG","...GGGG...","...GGGG...","...GGGG..."]
LEFT=["...G....","..GG....",".GGGGGGG","GGGGGGGG",".GGGGGGG","..GG....","...G...."]
CROIX=["GG...GG","GGG.GGG",".GGGGG.","..GGG..",".GGGGG.","GGG.GGG","GG...GG"]
CHECK=["........GG",".......GGG","......GGG.","GG...GGG..","GGG.GGG...",".GGGGG....","..GGG.....","...G......"]
PLUS=["...GGG...","...GGG...","...GGG...","GGGGGGGGG","GGGGGGGGG","GGGGGGGGG","...GGG...","...GGG...","...GGG..."]
def plate(rows,c,clair,bord):    # action (retour, page, fermer) : à plat, contour foncé, reflet en haut
    w,h=len(rows[0]),len(rows); im=Image.new('RGBA',(w+2,h+2),(0,0,0,0)); g=lambda x,y:0<=y<h and 0<=x<w and rows[y][x]!='.'
    for y in range(-1,h+1):
        for x in range(-1,w+1):
            if g(x,y): im.putpixel((x+1,y+1),rgb(c if g(x,y-1) else clair)+(255,))
            elif g(x+1,y) or g(x-1,y) or g(x,y+1) or g(x,y-1): im.putpixel((x+1,y+1),rgb(bord)+(255,))
    return im.resize((im.width*2,im.height*2),Image.NEAREST)
def arrow(m=False): return lambda p: plate([r[::-1] for r in LEFT] if m else LEFT,'#f0785a','#ffb08e','#8a3a44')
def maison(p): v=Vox(); house(v,0,0,0,p); return v
def drapeau(p):
    v=Vox(); v.box(-2,0,-2,2,0,2,'#b9a0b4'); v.box(0,1,0,0,13,0,'#7a4d2a')
    for x in range(1,9): v.box(x,8+(x//3)%2,0,x,12+(x//3)%2,0,p['pop'])
    v.put(0,14,0,'#ffd04a'); return v
def porte(p):
    v=Vox(); v.box(0,0,0,7,13,1,'#b9a0b4'); v.box(1,0,0,6,12,1,'#ffe9a0',True); v.box(1,0,2,1,12,7,'#a86a3c'); v.put(1,6,6,'#ffd04a'); return v
def panneau(p):
    v=Vox(); v.box(5,0,1,6,6,1,'#7a4d2a'); v.box(0,6,1,11,12,2,'#d29a5e')
    for y in (8,10): v.box(2,y,3,9-(y==8)*2,y,3,'#7a4d2a')
    return v
def poubelle(p):
    v=Vox(); v.box(0,0,0,7,8,7,'#e2505a'); v.box(-1,9,-1,8,10,8,'#f07880'); v.box(3,11,3,4,11,4,'#ffc9cc')
    for x in (1,3,5): v.box(x,1,8,x,6,8,'#b43640')
    return v
def inter(on):                   # interrupteur à plat
    q=Image.new('RGBA',(32,32),(0,0,0,0)); d=ImageDraw.Draw(q); a,b,c=('#4f9950','#7cc46a','#24602e') if on else ('#d9606a','#f09aa0','#7a2432'); f=lambda r,k:d.rectangle(r,fill=rgb(k)+(255,))
    f([4,8,27,23],c); f([2,10,29,21],c); f([4,10,27,21],a); f([4,10,27,11],b); x=16 if on else 4; f([x,10,x+11,21],'#fff8ee'); f([x,20,x+11,21],'#e2c9bd'); return lambda p:q
def bloc(p):
    v=Vox(); rnd=random.Random(2)
    for x in range(10):
        for y in range(10):
            for z in range(10):
                if max(x,y,z)==9: v.put(x,y,z,rnd.choice(p['grass'] if y>7 or (y==7 and rnd.random()<.5) else p['dirt']))
    return v
def lanterne(p):
    v=Vox(); v.box(1,0,1,7,1,7,'#4a4458'); v.box(2,2,2,6,8,6,'#ffd45e',True); v.box(1,9,1,7,10,7,'#4a4458'); v.box(2,11,2,6,11,6,'#5d566e'); v.box(4,12,4,4,14,4,'#7d7690')
    for x in (1,7):
        for z in (1,7): v.box(x,2,z,x,8,z,'#5d566e')
    return v
POUSSE=["..PP..PP..",".PQQPPQQP.","PQPPQPPQPP","PPQPPPQPPP",".PPPQPPPP.","..PPTPPP..","....TT....","....TT....","...GTTG...","..GGGGGG.."]
BLE=["..J..J..J.",".JYJJYJJYJ",".JYJJYJJYJ",".YJYYJYYJY","..J..J..J.","..V..V..V.","..V.VV..V.","..VV.V.VV.","...VVVVV..","....VVV..."]
GEMME=["..BBBBBB..",".BWWMMMMB.","BWWMMMMMDB","BWMMMMMMDB",".BMMMMMDB.","..BMMMDB..","...BMDB...","....BB...."]
OEUF=["...WWW....","..WWWWW...",".WWPPWWWW.",".WWPPWWWW.","WWWWWWWPPW","WWWWWWWPPW","WWPPWWWWWW",".WPPWWWWS.",".WWWWWWSS.","...SSSS..."]
ICONS.update(bloc=bloc,lanterne=lanterne,pousse=lambda p:sprite(POUSSE,{'P':'#ff9fc0','Q':'#ffc6da','T':'#7a4d2a','G':'#83c571'}),ble=lambda p:sprite(BLE,{'J':'#ffce5a','Y':'#e0a030','V':'#7fae4a'}),
  gemme=lambda p:sprite(GEMME,{'B':'#3f9fc0','W':'#ffffff','M':'#8fe0ee','D':'#5fc0da'},3),oeuf=lambda p:sprite(OEUF,{'W':'#fff3e4','P':'#ff9fc0','S':'#e2c9bd'},4))
LAB.update(bloc='Blocs',pousse='Nature',ble='Cultures',gemme='Minerais',oeuf='Créatures',lanterne='Déco')
ICONS.update(maison=maison,drapeau=drapeau,porte=porte,panneau=panneau,poubelle=poubelle,oui=lambda p:sprite(CHECK,{'G':'#5fbf5a'},3),
  retour=arrow(),prec=arrow(),suiv=arrow(True),plus=lambda p:sprite(PLUS,{'G':'#5fbf5a'},2),on=inter(True),off=inter(False))
LAB.update(maison='Rejoindre',drapeau='Arrivée',porte='Visiteurs',panneau='Droits',poubelle='Effacer',oui='Confirmer',retour='',plus='',prec='',suiv='')

# ---------- morceaux de menus, placés en cases : (c)olonne 0 à 8, (r)angée 0 à 5 ----------
def zone(c,r,w,h):
    def f(im,p):
        x,y,W,H=slot(c,r,w,h); panel(im,(x-4,y-4,W+8,H+8),p['card'][1],p,rgb(p['edge']),6)
        for i in range(w):
            for j in range(h): a,b,A,B=slot(c+i,r+j,1,1); case(im,p,a,b,'#fff8ee')
    return f
def ligne(r,lab):
    def f(im,p):
        x,y,W,H=slot(0,r,8,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4); text(im,(x+16,y+H/2+7),lab,J(20),rgb(p['ink']),None,'ls')
        x,y,W,H=slot(8,r,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4)
    return f
def bt(c,r,w,lab,vert=False):
    def f(im,p):
        x,y,W,H=slot(c,r,w,1); a,b=('#4f9950','#2f7a3a') if vert else ('#d9604a','#b0403f'); bord='#24602e' if vert else p['edge2']
        panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,[a,b]),p,rgb(bord),4,mix(rgb(a),(255,255,255),.55)); text(im,(x+W/2,y+H/2+7),lab,J(20),(255,255,255),rgb(bord))
    return f
def bandeau(c,r,w,lab):          # étiquette à gauche, nombre écrit par le plugin à droite
    def f(im,p):
        x,y,W,H=slot(c,r,w,1); panel(im,(x+2,y+2,W-4,H-4),p['ink'],p,rgb(p['edge2']),4); text(im,(x+14,y+H/2+7),lab,J(20),(255,255,255),None,'ls')
    return f
def vitrine(im,p):               # grand cadre de l'objet choisi, case en (1,1)
    x,y,W,H=slot(0,0,3,4); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,p,21,.7),p,rgb(p['edge']),6)
    x,y,W,H=slot(1,1,1,1); panel(im,(x-10,y-10,W+20,H+20),'#fff8ee',p,rgb(p['edge2']),6)
def solde(im,p): panel(im,(190,288,180,24),p['ink'],p,rgb(p['edge2']),4)
def piste(im,p,x,y,w): panel(im,(x*2,y*2,w*2,14),'#ead0c8',p,rgb(p['ink']),2)      # barre vide, remplie par le plugin (Dessin.barre) ; en pixels d'interface
def carte(c,r,nom=None,niveau=False,taille=18):      # 3×2 cases : objet, nom, « Niv. », barre ; taille : la même pour toutes les cartes d'un menu. Sans nom, le plugin l'écrit (Dessin.mot)
    def f(im,p):
        x,y,W,H=slot(c,r,3,2); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),6,(255,255,255)); panel(im,(x+4,y+4,32,32),'#fff8ee',p,rgb(p['slotb']),2)
        if nom: text(im,(x+39,y+20),nom,J(textes.tenir(nom,taille,W-46),True),rgb(p['ink']),None,'ls')
        if niveau: text(im,(x+39,y+38),'Niv.',J(15),rgb('#a8566a'),None,'ls')
        piste(im,p,x//2+5,y//2+23,44)
    return f
def etape(r,lab):                # bandeau sur toute la largeur, avec une barre à droite
    def f(im,p): bandeau(0,r,9,lab)(im,p); piste(im,p,95,40+18*r,84)
    return f
BAS=[('retour',0,5,1,1),('cross',8,5,1,1)]
def heros(c,r,w,h):
    def f(im,p):
        x,y,W,H=slot(c,r,w,h); x+=2;y+=2;W-=4;H-=4
        panel(im,(x,y,W,H),scene(W-4,H-4,p,9,1.1),p,rgb(p['edge']),6); paste(im,fit(island(p),p,W,H*1.25),x+W/2,y+H/2+16,(x+2,y+2,W-4,H-4))
    return f
ARC=['....RRRRR....','..RRJJJJJRR..','.RJJVVVVVJJR.','.RJVBBBBBVJR.','RJVBB...BBVJR','RJVB.....BVJR','WWVB.....BVWW','WWWWW...WWWWW','WWWWW...WWWWW']
ICONS['ambiance']=lambda p:sprite(ARC,{'R':'#f0785a','J':'#ffd45e','V':'#8fcf7a','B':'#7fb4ee','W':'#ffffff'},3); LAB['ambiance']='Ambiance'
ICONS['haut']=lambda p:sprite(UP,{'G':'#5fbf5a'},3); LAB['haut']='Améliorer'
ICONS['cross_grand']=ICONS['cross']; ICONS['cross']=lambda p:plate(CROIX,'#e2505a','#ff9a9a','#7a2432'); LAB['cross_grand']='Annuler'

# ---------- fabrication ----------
class Pack:
    """Fichiers d'un pack. espace = nom réservé à ce plugin (« nuagine_metiers ») : deux plugins ne se marchent jamais dessus."""
    def __init__(s,espace): s.e=espace; s.F={}; s.apercus={}; s.vues={}; s.ns=f'assets/{espace}/'
    def png(s,chemin,im): b=io.BytesIO(); im.save(b,'PNG',optimize=True); s.F[chemin]=b.getvalue()
    def js(s,chemin,o): s.F[chemin]=json.dumps(o,ensure_ascii=False,separators=(',',':')).encode()
    def unique(s,n,im):
        """Une image déjà présente (bords, inventaire) ne sert qu'une fois : renvoie son nom."""
        k=(im.size,im.tobytes())
        if k not in s.vues: s.vues[k]=n; s.png(f'{s.ns}textures/font/{n}.png',im)
        return s.vues[k]
    def fond(s,m,titre,cartes):
        """Un fond = une police du même nom : 6 lignes de 5 tuiles de 42×40 pixels d'interface (256 points au plus par tuile)."""
        prov=[{"type":"space","advances":{"\uE000":-24,"\uE001":-208,"\uE002":-1}}]; hd=fini(menu(K,titre,cartes),N); s.apercus[m]=hd
        for i in range(LIG*COL):
            l,k=divmod(i,COL); x,y=k*42*N,l*40*N; q=hd.crop((x,y,min(x+42*N,hd.width),y+40*N)); z=(q.width-1,q.height//2)
            if not q.getpixel(z)[3]: q.putpixel(z,(255,255,255,1))      # fixe la largeur du caractère
            n=s.unique(f'{m}_{i}',q); prov.append({"type":"bitmap","file":f"{s.e}:font/{n}.png","height":40,"ascent":31-40*l,"chars":[chr(0xE100+i)]})
        s.js(f'{s.ns}font/{m}.json',{"providers":prov})
    def mots(s,nom,l,largeur,hauteur,taille=18):
        """Mots foncés que le plugin pose sur une carte de la rangée 0 : police « espace:nom », un caractère par mot depuis U+E100 (Dessin.mot)."""
        prov=[]; taille=min(textes.tenir(t,taille,largeur*2-6) for t in l)
        for i,t in enumerate(l):
            s.png(f'{s.ns}textures/font/{nom}_{i}.png',textes.mot(t,taille,largeur,13,10,rgb(P['ink']),N)); prov.append({"type":"bitmap","file":f"{s.e}:font/{nom}_{i}.png","height":13,"ascent":31-hauteur,"chars":[chr(0xE100+i)]})
        s.js(f'{s.ns}font/{nom}.json',{"providers":prov})
    def icone(s,n,im,deborde=False,**plus):      # deborde : l'icône peut dépasser de sa case
        s.png(f'{s.ns}textures/item/{n}.png',im); s.js(f'{s.ns}models/item/{n}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{s.e}:item/{n}"},**plus}); s.js(f'{s.ns}items/{n}.json',{"model":{"type":"minecraft:model","model":f"{s.e}:item/{n}"},**({"oversized_in_gui":True} if deborde else {})})
    def ecrire(s,sortie):
        with zipfile.ZipFile(sortie,'w',zipfile.ZIP_DEFLATED) as z:
            for n in sorted(s.F): z.writestr(zipfile.ZipInfo(n,(2026,1,1,0,0,0)),s.F[n],zipfile.ZIP_DEFLATED)
        print(s.e,os.path.getsize(sortie)//1024,'Ko')
        if os.environ.get('APERCU'):                # planche de tous les fonds, à regarder avant de publier
            o=Image.new('RGB',(416*min(4,len(s.apercus)),480*((len(s.apercus)+3)//4)),'#444')
            for i,im in enumerate(q.resize((416,480),Image.LANCZOS) for q in s.apercus.values()): o.paste(im,(416*(i%4),480*(i//4)),im)
            o.save(os.environ['APERCU'])
def ecrire(fichier,espace,menus,mots={}):
    """menus = {nom : (titre, [morceaux])}, mots = {police : (liste, largeur, hauteur)}. Écrit plugin/src/main/resources/pack.zip à côté de fonds.py."""
    k=Pack(espace)
    for m,(t,c) in menus.items(): k.fond(m,t,c)
    for m,q in mots.items(): k.mots(m,*q)
    k.ecrire(os.path.join(os.path.dirname(os.path.abspath(fichier)),'plugin/src/main/resources/pack.zip'))
