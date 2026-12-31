import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../../outils'))
from fonds import *

def derniere(lab):               # sixième ligne, entre Retour et Fermer
    def f(im,p):
        x,y,W,H=slot(1,5,6,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4); text(im,(x+16,y+H/2+7),lab,J(20),rgb(p['ink']),None,'ls')
        x,y,W,H=slot(7,5,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4)
    return f
k=Pack('nuagine_reglages')
# même ordre que NuagineReglages.LIGNES
k.fond('reglages','Réglages',[*[ligne(r,t) for r,t in enumerate(('Tableau de score','Événements','Messages privés','Son des mentions','Arrivées et départs'))],*BAS])
# avec NuagineAmbiance : une ligne de plus
k.fond('complet','Réglages',[*[ligne(r,t) for r,t in enumerate(('Tableau de score','Événements','Messages privés','Son des mentions','Arrivées et départs'))],derniere('Ambiances des îles'),*BAS])
k.ecrire(ICI+'/src/main/resources/pack.zip')
