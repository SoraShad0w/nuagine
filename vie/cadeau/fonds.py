import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../../outils'))
from fonds import *

def gris(im,p):                  # bouton éteint : cadeau déjà pris, ou pas encore prêt
    x,y,W,H=slot(2,3,5,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,['#8f7d77','#75645f']),p,rgb('#54453f'),4,(190,176,170)); text(im,(x+W/2,y+H/2+7),'Reviens plus tard',J(20),(255,255,255),rgb('#54453f'))
k=Pack('nuagine_cadeau')
k.fond('cadeau','Cadeau du jour',[zone(1,1,7,1),bt(2,3,5,'Ouvrir le cadeau',True),*BAS,solde])
k.fond('attente','Cadeau du jour',[zone(1,1,7,1),gris,*BAS,solde])
# flèche au-dessus du jour, à plat : vue de face, elle se lit mieux qu'en volume
FL=['....DDDDDD....','....DLLLLD....','....DGGGGD....','....DGGGGD....','DDDDDGGGGDDDDD','DLGGGGGGGGGGLD','.DGGGGGGGGGGD.','..DGGGGGGGGD..','...DGGGGGGD...','....DGGGGD....','.....DGGD.....','......DD......']
o=Image.new('RGBA',(16,16)); [o.putpixel((x+1,y+3),rgb({'D':'#7a2f3a','G':'#ef6f55','L':'#ffb59a'}[c])+(255,)) for y,l in enumerate(FL) for x,c in enumerate(l) if c!='.']; k.icone('ici',o)
k.ecrire(ICI+'/src/main/resources/pack.zip')
