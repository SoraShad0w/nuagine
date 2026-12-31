import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../../outils'))
sys.path.insert(0,os.path.join(ICI,'../commun')); import fonds, nets; nets.activer(fonds)      # avant l'import ci-dessous
from fonds import *

def gris(im,p): bt(2,3,5,'Reviens plus tard')(im,{**p,'accent':'#b8a29b','accent2':'#968079','edge2':'#7a655f'})      # bouton éteint : cadeau déjà pris, ou pas encore prêt
k=Pack('nuagine_cadeau')
k.fond('cadeau','Cadeau du jour',[zone(1,1,7,1),bt(2,3,5,'Ouvrir le cadeau',True),*BAS,solde])
k.fond('attente','Cadeau du jour',[zone(1,1,7,1),gris,*BAS,solde])
k.ecrire(ICI+'/src/main/resources/pack.zip')
