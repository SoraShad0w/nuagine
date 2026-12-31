#!/usr/bin/env python3
"""Personnage de la boutique, en deux styles à choisir : tanuki (piste A) et marchande (piste B).
boutique.py <dossier du pack> [planche.png]"""
import sys
from atelier import *
C = dict(rose='#f58fb4', rose2='#d9608f', clair='#ffc3d6', creme='#fff3e4', creme2='#f3dccb', or_='#ffcf57', or2='#e09a2e', nuit='#2c1a2b', brun='#5a2f2b', prune='#5e2f4a', prune2='#47223a')
CR, W2, O, O2, N, RO, R2 = C['creme'], C['creme2'], C['or_'], C['or2'], C['nuit'], C['rose'], C['rose2']
FL = dict(a=CR, b=C['clair'], c=O)
creme, rose, fonce, dor = grain(CR, W2), grain(RO, '#ee84ab', .12), grain(R2, '#cc5583', .12), bord(O, O2)

# ---------- pièce de monnaie en pétale, commune aux deux ----------
def monnaie(x, y, z):
    m = sur(bord(O, O2), [(PETALE, dict(a='#fff6d6', b=RO, c=R2), .5, .5)], ('south', 'north'))
    return [((x - 3, y - 2.4, z - .6), (x + 3, y + 2.4, z + .6), m), ((x - 2.4, y - 3, z - .55), (x + 2.4, y + 3, z + .55), dor)]

# ---------- A : le tanuki ----------
P1, P2, M1, M2 = '#a67a56', '#96694a', '#54382f', '#452c27'
poil, masque = grain(P1, P2, .14), grain(M1, M2, .14)
def tete_t(i, j, w, h, f, r):      # devant : 26 x 20
    c = poil(i, j, w, h, f, r)
    if f != 'south': return c
    x = min(i, w - 1 - i)
    if 11 <= i <= 14 and j < 7: c = rgb('#c79a70')                                   # raie claire du front
    if j in (4, 5) and 3 + (j == 4) <= x <= 8: c = rgb(CR)                           # sourcils
    if 6 <= j <= 14 and (3 - (j > 8) - (j > 10)) <= x <= (10 if 8 <= j <= 12 else 9): c = masque(i, j, w, h, f, r)
    if j >= 15 and x < 8 or j > 11 and x < 2: c = creme(i, j, w, h, f, r)
    if 7 <= j <= 12 and 5 <= x <= 8 and not (j in (7, 12) and x in (5, 8)):          # yeux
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
TANUKI = Modele('boutique_a', {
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
}, 256)
POSE_T = {'corps': ((0, 0, 0), (0, 0, 0)), 'tete': ((0, 0, 0), (0, 0, 5)), 'bras_d': ((-.6, .4, .6), (-24, 0, -112)), 'bras_g': ((0, 0, 0), (-38, 0, 14)), 'bourse': ((0, 0, 0), (38, 0, -10)), 'queue': ((0, 0, 0), (0, 0, -16)), 'feuille': ((0, 0, 0), (0, 12, 0)), 'oreille_g': ((0, 0, 0), (0, 0, -8)), 'oreille_d': ((0, 0, 0), (0, 0, 8))}
POSE_T['monnaie'] = ((-3, -1.4, .6), (0, 0, 112))

# ---------- B : la marchande ----------
H1, H2 = '#7a463a', '#653629'
peau, chev = grain('#ffdcc4', '#fbd0b6', .08, .06), grain(H1, H2, .22, .16)
def visage(i, j, w, h, f, r):      # 22 x 20
    c = peau(i, j, w, h, f, r)
    if f != 'south': return c
    x = min(i, w - 1 - i)
    if j == 6 and 4 <= x <= 7: c = rgb(H2)                                            # sourcils
    if 8 <= j <= 14 and 4 <= x <= 7:                                                  # yeux
        c = rgb('#ffffff') if x == 4 and j > 9 else rgb('#7a3d2a') if j > 11 else rgb('#3a1d25')
        if j == 8 or (j == 9 and x == 4): c = rgb('#3a1d25')
        if j in (13, 14) and x in (5, 6): c = rgb('#c9783f')
        if j in (9, 10) and i in (6, 16): c = rgb('#ffffff')
        if j == 14 and x in (4, 7): c = peau(i, j, w, h, f, r)
    if j in (15, 16) and 2 <= x <= 5: c = rgb('#ffa9b4')
    if j == 16 and x == 9 or j == 17 and x == 10: c = rgb('#b8504f')
    return c
