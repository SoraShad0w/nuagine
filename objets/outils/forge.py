"""La Forge de l'aube : modèle en cubes de 16 × 16 unités au sol, texture de 256 × 256 points dessinée ici."""
import math, random
from PIL import Image
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def mul(c, k): return tuple(max(0, min(255, round(v * k))) for v in c)
T = 256                                                    # points de texture ; 1 unité du jeu = 2 points
class Planche:
    """Range chaque face dans la texture : une matière = une petite fonction qui colore un point."""
    def __init__(s): s.im = Image.new('RGBA', (T, T), (0, 0, 0, 0)); s.x = s.y = s.h = 0; s.vu = {}; s.rnd = random.Random(7)
    def face(s, w, h, mat, haut):
        w, h = max(1, round(w * 2)), max(1, round(h * 2)); k = (w, h, mat, haut)
        if k in s.vu: return s.vu[k]
        if s.x + w > T: s.x = 0; s.y += s.h; s.h = 0
        if s.y + h > T: raise SystemExit('texture pleine')
        for i in range(w):
            for j in range(h): s.im.putpixel((s.x + i, s.y + j), MATIERES[mat](i, j, w, h, haut, s.rnd) + (255,))
        uv = [s.x * 16 / T, s.y * 16 / T, (s.x + w) * 16 / T, (s.y + h) * 16 / T]; s.x += w; s.h = max(s.h, h); s.vu[k] = uv; return uv
