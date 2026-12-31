#!/usr/bin/env python3
"""Mouvements des cinq personnages : « repos » (en boucle) et « salut » (une fois). Écrit ce que le plugin embarque : pack.zip et un fichier de poses par personnage, au format de Kitsu.
animations.py [mouvements.gif]"""
import sys, tempfile, zipfile
from personnages import *
RES = ICI + '/../plugin/src/main/resources'
TAILLES = dict(boutique=1.15, marche=1.15, quetes=1.1, metiers=1.1, gardien=1.25)
TENU = dict(balance=('bras_g', (0, 0, 5)), plume=('aile_d', (0, 0, 16)), parchemin=('aile_g', (-12, -10, -4)), marteau=('bras_d', (0, 0, 14)), baton=('aile_d', (0, 0, 2)))     # objet tenu : bras, angle gardé
s = lambda t, k=1, d=0: math.sin(2 * math.pi * (k * t + d))
def cloche(t, a=.18, b=.8): x = min(lim(t / a), lim((1 - t) / (1 - b))); return x * x * (3 - 2 * x)     # monte, reste, redescend
def bouge(P, **mv):
    """Ajoute à une pose des écarts (décalage, degrés), puis redresse les objets tenus."""
    o = {k: (tuple(v[0]), tuple(v[1])) for k, v in P.items()}
    for n, (d, r) in mv.items():
        a, b = o.get(n, ((0, 0, 0), (0, 0, 0))); a = tuple(a[k] + d[k] for k in range(3))
        o[n] = (a, b if n in TENU else tuple(b[k] + r[k] for k in range(3)))
    for n, (bras, voulu) in TENU.items():
        if n in P: o[n] = (o[n][0], droit(o[bras][1], tuple(voulu[k] + mv.get(n, (0, (0, 0, 0)))[1][k] for k in range(3))))
    return o
Z0 = (0, 0, 0)
r = lambda x=0, y=0, z=0: (Z0, (x, y, z))
def oreilles(t, g=5): return dict(oreille_g=r(z=-g * max(0, s(t, 1, .1)) ** 6), oreille_d=r(z=g * max(0, s(t, 1, .6)) ** 6))
REPOS = dict(
    boutique=lambda t: dict(tete=((0, .25 * s(t), 0), (1.5 * s(t, 1, .1), 0, 2 * s(t, 1, .25))), sac=((0, .25 * s(t, 1, -.08), 0), (0, 0, 1.2 * s(t, 1, .25))), lanterne=r(z=7 * s(t, 1, .1)), queue=r(y=13 * s(t, 2), z=3 * s(t)), bras_d=r(z=5 * s(t, 1, .2)), bras_g=r(z=2.5 * s(t)), bourse=r(z=-6 * s(t, 1, -.1)), feuille=r(y=8 * s(t)), **oreilles(t, 12)),
    marche=lambda t: dict(tete=((0, .25 * s(t), 0), (1.5 * s(t, 1, .1), 0, 2.5 * s(t, 1, .25))), soleil=r(z=2 * s(t)), bras_d=((0, 0, .6 * s(t, 2)), (15 * s(t, 2), 0, 0)), bras_g=r(z=2 * s(t)), balance=r(z=3.5 * s(t)), plateau_g=r(z=-3.5 * s(t)), plateau_d=r(z=-3.5 * s(t)), queue=r(y=10 * s(t), z=5 * s(t, 1, .2)), **oreilles(t, 12)),
    quetes=lambda t: dict(tete=((0, .25 * s(t), 0), (2 * s(t, 1, .1), 0, 3 * s(t, 1, .25))), sac=((0, .2 * s(t, 1, -.1), 0), Z0), aile_d=((0, 0, 0), (5 * s(t, 3), 0, 3 * s(t, 1))), plume=r(z=7 * s(t, 3, .2)), aile_g=r(z=2 * s(t)), parchemin=((0, .3 * s(t), 0), (0, 0, 1.5 * s(t, 1, .2))),
        lettre_1=((0, 1.3 * s(t), 0), (0, 10 * s(t, 1, .3), 7 * s(t, 1, .2))), lettre_2=((0, 1.2 * s(t, 1, .35), 0), (0, 10 * s(t, 1, .6), 7 * s(t, 1, .5))), lettre_3=((0, 1.4 * s(t, 1, .7), 0), (0, 10 * s(t), 7 * s(t, 1, .8))), aigrette_g=r(z=-3 * s(t)), aigrette_d=r(z=3 * s(t))),
    metiers=lambda t: dict(tete=((0, .3 * s(t), 0), (1.5 * s(t, 1, .1), 0, 2 * s(t, 1, .25))), outils=((0, .25 * s(t, 1, -.1), 0), (0, 0, 1 * s(t))), bras_d=((0, .25 * s(t), 0), (2 * s(t), 0, -2.5 * s(t))), marteau=r(z=5 * s(t, 1, .1)), bras_g=((0, .25 * s(t), 0), (4 * s(t, 1, .2), 0, 3 * s(t))), **oreilles(t, 12)),
    gardien=lambda t: dict(cou=((0, .2 * s(t), 0), (2 * s(t), 0, 1.5 * s(t, 1, .25))), tete=r(x=-2 * s(t), z=-2 * s(t, 1, .3)), cape=r(x=3 * s(t, 1, .1)), lanterne=((0, 0, 0), (0, 0, 7 * s(t, 1, .2))), aile_g=r(z=3 * s(t)), col=((0, .15 * s(t), 0), Z0)))
