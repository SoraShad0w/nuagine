import os, sys; sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'../outils'))
from fonds import *

ecrire(__file__,'nuagine_quetes',{
 'quetes':('Quêtes',[carte(k*3,0) for k in range(3)]+[etape(2,'Aventure'),zone(0,3,9,2),*BAS]),
},{'mots':(('Du jour','Pierre','Bûches','Récolte','Monstres','Vente','Minerais','Pêche','Élevage','Four'),34,35)})     # noms courts : même ordre que MenuQuetes.java
