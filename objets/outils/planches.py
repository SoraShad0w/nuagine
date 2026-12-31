"""Assemble les images finales de objets/apercus à partir de .cache/r (voir rendu.py)."""
import os, subprocess, sys
ICI = os.path.dirname(os.path.abspath(__file__)); os.chdir(ICI); M = '.cache/n'
if not os.path.exists(M + '/fonds.py'):                      # dessin des menus : lu dans l'étape 4 tant qu'elle n'est pas sur main
    os.makedirs(M + '/fonts', exist_ok=True)
    for f in ('fonds.py', 'dessin.py', 'voxel.py', 'fonts/fredoka-bold.ttf'): open(f'{M}/{f}', 'wb').write(subprocess.run(['git', 'show', 'origin/etape-4:outils/' + f], capture_output=True, check=True).stdout)
sys.path.insert(0, M)
from fonds import *
R = lambda n: Image.open(f'.cache/r/{n}.png').convert('RGBA'); OUT = '../apercus/'
NOMS = dict(pioche="Pioche de l'aube", houe='Houe des semis', hache='Hache du bûcheron', canne='Canne aux nuages', eclat="Éclat d'aube", soie='Soie de nuage', petale='Pétale cristallisé')
F = lambda t: ImageFont.truetype(M + '/fonts/fredoka-bold.ttf', t); INK = rgb(P['ink'])
def fond(w, h): return scene(w // 2, h // 2, P, 5, 1.2).resize((w, h), Image.NEAREST)
def carton(im, x, y, w, h): q = Image.new('RGBA', (w // 2, h // 2), (0, 0, 0, 0)); panel(q, (0, 0, w // 2, h // 2), '#fff8ee', P, rgb(P['edge']), 6); im.alpha_composite(q.resize((w, h), Image.NEAREST), (x, y))
def titre(im, xy, t, n=40, a='mm'): ImageDraw.Draw(im).text(xy, t, font=F(n), fill=INK, anchor=a)

# 1. les objets, un style par ligne
im = fond(1920, 1130)
for l, (st, nom) in enumerate((('aube', 'Style « Aube »'), ('ciel', 'Style « Ciel »'))):
    y = 40 + l * 545; titre(im, (50, y + 24), nom, 44, 'lm')
    for i, o in enumerate(NOMS):
        x = 38 + i * 264; carton(im, x, y + 64, 252, 420); im.alpha_composite(R(f'{st}_{o}').resize((236, 236), Image.LANCZOS), (x + 8, y + 84)); im.alpha_composite(R(f'{st}_c_{o}').resize((64, 64), Image.NEAREST), (x + 94, y + 336)); titre(im, (x + 126, y + 446), NOMS[o], 25)
im.convert('RGB').save(OUT + 'objets.png', optimize=True)
# 2. en main
im = Image.new('RGBA', (1920, 1080))
for i, o in enumerate(('pioche', 'houe', 'hache', 'canne')):
    x, y = i % 2 * 960, i // 2 * 540; im.alpha_composite(R('aube_main_' + o).resize((960, 540), Image.LANCZOS), (x, y)); carton(im, x + 24, y + 24, 400, 70); titre(im, (x + 224, y + 58), NOMS[o], 32)
im.convert('RGB').save(OUT + 'en-main.jpg', quality=90)
# 3. la forge
R('aube_ile').convert('RGB').save(OUT + 'forge-ile.jpg', quality=90); R('aube_pres').convert('RGB').save(OUT + 'forge-pres.jpg', quality=90)
# 4. menu et inventaire (maquette)

K6 = [vitrine, bandeau(3, 0, 6, 'Il faut'), zone(4, 1, 4, 1), bandeau(3, 2, 6, 'Durée : 10 min'), bt(3, 3, 6, 'Fabriquer', True), zone(0, 4, 4, 1), bt(4, 4, 5, 'Réparer mon outil'), *BAS, solde]
K6.append(lambda im, p: text(im, (280, 306), '2 480 pétales', J(18), (255, 255, 255)))
g = menu('nuagine', "Forge de l'aube", K6); im = fini(g, 6); k = 3
def met(o, x, y, n=1, van=False):
    q = Image.open(f'.cache/assets/minecraft/textures/item/{o}.png').convert('RGBA').resize((96, 96), Image.NEAREST) if van else R('aube_c_' + o).resize((96, 96), Image.LANCZOS)
    im.alpha_composite(q, (x * k + 6, y * k + 6))
    if n > 1:
        d = ImageDraw.Draw(im); d.text((x * k + 106, y * k + 108), str(n), font=F(48), fill='#3f2a35', anchor='rs'); d.text((x * k + 101, y * k + 103), str(n), font=F(48), fill='#ffffff', anchor='rs')
def c(o, col, l, n=1, van=False): x, y, _, _ = slot(col, l, 1, 1); met(o, x, y, n, van)
def inv(o, col, r, n=1, van=False): met(o, (23 + 18 * col) * 2, (18 + (139, 157, 175, 197)[r]) * 2, n, van)
c('pioche', 1, 1); c('eclat', 4, 1, 24); c('petale', 5, 1, 4); c('iron_ingot', 6, 1, 3, True); c('stick', 7, 1, 2, True)
for i, o in enumerate(('pioche', 'houe', 'hache', 'canne')): c(o, i, 4); inv(o, i, 3)
inv('eclat', 0, 0, 37); inv('soie', 1, 0, 12); inv('petale', 2, 0, 6); inv('iron_ingot', 3, 0, 16, True); inv('stick', 4, 0, 32, True); inv('forge', 5, 0); inv('bread', 8, 3, 12, True); inv('wheat', 0, 1, 41, True); inv('diamond', 1, 1, 3, True)
b = fond(1500, 1500); b.alpha_composite(im.resize((im.width * 1440 // im.height, 1440), Image.LANCZOS), ((1500 - im.width * 1440 // im.height) // 2, 30)); b.convert('RGB').save(OUT + 'menu-et-inventaire.png', optimize=True)
