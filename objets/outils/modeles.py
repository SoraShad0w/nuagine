"""Dessine les objets magiques de NuagineObjets et écrit leurs modèles en cubes (format du jeu 1.21.11) dans objets/pack.
Usage : python3 objets/outils/modeles.py"""
import json, math, os, shutil
from PIL import Image, ImageDraw
ICI = os.path.dirname(os.path.abspath(__file__)); SORTIE = os.path.join(ICI, '..', 'pack')
NS = 'nuagine_objets'; N = 32                       # dessin de 32 × 32 points = 16 unités du jeu
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def mix(a, b, t): return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))

# ---------- couleurs : rose, lilas, crème et or ----------
BOIS = dict(rampe=['#a5603f', '#8a4c34', '#74402f'], bord='#4a2a34', clair='#c98258')
SOIE = dict(rampe=['#fff6ea', '#f3dcf2', '#d9b8ec'], bord='#9a6fb0', clair='#ffffff')
OR = dict(rampe=['#ffe9a0', '#ffd45e', '#f2ac3c'], bord='#a8652c', clair='#fff8d8')
ROSE = dict(rampe=['#ffd3e2', '#ffb4cf', '#ff8fb5'], bord='#a8487e', clair='#ffffff')
CLAIR = dict(rampe=['#fffbe8', '#ffe3dc', '#ffc0d8', '#eaa6e4'], bord='#7d4a9c', clair='#ffffff')      # facette au soleil
OMBRE = dict(rampe=['#ffc3d6', '#e9a0dc', '#c08cec', '#9a78dc'], bord='#7d4a9c', clair='#f6c8ee')      # facette à l'ombre
RUNE = '#fff0a8'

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
    d.peindre(d.masque([(0, bas - 1.4), (2.6, bas + 1.6), (0, bas + 5), (-2.6, bas + 1.6)]), CLAIR, 2.5, 5)                 # petit cristal au talon
    for u in (bas + 7, bas + 13.4): d.peindre(d.masque([(-e - .4, u), (e + .4, u), (e + .4, u + 1.7), (-e - .4, u + 1.7)]), OR, 2, bord=False)
    d.peindre(d.masque([(-e, bas + 8.7), (e, bas + 8.7), (e, bas + 13.4), (-e, bas + 13.4)]), SOIE, 1.8)                    # poignée de soie
def cristal(d, haut, bas, ep=2, lum=5, diag=True):
    """Lame de cristal : une facette claire, une facette à l'ombre, un contour prune commun."""
    m, o = d.masque(haut, bas, diag=diag), d.masque(bas, diag=diag); d.peindre(m, CLAIR, ep, lum); q = Dessin(); q.peindre(o, OMBRE, ep, lum, bord=False)
    for p, v in q.p.items():
        if d.p[p][0] != rgb(CLAIR['bord']): d.p[p] = v
def runes(d, *pts, diag=True):
    """Signes d'or gravés, un point chacun, posés seulement sur l'objet."""
    r2 = math.sqrt(.5)
    for v, u in pts:
        q = (int(N / 2 + (v + u) * r2), int(N / 2 + (v - u) * r2)) if diag else (v, u)
        if q in d.p: d.p[q] = (rgb(RUNE), d.p[q][1], 12)
def joyau(d, v, u, r=2.6, h=4.6):
    d.peindre(d.masque((v, u, r + 1.3)), OR, 3); d.peindre(d.masque([(v, u + h), (v + r, u), (v, u - h * .8), (v - r, u)]), CLAIR, 4, 10)
def etincelles(d, *pts):
    for x, y in pts: d.p.setdefault((x, y), (rgb(RUNE), .6, 14))

# ---------- les objets ----------
def lames(d, k=1):
    for s in (-1, 1):
        f = lambda l: [(v * s, u) for v, u in l]
        cristal(d, f([(1, 13.6), (7.5 * k, 13.4), (15.6 * k, 5.4), (8.4 * k, 10.6), (1, 10.6)]), f([(1, 10.8), (8.4 * k, 10.8), (15.6 * k, 5.4), (8 * k, 7.8), (1, 7.6)]))
def pioche():
    d = Dessin(); manche(d); lames(d); joyau(d, 0, 10.8); return d
def houe():          # une seule grande lame de faucille : l'aile opposée reste petite, pour ne pas ressembler à la pioche
    d = Dessin(); manche(d, haut=14)
    cristal(d, [(0, 13.6), (4, 16.4), (9.4, 16), (14, 12.6), (16.4, 7), (16.2, 0), (13.4, -6.6), (12.6, -.4), (10.2, 4.8), (6, 8.2), (0, 9)], [(0, 10.4), (6, 10.2), (11, 7.2), (13.6, 1.6), (13.4, -6.6), (12.6, -.4), (10.2, 4.8), (6, 8.2), (0, 9)])
    cristal(d, [(-1, 12.8), (-4.6, 16), (-8.4, 14.2), (-7.2, 9.8), (-4, 7.8), (-1, 8.6)], [(-1, 10.6), (-5, 11.2), (-8.4, 14.2), (-7.2, 9.8), (-4, 7.8), (-1, 8.6)])
    d.peindre(d.masque([(0, 20), (2, 15.6), (0, 12), (-2, 15.6)]), CLAIR, 2.6, 8)
    runes(d, (5.4, 12.6), (9.6, 11), (12.8, 7)); joyau(d, 0, 10.6); return d
