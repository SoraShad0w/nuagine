"""Les vrais modèles du plugin, dessinés par nos outils (aucune image du jeu) : python3 iles/outils/modeles.py
Écrit apercus/6-modeles.png (tous à la même échelle, avec un joueur) et apercus/7-croissance.gif."""
import importlib.util, os; from PIL import Image
ICI=os.path.dirname(os.path.abspath(__file__)); s=importlib.util.spec_from_file_location('menus',ICI+'/../fonds.py'); M=importlib.util.module_from_spec(s); s.loader.exec_module(M); import dessin
S=ICI+'/../apercus/'; NOMS=('Pousse','Tige','Arbrisseau','Jeune arbre','Bel arbre','Grand arbre','Arbre-cœur'); U=7.
V=[]
for a in range(1,8): e=4 if a<3 else 1; V.append(M.render(M.sur_ile(a,(4,4,6,8,10,13,16)[a-1]*e,e,True),U/e,ss=2,glow=0))
L=[max(m.width,150)+14 for m in V]; W=sum(L)+60; H=max(m.height for m in V)+40
dessin.TEXTES.clear(); im=M.grad(W,H+190,['#fff8ee','#ffdfd4']).convert('RGBA'); im.alpha_composite(M.scene(W-40,H,M.P,5,1.6).convert('RGBA').resize((W-40,H)),(20,80)); dessin.TEXTES.clear()
M.text(im,(26,54),"L'Arbre-cœur : les sept âges, à la même échelle",M.J(36,True),M.INK,None,'ls'); x=30
for k,m in enumerate(V):
    im.alpha_composite(m,(x+(L[k]-m.width)//2,80+H-16-m.height)); c=x+L[k]//2; M.text(im,(c,80+H+36),f'{k+1}. {NOMS[k]}',M.J(23,True),M.INK,None,'ms'); M.text(im,(c,80+H+66),f'{M.A.HAUTEUR[k]} bloc'+'s'*(k>0),M.J(20),M.ROSE,None,'ms'); x+=L[k]
M.text(im,(26,80+H+98),'Le petit personnage bleu a la taille d\'un joueur.',M.J(20),M.ROSE,None,'ls')
dessin.fini(im,2).convert('RGB').save(S+'6-modeles.png',optimize=True)
B=max(m.width for m in V)+20; G=[]
for m in V: f=M.scene(B,H,M.P,9,1).convert('RGBA').resize((B,H)); f.alpha_composite(m,((B-m.width)//2,H-10-m.height)); G.append(f.convert('RGB'))
G[0].save(S+'7-croissance.gif',save_all=True,append_images=G[1:],duration=[800]*6+[2200],loop=0); print(im.size,[os.path.getsize(S+n)//1024 for n in ('6-modeles.png','7-croissance.gif')],'Ko')
