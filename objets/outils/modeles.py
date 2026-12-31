"""Dessine les objets de NuagineObjets et écrit leurs modèles en cubes (format du jeu 1.21.11) dans objets/pack.
Usage : python3 objets/outils/modeles.py [aube|ciel]   (« ciel » = variante de couleurs, écrite dans objets/outils/.cache/ciel)"""
import json, math, os, random, shutil, sys
from PIL import Image, ImageDraw
ICI = os.path.dirname(os.path.abspath(__file__)); STYLE = sys.argv[1] if len(sys.argv) > 1 else 'aube'
SORTIE = os.path.join(ICI, '..', 'pack') if STYLE == 'aube' else os.path.join(ICI, '.cache', STYLE)
NS = 'nuagine_objets'; N = 32                       # dessin de 32 × 32 points = 16 unités du jeu
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def mix(a, b, t): return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))

# ---------- couleurs (reprises du thème « nuagine » de outils/dessin.py) ----------
BOIS = dict(rampe=['#a5603f', '#8a4c34', '#74402f'], bord='#54302a', clair='#c98258')
NUAGE = dict(rampe=['#ffffff', '#fff3ee', '#ffdfe2'], bord='#dba4b4', clair='#ffffff')
OR = dict(rampe=['#ffe9a0', '#ffd45e', '#f2ac3c'], bord='#b0702a', clair='#fff8d8')
ROSE = dict(rampe=['#ffd3e2', '#ffb4cf', '#ff8fb5'], bord='#b84f78', clair='#ffffff')
METAL = dict(aube=dict(rampe=['#ffe6b0', '#ffc79a', '#ff9f8f', '#f77f9b'], bord='#a8455f', clair='#fffbe6'),
             ciel=dict(rampe=['#f4fdff', '#c4eefa', '#8fd8ee', '#74b4e6'], bord='#3f6ea6', clair='#ffffff'))[STYLE]
FIL = '#ffc6da'

class Dessin:
    """Points (x, y) -> (couleur, épaisseur en unités, lumière)."""
    def __init__(s): s.p = {}
    def masque(s, *formes, diag=True):
        """Formes : polygones ou cercles (cx, cy, r), en repère d'outil debout (u vers le haut du manche, v à droite) si diag."""
        k = 8; im = Image.new('L', (N * k, N * k)); d = ImageDraw.Draw(im); r2 = math.sqrt(.5)
        def P(v, u): return ((N / 2 + (v + u) * r2) * k, (N / 2 + (v - u) * r2) * k) if diag else (v * k, u * k)
        for f in formes:
            if len(f) == 3 and not isinstance(f[0], tuple): x, y = P(f[0], f[1]); r = f[2] * k; d.ellipse([x - r, y - r, x + r, y + r], fill=255)
            else: d.polygon([P(*q) for q in f], fill=255)
        im = im.resize((N, N), Image.BOX); return {(x, y) for x in range(N) for y in range(N) if im.getpixel((x, y)) > 120}
    def peindre(s, m, pal, ep, lum=0, sens=(1, 1), bord=True):
        """Dégradé en bandes nettes, contour sombre, filet clair en haut à gauche."""
        if not m: return s
        t = {q: q[0] * sens[0] + q[1] * sens[1] for q in m}; a, b = min(t.values()), max(t.values()); R = [rgb(c) for c in pal['rampe']]
        for (x, y) in m:
            q = (t[x, y] - a) / max(1e-6, b - a) * len(R) + (.22 if (x + y) % 2 else -.0); c = R[min(len(R) - 1, int(q))]
            v = [(x + i, y + j) in m for i, j in ((-1, 0), (0, -1), (1, 0), (0, 1))]
            if bord and not all(v): c = rgb(pal['bord'])
            elif bord and ((x - 2, y) not in m or (x, y - 2) not in m): c = rgb(pal['clair'])
            s.p[x, y] = (c, ep, lum)
        return s
    def point(s, x, y, c, ep=1, lum=0): s.p[x, y] = (rgb(c), ep, lum)
    def image(s):
        im = Image.new('RGBA', (N, N), (0, 0, 0, 0))
        for q, (c, _, _) in s.p.items(): im.putpixel(q, c + (255,))
        return im
    def cubes(s):
        """Rectangles les plus grands possibles, par épaisseur et lumière ; chaque face reprend les points du dessin."""
        reste = dict(s.p); L = []; u = 16 / N
        while reste:
            x, y = min(reste, key=lambda q: (q[1], q[0])); g = reste[x, y][1:]; ok = lambda a, b: (a, b) in reste and reste[a, b][1:] == g
            best = (0,); w = 0
            while ok(x + w, y): w += 1
            h = 0; lw = w
            while lw:
                k = 0
                while k < lw and ok(x + k, y + h): k += 1
                if k < lw: lw = k
                if not lw: break
                h += 1
                if lw * h > best[0]: best = (lw * h, lw, h)
            _, w, h = best
            for a in range(x, x + w):
                for b in range(y, y + h): del reste[a, b]
            e, lum = g; x0, x1, y0, y1 = x * u, (x + w) * u, y * u, (y + h) * u
            vu = lambda a, b: s.p.get((a, b), (0, 0, 0))[1] < e          # une face cachée par un voisin aussi épais est inutile
            F = {'south': [x0, y0, x1, y1], 'north': [x1, y0, x0, y1]}
            if any(vu(a, y - 1) for a in range(x, x + w)): F['up'] = [x0, y0, x1, y0 + u]
            if any(vu(a, y + h) for a in range(x, x + w)): F['down'] = [x0, y1 - u, x1, y1]
            if any(vu(x - 1, b) for b in range(y, y + h)): F['west'] = [x0, y0, x0 + u, y1]
            if any(vu(x + w, b) for b in range(y, y + h)): F['east'] = [x1 - u, y0, x1, y1]
            o = {'from': [x0, 16 - y1, 8 - e / 2], 'to': [x1, 16 - y0, 8 + e / 2], 'faces': {k: {'uv': v, 'texture': '#t'} for k, v in F.items()}}
            if lum: o['light_emission'] = lum
            L.append(o)
        return L