def salut(nom, t):
    c, v = cloche(t), s(t, 4) * cloche(t, .3, .75); saut = max(0, math.sin(math.pi * lim(t / .3)))
    bond = lambda h: ((0, h * saut, 0), Z0)
    if nom == 'boutique': return dict(corps=bond(2.6), tete=((0, .4 * saut, 0), (6 * c, 0, -9 * c + 2 * v)), bras_d=((0, .6 * c, 0), (4 * c, 0, -22 * c + 15 * v)), queue=r(y=22 * v, z=-10 * c), sac=((0, 1.2 * saut, 0), (0, 0, 2 * v)), lanterne=r(z=12 * v), bourse=r(z=10 * v), oreille_g=r(z=-10 * saut), oreille_d=r(z=10 * saut), feuille=((0, 1.6 * saut, 0), (0, 30 * saut, 0)))
    if nom == 'marche': return dict(corps=bond(2.2), tete=((0, .4 * saut, 0), (5 * c, 0, 11 * c + 2 * v)), bras_d=((0, .5 * c, .8 * c), (-10 * c + 26 * v, 0, 0)), soleil=((0, .8 * saut, 0), (0, 0, 6 * v)), balance=r(z=6 * v), plateau_g=r(z=-10 * v), plateau_d=r(z=-10 * v), queue=r(y=18 * v, z=8 * c), oreille_g=r(z=-10 * saut), oreille_d=r(z=10 * saut))
    if nom == 'quetes': return dict(corps=bond(3), tete=((0, .4 * saut, 0), (0, 0, -12 * c)), aile_d=r(x=10 * c, z=-34 * c + 13 * v), plume=r(z=-10 * c + 10 * v), aile_g=r(z=7 * saut), sac=((0, .8 * saut, 0), Z0), aigrette_g=r(z=-12 * c), aigrette_d=r(z=12 * c),
        lettre_1=((-1.5 * c, 3 * c, 0), (0, 40 * v, 10 * c)), lettre_2=((1.5 * c, 3.4 * c, 0), (0, -40 * v, -10 * c)), lettre_3=((1 * c, 3 * c, 0), (0, 40 * v, 10 * c)))
    if nom == 'metiers': return dict(corps=bond(1.6), tete=((0, .4 * saut, 0), (4 * c, 0, -8 * c + 2 * v)), bras_g=((1.6 * c, .6 * c, .4 * c), (8 * c, 0, 112 * c + 16 * v)), outils=((0, 1 * saut, 0), (0, 0, 2 * v)), marteau=r(z=5 * c), oreille_g=r(z=-10 * saut), oreille_d=r(z=10 * saut))
    b = cloche(lim(t / .55), .4, .62)      # la grue s'incline d'abord, puis relève la tête et salue de l'aile
    return dict(cou=r(x=20 * b - 3 * c), col=r(x=4 * b), tete=r(x=6 * b, z=-6 * c * (1 - b) + 3 * v), aile_g=((.6 * c, 0, 0), (-10 * c, 0, 84 * c + 14 * v)), cape=r(x=-7 * b), lanterne=r(z=12 * v))
ANIMS = dict(repos=(80, 4, True, lambda n, t: REPOS[n](t)), salut=(48, 2, False, lambda n, t: salut(n, t)))     # durée et écart entre deux images clés en ticks, en boucle
def poses(m, P):
    f = lambda t: [round(v, 4) + 0 for v in t]; k = {}
    o = dict(taille=TAILLES[m.nom], pieces=[n for n in m.pieces if '~' not in n], animations=k, clin={'tete': 'tete_clin'})
    for n, (ticks, pas, boucle, fn) in ANIMS.items():
        cles = []
        for t in range(0, ticks + 1, pas):
            Q = bouge(P, **fn(m.nom, t / ticks)); b = m.bas(Q); assert b > -.7, (m.nom, n, t, 'passe sous le sol', b)
            cles.append(dict(t=t, poses={p: [f(v / 16 for v in a), f(q)] for p, (a, q) in m.monde(Q).items()}))
        k[n] = dict(ticks=ticks, boucle=boucle, pas=pas, cles=cles)
    return o
def image(a):
    n, t = a; im = Image.new('RGB', (1300, 300), '#f9c9d6')
    for i, (_, m, P) in enumerate(TOUS): x = m.rendu(bouge(P, **ANIMS[n][3](m.nom, t / ANIMS[n][0])), 290, 18, 8, 5.6); im.paste(x, (i * 258 - 8, 4), x)
    return im
if __name__ == '__main__':
    os.makedirs(RES + '/personnages', exist_ok=True)
    with tempfile.TemporaryDirectory() as d:
        for _, m, P in TOUS:
            m.ecrire(d); x = json.dumps(poses(m, P), separators=(',', ':')); open(f'{RES}/personnages/{m.nom}.json', 'w').write(x); print(m.nom, len(x) // 1024, 'Ko de poses')
        with zipfile.ZipFile(RES + '/pack.zip', 'w', zipfile.ZIP_DEFLATED) as z:      # sans pack.mcmeta ; dates fixes : même contenu, même fichier
            for a in sorted(os.path.join(b, x) for b, _, l in os.walk(d + '/assets') for x in l): z.writestr(zipfile.ZipInfo(os.path.relpath(a, d), (2026, 1, 1, 0, 0, 0)), open(a, 'rb').read(), zipfile.ZIP_DEFLATED)
    print('pack.zip', os.path.getsize(RES + '/pack.zip') // 1024, 'Ko')
    if len(sys.argv) > 1:      # aperçu : le salut, puis le repos
        from concurrent.futures import ProcessPoolExecutor
        with ProcessPoolExecutor() as ex: R = list(ex.map(image, [('salut', t) for t in range(0, 48, 2)] + [('repos', t) for t in range(0, 80, 2)]))
        p = R[0].quantize(128); R = [x.quantize(palette=p, dither=0) for x in R]; R[0].save(sys.argv[1], save_all=True, append_images=R[1:], duration=100, loop=0, optimize=True)
