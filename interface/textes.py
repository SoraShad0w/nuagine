"""Écriture nette des textes des menus.

Le jeu réduit les fonds sans les lisser : il garde 1 point sur 3 (échelle 2), 1 sur 2 (échelle 3) ou 2 sur 3 (échelle 4).
On adoucit donc le bord des lettres AVANT, sur 2 points, avec une graisse 600 et un peu d'air entre les lettres.

Essai sans toucher à outils/ : python3 interface/textes.py <dossier outils> <pack.zip à créer>
"""
import os, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont
ICI = os.path.dirname(os.path.abspath(__file__)); GRAISSE, ESPACE, K = 600, 1/3, 8     # ESPACE : en points de dessin (2 par pixel d'interface)
TAILLES = {40: 34, 20: 18}

def police(t):
    f = ImageFont.truetype(ICI + '/polices/Fredoka.ttf', t); f.set_variation_by_axes([GRAISSE, 100]); return f
class Lettres:
    """Remplace J(taille) : même usage (size, getlength)."""
    def __init__(s, t): s.size = TAILLES.get(t, t); s.f = police(s.size * 8)
    def pas(s, c, suite): return s.f.getlength(c) / 8 + (ESPACE + (1.3 if c in 'îÎïÏ' and suite in 'lLtf' else 0) if suite else 0)     # l'accent du « î » toucherait la lettre haute suivante
    def getlength(s, t): return sum(s.pas(c, t[i+1:i+2]) for i, c in enumerate(t))
def masque(taille, t, x, y, k):
    """Lettres seules, avec leur coin : k = points d'image par point de dessin."""
    l = Lettres.__new__(Lettres); l.size = taille; l.f = police(taille * 8); m = 6
    x0, y0 = int(x*k) - m, int((y - taille)*k) - m; W, H = int(l.getlength(t)*k) + 2*m + 6, int(taille*1.5*k) + 2*m
    a = Image.new('L', (W*K, H*K)); d = ImageDraw.Draw(a); f = police(round(taille*k*K)); q = x
    for i, c in enumerate(t): d.text(((q*k - x0)*K, (y*k - y0)*K), c, font=f, fill=255, anchor='ls'); q += l.pas(c, t[i+1:i+2])
    return adoucir(a), (x0, y0)
def adoucir(a):
    v = np.asarray(a, float); n = 2*K
    for axe in (0, 1): v = np.apply_along_axis(np.convolve, axe, v, np.ones(n)/n, "same")
    return Image.fromarray(np.clip(v, 0, 255).astype('uint8')).resize((a.width//K, a.height//K), Image.BOX)
def ecrire(im, x, y, t, taille, c, k):
    a, coin = masque(taille, t, x, y, k); im.paste(Image.new('RGBA', a.size, tuple(c) + (255,)), coin, a)
def fini(textes, im, n):
    k = n/2; o = im.resize((int(im.width*k), int(im.height*k)), Image.NEAREST)
    for x, y, s, t, c, sh, off in textes:
        if sh: ecrire(o, x + off/2, y + off/2, s, t, sh, k)
        ecrire(o, x, y, s, t, c, k)
    return o
def chiffre(q, w, N, c):             # même réglage pour les nombres posés par le plugin, en blanc
    a = Image.new('L', (w*N*K, 10*N*K)); ImageDraw.Draw(a).text((w*N*K/2, 8*N*K), c, font=police(56*K), fill=255, anchor='ms'); q.paste(Image.new('RGBA', q.size, (255,)*4), (0, 0), adoucir(a))

if __name__ == '__main__':
    outils, sortie = map(os.path.abspath, sys.argv[1:3]); sys.path.insert(0, outils); import dessin
    dessin.J = Lettres; dessin.fini = lambda im, n: fini(dessin.TEXTES, im, n)
    s = open(outils + '/pack.py').read()
    for a, b in (("d.text((w*N/2,8*N),c,font=fch,fill='#ffffff',anchor='ms')", 'chiffre(q,w,N,c)'), ("out=here+'/../plugin/src/main/resources/pack.zip'", f'out={sortie!r}')):
        assert s.count(a) == 1, a; s = s.replace(a, b)
    exec(compile(s, 'pack.py', 'exec'), {'__name__': 'pack', '__file__': outils + '/pack.py', 'chiffre': chiffre})