def bande(f, g, a, b, n=28):
    """Surface entre deux courbes u = f(v) et u = g(v)."""
    V = [a + (b - a) * i / n for i in range(n + 1)]; return [(v, f(v)) for v in V] + [(v, g(v)) for v in reversed(V)]
def manche(d, bas=-20, haut=12, e=1.55):
    d.peindre(d.masque([(-e, bas), (e, bas), (e, haut), (-e, haut)]), BOIS, 1.5, sens=(1, 1))
    d.peindre(d.masque([(-e - .5, bas + 1), (e + .5, bas + 1), (e + .5, bas + 4), (-e - .5, bas + 4)]), OR, 2)          # talon doré
    d.peindre(d.masque([(-e - .5, bas + 8), (e + .5, bas + 8), (e + .5, bas + 13), (-e - .5, bas + 13)]), NUAGE, 2)     # poignée de soie

# ---------- les objets ----------
def pioche():
    d = Dessin(); manche(d)
    d.peindre(d.masque(bande(lambda v: 16.2 - v * v / 21, lambda v: 9 - v * v / 58, -15, 15)), METAL, 2, sens=(1, 1))
    d.peindre(d.masque((-3.9, 7.6, 2.3), (3.9, 7.6, 2.3), (0, 8.4, 3)), NUAGE, 3)
    d.peindre(d.masque((0, 9.4, 1.6)), OR, 3.5, 9, bord=False); return d
def houe():
    d = Dessin(); manche(d)
    lame = [(-5.5, 13), (-1, 15.6), (4.5, 15.8), (9.6, 13.8), (13, 9.6), (14, 2.5), (12.6, -.8), (9.8, 2), (7.4, 6), (4, 8.6), (-2, 9.6)]
    d.peindre(d.masque(lame), METAL, 2, sens=(1, 1)); d.peindre(d.masque((-2.9, 9.2, 2.2), (2.6, 8.6, 2.1), (0, 9.4, 2.7)), NUAGE, 3)
    d.peindre(d.masque((0, 10, 1.6)), OR, 3.5, 9, bord=False)
    return d
def hache():
    d = Dessin(); manche(d, haut=13.5)
    c = [(3.4 + 10.4 * math.sin(t), 6 + 11 * math.cos(t)) for t in [math.pi * (.10 + .80 * i / 24) for i in range(25)]]
    d.peindre(d.masque([(-4.5, 9.5), (0, 10.5), (4.5, 11)] + c + [(4.5, 2.5), (0, 3), (-4.5, 4)]), METAL, 2, sens=(1, 1))
    d.peindre(d.masque((-1.4, 9.3, 2), (.2, 6.6, 2.6), (-1.2, 3.9, 2)), NUAGE, 3)
    d.peindre(d.masque((.2, 6.6, 1.5)), OR, 3.5, 9, bord=False); return d
