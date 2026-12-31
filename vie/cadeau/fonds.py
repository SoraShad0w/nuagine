import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../../outils'))
from fonds import *

k=Pack('nuagine_cadeau')
k.fond('cadeau','Cadeau du jour',[zone(1,1,7,1),bt(2,3,5,'Ouvrir le cadeau',True),*BAS,solde])
k.ecrire(ICI+'/src/main/resources/pack.zip')
