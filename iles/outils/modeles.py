"""Les vrais modèles du plugin, dessinés par nos outils (aucune image du jeu) : python3 iles/outils/modeles.py
Écrit apercus/6-modeles.png et apercus/7-croissance.gif."""
import importlib.util, os; from PIL import Image
ICI=os.path.dirname(os.path.abspath(__file__)); s=importlib.util.spec_from_file_location('menus',ICI+'/../fonds.py'); M=importlib.util.module_from_spec(s); s.loader.exec_module(M)
S=ICI+'/../apercus/'; NOMS=('Pousse','Tige','Arbrisseau','Jeune arbre','Bel arbre','Grand arbre','Arbre-cœur')
W,H=440,440; im=M.grad(4*W+100,2*(H+70)+100,['#fff8ee','#ffdfd4']).convert('RGBA'); M.text(im,(30,58),"L'Arbre-cœur : les modèles du plugin",M.J(38,True),M.INK,None,'ls'); G=[]
for k in range(7):
    p=M.portrait(k+1,W,H); G.append(p.convert('RGB')); x,y=20+k%4*(W+20),85+k//4*(H+70); im.alpha_composite(p,(x,y)); M.text(im,(x+W//2,y+H+38),f'{k+1}. {NOMS[k]}',M.J(26,True),M.INK,None,'ms')
M.text(im,(20+3*(W+20)+20,85+H+70+200),'Pas tous à la même échelle.',M.J(24),M.ROSE,None,'ls')
import dessin; dessin.fini(im,2).convert('RGB').save(S+'6-modeles.png',optimize=True); G[0].save(S+'7-croissance.gif',save_all=True,append_images=G[1:],duration=[700]*6+[2200],loop=0)
print([os.path.getsize(S+n)//1024 for n in ('6-modeles.png','7-croissance.gif')],'Ko')