def pierre(i, j, w, h, haut, r):                            # briques de pierre rose
    l = j // 6; joint = j % 6 == 5 or (i + (l % 2) * 5) % 10 == 9
    if haut: joint = (i % 12 == 11 or j % 12 == 11)
    c = rgb(['#d9b2c4', '#d2a8bc', '#e0bccb'][(l * 7 + (i + (l % 2) * 5) // 10 * 3) % 3]); return mul(rgb('#a87c98'), r.uniform(.97, 1.03)) if joint else mul(c, r.uniform(.97, 1.03) * (1.05 if j % 6 == 0 else 1))
def creme(i, j, w, h, haut, r): return mul(rgb('#fff1e2'), (1 if 0 < j < h - 1 or haut else .93 if j else 1.0) * r.uniform(.985, 1.0))
def dore(i, j, w, h, haut, r): return rgb('#fff0b0') if j == 0 else rgb('#d9922f') if j == h - 1 else rgb('#ffcf57') if (i + j) % 7 else rgb('#ffe08a')
def bois(i, j, w, h, haut, r): return mul(rgb('#8a4c34' if (j // 2 + (i // 9)) % 2 else '#99583b'), r.uniform(.95, 1.05))
def nuage(i, j, w, h, haut, r): return rgb('#ffffff') if haut or j < h * .45 else rgb('#fff0f1') if j < h * .75 else rgb('#fbd9e0')
def suie(i, j, w, h, haut, r): return mul(rgb('#6a3f58'), r.uniform(.92, 1.06))
def soleil(i, j, w, h, haut, r): t = j / max(1, h - 1); return rgb('#fff3b8' if t < .3 else '#ffe08a' if t < .62 else '#ffc068')
def rayon(i, j, w, h, haut, r): return rgb('#ffc79a' if (i + j) % 5 else '#ffd9ae')
def feu(i, j, w, h, haut, r):
    t = 1 - j / max(1, h - 1) + .18 * math.sin(i * 1.3); return rgb('#fffbe0' if t < .28 else '#ffe08a' if t < .52 else '#ffb070' if t < .8 else '#ff8f9f')
def braise(i, j, w, h, haut, r): return rgb(r.choice(['#b5607a', '#c46f7c', '#a5556f', '#d98a80']))
def fleur(i, j, w, h, haut, r): return rgb(r.choice(['#ff9fc0', '#ffb4cf', '#ffc6da', '#f788ae']))
def fer(i, j, w, h, haut, r): return mul(rgb(METAL['rampe'][min(len(METAL['rampe']) - 1, (i * len(METAL['rampe'])) // w)]), 1.03 if haut or j == 0 else .95)
MATIERES = dict(pierre=pierre, creme=creme, dore=dore, bois=bois, nuage=nuage, suie=suie, soleil=soleil, rayon=rayon, feu=feu, braise=braise, fleur=fleur, fer=fer); METAL = None

def forge(ecrire, NS, active, metal):
    global METAL; METAL = metal; P = Planche(); L = []
    def c(x0, y0, z0, x1, y1, z1, mat, lum=0, rot=None, sans=()):
        w, h, d = x1 - x0, y1 - y0, z1 - z0; t = dict(north=(w, h), south=(w, h), east=(d, h), west=(d, h), up=(w, d), down=(w, d))
        o = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {k: {'uv': P.face(*v, mat, k in ('up', 'down')), 'texture': '#t'} for k, v in t.items() if k not in sans}}
        if rot: o['rotation'] = rot
        if lum: o['light_emission'] = lum
        L.append(o)
    # socle et corps ; la bouche s'ouvre au sud
    c(0, 0, 0, 16, 2, 16, 'pierre'); c(.5, 2, .5, 15.5, 2.75, 15.5, 'creme')
    c(1, 2.75, 1, 15, 11, 5, 'pierre'); c(1, 2.75, 5, 4, 11, 14, 'pierre'); c(12, 2.75, 5, 15, 11, 14, 'pierre'); c(4, 9, 5, 12, 11, 14, 'pierre')
    c(4, 2.75, 5, 12, 9, 5.5, 'suie', 3 if active else 0); c(4, 2.75, 5.5, 12, 3.25, 14, 'braise', 12 if active else 0)
    c(4, 7.5, 12, 5.5, 9, 14, 'pierre'); c(10.5, 7.5, 12, 12, 9, 14, 'pierre')                                             # arrondi de la bouche
    for a in ((3.25, 2.75, 14, 4.25, 8, 14.5), (11.75, 2.75, 14, 12.75, 8, 14.5), (4, 8, 14, 5.5, 9, 14.5), (10.5, 8, 14, 12, 9, 14.5), (5, 9, 14, 11, 10, 14.5)): c(*a, 'dore')
    if active:
        for x, h, z in ((4.75, 2.6, 8), (6.25, 4.2, 9), (8.25, 5, 8.5), (10, 3.2, 9.5)): c(x, 3.25, z, x + 1.5, 3.25 + h, z + 1.5, 'feu', 15)
    else:
        c(5, 3.25, 8, 11, 4, 9.5, 'bois', rot={'origin': [8, 3.5, 9], 'y': 20, 'x': 0, 'z': 0}); c(5, 3.5, 9.5, 11, 4.25, 11, 'bois', rot={'origin': [8, 3.5, 10], 'y': -24, 'x': 0, 'z': 0})
    # plateau, plaque de travail en métal de l'aube
    c(.5, 11, .5, 15.5, 12, 15.5, 'creme'); c(.25, 11.25, .25, 15.75, 11.75, 15.75, 'dore'); c(4, 12, 8, 12, 12.5, 14, 'dore'); c(4.5, 12.5, 8.5, 11.5, 13, 13.5, 'fer')
    # soleil levant : demi-disque et rayons
    for x0, y1 in ((2, 13.5), (2.5, 15), (3.25, 16.25), (4.25, 17.25), (5.5, 18)): c(x0, 12, 3 + x0 * .01, 16 - x0, y1, 5 - x0 * .01, 'soleil', 15 if active else 7, sans=('down',))
    for a in (-72, -45, -18, 18, 45, 72): c(7.4, 19.2, 3.6, 8.6, 21.2 if abs(a) in (18, 72) else 22, 4.4, 'rayon', 12 if active else 5, rot={'origin': [8, 12, 4], 'x': 0, 'y': 0, 'z': a})
    # nuages au pied du soleil et du socle
    for a in ((0, 12, 1.5, 5, 14, 6.5), (1, 14, 2.5, 4, 15, 5.5), (11.5, 12, 1.5, 16, 14, 6.5), (12.5, 14, 2.5, 15, 15.25, 5.5), (4.5, 12, 5, 7.5, 13.25, 7.5), (9, 12, 5, 12, 13, 7.5),
              (-.75, 0, 11, 3, 2.5, 16.75), (0, 2.5, 12.5, 2.25, 3.75, 16), (13.5, 0, 12, 16.75, 2.25, 16.75), (14.25, 0, -.75, 16.75, 3, 3.5), (-.75, 0, -.5, 1.5, 2, 4)): c(*a, 'nuage')
    # branche de cerisier sur le côté est
    c(15, 2.5, 6.5, 15.75, 8, 7.5, 'bois'); c(15, 7, 7, 15.75, 10.5, 8, 'bois', rot={'origin': [15.4, 7.5, 7.5], 'x': 28, 'y': 0, 'z': 0})
    for a in ((14.9, 8.5, 8.5, 16.6, 10.5, 11), (15, 10, 7, 16.75, 12.5, 9.75), (14.9, 6.25, 5, 16.4, 8, 6.75), (15.25, 12, 8, 16.25, 13, 9.25), (15, 7.5, 10.5, 16.2, 8.75, 11.75)): c(*a, 'fleur')
    n = 'forge' + '_active' * active; ecrire(f'{NS}/textures/block/{n}.png', P.im)
    q = lambda ro, tr, sc: {'rotation': ro, 'translation': tr, 'scale': [sc] * 3}
    ecrire(f'{NS}/models/block/{n}.json', {'textures': {'t': f'{NS}:block/{n}', 'particle': f'{NS}:block/{n}'}, 'gui_light': 'side', 'display': {'gui': q([28, 35, 0], [0, -1.6, 0], .56), 'ground': q([0, 0, 0], [0, 3, 0], .3), 'fixed': q([0, 0, 0], [0, 0, 0], 1),
        'thirdperson_righthand': q([75, 45, 0], [0, 2.5, 0], .375), 'firstperson_righthand': q([0, 45, 0], [0, 0, 0], .4)}, 'elements': L}); return len(L)
