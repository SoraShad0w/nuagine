#!/usr/bin/env python3
"""Les cinq personnages du spawn, de la famille de Kitsu. Style choisi par la personne le 31 décembre 2026.
personnages.py <dossier du pack> [planche.png]"""
import sys
from PIL import ImageDraw, ImageFont
from atelier import *
C = dict(rose='#f58fb4', rose2='#d9608f', clair='#ffc3d6', creme='#fff3e4', creme2='#f3dccb', or_='#ffcf57', or2='#e09a2e', nuit='#2c1a2b', brun='#5a2f2b', prune='#6d2d42', prune2='#592236')
CR, W2, O, O2, N, RO, R2 = C['creme'], C['creme2'], C['or_'], C['or2'], C['nuit'], C['rose'], C['rose2']
FL = dict(a=CR, b=C['clair'], c=O)
creme, rose, fonce, dor = grain(CR, W2), grain(RO, '#ee84ab', .12), grain(R2, '#cc5583', .12), bord(O, O2)

# ---------- pièce de monnaie en pétale, commune aux deux ----------
def monnaie(x, y, z):
    m = sur(bord(O, O2), [(PETALE, dict(a='#fff6d6', b=RO, c=R2), .5, .5)], ('south', 'north'))
    return [((x - 3, y - 2.4, z - .6), (x + 3, y + 2.4, z + .6), m), ((x - 2.4, y - 3, z - .55), (x + 2.4, y + 3, z + .55), dor)]

def perso(nom, pieces, clins):     # clins : cube de la tête -> matière aux yeux fermés
    p, v, c = pieces['tete']; pieces['tete~clin'] = (p, v, [(k[0], k[1], clins.get(i, k[2]), *k[3:]) for i, k in enumerate(c)]); return Modele(nom, pieces, 256)