def canne(lancee=False):
    d = Dessin(); d.peindre(d.masque([(-1.2, -20), (1.2, -20), (.75, 18), (-.75, 18)]), BOIS, 1.2)
    d.peindre(d.masque([(-1.7, -19), (1.7, -19), (1.7, -16), (-1.7, -16)]), OR, 2); d.peindre(d.masque([(-1.7, -13), (1.7, -13), (1.7, -7), (-1.7, -7)]), NUAGE, 2)
    d.peindre(d.masque((2.6, -3.5, 3), (3, -.4, 2.2)), NUAGE, 3); d.peindre(d.masque((2.6, -3, 1.4)), OR, 3.5, 9, bord=False)          # moulinet
    for u in (4, 11): d.peindre(d.masque([(-1.4, u), (1.4, u), (1.4, u + 1.6), (-1.4, u + 1.6)]), OR, 1.6, bord=False)
    if not lancee:
        for y in range(4, 20): d.point(28, y, FIL if y % 4 else '#ffffff', .5)
        d.peindre(d.masque([(28.5, 18), (31.4, 22), (30.6, 26), (28.5, 27.6), (26.4, 26), (25.6, 22)], diag=False), ROSE, 2, 6, sens=(1, 1))
    return d
def eclat():
    d = Dessin(); P = dict(METAL, rampe=['#fff6cf', '#ffe09a', '#ffbd86', '#ff9a94', '#f77f9b']) if STYLE == 'aube' else METAL
    d.peindre(d.masque([(5, 15), (9.5, 11), (13, 16), (13, 27), (8, 28), (5, 24)], diag=False), P, 2.5, 6, sens=(0, 1))
    d.peindre(d.masque([(20, 17), (24.5, 14), (28, 18), (26.5, 26), (22, 28), (18.5, 26)], diag=False), P, 2.5, 6, sens=(0, 1))
    d.peindre(d.masque([(16.5, 2), (22, 8), (21, 26), (16, 30), (10.5, 26), (10.5, 9)], diag=False), P, 4, 8, sens=(0, 1))
    for y in range(6, 28): d.p[16, y] = (mix(d.p[16, y][0], (255, 255, 255), .55), 4, 8)                                              # arête
    for y in range(10, 27): d.p[19, y] = (mix(d.p[19, y][0], rgb(METAL['bord']), .18), 4, 8); d.p[18, y] = (mix(d.p[18, y][0], rgb(METAL['bord']), .10), 4, 8)
    return d
def soie():
    d = Dessin(); B = dict(rampe=['#c98258', '#a5603f', '#8a4c34'], bord='#54302a', clair='#e3a679')
    d.peindre(d.masque([(9, 6), (23, 6), (23, 26), (9, 26)], (10, 11, 4.6), (22, 11, 4.6), (8.4, 16.4, 5), (23.6, 16.4, 5), (10, 21.6, 4.6), (22, 21.6, 4.6), diag=False), NUAGE, 6, sens=(1, 1))
    for (x, y), (c, e, l) in list(d.p.items()):                                                                                   # fils enroulés, en biais
        if c != rgb(NUAGE['bord']) and (y * 2 + x) % 9 < 2: d.p[x, y] = (rgb('#ffbfd4' if (y * 2 + x) % 18 < 9 else '#ffd9b8'), e, l)
    for y in (2, 26): d.peindre(d.masque([(7, y), (25, y), (25, y + 4), (7, y + 4)], diag=False), B, 7, sens=(1, 1))
    d.peindre(d.masque([(13, 0), (19, 0), (19, 3), (13, 3)], diag=False), OR, 4)
    for x, y in ((28, 19), (29, 20), (30, 21), (30, 22), (29, 23), (28, 24), (28, 25), (29, 26), (30, 27)): d.point(x, y, '#ffc9da', 1)
    return d
def petale():
    d = Dessin(); f = [(16, 30), (8, 24), (3.6, 15), (5, 7), (10, 2.6), (14, 3.4), (16, 7), (18, 3.4), (22, 2.6), (27, 7), (28.4, 15), (24, 24)]
    m = d.masque(f, diag=False); d.peindre(m, ROSE, 3, 4, sens=(0, 1)); b = rgb(ROSE['bord'])
    F = [([(16, 7), (10, 13), (16, 21), (22, 13)], '#fff0f6'), ([(10, 13), (16, 21), (16, 30), (8, 24)], '#ff9fc0'), ([(22, 13), (24, 24), (16, 30), (16, 21)], '#f77fa8'), ([(22, 13), (18, 3), (27, 7), (29, 15), (24, 24)], '#ffa9c8')]
    for q, c in F:
        for p in d.masque(q, diag=False) & m:
            if d.p[p][0] != b: d.p[p] = (rgb(c), 4 if c == '#fff0f6' else 3, 6 if c == '#fff0f6' else 4)
    for p in ((7, 9), (7, 10), (8, 8), (9, 7), (7, 11)): d.p[p] = (rgb('#ffffff'), 3, 4)
    return d

