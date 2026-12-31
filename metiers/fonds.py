import os, sys; sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'../outils'))
from fonds import *

ecrire(__file__,'nuagine_metiers',{
 'metiers':('Métiers',[carte(k%3*3,k//3*2,n,True,15) for k,n in enumerate(('Mineur','Bûcheron','Fermier','Éleveur','Chasseur','Pêcheur'))]+[bt(0,4,9,'Comment ça marche ?'),*BAS]),
})
