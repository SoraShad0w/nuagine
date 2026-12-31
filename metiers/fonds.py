import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../outils'))
from fonds import *
NOMS=('Mineur','Bûcheron','Fermier','Éleveur','Chasseur','Pêcheur')     # même ordre que Metier.java

def palier(i,n):                 # case de l'objet, et le niveau écrit dessous
    def f(im,p):
        x,y,W,H=slot(i%5*2,1+i//5*2,1,2); panel(im,(x-4,y+2,W+8,H-4),grad(W+4,H-8,p['card']),p,rgb(p['edge']),6,(255,255,255)); panel(im,(x+2,y+5,32,32),'#fff8ee',p,rgb(p['slotb']),2)
        text(im,(x+W/2,y+H-11),str(n),J(18),rgb(p['ink']),None)
    return f
def bande(r,nom=None):           # une rangée : objet, nom, barre
    def f(im,p):
        x,y,W,H=slot(0,r,9,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4,(255,255,255)); panel(im,(x+4,y+4,28,28),'#fff8ee',p,rgb(p['slotb']),2)
        if nom: text(im,(x+42,y+H/2+6),nom,J(18,True),rgb(p['ink']),None,'ls')
        piste(im,p,103,40+18*r,76)
    return f
def cadenas():
    im=Image.new('RGBA',(16,16),(0,0,0,0)); d=ImageDraw.Draw(im)
    d.rectangle((4,1,11,8),outline='#6a5460',width=2); d.rectangle((2,7,13,14),fill='#b9a6ac',outline='#6a5460'); d.rectangle((3,8,12,8),fill='#e6d8d4'); d.rectangle((7,10,8,12),fill='#6a5460')
    return im

k=Pack('nuagine_metiers'); cartes=[carte(i%3*3,i//3*2,n,True,15) for i,n in enumerate(NOMS)]
k.fond('metiers','Métiers',cartes+[bt(0,4,9,'Comment ça marche ?'),*BAS])
k.fond('metiers_aventure','Métiers',cartes+[bande(4,'Aventurier'),bt(1,5,7,'Comment ça marche ?'),*BAS])      # quand le plugin Aventure est là
k.fond('paliers','Paliers',[bande(0)]+[palier(i,n) for i,n in enumerate((5,10,25,50,75,100,125,150,175,200))]+BAS)
k.mots('mots',(*NOMS,'Aventurier'),60,37); k.icone('cadenas',cadenas())
for d,_,l in os.walk(ICI+'/pack'):            # trophées et décors (branche pack), et leurs objets de remplacement (objets.py)
    for n in l: k.F[os.path.relpath(os.path.join(d,n),ICI+'/pack')]=open(os.path.join(d,n),'rb').read()
k.ecrire(os.path.join(ICI,'plugin/src/main/resources/pack.zip'))
