import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../outils'))
from fonds import *
from chemin import paliers
NOMS=('Mineur','Bûcheron','Fermier','Éleveur','Chasseur','Pêcheur')     # même ordre que Metier.java

def bande(r,nom=None):           # une rangée : objet, nom, barre
    def f(im,p):
        x,y,W,H=slot(0,r,9,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4,(255,255,255)); panel(im,(x+4,y+4,28,28),'#fff8ee',p,rgb(p['slotb']),2)
        if nom: text(im,(x+42,y+H/2+6),nom,J(18,True),rgb(p['ink']),None,'ls')
        piste(im,p,103,40+18*r,76)
    return f
k=Pack('nuagine_metiers'); cartes=[carte(i%3*3,i//3*2,n,True,15) for i,n in enumerate(NOMS)]
k.fond('metiers','Métiers',cartes+[bt(0,4,9,'Comment ça marche ?'),*BAS])
k.fond('metiers_aventure','Métiers',cartes+[bande(4,'Aventurier'),bt(1,5,7,'Comment ça marche ?'),*BAS])      # quand le plugin Aventure est là
paliers(k)
for d,_,l in os.walk(ICI+'/pack'):            # trophées et décors (branche pack), et leurs objets de remplacement (objets.py)
    for n in l: k.F[os.path.relpath(os.path.join(d,n),ICI+'/pack')]=open(os.path.join(d,n),'rb').read()
k.ecrire(os.path.join(ICI,'plugin/src/main/resources/pack.zip'))
