import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../../outils'))
sys.path.insert(0,os.path.join(ICI,'../commun')); import fonds, nets; nets.activer(fonds)      # avant l'import ci-dessous
from fonds import *

k=Pack('nuagine_reglages')
# même ordre que NuagineReglages.LIGNES
k.fond('reglages','Réglages',[*[ligne(r,t) for r,t in enumerate(('Tableau de score','Événements','Messages privés','Son des mentions','Arrivées et départs'))],*BAS])
k.ecrire(ICI+'/src/main/resources/pack.zip')
