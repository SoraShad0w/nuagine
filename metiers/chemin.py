"""Page d'un métier : dix récompenses posées sur des îlots, reliées par un pont qui se remplit avec le niveau.
Le chemin part en bas à gauche (niveau 5), monte par l'échelle de droite et finit en haut à gauche (niveau 200).
Dans fonds.py : from chemin import paliers, puis paliers(k) avec k = Pack('nuagine_metiers'). Cela crée un fond par métier : nuagine_metiers:paliers_mineur, etc.
Case de l'étape i : place(i). Pont entre l'étape i et la suivante : pont(i), rempli par Dessin.barre."""
import random
from fonds import *

NIVEAUX=(5,10,25,50,75,100,125,150,175,200)
def place(i): return (2*i,3) if i<5 else (18-2*i,1)          # colonne, ligne
def pont(i):                                                 # x, rangée, largeur ; None = échelle (entre 75 et 100)
    if i==4: return None
    return (23+18*(min(place(i)[0],place(i+1)[0])+1),place(i)[1],18)

# ciel (haut, milieu, bas), herbe, terre, décor
DECORS={
 'mineur':  ('Mineur',  ['#8fa9cf','#c3cfe2','#f0dfd2'],('#aab4c4','#8b96aa'),('#77809a','#626a84'),'pierre'),
 'bucheron':('Bûcheron',['#8cc3ee','#ffd0dc','#ffe9cf'],('#8fcf6a','#6fb455'),('#a8754c','#8a5c3c'),'arbre'),
 'fermier': ('Fermier', ['#86c4f0','#d8ecf0','#ffeab8'],('#c98f58','#a8713f'),('#9a6840','#7e5232'),'ble'),
 'eleveur': ('Éleveur', ['#93d0f0','#dff2e2','#f6f6c8'],('#a4d874','#82be5a'),('#a8754c','#8a5c3c'),'fleur'),
 'chasseur':('Chasseur',['#3b4372','#7a6a98','#f0a88c'],('#6c8f72','#547459'),('#6b5a68','#544654'),'champignon'),
 'pecheur': ('Pêcheur', ['#6fc4ea','#a8e2ea','#e6f7ea'],('#f0dca0','#dcc27e'),('#c9a670','#ab8856'),'roseau'),
 'aventurier':('Aventurier',['#f59db0','#ffc9b0','#ffeec4'],('#e6cfae','#c9ac86'),('#b08a72','#8f6c5a'),'lanterne'),
}
MINI={                                                       # petits décors posés sur l'herbe, à côté de la case
 'pierre':(["..C..",".CWC.","CWCCc",".CCc."],{'C':'#5fc0dc','W':'#d6f6ff','c':'#3a92b4'}),
 'arbre':([".PPP.","PPpPP","PpPPp","..B..","..B.."],{'P':'#ffb3cb','p':'#f58fb0','B':'#7a4d2a'}),
 'ble':(["Y.Y.Y","YyYyY","y.y.y","g.g.g"],{'Y':'#ffd45e','y':'#e2a93a','g':'#8fae4a'}),
 'fleur':([".R.W.","RYRYW",".R.W.",".g.g."],{'R':'#ff7f9f','Y':'#ffe08a','W':'#ffffff','g':'#4f9950'}),
 'champignon':([".RRR.","RWRRW","..T..","..T.."],{'R':'#e2505a','W':'#ffe9dc','T':'#f0dcc8'}),
 'roseau':(["B...B","B.g.B","g.g.g","g.g.g"],{'B':'#8a5a34','g':'#5fae6a'}),
 'lanterne':(["BBB..","B.F..","BFYF.","B.F..","B...."],{'B':'#7a4d2a','F':'#d9923a','Y':'#ffe9a0'}),
}
def rect(d,x,y,w,h,c): d.rectangle([x,y,x+w-1,y+h-1],fill=rgb(c)+(255,))
def mini(d,nom,x,sol):                                       # x = bord gauche, sol = ligne de l'herbe
    l,c=MINI[nom]; y=sol-2*len(l)
    for j,r in enumerate(l):
        for i,q in enumerate(r):
            if q!='.': rect(d,x+2*i,y+2*j,2,2,c[q])
def ilot(im,d,p,x,y,herbe,terre,deco,cote,g):                 # x,y = coin de la case ; l'îlot porte la case
    a,b=x-14,y+34; W=64
    for k in range(13):                                      # terre en pointe
        r=(k*k)//6+(2 if k%3 else 0); rect(d,a+2+r,b+4+2*k,W-4-2*r,2,terre[k%4==3 or g.random()<.25])
    rect(d,a,b-2,W,4,herbe[0]); rect(d,a,b+2,W,4,herbe[1])
    for k in range(0,W-4,8): rect(d,a+k+g.choice((0,2)),b+6,4,2,herbe[1])
    mini(d,deco,a+1 if cote else a+W-11,b-2)
def cadre(im,p,x,y,w,h): b=Image.new('RGBA',(w,h),rgb(p['edge'])+(255,)); m=cut((w,h),6); m.paste(0,(2,2),cut((w-4,h-4),4)); im.paste(b,(x,y),m)
def chemin(cle):
    nom,ciel,herbe,terre,deco=DECORS[cle]
    def f(im0,p):
        im=im0.copy(); g=random.Random(cle); x,y,W,H=slot(0,1,9,4); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,{**p,'sky':ciel,'cloud':'#ffffff'},len(cle),.8),p,rgb(p['edge']),6)
        d=ImageDraw.Draw(im); X,Y,_,_=slot(8,2,1,1)
        for q in (X+8,X+26): rect(d,q,Y-4,4,44,'#8a5a34')                    # échelle
        for q in range(0,44,8): rect(d,X+12,Y-2+q,14,3,'#c98f58')
        for i in range(10):
            c,r=place(i); X,Y,_,_=slot(c,r,1,1); ilot(im,d,p,X,Y,herbe,terre,deco,c==8 or (c>0 and i%2==1),g)
        im0.paste(im.crop((x+4,y+4,x+W-4,y+H-4)),(x+4,y+4)); im=im0; cadre(im,p,x+2,y+2,W-4,H-4)      # rien ne dépasse du cadre
        for i in range(9):
            q=pont(i)
            if q: piste(im,p,q[0]-1,35+18*q[1]+5,q[2]+2)
        for i,n in enumerate(NIVEAUX):
            c,r=place(i); X,Y,_,_=slot(c,r,1,1); fin=n==200
            if fin: panel(im,(X-3,Y-3,42,42),'#ffd45e',p,rgb('#a8661c'),6,rgb('#fff2b8'))
            case(im,p,X,Y,'#fff3c4' if fin else '#fff8ee')
            t=40 if n>99 else 32; panel(im,(X+18-t//2,Y+42,t,22),'#b9741c' if fin else p['ink'],p,rgb('#7a4510' if fin else p['edge2']),4); text(im,(X+18,Y+53),str(n),J(17),(255,255,255),None)
    return f
def tete(im,p):                                              # objet du métier, niveau écrit par le plugin, barre du niveau en cours
    x,y,W,H=slot(0,0,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4); bandeau(1,0,8,'Niveau')(im,p); piste(im,p,112,40,67)
def paliers(k):
    for cle,v in DECORS.items(): k.fond('paliers_'+cle,v[0],[tete,chemin(cle),*BAS])
