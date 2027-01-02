"""Houe des semis accordée à la Hache et à la Canne choisies, sans toucher au pack : python3 objets/outils/propositions.py -> apercus/choix-houe.jpg
A : le modèle actuel. B : celui d'ici. Après le choix, le dessin retenu va dans modeles.py et ce fichier disparaît."""
import os, math, shutil, modeles as m
from modeles import *
def houe_b():
    d = Dessin(); manche(d, haut=14)
    cristal(d, [(1, 13.4), (6, 14.8), (11, 12.6), (14, 7), (14.6, -3), (10.8, 5.4), (6, 9), (1, 9.8)], [(1, 10.4), (6.4, 10.4), (11, 7.6), (14.6, -3), (10.4, 4.4), (6.6, 7.6), (1, 8.4)])
    cristal(d, [(-1, 12.6), (-5, 16.6), (-10.6, 14.4), (-9, 9.4), (-5, 7.4), (-1, 8.6)], [(-1, 10.6), (-6, 11.4), (-10.6, 14.4), (-9, 9.4), (-5, 7.4), (-1, 8.6)])       # petite aile, comme la hache
    d.peindre(d.masque([(0, 20), (2, 15.6), (0, 12), (-2, 15.6)]), CLAIR, 2.6, 8); runes(d, (5.6, 12), (9, 10.6), (11.8, 7)); joyau(d, 0, 10.6); return d
if __name__ == '__main__':
    m.SORTIE = '.cache/choix'; os.chdir(m.ICI); shutil.rmtree(m.SORTIE, ignore_errors=True); shutil.copytree('../pack', m.SORTIE); print(objet('houe_b', houe_b(), MAIN))
    import rendu; L = ['houe', 'houe_b']; rendu.lancer(rendu.charger('.cache/choix'), [[o, 'objet', 520, 520, rendu.NS + o, -32] for o in L] + [['c_' + o, 'case', 128, rendu.NS + o] for o in L] + [['main_' + o, 'main', 1280, 720, rendu.NS + o] for o in L])
    src = open('planches.py').read(); exec(src[:src.index('# 1. les objets')])
    im = fond(1920, 610)
    for i, (o, t) in enumerate(zip(L, ('Houe A : actuelle', 'Houe B : accordée'))):
        x, y = 30 + i % 2 * 940, 30 + i // 2 * 570; carton(im, x, y, 920, 550); im.alpha_composite(R(o).resize((400, 400), Image.LANCZOS), (x + 14, y + 100)); im.alpha_composite(R('main_' + o).crop((480, 0, 1280, 720)).resize((460, 414), Image.LANCZOS), (x + 436, y + 104)); im.alpha_composite(R('c_' + o).resize((64, 64), Image.NEAREST), (x + 24, y + 24)); titre(im, (x + 460, y + 58), t, 40)
    im.convert('RGB').save(OUT + 'choix-houe.jpg', quality=90)
