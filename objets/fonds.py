"""Fonds de la Forge et objets de la première sortie : python3 objets/fonds.py écrit plugin/src/main/resources/pack.zip (APERCU=image.png pour regarder)."""
import os, sys, json
ICI = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(ICI, '../outils')); sys.path.insert(0, os.environ.get('INTERFACE', os.path.join(ICI, '../interface')))
import dessin
try:                                       # lettres nettes du pôle Interface, dès qu'elles sont là
    import textes; dessin.J = textes.Lettres; dessin.fini = lambda im, n: textes.fini(dessin.TEXTES, im, n)
except ImportError: print('interface/textes.py absent : lettres ordinaires')
from fonds import *
if __name__ == '__main__':
    def gris(c, r, w, lab):
        def f(im, p):
            x, y, W, H = slot(c, r, w, 1); panel(im, (x+2, y+2, W-4, H-4), '#e6d8d4', p, rgb('#b8a4a4'), 4); text(im, (x+W/2, y+H/2+7), lab, J(20), rgb('#6a5460'))
        return f
    def page(*haut): return ("Forge de l'aube", [vitrine, *haut, zone(0, 4, 4, 1), bt(4, 4, 5, 'Réparer mon outil'), *BAS, solde])
    def recette(info, action, vert): return page(bandeau(3, 0, 6, 'Il faut'), zone(4, 1, 4, 1), bandeau(3, 2, 6, info), (bt(3, 3, 6, action, True) if vert else gris(3, 3, 6, action)))
    class Leger(Pack):                     # 256 couleurs par tuile : trois fois moins lourd
        def png(s, chemin, im):
            q = im.quantize(256, Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG); super().png(chemin, q if len(im.getcolors(1 << 20) or range(999)) > 256 else im)
    k = Leger('nuagine_objets')
    for m, (t, c) in {'forge': recette('Prix', 'Acheter la Forge', True), 'forge_non': recette('Prix', 'Acheter la Forge', False), 'pioche': recette('Minutes', 'Fabriquer', True), 'pioche_non': recette('Minutes', 'Fabriquer', False),
        'cours': page(bandeau(3, 0, 6, 'En fabrication'), bandeau(3, 2, 6, 'Minutes restantes'), bt(3, 3, 6, 'Actualiser')), 'pret': page(bandeau(3, 0, 6, "C'est prêt !"), bt(3, 3, 6, 'Récupérer', True)), 'posee': page(bandeau(3, 0, 6, 'Elle est sur ton île'), bt(3, 3, 6, 'Ranger la Forge'))}.items(): k.fond(m, t, c)
    A = os.path.join(ICI, 'pack', 'assets'); garde = ('pioche', 'eclat', 'petale', 'forge')
    for d, _, l in os.walk(A):
        for f in l:
            ch = os.path.relpath(os.path.join(d, f), os.path.dirname(A)).replace(os.sep, '/')
            if ch.startswith('assets/minecraft/items/') and f[:-5] in ('diamond_pickaxe', 'amethyst_shard', 'nautilus_shell', 'blast_furnace') or 'nuagine_objets' in ch and f.startswith(garde): k.F[ch] = open(os.path.join(d, f), 'rb').read()
    k.ecrire(os.path.join(ICI, 'plugin/src/main/resources/pack.zip'))
