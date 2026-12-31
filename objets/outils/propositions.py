"""Deux dessins au choix pour la Hache et la Canne, sans toucher au pack : python3 objets/outils/propositions.py -> apercus/choix-hache-canne.jpg
A : les modèles actuels. B : ceux d'ici. Après le choix, le dessin retenu va dans modeles.py et ce fichier disparaît."""
import os, math, shutil, modeles as m
from modeles import *
def hache_b():
    d = Dessin(); manche(d, haut=14)
    for s in (-1, 1):
        f = lambda l: [(v * s, u) for v, u in l]
        cristal(d, f([(1, 9.6), (4, 11), (8, 15.4), (12.4, 12.6), (13.4, 7), (12, 1), (8, -2.4), (4.6, 2.4), (1, 4)]), f([(1, 6.8), (7.4, 6.8), (13.4, 7), (12, 1), (8, -2.4), (4.6, 2.4), (1, 4)]))
        runes(d, *f([(7.6, 9.6), (9, 6.8), (7.6, 3.4)]))
    d.peindre(d.masque([(0, 20), (2, 15.6), (0, 12), (-2, 15.6)]), CLAIR, 2.6, 8); joyau(d, 0, 6.8); return d
def canne_b():
    d = Dessin(); d.peindre(d.masque([(-1.35, -19), (1.35, -19), (.8, 10), (-.8, 10)]), BOIS, 1.4)
    d.peindre(d.masque([(-1.6, -14), (1.6, -14), (1.6, -8), (-1.6, -8)]), SOIE, 1.8)
    for u in (-15.4, -7.6, 3): d.peindre(d.masque([(-1.9, u), (1.9, u), (1.9, u + 1.7), (-1.9, u + 1.7)]), OR, 2, bord=False)
    for a in range(5): d.peindre(d.masque((2.7 * math.cos(a * 1.257 + .3), -19 + 2.7 * math.sin(a * 1.257 + .3), 1.9)), ROSE, 2.4, 4, bord=False)      # fleur au talon
    d.peindre(d.masque((0, -19, 1.5)), OR, 3, 8, bord=False)
    lune = d.masque((0, 12.8, 6)) - d.masque((2.2, 15, 4.5)); d.peindre(lune, CLAIR, 2.6, 9)                                                       # croissant de lune au bout
    for p in d.masque((2, 14.8, 1.3)): d.p[p] = (rgb(RUNE), 2.6, 14)
    x = max(p[0] for p in lune); y0 = max(p[1] for p in lune if p[0] == x)
    for y in range(y0 + 1, 21): d.point(x, y, RUNE if y % 4 == 0 else '#ecc4ee', .5, 10 if y % 4 == 0 else 3)
    d.peindre(d.masque((x - 3, 25, 2.9), (x, 23, 3.4), (x + 1.4, 25.4, 2.6), [(x - 4, 25), (x + 2, 25), (x + 2, 28), (x - 4, 28)], diag=False), SOIE, 3, 6)          # petit nuage
    return d
if __name__ == '__main__':
    m.SORTIE = '.cache/choix'; os.chdir(m.ICI); shutil.rmtree(m.SORTIE, ignore_errors=True); shutil.copytree('../pack', m.SORTIE); print(objet('hache_b', hache_b(), MAIN), objet('canne_b', canne_b(), CANNE))
    import rendu; L = ['hache', 'hache_b', 'canne', 'canne_b']; rendu.lancer(rendu.charger('.cache/choix'), [[o, 'objet', 520, 520, rendu.NS + o, -32] for o in L] + [['c_' + o, 'case', 128, rendu.NS + o] for o in L] + [['main_' + o, 'main', 1280, 720, rendu.NS + o] for o in L])
    src = open('planches.py').read(); exec(src[:src.index('# 1. les objets')])
    im = fond(1920, 1180)
    for i, (o, t) in enumerate(zip(L, ('Hache A : demi-lune', 'Hache B : deux ailes', 'Canne A : étoile', 'Canne B : lune et nuage'))):
        x, y = 30 + i % 2 * 940, 30 + i // 2 * 570; carton(im, x, y, 920, 550); im.alpha_composite(R(o).resize((400, 400), Image.LANCZOS), (x + 14, y + 100)); im.alpha_composite(R('main_' + o).crop((480, 0, 1280, 720)).resize((460, 414), Image.LANCZOS), (x + 436, y + 104)); im.alpha_composite(R('c_' + o).resize((64, 64), Image.NEAREST), (x + 24, y + 24)); titre(im, (x + 460, y + 58), t, 40)
    im.convert('RGB').save(OUT + 'choix-hache-canne.jpg', quality=90)
