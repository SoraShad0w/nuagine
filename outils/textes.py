"""Écriture nette des textes des menus.

Le jeu réduit les fonds sans les lisser : il garde 1 point sur 3 (échelle 2), 1 sur 2 (échelle 3) ou 2 sur 3 (échelle 4).
On adoucit donc le bord des lettres AVANT, sur 2 points, avec une graisse 600 et un peu d'air entre les lettres."""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
GRAISSE,ESPACE,K=600,1/3,8             # ESPACE : en points de dessin (2 par pixel d'interface)
TAILLES={40:30,20:18}                  # 40 = titre, 20 = bouton

def police(t):
    f=ImageFont.truetype(os.path.dirname(os.path.abspath(__file__))+'/polices/Fredoka.ttf',t); f.set_variation_by_axes([GRAISSE,100]); return f
class Lettres:
    """Police d'un texte : size, getlength."""
    def __init__(s,t,exacte=False): s.size=t if exacte else TAILLES.get(t,t); s.f=police(s.size*8)
    def pas(s,c,suite): return s.f.getlength(c)/8+(ESPACE+(1.3 if c in 'îÎïÏ' and suite in 'lLtf' else 0) if suite else 0)     # l'accent du « î » toucherait la lettre haute suivante
    def getlength(s,t): return sum(s.pas(c,t[i+1:i+2]) for i,c in enumerate(t))
def tenir(t,taille,largeur):
    """Plus grande taille, jusqu'à « taille », qui tient dans la largeur."""
    while Lettres(taille,True).getlength(t)>largeur: taille-=.5
    return taille
def adoucir(a):
    v=np.asarray(a,float); n=2*K
    for axe in (0,1): v=np.apply_along_axis(np.convolve,axe,v,np.ones(n)/n,'same')
    return Image.fromarray(np.clip(v,0,255).astype('uint8')).resize((a.width//K,a.height//K),Image.BOX)
def masque(taille,t,x,y,k):
    """Lettres seules, avec leur coin : k = points d'image par point de dessin."""
    l=Lettres(taille,True); m=6; x0,y0=int(x*k)-m,int((y-taille)*k)-m; W,H=int(l.getlength(t)*k)+2*m+6,int(taille*1.5*k)+2*m
    a=Image.new('L',(W*K,H*K)); d=ImageDraw.Draw(a); f=police(round(taille*k*K)); q=x
    for i,c in enumerate(t): d.text(((q*k-x0)*K,(y*k-y0)*K),c,font=f,fill=255,anchor='ls'); q+=l.pas(c,t[i+1:i+2])
    return adoucir(a),(x0,y0)
def ecrire(im,x,y,t,taille,c,k):
    a,coin=masque(taille,t,x,y,k); im.paste(Image.new('RGBA',a.size,tuple(c)+(255,)),coin,a)
def chiffre(q,w,N,c):                  # nombres blancs posés par le plugin, centrés sur w pixels d'interface
    a=Image.new('L',(w*N*K,10*N*K)); ImageDraw.Draw(a).text((w*N*K/2,8*N*K),c,font=police(56*K),fill=255,anchor='ms'); q.paste(Image.new('RGBA',q.size,(255,)*4),(0,0),adoucir(a))
def mot(t,taille,w,h,base,c,N):        # mot de couleur, à gauche, sur w×h pixels d'interface ; base = ligne d'écriture
    q=Image.new('RGBA',(w*N,h*N),(0,0,0,0)); m,(a,b)=masque(taille,t,0,base*2,N/2); q.paste(Image.new('RGBA',m.size,tuple(c)+(255,)),(a,b),m)
    q.putpixel((w*N-1,0),(255,255,255,1)); return q       # fixe la largeur du caractère
