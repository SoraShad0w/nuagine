import math, os, random, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../outils'))
from fonds import *

CIELS=dict(cerisier=('#8fbcff','#c4dcff'),lucioles=('#0e0c24','#2c2350'),flocons=('#a9ccf5','#e6f1fc'),aube=('#8b86a8','#e58a52','#ffc46a'))
def carte_ciel(c,r,cle,nom):     # 4×2 cases : petite scène, nom en haut, bandeau sombre en bas pour l'état et le prix. Mêmes places que CARTES dans NuagineAmbiance
    def f(im,p):
        x,y,W,H=slot(c,r,4,2); x+=2; y+=2; W-=4; H-=4; g=grad(W-4,H-4,CIELS[cle]); d=ImageDraw.Draw(g); a=random.Random(cle)
        if cle=='aube': d.ellipse([72,14,94,36],fill=rgb('#fff0a8'))
        if cle=='lucioles': d.ellipse([76,6,88,18],fill=rgb('#f4ecff'))
        sol=rgb('#2f4a3c' if cle=='lucioles' else '#7fae4a'); d.ellipse([84,26,150,56],fill=sol)
        tronc=rgb('#4a2f38'); d.rectangle([114,16,118,30],fill=tronc); feuille=rgb('#7d5f9c' if cle=='lucioles' else '#f3a5c4')
        for q in ([102,6,130,18],[108,2,124,8]): d.rectangle(q,fill=feuille)
        for _ in range({'cerisier':26,'flocons':34,'lucioles':16,'aube':20}[cle]):
            u,v=a.randrange((W-8)//2)*2,a.randrange((H-36)//2)*2; d.rectangle([u,v,u+1,v+1],fill=rgb({'cerisier':'#ff7fae','flocons':'#ffffff','lucioles':'#ffe27a','aube':'#fff0a8'}[cle]))
        b=Image.new('RGBA',(W-4,32),rgb(p['ink'])+(255,)); g.paste(b,(0,H-4-32)); panel(im,(x,y,W,H),g,p,rgb(p['edge']),6)
        tw=int(J(20).getlength(nom))+18; panel(im,(x+4,y+5,tw//2*2,25),p['ink'],p,rgb(p['edge2']),4); text(im,(x+13,y+24),nom,J(20),(255,255,255),None,'ls')
        a,b,A,B=slot(c,r+1,1,1); panel(im,(a+4,b+2,A-8,B-6),'#4d1c30',p,rgb(p['edge2']),2)      # sombre : le niveau demandé y est écrit en blanc par le jeu
    return f

k=Pack('nuagine_ambiance')
k.fond('ambiance','Ambiances',[carte_ciel(0,0,'cerisier','Cerisier'),carte_ciel(5,0,'lucioles','Lucioles'),ligne(2,'Voir les ambiances'),carte_ciel(0,3,'flocons','Flocons'),carte_ciel(5,3,'aube','Aube'),*BAS,solde])
k.ecrire(ICI+'/src/main/resources/pack.zip')
