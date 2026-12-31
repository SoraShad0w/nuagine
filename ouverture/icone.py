"""Dessine server-icon.png (64x64), l'icône dans la liste des serveurs. Usage : python3 ouverture/icone.py"""
import os, random, sys
ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,ICI+'/../outils')
from dessin import *
p=TH['nuagine']; r=random.Random(4); v=Vox()
ground(v,0,0,0,5,p,r); tree(v,0,1,0,4,3,p['trunk'],p['leaves'],r)
im=grad(64,64,p['sky'])
for x,y,w,s in ((2,52,26,1),(40,58,26,5),(44,16,16,3)): cloud(im,x,y,w,'#ffffff',235,s,2)
s=next(k/8 for k in range(96,0,-1) if (lambda a:a.width<=60 and a.height<=60)(render(v,k/8)))
a=render(v,s); im.alpha_composite(a,((64-a.width)//2,(64-a.height)//2))
im.convert('RGB').save(ICI+'/server-icon.png',optimize=True)
im.resize((384,384),Image.NEAREST).convert('RGB').save(sys.argv[1]) if len(sys.argv)>1 else None