def hache():
    d = Dessin(); manche(d, haut=14)
    for s in (-1, 1):
        f = lambda l: [(v * s, u) for v, u in l]
        cristal(d, f([(1, 9.6), (4, 11), (8, 15.4), (12.4, 12.6), (13.4, 7), (12, 1), (8, -2.4), (4.6, 2.4), (1, 4)]), f([(1, 6.8), (7.4, 6.8), (13.4, 7), (12, 1), (8, -2.4), (4.6, 2.4), (1, 4)]))
        runes(d, *f([(7.6, 9.6), (9, 6.8), (7.6, 3.4)]))
    d.peindre(d.masque([(0, 20), (2, 15.6), (0, 12), (-2, 15.6)]), CLAIR, 2.6, 8); joyau(d, 0, 6.8); return d
def canne(lancee=False):
    d = Dessin(); d.peindre(d.masque([(-1.35, -19), (1.35, -19), (.8, 10), (-.8, 10)]), BOIS, 1.4)
    d.peindre(d.masque([(-1.6, -14), (1.6, -14), (1.6, -8), (-1.6, -8)]), SOIE, 1.8)
    for u in (-15.4, -7.6, 3): d.peindre(d.masque([(-1.9, u), (1.9, u), (1.9, u + 1.7), (-1.9, u + 1.7)]), OR, 2, bord=False)
    for a in range(5): d.peindre(d.masque((2.7 * math.cos(a * 1.257 + .3), -19 + 2.7 * math.sin(a * 1.257 + .3), 1.9)), ROSE, 2.4, 4, bord=False)      # fleur au talon
    d.peindre(d.masque((0, -19, 1.5)), OR, 3, 8, bord=False)
    lune = d.masque((0, 12.8, 6)) - d.masque((2.2, 15, 4.5)); d.peindre(lune, CLAIR, 2.6, 9)                                                       # croissant de lune au bout
    for p in d.masque((2, 14.8, 1.3)): d.p[p] = (rgb(RUNE), 2.6, 14)
    if not lancee:
        x = max(p[0] for p in lune); y0 = max(p[1] for p in lune if p[0] == x)
        for y in range(y0 + 1, 21): d.point(x, y, RUNE if y % 4 == 0 else '#ecc4ee', .5, 10 if y % 4 == 0 else 3)
        d.peindre(d.masque((x - 3, 25, 2.9), (x, 23, 3.4), (x + 1.4, 25.4, 2.6), [(x - 4, 25), (x + 2, 25), (x + 2, 28), (x - 4, 28)], diag=False), SOIE, 3, 6)          # petit nuage
    return d
def eclat():
    d = Dessin()
    cristal(d, [(8.6, 11.5), (12, 16), (12, 27), (8.6, 27)], [(8.6, 11.5), (4.6, 16), (5, 25), (8.6, 28)], 2.5, 6, False); cristal(d, [(24, 14), (28, 18), (27, 26), (24, 28)], [(24, 14), (20, 18), (20, 27), (24, 28)], 2.5, 6, False)
    cristal(d, [(16, 1.6), (22, 8.6), (21.4, 25), (16, 30)], [(16, 1.6), (10, 9), (10.6, 25.6), (16, 30)], 4, 8, False)
    for y in range(6, 27): d.p[16, y] = (mix(d.p[16, y][0], (255, 255, 255), .7), 4, 10)                                          # arête
    for x, y in ((19, 13), (18, 14), (19, 14), (20, 14), (19, 15)): d.p[x, y] = (rgb(RUNE), 4, 14)                                  # étoile gravée
    etincelles(d, (5, 7), (27, 7), (28, 8), (27, 9), (26, 8)); return d
