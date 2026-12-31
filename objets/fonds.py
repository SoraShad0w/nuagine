"""Fonds de la Forge et objets déjà codés : python3 objets/fonds.py écrit plugin/src/main/resources/pack.zip (APERCU=image.png pour regarder)."""
import os, sys, json
ICI = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(ICI, '../outils'))
import dessin
dessin.TH['nuagine'].update(accent='#a874d6', accent2='#7a4a9c', edge='#d9a4d4', edge2='#7d4a9c', slotb='#cfa8d6', ink='#4c2c68')      # violet, rose et or : réservés aux objets magiques
from fonds import *
if __name__ == '__main__':
    def gris(c, r, w, lab):
        def f(im, p):
            x, y, W, H = slot(c, r, w, 1); panel(im, (x+2, y+2, W-4, H-4), '#e6d8d4', p, rgb('#b8a4a4'), 4); text(im, (x+W/2, y+H/2+7), lab, J(20), rgb('#6a5460'))
        return f
    def violet(c, r, w, lab):              # bouton ordinaire, aux couleurs des objets magiques (le vert reste celui des outils communs)
        def f(im, p):
            x, y, W, H = slot(c, r, w, 1); panel(im, (x+2, y+2, W-4, H-4), grad(W-8, H-8, ['#9561c6', '#6f4399']), p, rgb('#4c2c68'), 4, rgb('#d3b2ee')); text(im, (x+W/2, y+H/2+7), lab, J(20), (255, 255, 255), rgb('#4c2c68'))
        return f
    def page(*haut): return ("Forge de l'aube", [vitrine, *haut, zone(0, 4, 5, 1), zone(4, 5, 3, 1), violet(5, 4, 4, 'Réparer'), *BAS, solde])
    def recette(info, action, vert): return page(bandeau(3, 0, 6, 'Il faut'), zone(4, 1, 5, 1), bandeau(3, 2, 6, info), (bt(3, 3, 6, action, True) if vert else gris(3, 3, 6, action)))
    class Leger(Pack):                     # 256 couleurs par tuile : trois fois moins lourd
        def png(s, chemin, im):
            q = im.quantize(256, Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG); super().png(chemin, q if len(im.getcolors(1 << 20) or range(999)) > 256 else im)
    k = Leger('nuagine_objets')
    for m, (t, c) in {'forge': recette('Prix', 'Acheter la Forge', True), 'forge_non': recette('Prix', 'Acheter la Forge', False), 'outil': recette('Minutes', 'Fabriquer', True), 'outil_non': recette('Minutes', 'Fabriquer', False),
        'cours': page(bandeau(3, 0, 6, 'En fabrication'), bandeau(3, 2, 6, 'Minutes restantes'), violet(3, 3, 6, 'Actualiser')), 'pret': page(bandeau(3, 0, 6, "C'est prêt !"), bt(3, 3, 6, 'Récupérer', True)), 'posee': page(bandeau(3, 0, 6, 'Elle est sur ton île'), violet(3, 3, 6, 'Ranger la Forge'))}.items(): k.fond(m, t, c)
    A = os.path.join(ICI, 'pack', 'assets'); garde = ('pioche', 'hache', 'canne', 'houe', 'eclat', 'soie', 'petale', 'forge')
    for d, _, l in os.walk(A):
        for f in l:
            ch = os.path.relpath(os.path.join(d, f), os.path.dirname(A)).replace(os.sep, '/')
            if ch.startswith('assets/minecraft/items/') and f[:-5] in ('diamond_pickaxe', 'amethyst_shard', 'nautilus_shell', 'blast_furnace', 'diamond_axe', 'diamond_hoe', 'fishing_rod', 'feather') or 'nuagine_objets' in ch and f.startswith(garde): k.F[ch] = open(os.path.join(d, f), 'rb').read()
    k.ecrire(os.path.join(ICI, 'plugin/src/main/resources/pack.zip'))
