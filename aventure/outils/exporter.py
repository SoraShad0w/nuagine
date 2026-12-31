#!/usr/bin/env python3
"""Du décor au plugin : exporter.py  (environ 20 s)
Écrit dans plugin/src/main/resources : chapitres/racines (blocs.txt.gz, reperes.json), kitsu.json, le biome d'aube et pack.zip.
chapitre.json (textes, réglages, ordre des salles) s'écrit à la main et n'est jamais touché ici.
Les modèles du Veilleur, des cloches et des brumes citent les textures du jeu par leur nom : aucune image de Mojang n'est copiée."""
import gzip, io, json, math, os, sys, zipfile
ICI = os.path.dirname(os.path.abspath(__file__)); AV = ICI + '/..'; NS = 'nuagine_aventure'; RES = AV + '/plugin/src/main/resources'; sys.path.insert(0, ICI)
import donjon as D
import kitsu as K
CH = RES + '/chapitres/racines'; os.makedirs(CH, exist_ok=True)
# ---------- modèles ----------
TEX = {'grass_block': 'grass_block_top', 'cherry_wood': 'cherry_log', 'stripped_cherry_wood': 'stripped_cherry_log', 'smooth_quartz': 'quartz_block_bottom', 'snow_block': 'snow'}
F6 = {'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0), 'south': (0, 0, 1), 'north': (0, 0, -1)}; OPP = {'east': 'west', 'west': 'east', 'south': 'north', 'north': 'south', 'up': 'up', 'down': 'down'}
MOD = {}
def modele(nom, cubes):
    """cubes = [(centre, taille, bloc, faces cachées)] en 16es de bloc autour du pivot. Le jeu tourne l'objet d'un demi-tour : x et z sont retournés."""
    tex = {}; el = []
    for (x, y, z), (sx, sy, sz), b, cache in cubes:
        b = b.split('[')[0]; t = tex.setdefault(TEX.get(b, b), str(len(tex))); fr = [8 - x - sx / 2, 8 + y - sy / 2, 8 - z - sz / 2]; to = [8 - x + sx / 2, 8 + y + sy / 2, 8 - z + sz / 2]
        assert min(fr) >= -16 and max(to) <= 32, (nom, fr, to)
        fs = {OPP[f]: {'texture': '#' + t, 'uv': [0, 0, 16, 16]} for f in F6 if f not in cache}
        if fs: el.append({'from': [round(v, 3) for v in fr], 'to': [round(v, 3) for v in to], 'faces': fs})
    MOD[nom] = {'textures': {**{k: 'minecraft:block/' + n for n, k in tex.items()}, 'particle': 'minecraft:block/' + next(iter(tex))}, 'elements': el}
def cloche(k=1.0, y0=0.0, z0=0.0, x0=0.0):
    c = [((x0, y0 + h * k * 16, z0), (r * k * 16, e * k * 16, r * k * 16), b, ()) for h, r, e, b in ((-.06, .16, .14, 'stripped_cherry_wood'), (-.2, .42, .26, 'gold_block'), (-.42, .56, .26, 'gold_block'), (-.68, .66, .26, 'gold_block'), (-.9, .84, .16, 'raw_gold_block'))]
    return c + [((x0, y0 - 1.04 * k * 16, z0), (.2 * k * 16,) * 3, 'polished_blackstone', ())]
modele('cloche', cloche())
modele('brume', [((0, 0, 0), (13, 9, 11), 'white_wool', ()), ((-5, 3, -1), (7, 7, 8), 'snow_block', ()), ((4, 4, -1), (8, 7, 8), 'white_wool', ()), ((-6.5, -2, 0), (6, 5, 7), 'pink_wool', ()), ((6.5, -2, 0), (6, 5, 7), 'pink_wool', ()), ((-2.6, 0, 5.6), (1.6, 2.6, .6), 'black_concrete', ()), ((2.6, 0, 5.6), (1.6, 2.6, .6), 'black_concrete', ()), ((-4.4, -1.8, 5.6), (1.8, 1, .5), 'pink_concrete', ()), ((4.4, -1.8, 5.6), (1.8, 1, .5), 'pink_concrete', ())])
# le Veilleur : quatre pièces. Un cube de la maquette = 2 unités, agrandies par « taille ».
U = D.U; VX, VY, VZ = .5, 99 + U / 2, -179; PIV = {'corps': (0, 7, 0), 'tete': (0, 13, 1), 'main_g': (8, 2, 3), 'main_d': (-8, 2, 3)}; P = {n: [] for n in PIV}
def piece(x, y, z, n): return 'tete' if n == 'tete' else ('main_g' if x > 0 else 'main_d') if n == 'main' else 'corps'
QUI = {p: piece(*p, n) for p, (n, _) in D.V.items()}
for (x, y, z), (n, _) in D.V.items():
    q = QUI[(x, y, z)]; o = PIV[q]; cache = [f for f, (a, b, c) in F6.items() if QUI.get((x + a, y + b, z + c)) == q]
    if len(cache) < 6: P[q].append((((x - o[0]) * 2, (y - o[1]) * 2, (z - o[2]) * 2), (2, 2, 2), D.matiere(x, y, z, n), cache))
u = lambda v: v / U * 2      # blocs -> unités
def visage(ouvert):
    t = []; ox, oy, oz = PIV['tete']; zf = (4.55 - oz) * 2; yv = (13.6 - .5 - oy) * 2
    for sx in (-1, 1):
        if ouvert: t += [((u(sx * .98), yv + u(.05), zf + .1), (u(.4), u(.62), .3), 'black_concrete', ()), ((u(sx * .98 + .1), yv + u(.2), zf + .3), (u(.13), u(.16), .2), 'white_concrete', ())]
        else: t += [((u(sx * .98 + a), yv + u(b), zf + .1), (u(.19), u(.1), .3), 'black_concrete', ()) for a, b in ((-.42, .1), (-.25, 0), (-.08, -.05), (.08, -.05), (.25, 0), (.42, .1))]
        t.append(((u(sx * 1.62), yv - u(.5), zf), (u(.4), u(.24), .5), 'pink_concrete', ()))
    b = [(0, -.62, .3), (-.2, -.56, .14), (.2, -.56, .14), (-.32, -.46, .12), (.32, -.46, .12)] if ouvert else [(0, -.55, .24)]
    return t + [((u(a), yv + u(h), zf + .1), (u(l), u(.08), .3), 'black_concrete', ()) for a, h, l in b]
import random; R = random.Random(5); arbre = [((0, u(10.6 - 7.5 + .3), -3), (1, 3, 1), 'cherry_wood', ())]
for i in range(20): a, r = R.uniform(0, 6.28), R.uniform(0, 1.5); arbre.append(((u(math.cos(a) * r), u(3.4 + (1.5 - r) * R.uniform(0, .9)), -3 + u(math.sin(a) * r)), (2.1, 1.8, 2.1), 'cherry_leaves', ()))
modele('veilleur/corps', P['corps'] + [((x * 1, y, z), s, b, c) for (x, y, z), s, b, c in cloche(1.6 / U / 8, (9 - 7) * 2, (3.9) * 2)])
modele('veilleur/tete', P['tete'] + visage(False) + arbre); modele('veilleur/eveil', P['tete'] + visage(True) + arbre); modele('veilleur/main_g', P['main_g']); modele('veilleur/main_d', P['main_d'])
# ---------- repères ----------
ici = lambda p: [round(VX + p[0] * U, 3), round(VY + p[1] * U, 3), round(VZ + p[2] * U, 3)]
Q = D.REP
REP = {'depart': Q['depart'], 'bornes': [-64, -224, 63, 47], 'chute': Q['chute'], 'lanternes': Q['lanternes'], 'portes': Q['portes'], 'secret': {'feuilles': Q['secret'], 'piece': [13, 97, -149, 22, 104, -137]}, 'sonnettes': [c for c in D.SON if c[3] != 1.6], 'salles': {
    'carillons': {'cloches': Q['carillons']}, 'puits': {'marches': [[round(x, 1), y, round(z, 1)] for x, y, z in Q['puits']]}, 'brumes': {'naissances': Q['brumes']}, 'souvenirs': {'socles': Q['souvenirs']},
    'veilleur': {'centre': [.5, 99, -178], 'cloches': Q['cloches'], 'taille': U * 8, 'pieces': {k: ici(v) for k, v in PIV.items()}}}}
corps = set()       # on ne traverse pas le Veilleur
for (x, y, z), (n, _) in D.V.items():
    p = (math.floor(VX + x * U), math.floor(VY + y * U), math.floor(VZ + z * U))
    if n in ('corps', 'pied', 'bras') and p[1] < 105: corps.add(p)
for p in corps:
    if (D.B.get(p) or 'light').startswith('light'): D.B[p] = 'barrier'
# ---------- blocs ----------
pal = {}; L = []; vu = set()
for (x, y, z), b in sorted(D.B.items(), key=lambda q: (q[0][1], q[0][2], q[0][0])):
    if not -60 < x < 60 or (x, y, z) in vu: continue       # la scène de pose de Kitsu reste dans la maquette
    n = x
    while D.B.get((n + 1, y, z)) == b and n + 1 < 60: n += 1; vu.add((n, y, z))
    L.append(f'{pal.setdefault("minecraft:" + b, len(pal))} {x} {y} {z} {n - x + 1}')
t = '\n'.join(pal) + '\n\n' + '\n'.join(L) + '\n'
with open(CH + '/blocs.txt.gz', 'wb') as f: f.write(gzip.compress(t.encode(), 9, mtime=0))
json.dump(REP, open(CH + '/reperes.json', 'w'), separators=(',', ':')); K.ecrire_pack(); K.ecrire_poses(); open(RES + '/kitsu.json', 'w').write(open(AV + '/kitsu.json').read())
# ---------- biome et pack ----------
b = RES + '/aube/data/nuagine_aventure/worldgen/biome'; os.makedirs(b, exist_ok=True); json.dump({'pack': {'description': 'Ciel d\'aube', 'min_format': 94, 'max_format': 99}}, open(RES + '/aube/pack.mcmeta', 'w')); json.dump(D.BIOME, open(b + '/aube.json', 'w'))
F = {}
for d, _, fs in os.walk(AV + '/pack/assets'):
    for f in fs: q = os.path.join(d, f); F[os.path.relpath(q, AV + '/pack')] = open(q, 'rb').read()
for n, m in MOD.items(): F[f'assets/{NS}/models/{n}.json'] = json.dumps(m, separators=(',', ':')).encode(); F[f'assets/{NS}/items/{n}.json'] = json.dumps({'model': {'type': 'minecraft:model', 'model': f'{NS}:{n}'}}).encode()
OUT = next((o for o in (AV + '/../outils', os.environ.get('NUAGINE_OUTILS', '')) if o and os.path.exists(o + '/fonds.py')), None)      # outils communs d'etape-4
if OUT:
    sys.path.insert(0, OUT); from fonds import Pack, zone, bt, bandeau, BAS
    k = Pack(NS); k.fond('aventure', 'Aventure', [zone(0, 0, 9, 1), zone(0, 1, 9, 1), zone(0, 2, 4, 1), bt(4, 2, 5, 'Mon groupe'), zone(0, 3, 9, 1), bt(0, 4, 6, 'Partir', True), bt(6, 4, 3, 'Aide'), *BAS]); F.update(k.F)
    if os.environ.get('APERCU'): k.apercus['aventure'].save(os.environ['APERCU'])
else: print('ATTENTION : fonds.py introuvable, menu sans dessin (NUAGINE_OUTILS=dossier outils d\'etape-4)')
o = io.BytesIO()
with zipfile.ZipFile(o, 'w', zipfile.ZIP_DEFLATED) as z:
    for n in sorted(F): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), F[n], zipfile.ZIP_DEFLATED)
open(RES + '/pack.zip', 'wb').write(o.getvalue())
print(len(pal), 'sortes de blocs,', len(L), 'lignes,', len(D.SON), 'cloches,', {n: len(m['elements']) for n, m in MOD.items()}, len(o.getvalue()) // 1024, 'Ko de pack')