def oeil(i, j, w, x0, y0, l, h, iris, trait='#1d0f1a', clin=False):
    """Couleur d'un point des yeux, ou None. Même œil que le tanuki : grand, sombre, un reflet en haut, l'iris en bas."""
    g = i < w / 2; k = i - x0 if g else i - (w - x0 - l); y = j - y0
    if not (0 <= k < l and 0 <= y < h): return None
    if clin: return rgb(trait) if (y == h // 2 + 1 and 0 < k < l - 1) or (y == h // 2 and k in (0, l - 1)) else None
    if y in (0, h - 1) and k in (0, l - 1): return None
    if y in (1, 2) and (k in (1, 2) if l > 4 else k == 1): return rgb('#ffffff')
    if y == h - 2 and k == l - 2: return mix(rgb(iris), (255, 255, 255), .45)
    return rgb(iris) if y >= h - 3 and 0 < k < l - 1 else rgb(trait)
def griffes(m, c, n=3): return lambda i, j, w, h, f, r: rgb(c) if f == 'south' and j >= h - 2 and i % n == 1 else m(i, j, w, h, f, r)
cuir, cuir2 = grain('#a9683c', '#9a5c33', .15), grain('#6b3b2b', '#5c3124', .12)
fer, blanc = grain('#a9adb8', '#999eaa', .12), grain('#ffffff', '#f3ecec', .12, .08)
prune = grain(C['prune'], C['prune2'], .15)


# ---------- Boutique : le tanuki ----------
P1, P2, M1, M2 = '#a67a56', '#96694a', '#54382f', '#452c27'
poil, masque = grain(P1, P2, .14), grain(M1, M2, .14)
def tete_t(i, j, w, h, f, r, clin=False):      # devant : 26 x 20
    c = poil(i, j, w, h, f, r)
    if f != 'south': return c
    x = min(i, w - 1 - i)
    if 11 <= i <= 14 and j < 7: c = rgb('#c79a70')                                   # raie claire du front
    if j in (4, 5) and 3 + (j == 4) <= x <= 8: c = rgb(CR)                           # sourcils
    if 6 <= j <= 14 and (3 - (j > 8) - (j > 10)) <= x <= (10 if 8 <= j <= 12 else 9): c = masque(i, j, w, h, f, r)
    if j >= 15 and x < 8 or j > 11 and x < 2: c = creme(i, j, w, h, f, r)
    if 7 <= j <= 12 and 5 <= x <= 8 and not (j in (7, 12) and x in (5, 8)):          # yeux
        if clin: return rgb('#fff3e4') if j == 11 and 5 <= x <= 8 or j == 10 and x in (5, 8) else masque(i, j, w, h, f, r)
        c = rgb('#1d0f1a')
        if j >= 10 and x in (6, 7): c = rgb('#a8622f')
        if j in (8, 9) and i in (6, 7, 18, 19): c = rgb('#ffffff')
        if j == 11 and i in (8, 20): c = rgb('#e8b98a')
    if j in (15, 16) and x in (3, 4, 5, 6): c = rgb('#f7a3ba')                       # joues roses
    return c
def museau_t(i, j, w, h, f, r):    # 12 x 8
    if f == 'south' and (j == 5 and i in (3, 5, 6, 8) or j == 4 and i in (2, 9) or j in (3, 4) and i in (5, 6)): return rgb(C['brun'])
    if f == 'south' and j == 6 and i in (5, 6): return rgb('#e5738f')
    return creme(i, j, w, h, f, r)
def oreille_t(i, j, w, h, f, r): return rgb('#f2b3a6') if f == 'south' and 1 < i < w - 2 and j > 1 else masque(i, j, w, h, f, r)
def queue_t(i, j, w, h, f, r): return (masque if (i // 4) % 2 else poil)(i, j, w, h, f, r) if f not in ('east', 'west') else masque(i, j, w, h, f, r)
def pied(i, j, w, h, f, r): return rgb('#f2b3a6') if f == 'south' and j == 1 and i % 3 == 1 else masque(i, j, w, h, f, r)
def tablier(i, j, w, h, f, r):
    c = rose(i, j, w, h, f, r)
    if f == 'south':
        if j >= h - 2: c = rgb(CR) if (i // 2) % 2 or j == h - 2 else rgb(RO)        # volant
        if 4 <= j <= h - 4 and 4 <= i <= w - 5 and (j == 4 or i in (4, w - 5) or j == h - 4): c = rgb(R2)   # grande poche
    return c
def baluchon(i, j, w, h, f, r):    # tissu à fleurs
    c = fonce(i, j, w, h, f, r); u, v = (i + (j // 9) * 5) % 11, j % 9
    if u < 5 and v < 5 and FLEUR[v][u] != '.': c = rgb({'a': '#ffd9e4', 'b': CR, 'c': O}[FLEUR[v][u]])
    return c
def lanterne(i, j, w, h, f, r): return rgb(O2) if j in (0, h - 1) else rgb('#fff0c2') if j % 3 else rgb('#ffd98a')
rouleau = lambda i, j, w, h, f, r: rgb(O2) if j < 2 or f in ('up', 'down') else rgb(CR) if (i + j) % 5 else rgb('#f7c6d4')
vert, tige = grain('#8fc25e', '#7bb04d', .15), bois('#7a4a35', '#5f3628')
feuille = lambda i, j, w, h, f, r: rgb('#c3e08f') if f == 'up' and i in (w // 2, w // 2 - 1) else vert(i, j, w, h, f, r)
def grand(cubes, kx=1.36, ky=1.14, dx=0, dy=0):   # agrandit le sac, pour qu'il dépasse de la tête vu de face
    g = lambda p: (p[0] * kx + dx, 7 + (p[1] - 7) * ky + dy, p[2]); return [(g(c[0]), g(c[1]), *c[2:]) for c in cubes]
TANUKI = perso('boutique', {
 'corps': (None, (0, 5, 0), [
   ((-5.6, 4, -4), (5.6, 14.6, 4), poil), ((-6.6, 4.4, -4.7), (6.6, 11.6, 4.3), poil), ((-5.8, 3.4, -3.8), (5.8, 4.4, 3.8), poil),
   ((-5.2, 3.6, 4.2), (5.2, 11.2, 5.4), tablier), ((-3.6, 11, 3.9), (3.6, 14.4, 4.9), sur(rose, [(PETALE, dict(a=CR, b=C['clair'], c=O), .5, .3)])),
   ((-6.9, 9.4, -5), (6.9, 11, 4.7), fonce),
   ((3.8, 10.6, 3.9), (5.5, 14.9, 5.2), fonce), ((-5.5, 10.6, 3.9), (-3.8, 14.9, 5.2), fonce), ((3.8, 14, -5), (5.5, 15.1, 5.1), fonce), ((-5.5, 14, -5), (-3.8, 15.1, 5.1), fonce),
   ((1.1, 0, -2.6), (5.3, 4.4, 2.4), masque), ((.9, 0, 1.2), (5.5, 2.3, 5), pied), ((-5.3, 0, -2.6), (-1.1, 4.4, 2.4), masque), ((-5.5, 0, 1.2), (-.9, 2.3, 5), pied)]),
 'tete': ('corps', (0, 14.6, 0), [
   ((-6.5, 15, -4.6), (6.5, 25, 5), tete_t), ((-7.4, 16, -3.8), (7.4, 23.4, 4), poil), ((-5.3, 25, -3.7), (5.3, 26.1, 4), poil),
   ((-8.4, 15.4, -1.4), (-6.4, 19.4, 3), creme), ((6.4, 15.4, -1.4), (8.4, 19.4, 3), creme), ((-8.9, 16.4, -.8), (-8.3, 18.4, 2.2), creme), ((8.3, 16.4, -.8), (8.9, 18.4, 2.2), creme),
   ((-3, 15.2, 4.8), (3, 19.2, 7.6), museau_t), ((-1.3, 18, 7.3), (1.3, 19.7, 8.3), bord('#3a222c', N))]),
 'oreille_g': ('tete', (5, 24.6, 0), [((3.2, 24.4, -1.1), (7.2, 28, 1), oreille_t), ((3.8, 28, -.9), (6.6, 28.8, .8), masque)]),
 'oreille_d': ('tete', (-5, 24.6, 0), [((-7.2, 24.4, -1.1), (-3.2, 28, 1), oreille_t), ((-6.6, 28, -.9), (-3.8, 28.8, .8), masque)]),
 'feuille': ('tete', (0, 26.1, .5), [((-2.6, 26.1, -1.6), (2.6, 26.8, 3.4), feuille), ((-1.7, 26.1, 3.4), (1.7, 26.8, 4.8), feuille), ((-.8, 26.1, 4.8), (.8, 26.7, 6), vert), ((-.4, 26.2, -3.2), (.4, 26.7, -1.6), tige)]),
 'queue': ('corps', (-3.5, 5.4, -4), [((-7.5, 3.6, -6.4), (-3, 7.4, -3), poil), ((-12.6, 3, -7.4), (-6.6, 9, -2), queue_t), ((-16.6, 3.6, -6.9), (-12.6, 8.4, -2.6), queue_t), ((-18.4, 4.6, -6), (-16.6, 7.4, -3.4), masque)]),
 'sac': ('corps', (0, 14, -5), grand([
   ((-9.4, 9, -15), (9.4, 24.4, -5), baluchon), ((-8, 7.6, -14), (8, 26, -6), baluchon), ((-10.6, 11, -13.6), (10.6, 22.4, -6.4), baluchon),
   ((-2.4, 25.6, -12), (2.4, 28.4, -8), fonce), ((1.8, 26.4, -11.6), (7.4, 29.4, -8.6), fonce, ('z', 24)), ((-7.4, 26.4, -11.6), (-1.8, 29.4, -8.6), fonce, ('z', -24)),
   ((6.6, 20, -12.6), (9.6, 33, -9.6), rouleau, ('z', -14)), ((3.6, 21, -13.6), (6.2, 32, -11), lambda i, j, w, h, f, r: rgb(O2) if j < 2 else rgb('#ffe3a6') if (i - j) % 4 else rgb('#f2a65a'), ('z', -5)),
   ((-8.4, 22, -11), (-7.4, 33.4, -10), tige, ('z', 14)), ((-11.4, 30, -11.6), (-7.6, 33.4, -8.6), sur(grain('#ffc3d6', '#f7a8c4', .3), [(FLEUR, dict(a=CR, b=RO, c=O), .5, .4)])), ((-13, 27.4, -11), (-10, 30, -8.4), grain('#ffc3d6', '#f58fb4', .3)), ((-8.4, 28, -11.4), (-5.8, 30.4, -8.8), grain('#ffd9e4', '#f7a8c4', .3))])),
 'lanterne': ('sac', (15.2, 17, -9), grand([((10.9, 15.6, -9.3), (11.5, 18, -8.7), tige), ((9.4, 14.8, -10.8), (13, 15.6, -7.2), bord(C['prune'], C['prune2'])), ((8.9, 9.8, -11.3), (13.5, 14.8, -6.7), lanterne), ((9.4, 9, -10.8), (13, 9.8, -7.2), bord(C['prune'], C['prune2']))], 1, 1, 4)),
 'bras_d': ('corps', (-6, 13, 0), [((-8.8, 6, -1.9), (-5.4, 14, 1.9), poil), ((-9.1, 4.2, -2.2), (-5.1, 7, 2.2), masque)]),
 'monnaie': ('bras_d', (-7.1, 4.4, 0), monnaie(-7.1, 1.8, 0)),
 'bras_g': ('corps', (6, 13, 0), [((5.4, 6, -1.9), (8.8, 14, 1.9), poil), ((5.1, 4.2, -2.2), (9.1, 7, 2.2), masque)]),
 'bourse': ('bras_g', (7.1, 5, 0), [((5.9, 3.2, -1.2), (8.3, 4.6, 1.2), dor), ((5, -1, -2.1), (9.2, 3.2, 2.1), sur(grain('#c94f64', '#b84358', .12), [(FLEUR, dict(a=O, b='#fff0b8', c=O2), .5, .5)]))]),
}, {0: lambda *a: tete_t(*a, clin=True)})
POSE_T = {'corps': ((0, 0, 0), (0, 0, 0)), 'tete': ((0, 0, 0), (0, 0, 5)), 'bras_d': ((-.6, .4, .6), (-24, 0, -112)), 'bras_g': ((0, 0, 0), (-38, 0, 14)), 'bourse': ((0, 0, 0), (38, 0, -10)), 'queue': ((0, 0, 0), (0, 0, -16)), 'feuille': ((0, 0, 0), (0, 12, 0)), 'oreille_g': ((0, 0, 0), (0, 0, -8)), 'oreille_d': ((0, 0, 0), (0, 0, 8))}
POSE_T['monnaie'] = ((-3, -1.4, .6), (0, 0, 112))

# ---------- Marché : le chat porte-bonheur ----------
chat, roux, brun = grain('#fff6e8', '#f6e6d2', .12), grain('#f0a04b', '#e5923e', .14), grain('#7a4a35', '#6c3f2d', .14)
veste, bandeau = grain('#f7bd45', '#efb03a', .12), grain('#cf4a5c', '#bd4052', .1)
def tete_c(i, j, w, h, f, r, clin=False):
    c = chat(i, j, w, h, f, r)
    if f in ('south', 'up', 'east') and (i > w * .56 if f == 'south' else i < w * .44 if f == 'east' else i > w * .56) and (f == 'up' or j < 8 + (i * 3 % 5 == 0)): c = roux(i, j, w, h, f, r)     # tache rousse, à sa gauche
    if f in ('south', 'up', 'west') and (i < w * .3 if f != 'west' else i > w * .5) and (f == 'up' or j < 5 + (i % 3 == 0)): c = brun(i, j, w, h, f, r)
    if f != 'south': return c
    x = min(i, w - 1 - i); o = oeil(i, j, w, 4, 7, 5, 6, '#5f9e4e', clin=clin)
    if o: return o
    return rgb('#f9a3b5') if j in (14, 15) and x in (2, 3, 4, 5) else c
def museau_c(i, j, w, h, f, r):    # 10 x 6
    if f == 'south' and (j == 0 and 3 <= i <= 6 or j == 1 and i in (4, 5)): return rgb('#e5738f')
    if f == 'south' and (j in (2, 3) and i in (4, 5) or j == 4 and i in (2, 3, 6, 7)): return rgb(C['brun'])
    return chat(i, j, w, h, f, r)
def veste_c(i, j, w, h, f, r):
    d = abs(i - w / 2 + .5)
    if f == 'south' and d < 5: return rgb(CR) if d > 3 else chat(i, j, w, h, f, r)
    if f == 'north' and abs(d) < 5 and 4 <= j <= 12: c = sur(veste, [(PETALE, dict(a=CR, b='#ffe3a6', c=R2), .5, .3)], ('north',))(i, j, w, h, f, r); return c
    return rgb(CR) if j >= h - 2 and f != 'up' else veste(i, j, w, h, f, r)
def soleil(i, j, w, h, f, r):      # grande pièce portée dans le dos
    if f not in ('south', 'north'): return rgb(O2)
    X, Y = i - w / 2 + .5, j - h / 2 + .5; R = math.hypot(X, Y)
    return rgb('#fff0b8') if 23 < R < 24.6 and math.degrees(math.atan2(Y, X)) % 30 < 15 else rgb(O2) if 20 < R < 21.4 else mix(rgb(O), (255, 255, 255), .12) if (i + j) % 17 < 3 else rgb(O)
oreille = lambda dehors, dedans='#f7b3bd': lambda i, j, w, h, f, r: rgb(dedans) if f == 'south' and 1 < i < w - 2 and j > 0 else dehors(i, j, w, h, f, r)
patte = lambda i, j, w, h, f, r: rgb('#f7a3b5') if f == 'south' and (j < 3 and i % 3 == 1 or 4 <= j <= 6 and abs(i - w / 2 + .5) < 2) else chat(i, j, w, h, f, r)
def pile(x, z, n): return [((x - 1.8 + .25 * (k % 2), k * .9, z - 1.8), (x + 1.8 + .25 * (k % 2), k * .9 + .85, z + 1.8), lambda i, j, w, h, f, r: rgb('#ffe08a') if f == 'up' and 1 < i < w - 2 and 1 < j < h - 2 else rgb(O) if j == 0 or f == 'up' else rgb(O2)) for k in range(n)]
def plateau(x, cont): return [((x - .15, 2.9, 7.6), (x + .15, 9.2, 7.9), dor), ((x - 2.9, 2.2, 5), (x + 2.9, 2.9, 10.6), bord('#e8a93a', '#b87522')), ((x - 2.2, 1.6, 5.7), (x + 2.2, 2.2, 9.9), bord('#c98528', '#a5671d')), *cont]
CHAT = perso('marche', {
 'corps': (None, (0, 5, 0), [
   ((-5.8, 3.4, -4), (5.8, 14.8, 4), chat), ((-6.6, 5, -4.8), (6.6, 14.9, 4.6), veste_c), ((-6.9, 7.6, -5.1), (6.9, 9.9, 4.9), sur(bandeau, [(FLEUR, dict(a=O, b='#fff0b8', c=O2), .5, .5)])),
   ((-4.6, 14.2, -3.6), (4.6, 15.7, 5.2), bandeau), ((-1.7, 11.6, 4.7), (1.7, 14.9, 7.4), lambda i, j, w, h, f, r: rgb(C['brun']) if f == 'south' and (j == h - 3 or j > h - 3 and i in (3, 4)) else rgb('#fff0b8') if (i, j) in ((1, 0), (1, 1)) else rgb(O2) if j == h - 1 else rgb(O)),
   *(p := [((1.2, 0, -2.6), (5.4, 4, 2.4), chat), ((1, 0, 1.4), (5.6, 2.4, 5), griffes(chat, '#f7a3b5'))]), *miroir(p), *pile(-9.6, 4, 5), *pile(-12.6, 1.6, 3), *pile(-7, 7.6, 2)]),
 'tete': ('corps', (0, 15.2, 0), [
   ((-6.6, 15.4, -4.8), (6.6, 25, 5), tete_c), ((-7.5, 16.2, -3.8), (7.5, 22.6, 4), chat), ((-5.4, 25, -3.8), (5.4, 25.9, 4), tete_c), ((-2.5, 16.4, 4.8), (2.5, 19.4, 6.8), museau_c),
   *(p := [((6.9, 18.9, 3.6), (11.4, 19.25, 4), blanc, ('z', 8)), ((6.9, 17.3, 3.6), (11.4, 17.65, 4), blanc, ('z', -8))]), *miroir(p)]),
 'oreille_g': ('tete', (4.6, 25, 0), [((2.2, 24.8, -1.2), (6.9, 27, 1), oreille(roux)), ((3.1, 27, -1), (6.5, 28.9, .8), oreille(roux)), ((4.2, 28.9, -.8), (6, 30.4, .6), roux)]),
 'oreille_d': ('tete', (-4.6, 25, 0), [((-6.9, 24.8, -1.2), (-2.2, 27, 1), oreille(brun)), ((-6.5, 27, -1), (-3.1, 28.9, .8), oreille(brun)), ((-6, 28.9, -.8), (-4.2, 30.4, .6), brun)]),
 'soleil': ('corps', (0, 18, -6), [((-13, 13, -7.4), (13, 23.6, -5.7), soleil), ((-11.2, 9.4, -7.35), (11.2, 27.2, -5.75), soleil), ((-9.2, 7.1, -7.3), (9.2, 29.5, -5.8), soleil), ((-5.3, 5.3, -7.25), (5.3, 31.3, -5.85), soleil)]),
 'queue': ('corps', (4, 5, -4), [((3, 3.6, -9), (6, 6.6, -4), chat), ((5, 3.8, -10.6), (13, 6.8, -7.6), chat), ((11.6, 5.6, -10.7), (14.6, 11, -7.5), chat), ((11.4, 11, -10.9), (14.8, 14.6, -7.3), roux)]),
 'bras_d': ('corps', (-6, 13, 0), [((-9.4, 7.4, -2.5), (-5.2, 14, 2.5), lambda i, j, w, h, f, r: rgb(CR) if j >= h - 2 and f not in ('up', 'down') else veste(i, j, w, h, f, r)), ((-9, 3, -2.1), (-5.4, 8, 2.1), patte)]),
 'bras_g': ('corps', (6, 13, 0), [((5.2, 7.4, -2.5), (9.4, 14, 2.5), lambda i, j, w, h, f, r: rgb(CR) if j >= h - 2 and f not in ('up', 'down') else veste(i, j, w, h, f, r)), ((5.4, 3.4, -2.1), (9, 8, 2.1), chat)]),
 'balance': ('bras_g', (7.2, 4.4, 0), [((6.75, .4, -.45), (7.65, 5.4, .45), dor), ((6.1, 4.6, -1.1), (8.3, 6.2, 1.1), dor), ((.2, -.9, -.6), (14.2, .4, .6), bord(O, O2)), ((5.8, -1.5, -.9), (8.6, .9, .9), bandeau)]),
 'plateau_g': ('balance', (13.4, -.6, 0), [((a[0], a[1] - 9.8, a[2] - 7.75), (b[0], b[1] - 9.8, b[2] - 7.75), m) for a, b, m in plateau(13.4, [((11.8, 2.9, 6.4), (13.6, 4.8, 8.4), grain('#f2734f', '#e0603f', .1)), ((13.4, 2.9, 7.6), (15.2, 4.4, 9.4), grain('#8fc25e', '#7bb04d', .1))])]),
 'plateau_d': ('balance', (1, -.6, 0), [((a[0], a[1] - 9.8, a[2] - 7.75), (b[0], b[1] - 9.8, b[2] - 7.75), m) for a, b, m in plateau(1, [((-.8, 2.9, 6.2), (2.6, 3.8, 9.2), dor), ((-.4, 3.8, 6.6), (2.2, 4.7, 8.8), dor)])]),
}, {0: lambda *a: tete_c(*a, clin=True)})
B = (-92, 0, 30); POSE_C = {'tete': ((0, 0, 0), (0, 0, -5)), 'bras_d': ((-2.4, .4, .8), (-16, 0, -150)), 'bras_g': ((0, 0, 0), B), 'balance': ((0, 0, 0), droit(B, (0, 0, 5))), 'plateau_g': ((0, 0, 0), (0, 0, -5)), 'plateau_d': ((0, 0, 0), (0, 0, -5)), 'oreille_g': ((0, 0, 0), (0, 0, -6)), 'oreille_d': ((0, 0, 0), (0, 0, 6))}

# ---------- Quêtes : la chouette postière ----------
nuit, clair, plume = grain('#3b4f8c', '#33467f', .16), grain('#6a82c2', '#5e76b6', .16), grain('#fff3e4', '#f0dfd0', .14)
def ventre(i, j, w, h, f, r):      # plumes en écailles
    q = (i + 3 * ((j // 5) % 2)) % 6; return rgb('#8fa3d6') if f == 'south' and (j % 5 == 1 and q in (0, 4) or j % 5 == 2 and q in (1, 2, 3)) else plume(i, j, w, h, f, r)
def disque(clin):                  # un côté du visage : 13 x 15
    def m(i, j, w, h, f, r):
        if f == 'south':
            X, Y = abs(i - w / 2 + .5), j - 7
            if clin:
                if Y == 1 and X < 3 or Y == 0 and X == 3: return rgb('#1d0f1a')
            elif X <= 3 and -3 <= Y <= 3 and not (X > 2 and abs(Y) > 2):
                return rgb('#ffffff') if i - (w - 1) // 2 in (-2, -1) and Y in (-2, -1) else rgb('#1d0f1a') if X <= 2 and -2 <= Y <= 2 else rgb('#ffb63d')
        return plume(i, j, w, h, f, r)
    return m
def aile(i, j, w, h, f, r): return clair(i, j, w, h, f, r) if j > h * .4 and (j + (i % 3 == 1)) % 5 == 0 else nuit(i, j, w, h, f, r)
papier = grain('#fdeccb', '#f3dcb2', .12, .04)
def page(i, j, w, h, f, r):
    if f != 'south': return papier(i, j, w, h, f, r)
    if j in (3, 4) and 3 <= i < w - 3: return rgb('#cf4a5c')
    if j in (7, 9, 11, 13) and 2 <= i < w - 2 - (j * 5) % 4: return rgb('#8a6a55')
    if j >= h - 5 and w - 7 <= i < w - 3 and j < h - 1: return rgb('#d9608f')
    return papier(i, j, w, h, f, r)
def lettre(x, y, z, sceau): return [((x - 3.4, y - 2.3, z - .35), (x + 3.4, y + 2.3, z + .35), lambda i, j, w, h, f, r: papier(i, j, w, h, f, r) if f not in ('south', 'north') else rgb(sceau) if abs(i - w / 2 + .5) < 2 and 3 <= j <= 5 else rgb('#d9b98a') if j in (0, h - 1) or i in (0, w - 1) or j == round(min(i, w - 1 - i) * .75) else papier(i, j, w, h, f, r))]
def lunette(x): return [((x - 3.5, 23, 6.1), (x + 3.5, 23.8, 7), dor), ((x - 3.5, 16.8, 6.1), (x + 3.5, 17.6, 7), dor), ((x - 3.9, 17.4, 6.1), (x - 3.1, 23.2, 7), dor), ((x + 3.1, 17.4, 6.1), (x + 3.9, 23.2, 7), dor)]
rouleau2 = lambda ruban: lambda i, j, w, h, f, r: rgb('#d9b98a') if f in ('up', 'down') and (i + j) % 3 == 0 else rgb(ruban) if h > 12 and 5 <= j <= 8 else papier(i, j, w, h, f, r)
CHOUETTE = perso('quetes', {
 'corps': (None, (0, 4, 0), [
   ((-7, 2.4, -5), (7, 15.4, 5), nuit), ((-7.9, 3.6, -4.3), (7.9, 12.6, 4.3), nuit), ((-5.6, 3, 4.6), (5.6, 14.4, 5.7), ventre), ((-4, 3, -7.4), (4, 5, -4.6), aile), ((-3.4, 1.4, -9.4), (3.4, 3.4, -6.4), aile),
   *(p := [((1.2, .9, -1), (4.8, 2.6, 3), plume), ((.9, 0, .6), (5.1, 1.2, 5.4), griffes(grain('#f2a03d', '#e29132'), '#8a5a26'))]), *miroir(p),
   ((-1, 1.6, 5.4), (1, 17.4, 6.3), cuir2, ('z', 42)), ((3, 1.8, 5.3), (9.4, 7.4, 8), lambda i, j, w, h, f, r: rgb(O) if f == 'south' and 4 <= j <= 6 and abs(i - w / 2 + .5) < 1.5 else rgb('#6b3b2b') if f == 'south' and j == 5 else cuir(i, j, w, h, f, r)), ((4, 6.8, 6), (7.8, 9.4, 6.6), papier)]),
 'sac': ('corps', (0, 12, -6), [((-6, 5, -10.4), (6, 17, -4.8), cuir), ((-6.6, 14.6, -11), (6.6, 17.2, -4.6), cuir2), ((4.6, 14, -9.6), (8.4, 31, -5.8), rouleau2('#cf4a5c'), ('z', -22)), ((-8.4, 14, -9.6), (-4.6, 29.6, -5.8), rouleau2('#6a82c2'), ('z', 22)), ((-1.8, 15, -10), (1.8, 33.4, -6.4), rouleau2(O2), ('z', 5))]),
 'tete': ('corps', (0, 15, 0), [
   ((-7.2, 14.8, -4.8), (7.2, 25.4, 5), nuit), ((-7.8, 16, -3.8), (7.8, 23.6, 4), nuit), ((-7, 16.4, 4.8), (-.3, 24, 6), disque(False)), ((.3, 16.4, 4.8), (7, 24, 6), disque(False)),
   ((-1.1, 16, 5.9), (1.1, 19.6, 8), lambda i, j, w, h, f, r: rgb('#d9822b') if j >= h - 2 else rgb('#ffab40')), *lunette(-3.7), *lunette(3.7), ((-.7, 20.4, 6.2), (.7, 21.2, 6.9), dor),
   ((-5.6, 25.4, -4.4), (5.6, 28.4, 4.2), lambda i, j, w, h, f, r: rgb(O) if j in (h - 2, h - 1) and f not in ('up', 'down') else bandeau(i, j, w, h, f, r)), ((-4.8, 25.2, 4.1), (4.8, 26, 7.2), prune), ((-1.6, 26.3, 4.1), (1.6, 29.3, 4.9), sur(bord(O, O2), [(FLEUR, dict(a='#fff0b8', b=CR, c=R2), .5, .5)]))]),
 'aigrette_g': ('tete', (6.4, 24.8, 0), [((5, 24.4, -1.6), (8.4, 27.6, 1.4), nuit), ((6, 27.6, -1.3), (9, 30, 1.1), nuit), ((7.4, 30, -1), (9.4, 31.8, .8), clair)]),
 'aigrette_d': ('tete', (-6.4, 24.8, 0), miroir([((5, 24.4, -1.6), (8.4, 27.6, 1.4), nuit), ((6, 27.6, -1.3), (9, 30, 1.1), nuit), ((7.4, 30, -1), (9.4, 31.8, .8), clair)])),
 'aile_g': ('corps', (7.4, 13.6, 0), a := [((7, 5, -3.6), (9.4, 14.6, 3.6), aile), ((7.1, 2.4, -2.8), (9.2, 5, 2.6), clair)]), 'aile_d': ('corps', (-7.4, 13.6, 0), miroir(a)),
 'plume': ('aile_d', (-8.2, 3.6, 0), [((-8.5, .4, -.3), (-7.9, 16.6, .3), bord('#fff3e4', '#d9b98a')), ((-8.45, -1, -.25), (-7.95, .4, .25), bord(C['brun'], N)), ((-10.6, 6, -.2), (-7.7, 15, .2), rose), ((-8.3, 5, -.15), (-6.2, 14, .15), rose), ((-9.8, 15, -.2), (-7.2, 18, .2), grain('#ffc3d6', '#f7a8c4', .2))]),
 'parchemin': ('aile_g', (8.2, 3.6, 0), [((3.6, -1.6, -.3), (12.8, 9.6, .3), page), ((2.8, 9, -1), (13.6, 10.8, .8), rouleau2(O2)), ((2.8, -3, -1), (13.6, -1.2, .8), rouleau2(O2))]),
 'lettre_1': (None, (-13.6, 27, 1), lettre(-13.6, 27, 1, '#cf4a5c')), 'lettre_2': (None, (13.8, 24, -1), lettre(13.8, 24, -1, '#f58fb4')), 'lettre_3': (None, (11, 34, -3), lettre(11, 34, -3, '#e09a2e')),
}, {2: disque(True), 3: disque(True)})
D, G = (-30, 0, -44), (-58, 0, 30); POSE_Q = {'tete': ((0, 0, 0), (0, 0, 6)), 'aile_d': ((0, 0, 0), D), 'plume': ((0, 0, 0), droit(D, (0, 0, 16))), 'aile_g': ((0, 0, 0), G), 'parchemin': ((2.6, -2.2, 4.4), droit(G, (-12, -10, -4))), 'lettre_1': ((0, 0, 0), (0, 20, 14)), 'lettre_2': ((0, 0, 0), (0, -20, -12)), 'lettre_3': ((0, 0, 0), (0, -10, 10)), 'aigrette_g': ((0, 0, 0), (0, 0, -6)), 'aigrette_d': ((0, 0, 0), (0, 0, 6))}

# ---------- Métiers : l'ours artisan ----------
ours, museau_f = grain('#8f5a35', '#81502e', .16), grain('#e8bd8c', '#dcae7c', .12)
vert2 = grain('#6fa04f', '#639345', .14)
def tete_o(i, j, w, h, f, r, clin=False):   # 28 x 20
    c = ours(i, j, w, h, f, r)
    if f != 'south': return c
    x = min(i, w - 1 - i); o = oeil(i, j, w, 3, 9, 5, 6, '#a8622f', clin=clin)
    return o or (rgb('#6b4022') if j == 7 and 3 <= x <= 7 else rgb('#e88f83') if j in (16, 17) and x in (2, 3, 4, 5) else c)
def museau_o(i, j, w, h, f, r): return rgb(C['brun']) if f == 'south' and (j in (4, 5) and i in (w // 2, w // 2 - 1) or j == 6 and 3 <= min(i, w - 1 - i) <= 5 or j == 5 and min(i, w - 1 - i) == 2) else museau_f(i, j, w, h, f, r)
def tablier_o(i, j, w, h, f, r):
    c = cuir(i, j, w, h, f, r)
    if f == 'south':
        if (i in (1, w - 2) or j == h - 2) and (i + j) % 3: c = rgb('#e8b57c')
        if 3 <= j <= 9 and 7 <= i <= w - 8 and (j in (3, 9) or i in (7, w - 8)): c = rgb('#7d4827')
    return c
verre = lambda i, j, w, h, f, r: rgb('#ffffff') if i + j in (3, 4) else rgb('#a8dbe6') if f == 'south' else rgb(O2)
cuivre = grain('#dd8a4e', '#cf7c42', .12)
def outils_dos():                  # pioche de cuivre et hache croisées
    m = bois('#a86c45', '#8a5538'); pioche = [((-.8, -1, -8.4), (.8, 33, -7), m), ((-2, 29, -8.9), (2, 32.6, -6.5), cuivre), ((-6.4, 29.4, -8.6), (6.4, 32, -6.8), cuivre), ((-9, 27.8, -8.5), (-5.8, 30.8, -6.9), cuivre), ((5.8, 27.8, -8.5), (9, 30.8, -6.9), cuivre), ((-10.4, 25.6, -8.4), (-8.4, 28.6, -7), bord('#f0ab74', '#cf7c42')), ((8.4, 25.6, -8.4), (10.4, 28.6, -7), bord('#f0ab74', '#cf7c42'))]
    hache = [((-.8, -1, -10), (.8, 33, -8.6), m), ((-1.6, 25.6, -10.4), (1.6, 31.4, -8.2), dor), ((1.4, 26, -10.1), (5, 31, -8.5), fer), ((4.6, 24.6, -10), (7, 32.4, -8.6), bord('#d5d8df', '#a9adb8'))]
    return groupe(pioche, (0, 14), 36) + groupe(hache, (0, 14), -34)
OURS = perso('metiers', {
 'corps': (None, (0, 5, 0), [
   ((-7.8, 3.8, -5.2), (7.8, 17, 5.2), ours), ((-8.8, 4.4, -5.8), (8.8, 9, 5.4), cuir2), ((-8.6, 9, -5.7), (8.6, 17.1, 5.5), vert2),
   ((-6.6, 2.8, 5.3), (6.6, 14.6, 6.5), tablier_o), *(p := [((3.6, 14, 5.2), (5.4, 17.6, 6.4), cuir), ((3.6, 17, -5.9), (5.4, 18, 6.2), cuir), ((1.4, 0, -3), (6.8, 4.4, 3), ours), ((1.1, 0, 1.4), (7.1, 2.6, 5.9), griffes(cuir2, '#8a5538'))]), *miroir(p),
   ((-9.2, 7.2, -6.2), (9.2, 9.4, 6.9), cuir2), ((-1.7, 6.6, 6.6), (1.7, 10, 7.5), sur(bord(O, O2), [(FLEUR, dict(a='#fff0b8', b=CR, c=R2), .5, .5)])),
   ((-6.6, 4.6, 6.8), (-3, 8.4, 8.2), cuir), ((-6.2, 7.6, 7), (-5.2, 12.4, 7.9), fer), ((-4.4, 7.8, 7), (-3.4, 11.4, 7.9), bandeau), ((3, 4.6, 6.8), (6.6, 8.4, 8.2), cuir), ((3.5, 7.8, 7.1), (6.1, 12, 7.8), lambda i, j, w, h, f, r: rgb(C['brun']) if j % 2 and i < 2 else rgb(O))]),
 'outils': ('corps', (0, 15, -7), outils_dos()),
 'tete': ('corps', (0, 17, 0), [
   ((-7, 17, -5), (7, 27, 5.4), tete_o), ((-7.9, 17.8, -4), (7.9, 24.6, 4.2), ours), ((-5.8, 27, -4), (5.8, 28, 4.2), ours), ((-3.7, 17.2, 5.2), (3.7, 21.2, 8.4), museau_o), ((-1.6, 20, 8), (1.6, 22, 9.2), bord('#3a222c', N)),
   ((-7.4, 25, -5.4), (7.4, 26.6, 5.8), cuir2), *(p := [((.9, 24.4, 5.6), (6.1, 28.6, 6.9), dor), ((1.6, 25.1, 6.7), (5.4, 27.9, 7.3), verre)]), *miroir(p)]),
 'oreille_g': ('tete', (6, 26.6, 0), a := [((4, 26, -1.6), (8.8, 30.2, 1), oreille(ours, '#e8bd8c')), ((4.8, 30.2, -1.3), (8, 31, .7), ours)]), 'oreille_d': ('tete', (-6, 26.6, 0), miroir(a)),
 'bras_g': ('corps', (8.4, 15.4, 0), a := [((7.6, 8.4, -2.9), (12.4, 16.8, 2.9), lambda i, j, w, h, f, r: rgb('#4f7a37') if j >= h - 2 and f not in ('up', 'down') else vert2(i, j, w, h, f, r)), ((7.9, 3.4, -2.5), (12.1, 9, 2.5), griffes(ours, '#5a3420'))]), 'bras_d': ('corps', (-8.4, 15.4, 0), miroir(a)),
 'marteau': ('bras_d', (-10, 4.6, 0), [((-10.8, -3, -.8), (-9.2, 17, .8), bois('#a86c45', '#8a5538')), ((-11.1, 2.6, -1.1), (-8.9, 6.6, 1.1), cuir2), ((-15.4, 15.6, -3.2), (-4.6, 22, 3.2), fer), ((-16.6, 15, -3.7), (-14, 22.6, 3.7), bord('#c3c7d0', '#8c909c')), ((-6, 15, -3.7), (-3.4, 22.6, 3.7), bord('#c3c7d0', '#8c909c')), ((-11.4, 15.2, -3.6), (-8.6, 22.4, 3.6), dor)]),
}, {0: lambda *a: tete_o(*a, clin=True)})
E_ = (-34, 0, -30); POSE_O = {'tete': ((0, 0, 0), (0, 0, 4)), 'bras_d': ((0, 0, 0), E_), 'marteau': ((0, 0, 0), droit(E_, (0, 0, 14))), 'bras_g': ((.4, 0, .6), (-20, 0, 24)), 'oreille_g': ((0, 0, 0), (0, 0, -6)), 'oreille_d': ((0, 0, 0), (0, 0, 6))}

# ---------- Porte des îles : la grue gardienne ----------
neige, nuee, paille = grain('#ffffff', '#f4eef0', .14, .08), grain('#fdeff4', '#f7dbe5', .2, .16), grain('#e9c57c', '#dcb469', .2)
rouge = grain('#d9485a', '#c93f50', .12)
def tete_g(i, j, w, h, f, r, clin=False):   # 17 x 14
    c = neige(i, j, w, h, f, r)
    if f in ('east', 'west', 'north') and j > h * .55: return prune(i, j, w, h, f, r)
    if f != 'south': return c
    x = min(i, w - 1 - i); o = oeil(i, j, w, 1, 4, 4, 6, '#b8433f', clin=clin)
    return o or (rgb('#d9485a') if j < 3 and x > 3 else rgb('#f9b3c4') if j in (10, 11) and x in (1, 2, 3) else c)
def cape(i, j, w, h, f, r): return nuee(i, j, w, h, f, r) if j > h * .8 - 2 * math.sin(i * .7) else sur(prune, [(PETALE, dict(a=RO, b=C['clair'], c=O), .5, .35)], ('north',))(i, j, w, h, f, r)
aile_b = lambda i, j, w, h, f, r: rgb('#e9dfe6') if j > 3 and (j + (i % 3 == 1)) % 6 == 0 else neige(i, j, w, h, f, r)
nuages = lambda l: [((x - a, y - b, z - c), (x + a, y + b, z + c), nuee) for x, y, z, a, b, c in l]
chapeau = lambda i, j, w, h, f, r: rgb(O2) if f in ('south', 'north', 'east', 'west') else mul(paille(i, j, w, h, f, r), .93 if (i + j) % 4 == 0 else 1)
GRUE = perso('gardien', {
 'corps': (None, (0, 11, 0), [
   *(p := [((1.1, 0, -.8), (2.7, 12, .8), prune), ((.6, 0, -1.8), (3.2, .9, 3.8), prune), ((.9, 5.4, -1), (2.9, 7, 1), dor)]), *miroir(p),
   ((-5.2, 10.4, -6), (5.2, 20.4, 4.4), neige), ((-4.4, 9.4, -4.6), (4.4, 10.6, 3.4), neige), ((-1.9, 8, 4.3), (1.9, 18, 5.1), lambda i, j, w, h, f, r: rgb(O) if j >= h - 2 or i in (0, w - 1) else sur(rouge, [(FLEUR, dict(a=CR, b=C['clair'], c=O), .5, .6)])(i, j, w, h, f, r)),
   ((-3.6, 9, -10.4), (3.6, 14, -5.6), prune), ((-2.8, 6.4, -12.6), (2.8, 11, -8.6), prune)]),
 'cape': ('corps', (0, 20, -4), [((-8.4, 6, -8), (8.4, 20.6, -6.2), cape), *(p := [((7, 7, -7.6), (8.6, 19.6, -1.6), cape)]), *miroir(p), *nuages([(-6.4, 6, -7.4, 3, 1.9, 2.1), (-1, 5.2, -7.6, 3.6, 2.1, 2.4), (5.4, 5.9, -7.3, 3.4, 2, 2.2)])]),
 'col': ('corps', (0, 19, 0), [*nuages([(-6.6, 19.6, -1, 3.2, 2.5, 4), (6.6, 19.6, -1, 3.2, 2.5, 4), (-3.4, 19.4, 4.2, 3.6, 2.2, 2.2), (3.6, 19.2, 4.3, 3.3, 2, 2.1), (0, 20.4, -5.4, 5.6, 2.6, 2.6), (-5.4, 21.6, -3.6, 2.3, 1.6, 2.3), (5.2, 21.5, -3.2, 2.5, 1.7, 2.4)]), ((-1.8, 17.2, 6), (1.8, 20.8, 7), sur(bord(O, O2), [(FLEUR, dict(a='#fff0b8', b=CR, c=R2), .5, .5)]))]),
 'cou': ('corps', (0, 20, 0), [((-2, 20, -2), (2, 29, 2), lambda i, j, w, h, f, r: neige(i, j, w, h, f, r) if f == 'north' or j < 4 else prune(i, j, w, h, f, r))]),
 'tete': ('cou', (0, 28, 0), [((-4.3, 27.6, -3.6), (4.3, 34.8, 4.2), tete_g), ((-4.8, 28.4, -2.6), (4.8, 33, 3), neige), ((-1.2, 28.9, 4.1), (1.2, 31, 9.4), lambda i, j, w, h, f, r: rgb('#c98528') if j >= h - 1 and f != 'up' else rgb('#f2b44c')), ((-.8, 29, 9.3), (.8, 30.4, 11.6), lambda i, j, w, h, f, r: rgb('#8a5a26'))]),
 'chapeau': ('tete', (0, 34.6, 0), [((-9, 33.9, -8.6), (9, 34.9, 9.4), chapeau), ((-7, 34.9, -6.6), (7, 36, 7.4), chapeau), ((-4.9, 36, -4.5), (4.9, 37.2, 5.3), chapeau), ((-2.8, 37.2, -2.4), (2.8, 38.3, 3.2), chapeau), ((-1, 38.3, -.6), (1, 39.6, 1.4), rouge),
   *(p := [((4.6, 26, 1.4), (5.2, 34, 2.2), rouge)]), *miroir(p)]),
 'aile_g': ('corps', (5.6, 18.6, -.6), a := [((5.2, 9.6, -3.8), (7.8, 19.6, 3), aile_b), ((5.3, 5.4, -3.2), (7.6, 9.6, 2.4), prune), ((5.4, 3.4, -2.4), (7.4, 5.4, 1), prune)]), 'aile_d': ('corps', (-5.6, 18.6, -.6), miroir(a)),
 'baton': ('aile_d', (-6.5, 6.4, 0), [((-7.2, -4.4, -.7), (-5.8, 29, .7), bois('#8a4c34', '#6e3a28')), ((-7.5, 4, -1), (-5.5, 7.6, 1), rouge), ((-7.6, 27.6, -1.1), (-5.4, 29.6, 1.1), dor), ((-15.6, 29, -.6), (-5.8, 30.3, .6), bois('#8a4c34', '#6e3a28')), *nuages([(-6.6, 28.6, 0, 2.7, 1.5, 1.8), (-4.8, 29.1, .2, 1.9, 1.2, 2)])]),
 'lanterne': ('baton', (-14, 29.2, 0), [((-14.3, 26.0, -.3), (-13.7, 29.4, .3), dor), ((-16.2, 25.0, -2.2), (-11.8, 26.2, 2.2), prune), ((-16.8, 18.4, -2.8), (-11.2, 25.0, 2.8), sur(lanterne, [(PETALE, dict(a='#d9485a', b='#d9485a', c=O), .5, .5)])), ((-16.2, 17.4, -2.2), (-11.8, 18.4, 2.2), prune), ((-14.6, 14.6, -.6), (-13.4, 17.4, .6), rouge)]),
}, {0: lambda *a: tete_g(*a, clin=True)})
F_ = (-40, 0, -40); POSE_G = {'tete': ((0, 0, 0), (0, 0, 4)), 'aile_d': ((0, 0, 0), F_), 'baton': ((0, 0, 0), droit(F_, (0, 0, 2))), 'lanterne': ((0, 0, 0), (0, 0, -2)), 'aile_g': ((0, 0, 0), (0, 0, 14)), 'cape': ((0, 0, 0), (4, 0, 0))}
TOUS = [('Boutique : le tanuki', TANUKI, POSE_T), ('Marché : le chat porte-bonheur', CHAT, POSE_C), ('Quêtes : la chouette postière', CHOUETTE, POSE_Q), ("Métiers : l'ours artisan", OURS, POSE_O), ('Porte des îles : la grue gardienne', GRUE, POSE_G)]
if __name__ == '__main__':
    for _, m, _ in TOUS: m.ecrire(sys.argv[1]); print(m.nom, len(m.pieces), 'pièces,', sum(len(c) for _, _, c in m.pieces.values()), 'cubes, texture jusqu\'à', m.haut, 'sur', m.T, os.path.getsize(f'{sys.argv[1]}/assets/{NS}/textures/item/{m.nom}.png') // 1024, 'Ko')
    for t, m, p in TOUS:
        b = m.bas(p); assert b > -.6, (t, 'passe sous le sol', b)
    if len(sys.argv) > 2:
        im = Image.new('RGB', (2500, 1720), '#f9c9d6'); d = ImageDraw.Draw(im); fo = ImageFont.truetype(ICI + '/../../outils/fonts/fredoka-bold.ttf', 27)
        for l, (t, m, p) in enumerate(TOUS):
            d.text((l * 500 + 250, 40), t, '#3d2436', fo, 'mm')
            for k, a in enumerate((0, 32, 205)): r = m.rendu(p, 560, a, 8, 11.6); im.paste(r, (l * 500 - 30, k * 555 + 60), r)
        im.save(sys.argv[2])
