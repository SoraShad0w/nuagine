"""Menus et pack de NuagineArbre : python3 iles/fonds.py   (APERCU=image.png pour les regarder)
Écrit plugin/src/main/resources/pack.zip et arbre.json (place et taille de chaque pièce)."""
import json, os, random, sys, tempfile; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path[:0]=[ICI+'/../outils',ICI+'/modeles']
from fonds import *
import arbre as A
INK=rgb(P['ink']); ROSE=rgb('#a8566a'); RES=ICI+'/plugin/src/main/resources/'
TEINTES=dict(haut=('#ffd3e2','#ffc6da'),rose=('#ff9fc0','#ffabc8'),bas=('#e884ab','#dd78a2'),bois=('#6d4630','#7a5038','#5f3c28'))
def en_cubes(f,v,rnd,e=1):
    for q,c in f.v.items(): v.put(*q,rnd.choice(TEINTES[c]))
    for a,b,c,l in f.b:
        L=[range(round(a[i]*e),max(round(a[i]*e)+1,round(b[i]*e))) for i in range(3)]
        for x in L[0]:
            for y in L[1]:
                for z in L[2]: v.put(x,y,z,rnd.choice(TEINTES[c]) if c in TEINTES else c,l>9)
def sur_ile(age,R,e,joueur=False):   # le même arbre qu'en jeu, à mi-chemin de ses branches, sur un bout d'île ; e cubes par demi-bloc
    rnd=random.Random(age); v=Vox()
    for x in range(-R,R+1):
        for z in range(-R,R+1):
            d=(x*x+z*z)**.5/R
            if d<=1+rnd.uniform(-.06,.03):
                q=int((1-d)*R*.45)+1; v.put(x,-1,z,rnd.choice(P['grass'])); [v.put(x,-1-k,z,rnd.choice(P['dirt'])) for k in range(1,q+1)]
    en_cubes(A.tronc(age),v,rnd,e)
    if age>1: en_cubes(A.coeur(age),v,rnd,e)
    if age>2: [en_cubes(A.branche(age,b,min(mx,max(1,age-2))),v,rnd) for b,(_,mx) in A.BRANCHES.items()]
    if joueur:                       # deux blocs de haut, à droite de l'arbre
        x=round(R*.55); [v.put(x+a,b,c-x,'#4a4458' if b<e*1.5 else '#4f8fd0' if b<e*3 else '#e8b48c') for a in range(e) for b in range(4*e) for c in range(e)]
    return v
def portrait(age,w,h):
    v=sur_ile(age,(9,11,7,9,10,13,16)[age-1],5 if age<3 else 1)      # les deux plus petits, vus de plus près
    im=scene(w,h,P,9,1).convert('RGBA').resize((w,h)); u=8.
    while True:
        m=render(v,u,ss=2,glow=0)
        if m.width<=w-6 and m.height<=h-4: break
        u*=min((w-7)/m.width,(h-5)/m.height)
    im.alpha_composite(m,((w-m.width)//2,h-2-m.height)); return im
def cadre(im,p): x,y,W,H=slot(2,0,5,4); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,p,9,1),p,rgb(p['edge']),6)
def branche(c,r,nom,mx):             # 2×2 cases ; niveau et barre écrits par le plugin
    def f(im,p):
        x,y,W,H=slot(c,r,2,2); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),6,(255,255,255))
        text(im,(x+W/2,y+22),nom,J(textes.tenir(nom,17,W-14),True),INK); text(im,(x+29,y+38),f'sur {mx}',J(15),ROSE,None,'ls'); piste(im,p,x//2+5,y//2+23,26)
    return f
ENVIES=(('Mineur','Charbon, fer'),('Bûcheron','Bûches'),('Fermier','Blé, pain'),('Éleveur','Laine, cuir'),('Chasseur','Os, ficelle'),('Pêcheur','Poissons'))
def envie(c,r,nom,quoi):             # 3×2 cases ; barre écrite par le plugin
    def f(im,p):
        x,y,W,H=slot(c,r,3,2); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),6,(255,255,255))
        text(im,(x+10,y+21),nom,J(18,True),INK,None,'ls'); text(im,(x+10,y+39),quoi,J(15),ROSE,None,'ls'); piste(im,p,x//2+5,y//2+23,44)
    return f
if __name__=='__main__':
    k=Pack('nuagine_arbre')
    k.fond('arbre','Arbre-cœur',[cadre,branche(0,0,'Zone',5),branche(0,2,'Équipe',4),branche(7,0,'Minerais',5),branche(7,2,'Cultures',4),bandeau(0,4,5,"Âge de l'arbre"),bt(5,4,4,'Ses envies',True),('gear',4,5,1,1),*BAS,solde])
    E=[envie(k%3*3,k//3*2,*q) for k,q in enumerate(ENVIES)]
    k.fond('envies','Ses envies',[*E,bandeau(0,4,5,'Comblées sur 3'),bt(5,4,4,'Des pétales'),*BAS,solde])
    k.fond('grandir','Il est prêt !',[*E,bt(0,4,9,"Faire grandir l'arbre",True),*BAS])
    k.fond('graine','Une graine magique',[cadre,bt(2,4,5,'Planter la graine',True),*BAS])
    k.fond('reglages',"Régler l'arbre",[ligne(0,"Déplacer l'arbre"),ligne(1,'Taille affichée'),ligne(2,"Prénom de l'esprit"),ligne(3,"Voir les bulles de l'esprit"),*BAS])
    k.fond('prenoms','Son prénom',[zone(0,0,9,4),*BAS])
    y=slot(2,0,1,1)[1]//2+2; prov=[]
    for a in range(1,8): k.png(f'{k.ns}textures/font/portrait_{a}.png',portrait(a,172,136)); prov.append({"type":"bitmap","file":f"{k.e}:font/portrait_{a}.png","height":68,"ascent":31-y,"chars":[chr(0xE0FF+a)]})
    k.js(f'{k.ns}font/portraits.json',{"providers":prov})
    with tempfile.TemporaryDirectory() as d:
        A.PACK=d; o=A.tout(); A.pack(); os.remove(d+'/pack.mcmeta'); json.dump(o,open(RES+'arbre.json','w'),separators=(',',':'))
        for b,_,l in os.walk(d+'/assets'):
            for x in l: k.F[os.path.relpath(os.path.join(b,x),d)]=open(os.path.join(b,x),'rb').read()
    print('rayons',o['rayons']); k.ecrire(RES+'pack.zip')
