import os, sys; ICI=os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0,os.path.join(ICI,'../../outils'))
from fonds import *

def gris(im,p): bt(2,3,5,'Reviens plus tard')(im,{**p,'accent':'#b8a29b','accent2':'#968079','edge2':'#7a655f'})      # bouton éteint : cadeau déjà pris, ou pas encore prêt
k=Pack('nuagine_cadeau')
k.fond('cadeau','Cadeau du jour',[zone(1,1,7,1),bt(2,3,5,'Ouvrir le cadeau',True),*BAS,solde])
k.fond('attente','Cadeau du jour',[zone(1,1,7,1),gris,*BAS,solde])
# flèche au-dessus du jour, à plat : vue de face, elle se lit mieux qu'en volume
FL=['....DDDDDD....','....DLLLLD....','....DGGGGD....','....DGGGGD....','DDDDDGGGGDDDDD','DLGGGGGGGGGGLD','.DGGGGGGGGGGD.','..DGGGGGGGGD..','...DGGGGGGD...','....DGGGGD....','.....DGGD.....','......DD......']
o=Image.new('RGBA',(16,16)); [o.putpixel((x+1,y+3),rgb({'D':'#7a2f3a','G':'#ef6f55','L':'#ffb59a'}[c])+(255,)) for y,l in enumerate(FL) for x,c in enumerate(l) if c!='.']; k.icone('ici',o)
k.ecrire(ICI+'/src/main/resources/pack.zip')
