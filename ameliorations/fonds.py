import os, sys; sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'../outils'))
from fonds import *

def rang(r,lab):                 # amélioration : objet, nom, barre de 4 cases, bouton
    def f(im,p):
        x,y,W,H=slot(0,r,8,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4); text(im,(x+40,y+H/2+7),lab,J(19),rgb(p['ink']),None,'ls')
        x,y,W,H=slot(8,r,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4)
    return f

ecrire(__file__,'nuagine_ameliorations',{
 'ameliorations':('Améliorer',[rang(k,n) for k,n in enumerate(('Zone','Équipe','Minerais','Cultures'))]+[bandeau(0,4,9,"Niveau de l'île"),*BAS,solde]),
})
