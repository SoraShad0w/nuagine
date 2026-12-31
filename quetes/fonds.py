import os, sys; sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'../outils'))
from fonds import *

ecrire(__file__,'nuagine_quetes',{
 'quetes':('Quêtes',[carte(k*3,0,'Du jour') for k in range(3)]+[bandeau(0,2,9,'Aventure'),zone(0,3,9,2),*BAS]),
})