def soie():
    d = Dessin()
    d.peindre(d.masque([(9, 6), (23, 6), (23, 26), (9, 26)], (10, 11, 4.6), (22, 11, 4.6), (8.4, 16.4, 5), (23.6, 16.4, 5), (10, 21.6, 4.6), (22, 21.6, 4.6), diag=False), SOIE, 6, sens=(1, 1))
    for (x, y), (c, e, l) in list(d.p.items()):                                                                                   # fils enroulés, en biais
        if c != rgb(SOIE['bord']) and (y * 2 + x) % 9 < 2: d.p[x, y] = (rgb('#ffb4cf' if (y * 2 + x) % 18 < 9 else '#ffe0a8'), e, l)
    for y in (2, 26): d.peindre(d.masque([(7, y), (25, y), (25, y + 4), (7, y + 4)], diag=False), OR, 7, sens=(1, 1))
    d.peindre(d.masque([(16, 10.6), (19.6, 16), (16, 22), (12.4, 16)], diag=False), CLAIR, 7, 8)
    for x, y in ((28, 19), (29, 20), (30, 21), (30, 22), (29, 23), (28, 24), (28, 25), (29, 26), (30, 27)): d.point(x, y, RUNE if y % 3 == 0 else '#e3bdf0', 1, 6)
    return d
def petale():
    d = Dessin(); f = [(16, 30), (8, 24), (3.6, 15), (5, 7), (10, 2.6), (14, 3.4), (16, 7), (18, 3.4), (22, 2.6), (27, 7), (28.4, 15), (24, 24)]
    m = d.masque(f, diag=False); d.peindre(m, ROSE, 3, 4, sens=(0, 1)); b = rgb(ROSE['bord'])
    F = [([(16, 7), (10, 13), (16, 21), (22, 13)], '#fff4ea'), ([(10, 13), (16, 21), (16, 30), (8, 24)], '#f59fd0'), ([(22, 13), (24, 24), (16, 30), (16, 21)], '#c990e8'), ([(22, 13), (18, 3), (27, 7), (29, 15), (24, 24)], '#eaa6e4')]
    for q, c in F:
        for p in d.masque(q, diag=False) & m:
            if d.p[p][0] != b: d.p[p] = (rgb(c), 4 if c == '#fff4ea' else 3, 8 if c == '#fff4ea' else 4)
    for p in ((7, 9), (7, 10), (8, 8), (9, 7), (7, 11)): d.p[p] = (rgb('#ffffff'), 3, 4)
    for p in ((16, 12), (15, 13), (16, 13), (17, 13), (16, 14)): d.p[p] = (rgb('#ffd45e'), 4, 14)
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
    shutil.rmtree(SORTIE, ignore_errors=True); from forge import forges
    n = {'pioche': objet('pioche', pioche(), MAIN), 'houe': objet('houe', houe(), MAIN), 'hache': objet('hache', hache(), MAIN), 'canne': objet('canne', canne(), CANNE), 'canne_lancee': objet('canne_lancee', canne(True), CANNE),
         'eclat': objet('eclat', eclat(), OBJET), 'soie': objet('soie', soie(), OBJET), 'petale': objet('petale', petale(), OBJET)}
    f = forges(ecrire, NS); n.update(f)
    for o in ('pioche', 'houe', 'hache', 'canne', 'canne_lancee'):                                                                  # outil éteint : même forme, couleurs éteintes
        im = Image.open(os.path.join(SORTIE, 'assets', NS, f'textures/item/{o}.png')); usee = Image.new('RGBA', im.size); u = o + '_usee'
        for x in range(N):
            for y in range(N): q = im.getpixel((x, y)); usee.putpixel((x, y), tuple(int((c * .25 + sum(q[:3]) / 3 * .75) * .62) for c in q[:3]) + (q[3],))
        ecrire(f'{NS}/textures/item/{u}.png', usee); ecrire(f'{NS}/models/item/{u}.json', {'parent': f'{NS}:item/{o}', 'textures': {'t': f'{NS}:item/{u}', 'particle': f'{NS}:item/{u}'}})
    M = lambda x: mod(f'{NS}:item/{x}')
    choix('diamond_pickaxe', {k: M(k) for k in ('pioche', 'pioche_usee')}, mod('minecraft:item/diamond_pickaxe')); choix('diamond_hoe', {k: M(k) for k in ('houe', 'houe_usee')}, mod('minecraft:item/diamond_hoe')); choix('diamond_axe', {k: M(k) for k in ('hache', 'hache_usee')}, mod('minecraft:item/diamond_axe'))
    lancer = lambda a, b: {'type': 'minecraft:condition', 'property': 'minecraft:fishing_rod/cast', 'on_false': a, 'on_true': b}
    choix('fishing_rod', {'canne': lancer(M('canne'), M('canne_lancee')), 'canne_usee': lancer(M('canne_usee'), M('canne_lancee_usee'))}, lancer(mod('minecraft:item/fishing_rod'), mod('minecraft:item/fishing_rod_cast')))
    for b, k in (('amethyst_shard', 'eclat'), ('feather', 'soie'), ('nautilus_shell', 'petale')): choix(b, {k: M(k)}, mod('minecraft:item/' + b))
    choix('blast_furnace', {k: mod(f'{NS}:block/{k}') for k in f}, mod('minecraft:block/blast_furnace'))
    print('cubes par modèle :', n)
