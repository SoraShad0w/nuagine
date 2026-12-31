import os, sys; sys.path.insert(0,os.path.join(os.path.dirname(os.path.abspath(__file__)),'../outils'))
from fonds import *

def podium(im,p):
    x,y,W,H=slot(0,0,9,3); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,p,33,1),p,rgb(p['edge']),6)
    for c,r,n,(a,b) in ((4,0,'1',('#ffd45e','#e0a030')),(2,1,'2',('#e6e2ee','#b9b3c8')),(6,1,'3',('#eab088','#c07c50'))):
        x,y,W,H=slot(c,r,1,1); panel(im,(x-6,y-6,W+12,H+12),'#fff8ee',p,rgb(p['edge2']),6); h=(2-r)*36-10
        panel(im,(x-16,y+H+6,W+32,h),grad(W+28,h-4,[a,b]),p,rgb(p['edge2']),4,(255,255,255)); text(im,(x+W/2,y+H+6+h/2+7),n,J(20),(255,255,255),rgb(p['edge2']))

ecrire(__file__,'nuagine_niveaux',{
 'classement':('Classement',[podium,zone(0,3,9,2),bt(2,5,5,'Ma place',True),*BAS]),
 'niveau':('Niveau',[zone(0,0,9,4),bt(0,4,9,'Calculer le niveau',True),*BAS]),
})