def kimono(i, j, w, h, f, r):
    c = rose(i, j, w, h, f, r)
    if f == 'south':
        d = i - w / 2 + .5
        if j < 9 and abs(abs(d) - (8 - j) * .55) < 1.3: c = rgb(CR)
        elif j < 9 and abs(d) < (8 - j) * .55: c = peau(i, j, w, h, f, r)
    if f in ('north', 'east', 'west') and (i + 3 * (j // 6)) % 9 == 4 and j % 6 == 3: c = rgb(CR)
    return c
def manche(i, j, w, h, f, r):
    c = rose(i, j, w, h, f, r); u, v = (i + (j // 7) * 4) % 9, (j + 1) % 7
    if u < 5 and v < 5 and FLEUR[v][u] != '.': c = rgb({'a': '#ffd9e4', 'b': CR, 'c': O}[FLEUR[v][u]])
    return c
ourlet = lambda i, j, w, h, f, r: rgb(CR) if j >= h - 2 and f not in ('up', 'down') else manche(i, j, w, h, f, r)
pantalon = grain(C['prune'], C['prune2'], .2)
B1, B2, B3 = bois('#b9794f', '#96593a'), bois('#8a5038', '#6b3b2b'), bois('#d9a06b', '#bd8152')
def tiroirs(i, j, w, h, f, r):
    if j % 9 in (0, 8) or i % 12 in (0, 11): return rgb('#6b3b2b')
    if j % 9 in (4, 5) and i % 12 in (5, 6): return rgb(O)
    return B3(i, j, w, h, f, r)
tuile = lambda i, j, w, h, f, r: rgb('#47223a') if (i % 5 == 4 or j == h - 1) else rgb('#74405e') if i % 5 == 1 else rgb(C['prune'])
def lan(x, y, z): return [((x - .3, y + 5, z - .3), (x + .3, y + 8, z + .3), B2), ((x - 1.7, y + 4.4, z - 1.7), (x + 1.7, y + 5.2, z + 1.7), bord(C['prune'], C['prune2'])), ((x - 2.2, y, z - 2.2), (x + 2.2, y + 4.4, z + 2.2), lanterne), ((x - 1.7, y - .7, z - 1.7), (x + 1.7, y, z + 1.7), bord(C['prune'], C['prune2']))]
MARCHANDE = Modele('boutique_b', {
 'corps': (None, (0, 6, 0), [
   ((-4.3, 2.4, -2.8), (-.2, 7.6, 2.6), pantalon), ((.2, 2.4, -2.8), (4.3, 7.6, 2.6), pantalon),
   ((-3.8, .9, -2.2), (-.8, 2.6, 2.4), creme), ((.8, .9, -2.2), (3.8, 2.6, 2.4), creme), ((-4.1, 0, -2.8), (-.5, .9, 3.4), B1), ((.5, 0, -2.8), (4.1, .9, 3.4), B1), ((-3.6, 1.1, 1.9), (-1, 2.1, 2.9), fonce), ((1, 1.1, 1.9), (3.6, 2.1, 2.9), fonce),
   ((-4.5, 8.6, -3), (4.5, 17, 3), kimono), ((-5.2, 5.4, -3.6), (5.2, 9.4, 3.5), ourlet), ((-4.9, 9, -3.5), (4.9, 11.8, 3.4), sur(bord(O, O2), [(FLEUR, dict(a=CR, b=RO, c=R2), .5, .4)])),
   ((-3.6, 3.2, 3.3), (3.6, 9.2, 4), sur(lambda i, j, w, h, f, r: rgb(RO) if j >= h - 2 and (i // 2) % 2 else creme(i, j, w, h, f, r), [(PETALE, dict(a=RO, b=C['clair'], c=O), .5, .35)])),
   ((3.2, 11.4, 2.6), (4.4, 16.8, 3.7), B2), ((-4.4, 11.4, 2.6), (-3.2, 16.8, 3.7), B2)]),
 'tete': ('corps', (0, 17, 0), [
   ((-5.5, 17, -5), (5.5, 27, 5), visage), ((-6.1, 25.4, -5.7), (6.1, 28.2, 5.2), chev), ((-5, 28.2, -4.8), (5, 29, 4.2), chev), ((-6.1, 16.8, -5.8), (6.1, 25.6, -1.6), chev),
   ((5.1, 18.4, -1.8), (6.2, 25.6, 3), chev), ((-6.2, 18.4, -1.8), (-5.1, 25.6, 3), chev), ((5, 16.6, 3), (6.3, 25.6, 5.6), chev), ((-6.3, 16.6, 3), (-5, 25.6, 5.6), chev),
   ((-5.4, 23.8, 4.8), (-1, 27.4, 5.9), chev), ((-1.4, 24.8, 4.8), (2, 27.4, 6), chev), ((1.6, 23.6, 4.8), (5.4, 27.4, 5.8), chev), ((-6.4, 21.6, -2), (6.4, 22.8, -.4), chev)]),
 'chignon': ('tete', (0, 28.8, -1), [((-2.8, 28.8, -3.8), (2.8, 33, 1.6), chev), ((-3.4, 29.6, -3.2), (3.4, 32.2, 1), chev), ((-2.2, 28.4, -3), (2.2, 29.4, 2), fonce), ((-6, 30.4, -.8), (4.4, 31.1, -.1), dor, ('z', -12)),
   ((4, 26.4, 3.2), (7.4, 29.8, 5.6), sur(grain('#ffc3d6', '#f7a8c4', .2), [(['.aa.aa.', 'aaabaaa', 'aabcbaa', '.abcba.', 'aabcbaa', 'aaabaaa', '.aa.aa.'], dict(a=CR, b=C['clair'], c=O), .5, .5)], ('south', 'east'))), ((6.2, 23.4, 4), (7, 26.6, 4.8), lambda i, j, w, h, f, r: rgb(O) if j % 2 else rgb(CR))]),
 'hotte': ('corps', (0, 18, -4), [
   ((-7.4, 6, -11.6), (7.4, 27, -4.4), tiroirs), ((-8.4, 5, -12.2), (8.4, 6.4, -4), B2), ((-8.4, 26.6, -12.2), (8.4, 28, -4), B2), ((7.2, 5, -5.4), (8.6, 38, -4), B2), ((-8.6, 5, -5.4), (-7.2, 38, -4), B2), ((7.2, 5, -12.2), (8.6, 38, -10.8), B2), ((-8.6, 5, -12.2), (-7.2, 38, -10.8), B2),
   ((-11.4, 37.4, -13.4), (11.4, 39, -2.2), tuile), ((-9, 39, -11.6), (9, 40.4, -4.2), tuile), ((-6.4, 40.4, -9.6), (6.4, 41.4, -6.2), dor), ((-12.4, 38.4, -12.8), (-11, 40.2, -2.8), tuile), ((11, 38.4, -12.8), (12.4, 40.2, -2.8), tuile),
   ((-6.6, 28, -10), (-2.6, 33.4, -6), sur(grain('#7fb7b0', '#6fa8a2', .15), [(FLEUR, dict(a=CR, b=CR, c=O), .5, .6)])), ((-5.8, 33.4, -9.2), (-3.4, 34.6, -6.8), creme), ((2.6, 28, -10), (6.8, 30.6, -5), rouleau), ((2.6, 30.6, -10), (6.8, 33, -5), manche), ((3.2, 33, -9.4), (6.2, 35.2, -5.6), fonce)]),
 'lanterne_g': ('hotte', (11, 37, -4.6), lan(11, 29, -4.6)), 'lanterne_d': ('hotte', (-11, 37, -4.6), lan(-11, 29, -4.6)),
 'bras_d': ('corps', (-4.8, 15.6, 0), [((-7.6, 9.6, -2.3), (-4.2, 16.6, 2.3), manche), ((-8.2, 7, -3), (-4, 11.4, 3), ourlet), ((-7.4, 5.2, -1.4), (-4.9, 7.4, 1.4), peau)]),
 'monnaie': ('bras_d', (-6.1, 5.4, 0), monnaie(-6.1, 2.8, 0)),
 'bras_g': ('corps', (4.8, 15.6, 0), [((4.2, 9.6, -2.3), (7.6, 16.6, 2.3), manche), ((4, 7, -3), (8.2, 11.4, 3), ourlet), ((4.9, 5.2, -1.4), (7.4, 7.4, 1.4), peau)]),
 'panier': ('bras_g', (6.1, 5.6, 0), [((2.6, -1, -3), (9.6, 3, 3), lambda i, j, w, h, f, r: rgb('#c98f55') if (i // 2 + j // 2) % 2 else rgb('#e3b277')), ((2.2, 2.6, -3.4), (10, 3.8, 3.4), B1), ((3.2, 3.6, -2.4), (5.6, 5.4, 0), grain('#f2734f', '#e0603f', .1)), ((5.8, 3.6, -1.6), (8.8, 5.8, 1.6), grain('#ffc3d6', '#f58fb4', .3)), ((3, 3.6, .2), (5.8, 5, 2.6), vert)]),
}, 256)
POSE_M = {'tete': ((0, 0, 0), (0, 0, 5)), 'bras_d': ((-.3, 0, .4), (-20, 0, -124)), 'monnaie': ((-2.4, -2, .4), (0, 0, 124)), 'bras_g': ((0, 0, 0), (-62, 0, 6)), 'panier': ((0, 0, 0), (62, 0, 0))}
if __name__ == '__main__':
    for m in (TANUKI, MARCHANDE): m.ecrire(sys.argv[1]); print(m.nom, len(m.pieces), 'pièces,', sum(len(c) for _, _, c in m.pieces.values()), 'cubes, texture jusqu\'à', m.haut, 'sur', m.T)
    if len(sys.argv) > 2:
        im = Image.new('RGB', (1800, 1300), '#f9c9d6')
        for l, (m, p) in enumerate(((TANUKI, POSE_T), (MARCHANDE, POSE_M))):
            for k, a in enumerate((0, 35, 205)): r = m.rendu(p, 640, a, 10, 15); im.paste(r, (k * 600 - 20, l * 650 + 10), r)
        im.save(sys.argv[2])