# ---------- fichiers ----------
def ecrire(ch, o):
    ch = os.path.join(SORTIE, 'assets', ch); os.makedirs(os.path.dirname(ch), exist_ok=True)
    if isinstance(o, Image.Image): o.save(ch, optimize=True)
    else: open(ch, 'w').write(json.dumps(o, separators=(',', ':')))
def r(v): return [round(x, 4) for x in v]
def pose(rot, tr, sc): return {'rotation': rot, 'translation': tr, 'scale': [sc] * 3}
MAIN = {'thirdperson_righthand': pose([0, -90, 55], [0, 4.5, .5], .95), 'thirdperson_lefthand': pose([0, 90, -55], [0, 4.5, .5], .95),
        'firstperson_righthand': pose([0, 118, 20], [-.6, 2.8, -.6], .62), 'firstperson_lefthand': pose([0, -62, -20], [-.6, 2.8, -.6], .62)}
CANNE = {'thirdperson_righthand': pose([0, 90, 55], [0, 4, 2.5], .95), 'thirdperson_lefthand': pose([0, -90, -55], [0, 4, 2.5], .95),
         'firstperson_righthand': pose([0, 112, 20], [-.6, 2.4, -.2], .64), 'firstperson_lefthand': pose([0, -68, -20], [-.6, 2.4, -.2], .64)}
OBJET = {'thirdperson_righthand': pose([0, 0, 0], [0, 3, 1], .5), 'firstperson_righthand': pose([0, -90, 25], [1.13, 3.2, 1.13], .6)}
SOL = {'ground': pose([0, 0, 0], [0, 2, 0], .5), 'fixed': pose([0, 180, 0], [0, 0, 0], 1), 'gui': pose([0, 0, 0], [0, 0, 0], 1), 'head': pose([0, 180, 0], [0, 13, 7], 1)}
def objet(nom, d, pr):
    ecrire(f'{NS}/textures/item/{nom}.png', d.image()); c = d.cubes()
    for e in c:
        e['from'], e['to'] = r(e['from']), r(e['to'])
        for f in e['faces'].values(): f['uv'] = r(f['uv'])
    ecrire(f'{NS}/models/item/{nom}.json', {'textures': {'t': f'{NS}:item/{nom}', 'particle': f'{NS}:item/{nom}'}, 'gui_light': 'front', 'display': {**SOL, **pr}, 'elements': c}); return len(c)
def choix(base, cas, vanille):
    """L'objet du jeu garde son image ; seule la marque « custom_model_data » montre le nôtre. Sans pack : l'objet du jeu."""
    ecrire(f'minecraft/items/{base}.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:custom_model_data', 'cases': [{'when': f'nuagine:{k}', 'model': v} for k, v in cas.items()], 'fallback': vanille}})
def mod(n): return {'type': 'minecraft:model', 'model': n}
if __name__ == '__main__':
    shutil.rmtree(SORTIE, ignore_errors=True); from forge import forge
    n = {'pioche': objet('pioche', pioche(), MAIN), 'houe': objet('houe', houe(), MAIN), 'hache': objet('hache', hache(), MAIN), 'canne': objet('canne', canne(), CANNE), 'canne_lancee': objet('canne_lancee', canne(True), CANNE),
         'eclat': objet('eclat', eclat(), OBJET), 'soie': objet('soie', soie(), OBJET), 'petale': objet('petale', petale(), OBJET)}
    for a in (False, True): n['forge' + '_active' * a] = forge(ecrire, NS, a, METAL)
    M = lambda x: mod(f'{NS}:item/{x}')
    choix('diamond_pickaxe', {'pioche': M('pioche')}, mod('minecraft:item/diamond_pickaxe')); choix('diamond_hoe', {'houe': M('houe')}, mod('minecraft:item/diamond_hoe')); choix('diamond_axe', {'hache': M('hache')}, mod('minecraft:item/diamond_axe'))
    lancer = lambda a, b: {'type': 'minecraft:condition', 'property': 'minecraft:fishing_rod/cast', 'on_false': a, 'on_true': b}
    choix('fishing_rod', {'canne': lancer(M('canne'), M('canne_lancee'))}, lancer(mod('minecraft:item/fishing_rod'), mod('minecraft:item/fishing_rod_cast')))
    for b, k in (('amethyst_shard', 'eclat'), ('feather', 'soie'), ('nautilus_shell', 'petale')): choix(b, {k: M(k)}, mod('minecraft:item/' + b))
    choix('blast_furnace', {'forge': mod(f'{NS}:block/forge'), 'forge_active': mod(f'{NS}:block/forge_active')}, mod('minecraft:block/blast_furnace'))
    print(STYLE, 'cubes par modèle :', n)
