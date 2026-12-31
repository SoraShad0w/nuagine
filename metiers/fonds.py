import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../outils'))
from fonds import *
from chemin import paliers
NOMS=('Mineur','Bûcheron','Fermier','Éleveur','Chasseur','Pêcheur')     # même ordre que Metier.java

def bande(r,nom):                # une rangée : objet, nom, niveau écrit par le plugin (Nombre), barre
    def f(im,p):
        x,y,W,H=slot(0,r,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4); bandeau(1,r,8,'')(im,p)
        text(im,(x+48,y+H/2+6),nom,J(18),(255,255,255),None,'ls'); piste(im,p,122,40+18*r,57)
    return f
k=Pack('nuagine_metiers'); cartes=[carte(i%3*3,i//3*2,n,True,15) for i,n in enumerate(NOMS)]
k.fond('metiers','Métiers',cartes+[bt(0,4,9,'Comment ça marche ?'),*BAS])
k.fond('metiers_aventure','Métiers',cartes+[bande(4,'Aventurier'),bt(1,5,7,'Comment ça marche ?'),*BAS])      # quand le plugin Aventure est là
paliers(k)
for d,_,l in os.walk(ICI+'/pack'):            # trophées et décors (branche pack), et leurs objets de remplacement (objets.py)
    for n in l: k.F[os.path.relpath(os.path.join(d,n),ICI+'/pack')]=open(os.path.join(d,n),'rb').read()
k.ecrire(os.path.join(ICI,'plugin/src/main/resources/pack.zip'))
