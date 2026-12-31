#!/usr/bin/env python3
"""Maquette du premier donjon, « Le sanctuaire sous les racines ». Écrit un datapack : donjon.py <dossier du datapack>
Le chapitre 1 entier, du sud au nord : entrée (0, 100, 0), carillons, puits, brumes, souvenirs, Veilleur. Même graine, même résultat.
Les repères utiles au plugin vont dans ../chapitre1.json. verifier.py contrôle qu'on peut le parcourir à pied."""
import math, random, sys, os, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); import kitsu as K
R = random.Random(4207); B = {}; ENT = []; OX = OY = OZ = 0; CREUX = set(); REP = {'lanternes': [], 'portes': {}}; SON = []
D4 = [(1, 0, 'east'), (-1, 0, 'west'), (0, 1, 'south'), (0, -1, 'north')]
def s(x, y, z, b): B[(OX + x, OY + y, OZ + z)] = b
def g(x, y, z): return B.get((OX + x, OY + y, OZ + z))
def vide(x, y, z, b):
    if g(x, y, z) is None: s(x, y, z, b)
def ote(x, y, z): B.pop((OX + x, OY + y, OZ + z), None)
def lim(v, a=0, b=1): return max(a, min(b, v))
def liss(t): t = lim(t); return t * t * (3 - 2 * t)
_n = {}
def nb(i, j, k):
    if (i, j, k) not in _n: _n[(i, j, k)] = random.Random(i * 73856093 ^ j * 19349663 ^ k * 83492791).random()
    return _n[(i, j, k)]
def bruit(x, z, e, k=0):
    x /= e; z /= e; i, j = math.floor(x), math.floor(z); u, v = x - i, z - j; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v)
    return (nb(i, j, k) * (1 - u) + nb(i + 1, j, k) * u) * (1 - v) + (nb(i, j + 1, k) * (1 - u) + nb(i + 1, j + 1, k) * u) * v
def degrade(l, t, x, y, z, k=1.5):
    n = (bruit(x + y * .9, z - y * .7, 2.8, 50) * .65 + random.Random(x * 911 ^ y * 3571 ^ z * 7919).random() * .35 - .5) * k
    return l[int(lim(round(t * (len(l) - 1) + n), 0, len(l) - 1))]
FEU = 'cherry_leaves[persistent=true]'
def tube(pts, r0, r1, b, garde=lambda x, y, z: True):
    n = max(2, int(sum(math.dist(pts[i], pts[i + 1]) for i in range(len(pts) - 1)) * 2.2))
    for i in range(n + 1):
        t = i / n; u = t * (len(pts) - 1); j = min(int(u), len(pts) - 2); u -= j
        p = [pts[max(0, j - 1)], pts[j], pts[j + 1], pts[min(len(pts) - 1, j + 2)]]
        c = [.5 * (2 * p[1][k] + (p[2][k] - p[0][k]) * u + (2 * p[0][k] - 5 * p[1][k] + 4 * p[2][k] - p[3][k]) * u * u + (3 * p[1][k] - p[0][k] - 3 * p[2][k] + p[3][k]) * u ** 3) for k in range(3)]
        r = r0 + (r1 - r0) * t; q = math.ceil(r)
        for x in range(round(c[0]) - q, round(c[0]) + q + 1):
            for y in range(round(c[1]) - q, round(c[1]) + q + 1):
                for z in range(round(c[2]) - q, round(c[2]) + q + 1):
                    if math.dist((x, y, z), c) <= max(r + (bruit(x + y * .4, z, 2, 80) - .5) * .5 * (r > 1.3), .55) and garde(x, y, z): s(x, y, z, b)
def plateau(cx, cy, cz, r, ap):
    for lx, ly, lz, lr in [(0, 0, 0, r)] + [(math.cos(a) * r * .75, R.uniform(-.8, .8), math.sin(a) * r * .75, r * R.uniform(.45, .62)) for a in [R.uniform(0, 6.28) for _ in range(5)]]:
        q = math.ceil(lr) + 1
        for x in range(int(cx + lx) - q, int(cx + lx) + q + 1):
            for z in range(int(cz + lz) - q, int(cz + lz) + q + 1):
                e = 1 - math.hypot(x - cx - lx, z - cz - lz) / lr + (bruit(x, z, 1.9, 81) - .5) * .35
                if e <= 0: continue
                ht = lr * ap * math.sqrt(min(1, e * 1.7)); bas = math.floor(cy + ly - ht * .28 + .5)
                for y in range(bas, math.floor(cy + ly + ht + .5) + 1): vide(x, y, z, FEU)
                if e < .3 and R.random() < .16:
                    for k in range(1, R.randint(2, 4)): vide(x, bas - k, z, FEU)
def nuage(cx, cy, cz, rx, rz, h):
    o = R.uniform(0, 3.14); q = int(max(rx, rz) * 1.4) + 1; k = R.randint(0, 999)
    for x in range(-q, q + 1):
        for z in range(-q, q + 1):
            u, v = x * math.cos(o) + z * math.sin(o), -x * math.sin(o) + z * math.cos(o)
            e = 1 - (u / rx) ** 2 - (v / rz) ** 2 + (bruit(x, z, 5, k) - .5) * 1.15 + (bruit(x, z, 2.3, k + 1) - .5) * .35
            if e <= 0: continue
            hh = h * math.sqrt(min(e, 1.3)) * (.25 + 1.1 * bruit(x, z, 3.6, k + 2)); b0 = -round(1.3 * min(1, e) * bruit(x, z, 4, k + 3) * 1.6)
            for y in range(b0, round(hh) + 1): vide(cx + x, cy + y, cz + z, degrade(['pink_wool', 'white_wool', 'white_wool', 'snow_block', 'white_wool'], (y - b0) / (h + 2) + .12, cx + x, y, cz + z, .8))

# ---------- décors animés : cubes sans collision (block_display), comme le fera le plugin ----------
def quat(ax, a): m = math.sin(a / 2); return [ax[0] * m, ax[1] * m, ax[2] * m, math.cos(a / 2)]
def cube(x, y, z, sx, sy, sz, b, lum=None, rot=None):
    """Cube centré en (x, y, z)."""
    n, _, p = b.partition('['); et = f'Name:"minecraft:{n}"'
    if p: et += ',Properties:{' + ','.join('%s:"%s"' % tuple(q.split('=')) for q in p[:-1].split(',')) + '}'
    t = [-sx / 2, -sy / 2, -sz / 2] if not rot else None; q = rot or [0, 0, 0, 1]
    if rot:     # le centre reste en place : translation = -(rotation du demi-cube)
        v = [sx / 2, sy / 2, sz / 2]; a, b_, c, w = q; u = [b_ * v[2] - c * v[1], c * v[0] - a * v[2], a * v[1] - b_ * v[0]]; k = [u[i] + w * v[i] for i in range(3)]
        t = [-(v[i] + 2 * r) for i, r in enumerate([b_ * k[2] - c * k[1], c * k[0] - a * k[2], a * k[1] - b_ * k[0]])]
    f = lambda l: '[' + ','.join('%.3ff' % i for i in l) + ']'
    ENT.append(f'summon block_display {OX + x:.3f} {OY + y:.3f} {OZ + z:.3f} {{Tags:["maquette"],view_range:4f,block_state:{{{et}}},' + (f'brightness:{{sky:{lum},block:{lum}}},' if lum is not None else '') + f'transformation:{{translation:{f(t)},left_rotation:{f(q)},scale:{f([sx, sy, sz])},right_rotation:[0f,0f,0f,1f]}}}}')
def rayon(x, y, z, l, h, argb, yaw=0, pen=0):
    """Rai de lumière : un texte vide au fond coloré transparent. (x, y, z) = milieu du bas."""
    # fond d'un texte « espace » : environ 0.1 x 0.25 bloc à l'échelle 1
    for d in (0, 180):
        ENT.append(f'summon text_display {OX + x:.3f} {OY + y:.3f} {OZ + z:.3f} {{Tags:["maquette"],view_range:4f,Rotation:[{yaw + d}f,{pen if d == 0 else -pen}f],text:" ",background:{argb},brightness:{{sky:15,block:15}},transformation:{{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],scale:[{l / .125:.2f}f,{h / .275:.2f}f,1f],right_rotation:[0f,0f,0f,1f]}}}}')
def clochette(x, y, z, k, lum=None):
    """Petite cloche dorée ; (x, y, z) = son sommet, k = sa taille."""
    SON.append([round(OX + x, 2), round(OY + y, 2), round(OZ + z, 2), k])
    for h, r, b in ((-.06, .16, 'stripped_cherry_wood'), (-.2, .42, 'gold_block'), (-.42, .56, 'gold_block'), (-.68, .66, 'gold_block'), (-.9, .84, 'raw_gold_block')): cube(x, y + h * k, z, r * k, (.14 if r < .2 else .26 if r < .8 else .16) * k, r * k, b, lum)
    cube(x, y - 1.04 * k, z, .2 * k, .2 * k, .2 * k, 'polished_blackstone', lum)
def kitsu(x, y, z, a, nom='s_asseoir', t=1):
    """Kitsu dans une pose de kitsu.py ; (x, y, z) = le sol, regard vers l'angle a (0 = sud)."""
    ENT.extend(K.invocations(OX + x, OY + y, OZ + z, round(-math.degrees(a), 1), K.anime(nom, t)))
def joueur(x, y, z, yaw, coul, main=None):
    e = ','.join(f'{k}:{{id:"minecraft:leather_{v}",components:{{"minecraft:dyed_color":{coul}}}}}' for k, v in (('chest', 'chestplate'), ('legs', 'leggings'), ('feet', 'boots')))
    if main: e += f',mainhand:{{id:"minecraft:{main}"}}'
    ENT.append(f'summon mannequin {OX + x} {OY + y} {OZ + z} {{Tags:["maquette"],NoGravity:1b,immovable:1b,hide_description:1b,Rotation:[{yaw}f,0f],equipment:{{{e}}}}}')

def fleur(x, z, r):     # la fleur de cerisier de la place du spawn, en plus petit
    d = math.hypot(x, z); a = math.atan2(x, -z); pet = r * .82 * (.52 + .48 * abs(math.cos(2.5 * a)) ** .75)
    if d > r - .9: return 'polished_andesite'
    if d > r - 1.8: return 'stripped_cherry_wood'
    if abs(d - pet) < .6: return 'stripped_cherry_wood'
    if d < pet: return 'cherry_planks' if abs(math.sin(2.5 * a)) * d < .7 and d > 2.5 else degrade(['smooth_quartz', 'calcite', 'calcite', 'polished_diorite'], d / r, x, 0, z)
    return degrade(['polished_andesite', 'stone_bricks', 'andesite', 'mossy_stone_bricks'], .45, x, 0, z)
ROCHE = ['moss_block', 'stone', 'tuff', 'andesite', 'stone', 'tuff', 'cobbled_deepslate', 'deepslate']
def grosse_cloche(cx, haut, cz, k, usure=.12):
    """Cloche creuse en blocs, sommet à la hauteur « haut », environ 8k de haut."""
    H = round(8 * k)
    for i in range(H + 1):
        t = i / H; r = k * (1.5 + 1.75 * liss(t * 1.5) + 1.25 * max(0, t - .72) / .28)
        for x in range(-9, 10):
            for z in range(-9, 10):
                d = math.hypot(x, z)
                if d > r + .2 or (d < r - 1.1 and i > 1): continue
                b = 'raw_gold_block' if i in (H, H - 1) else 'stripped_cherry_wood' if i == round(H * .42) else 'gold_block'
                if b == 'gold_block' and bruit(x * 1.7 + i, z * 1.7 - i, 2.2, 91) > 1 - usure * 2: b = 'waxed_oxidized_cut_copper'
                s(cx + x, haut - i, cz + z, b)
    for i in range(0, 4): s(cx, haut + 1 + i, cz, 'cherry_wood')
    for i in range(round(H * .55), H + 1): s(cx, haut - i, cz, 'polished_blackstone')
    for x, z in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)): s(cx + x, haut - H - 1, cz + z, 'polished_blackstone')

# ==================== 1. L'entrée ====================
SOL = {}
def butte(x, z): return 11 * liss((15.5 - math.hypot(x * .82, z + 7)) / 9.5)
P = [(math.cos(a) * q * 25, math.sin(a) * q * 25, R.uniform(4, 8), R.uniform(9, 20)) for a, q in [(R.uniform(0, 6.28), R.uniform(.05, .75)) for _ in range(12)]] + [(1, -2, 11, 27)]
for x in range(-36, 37):
    for z in range(-34, 35):
        d = math.hypot(x, z); a = math.atan2(z, x); rr = 26 * (1 + .07 * math.sin(2 * a + 1) + .06 * math.sin(3 * a)) + (bruit(x, z, 7, 1) - .5) * 9 + (bruit(x, z, 3, 2) - .5) * 4
        if z > 8 and abs(x) < 14: rr = max(rr, 30 + bruit(x, z, 4, 7) * 3)
        if d > rr: continue
        t = d / rr; ch = abs(x + 1.5 * math.sin(z * .25)) < 2.6 and z > 5
        h = 100 + round(butte(x, z) * liss((1 - t) * 5 + .3) + (0 if ch or z > 4 and abs(x) < 5 else bruit(x, z, 7, 3) * 3.4 * liss((1 - t) * 4) * liss((abs(x) - 5) / 14)))
        ep = 4 + bruit(x, z, 4, 4) * 4 + 8 * (1 - t * t)
        for px, pz, pr, pp in P:
            q = math.hypot(x - px, z - pz) / pr
            if q < 1.6: ep = max(ep, 5 + pp * max(0, 1 - q / 1.6) ** 1.15 + (bruit(x, z, 2.4, 6) - .4) * 5)
        if t > .86: ep *= .25 + .75 * liss((1 - t) * 7)
        SOL[(x, z)] = h; b0 = 100 - max(3, int(ep))
        for y in range(b0, h + 1):
            p = h - y
            s(x, y, z, ('moss_block' if butte(x, z) > 1 and bruit(x, z, 3, 9) > .3 else 'grass_block') if p == 0 else 'moss_block' if p <= 2 and butte(x, z) > 1 else degrade(['dirt', 'rooted_dirt', 'dirt', 'coarse_dirt'], .4, x, y, z) if p <= 2 else degrade(ROCHE[1:], (100 - y) / 32, x, y, z))
        if ch and z < 31:
            s(x, 100, z, degrade(['calcite', 'polished_diorite', 'andesite', 'stone_bricks', 'moss_block'], abs(x) / 3.2, x, 0, z)); SOL[(x, z)] = 100
        if R.random() < .1:
            for k in range(1, R.randint(2, 7)): vide(x, b0 - k, z, 'cave_vines_plant[berries=%s]' % ('true' if R.random() < .4 else 'false'))
for (x, z), h in list(SOL.items()):
    for a, c, f in D4:
        if (x + a, z + c) not in SOL and bruit(x, z, 5, 70) > .45 and R.random() < .8:
            for k in range(R.randint(2, 8)): vide(x + a, h - k, z + c, FEU if k < 2 and bruit(x, z, 5, 70) > .6 else 'azalea_leaves[persistent=true]')
# couloir et porte ronde, au sud de la butte
PZ, PY, PR = 5, 104, 4
for z in range(-10, PZ + 5):
    for x in range(-7, 8):
        for y in range(94, 112):
            d = math.hypot(x, y - PY + (max(0, PZ - 2 - z) * .55)); creux = d < PR - (0 if z >= PZ - 1 else .3)
            if creux: ote(x, y, z)
            elif d < PR + 1.6 and z < PZ and g(x, y, z): s(x, y, z, degrade(['mossy_stone_bricks', 'stone_bricks', 'cracked_stone_bricks', 'tuff_bricks'], .4, x, y, z))
for z in range(-10, PZ + 5):     # sol en pente douce
    y = 100 - round(max(0, PZ - 2 - z) * .55)
    for x in range(-3, 4):
        for k in range(1, 4): s(x, y - k, z, 'stone_bricks')
        s(x, y, z, 'calcite' if abs(x) < 2 else 'polished_andesite')
        for k in range(1, 4 if abs(x) < 3 else 3): ote(x, y + k, z)
for x in range(-7, 8):
    for y in range(99, 112):
        d = math.hypot(x, y - PY)
        for z in (PZ, PZ + 1):
            if PR <= d < PR + 1.05: s(x, y, z, 'stripped_cherry_wood')
            elif PR + 1.05 <= d < PR + 2.1 and z == PZ or PR + 1.05 <= d < PR + 1.9: s(x, y, z, degrade(['calcite', 'polished_diorite', 'smooth_quartz', 'mossy_stone_bricks'], .4, x, y, z))
            elif d < PR and y > 100: ote(x, y, z)
s(0, 109, PZ + 2, 'gold_block')
for z in (2, -2, -6):       # lanternes du couloir
    y = 100 - round(max(0, PZ - 2 - z) * .55)
    for x in (-3, 3): s(x, y + 1, z, 'polished_andesite'); s(x, y + 2, z, 'pearlescent_froglight')
# le grand cerisier sur la butte, ses racines autour de la porte
TX, TZ = -1, -6; y0 = 110
tr = [(TX + math.sin(t * .75) * 2.2, y0 + t * 4.4, TZ + math.cos(t * .8) * 1.5 - 1.5) for t in range(7)]
bouts = [(tr[-1], 9)]
for i in range(8):
    a = .6 + i * 2.4; t = .45 + .5 * i / 7; p = tr[min(6, round(t * 6))]; l = 12.5 * (1.2 - .4 * t); fin = (p[0] + math.cos(a) * l, p[1] + R.uniform(3, 6), p[2] + math.sin(a) * l); mil = (p[0] + math.cos(a) * l * .5, p[1] + .8, p[2] + math.sin(a) * l * .5)
    tube([p, mil, fin], 1.7, .7, 'cherry_wood'); bouts.append((fin, R.uniform(6, 7.8)))
    for sg in (-1, 1):
        b = a + sg * .8; f2 = (mil[0] + math.cos(b) * l * .55, mil[1] + R.uniform(1, 4), mil[2] + math.sin(b) * l * .55); tube([mil, f2], .9, .5, 'cherry_wood'); bouts.append((f2, R.uniform(4.2, 5.6)))
tube(tr, 4, 2, 'cherry_wood')
hors_porte = lambda x, y, z: not (math.hypot(x, y - PY) < PR + 1.05 and z >= -11 and y > 94) and not (abs(x) < 3 and y > 99 and z > PZ)
for pts, r in (([(0, 114, -4), (-5, 113, 2), (-8, 108, 7), (-9, 101, 10), (-13, 99, 14)], 1.9), ([(0, 114, -4), (4, 113.5, 2), (8, 109, 6), (8, 102, 9), (11, 99, 14)], 1.9), ([(-1, 113, -3), (0, 112.6, 3), (3, 111, 7), (6.6, 106, 8), (6.4, 100, 9)], 1.1), ([(-1, 113, -3), (-3, 112, 5), (-6, 107, 8), (-6, 100, 8)], 1.1), ([(0, 113, -6), (-9, 110, -5), (-14, 103, -3), (-19, 100, -2)], 1.8), ([(0, 113, -6), (9, 110, -7), (14, 104, -5), (19, 100, -5)], 1.8)):
    tube(pts, r, r * .55, 'cherry_wood', hors_porte)
bouts += [((-14, 133, -3), 7.5), ((-9, 137, -9), 7), ((9, 138, -8), 6)]; tube([tr[4], (-8, 130, -5), (-14, 133, -3)], 1.8, .8, 'cherry_wood')
for (px, py, pz), r in bouts: plateau(px, py + .6, pz, r, .5)
# végétation, lanternes de pierre, nuages
for (x, z), h in SOL.items():
    if g(x, h, z) != 'grass_block' or g(x, h + 1, z): continue
    q, m = R.random(), bruit(x, z, 4, 33)
    if m > .62 and q < .7: s(x, h + 1, z, 'pink_petals[flower_amount=%d,facing=%s]' % (R.randint(2, 4), R.choice(D4)[2]))
    elif q < .22: s(x, h + 1, z, 'short_grass' if q < .14 else 'fern')
    elif q < .27: s(x, h + 1, z, R.choice(['azure_bluet', 'pink_tulip', 'lily_of_the_valley', 'flowering_azalea']))
    elif q < .29: s(x, h, z, 'moss_block')
for x, z in ((-5, 13), (5, 13), (-4, 20), (5, 20)):
    y = SOL.get((x, z), 100)
    for k, b in ((1, 'polished_andesite'), (2, 'andesite_wall'), (3, 'pearlescent_froglight'), (4, 'deepslate_tile_slab[type=bottom]')): s(x, y + k, z, b)
for a, b, c, d, e, f in ((-34, 84, 16, 13, 8, 5), (30, 82, 20, 14, 8, 5), (6, 74, 34, 16, 9, 5), (-20, 72, -26, 15, 9, 5), (36, 92, -20, 12, 7, 4), (-44, 104, -30, 13, 6, 5), (42, 118, -44, 15, 7, 6), (-16, 126, -60, 16, 7, 6)): nuage(a, b, c, d, e, f)
kitsu(2.6, 101, 19, .12); joueur(-.6, 101, 16.2, 176, 15773375); joueur(.9, 101, 14.4, 185, 16764032)
for x in (-1.6, 1.6): clochette(x, 107.9, PZ + .5, .8, 13)

# ==================== Kitsu : une pose de chaque mouvement ====================
OX = 200
for x in range(-9, 10):
    for z in range(-9, 10):
        d = math.hypot(x, z)
        if d > 8.5 + bruit(x, z, 3, 5): continue
        s(x, 100, z, 'moss_block' if bruit(x, z, 3, 9) > .4 else 'grass_block'); s(x, 99, z, 'dirt')
        if z < -1 and R.random() < .6 or d > 5: s(x, 101, z, 'pink_petals[flower_amount=4,facing=%s]' % R.choice(D4)[2])
tube([(-3, 100, -5), (-3.4, 104, -5.4), (-1.5, 108, -6)], 1.3, .8, 'cherry_wood'); plateau(-1.5, 108, -6, 6, .5); plateau(4, 107, -7, 4, .5)
for x in range(-3, 4): s(x, 101, 0, 'polished_diorite_slab[type=bottom]')
for x, a, n, t in ((-2.3, .9, 'marcher', .25), (-.6, .15, 's_asseoir', 1), (1.1, -.1, 'oreilles', .375), (2.9, -.5, 'joie', .3)): kitsu(x + .3, 101.5, .5, a, n, t)

# ==================== 2. La salle du gardien ====================
OX, OY, OZ = 0, -2, -178; RS, HS = 21, 25
def paroi(x, z):   # rayon intérieur, irrégulier
    a = math.atan2(z, x); return RS + 1.1 * math.sin(5 * a + 1) + .8 * math.sin(9 * a)
for x in range(-28, 29):
    for z in range(-28, 29):
        d = math.hypot(x, z)
        for y in range(94, 132):
            r = paroi(x, z) + (bruit(x + y * .5, z - y * .6, 4, 11) - .5) * 2.6; e = math.sqrt((d / r) ** 2 + (max(0, y - 104) / (HS - 3)) ** 2.6)
            if e < 1 and y > 100: continue
            if (e < 1 + 4.5 / RS or y <= 100) and d < 27:
                if d < 4.6 + (bruit(x, z, 2, 5) - .5) * 2.4 and y > 116: continue      # le puits de lumière
                s(x, y, z, degrade(ROCHE, .12 + .75 * lim((y - 100) / 24) + (.0 if y > 102 else -.1), x, y, z, 1.9))
def g_(x, y, z): return g(x, y, z) is not None
CEN, D0, D1 = 9.4, 9.4, 13.4
for x in range(-24, 25):
    for z in range(-24, 25):
        d = math.hypot(x, z)
        if g(x, 100, z) is None or d > paroi(x, z) + 2: continue
        pont = (abs(x) < 2.4 or abs(z) < 2.4) and D0 - .5 < d < D1 + 1
        if d <= CEN: s(x, 100, z, fleur(x, z, CEN))
        elif pont: s(x, 100, z, 'stripped_cherry_wood' if min(abs(x), abs(z)) == 2 else 'cherry_planks')
        elif d < D1 + (bruit(x, z, 3, 12) - .5) * 1.2:
            s(x, 100, z, 'water')       # un bloc de fond : on n'y coule jamais
            for y in (97, 98): s(x, y, z, 'stone')
            s(x, 99, z, 'sea_lantern' if R.random() < .3 else 'prismarine' if R.random() < .5 else 'calcite')
            if R.random() < .1: s(x, 101, z, 'lily_pad')
        else:
            v = (abs(x) < 2.4 or abs(z) < 2.4); b = degrade(['calcite', 'polished_diorite', 'andesite', 'moss_block'], .35, x, 0, z) if v else degrade(['moss_block', 'moss_block', 'moss_block', 'moss_block', 'mossy_cobblestone'], .4, x, 0, z); s(x, 100, z, b)
            if b == 'moss_block' and g(x, 101, z) is None:
                q = R.random(); m = bruit(x, z, 4, 33)
                if m > .58 and q < .75: s(x, 101, z, 'pink_petals[flower_amount=%d,facing=%s]' % (R.randint(2, 4), R.choice(D4)[2]))
                elif q < .3: s(x, 101, z, R.choice(['fern', 'moss_carpet', 'fern', 'flowering_azalea', 'azalea', 'short_grass']))
# racines géantes : du plafond au sol, le long de la paroi
for i in range(9):
    a = i * 2 * math.pi / 9 + .28; w = R.uniform(-.3, .3); f = lambda r, y, k: (math.cos(a + w * k) * r, y, math.sin(a + w * k) * r)
    if abs(math.sin(a) - 1) < .05: continue
    tube([f(5.5, 128, 0), f(11, 122, .4), f(17.5, 114, 1), f(18.6, 106, .6), f(17.2, 100, .2), f(15, 99, 0)], R.uniform(1.7, 2.3), R.uniform(.9, 1.2), 'cherry_wood', lambda x, y, z: not (D0 - .5 < math.hypot(x, z) < D1 and min(abs(x), abs(z)) < 3))
# plafond : lianes à baies lumineuses, feuilles de cerisier autour du puits, améthystes
for (X, Y, Z), b in list(B.items()):
    x, y, z = X - OX, Y - OY, Z - OZ
    if abs(x) > 22 or abs(z) > 24 or y < 108: continue
    if g(x, y - 1, z) is None and math.hypot(x, z) < 20:
        q = R.random(); d = math.hypot(x, z)
        if d < 9 and b != 'gold_block' and q < .5 and d > 4:
            for k in range(1, R.randint(2, 5)): vide(x, y - k, z, FEU)
        elif q < .07:
            L = R.randint(2, 8)
            for k in range(1, L + 1): vide(x, y - k, z, ('cave_vines' if k == L else 'cave_vines_plant') + '[berries=%s]' % ('true' if R.random() < .5 else 'false'))
        elif q < .1 and d > 10: s(x, y, z, 'amethyst_block'); vide(x, y - 1, z, 'amethyst_cluster[facing=down]')
grosse_cloche(0, 122, 0, 1.0)
for a in (.5, 2.4, 4.4): tube([(0, 124, 0), (math.cos(a) * 4, 126.5, math.sin(a) * 4), (math.cos(a) * 9, 127, math.sin(a) * 9)], 1.1, 1.3, 'cherry_wood', lambda x, y, z: y > 122)
# les trois petites cloches sur leur portique ; celle de droite est allumée
for x, z, on in ((-9, 2, 0), (9, 2, 1), (0, -8, 0)):
    for u in (-2, 2): s(x + u, 101, z, 'polished_andesite'); [s(x + u, y, z, 'stripped_cherry_log[axis=y]') for y in (102, 103)]
    for u in (-2, 2): s(x + u, 100, z, 'polished_andesite')
    for u in range(-3, 4): s(x + u, 104, z, 'stripped_cherry_log[axis=x]'); s(x + u, 105, z, 'deepslate_tile_slab[type=bottom]')
    s(x, 100, z, 'pearlescent_froglight' if on else 'polished_andesite'); clochette(x + .5, 104, z + .5, 1.25, 15 if on else 7)
    if on:
        for yw in (0, 45, 90, 135): rayon(x + .5, 101.05, z + .5, 2.6, 8, 0x38FF9FC0, yw)
        for k in range(9): q = k * .7; cube(x + .5 + math.cos(q) * (.9 + k * .06), 101.4 + k * .55, z + .5 + math.sin(q) * (.9 + k * .06), .13, .05, .13, 'pink_concrete', 15, quat((.6, .8, 0), k))
for x, z in ((-4, 15), (4, 15), (-4, -15), (4, -15), (15, -4), (15, 4), (-15, -4), (-15, 4)):
    for k, b in ((0, 'polished_andesite'), (1, 'polished_andesite'), (2, 'andesite_wall'), (3, 'pearlescent_froglight'), (4, 'deepslate_tile_slab[type=bottom]')): s(x, 100 + k, z, b)
    for u in (-1, 0, 1):
        for w in (-1, 0, 1):
            for y in range(101, 106):
                if (u or w) and g(x + u, y, z + w) not in (None, 'cherry_wood'): ote(x + u, y, z + w)
# puits de lumière : rais roses et pétales qui tombent
for x, z, l, y in ((-2.5, -6, 3.2, 10), (2.6, -6.5, 2.6, -14), (.3, -7, 1.8, 0)): rayon(x + .5, 101, z + .5, l, 26, 0x24FFD0DC, y)      # derrière le gardien : un fond transparent cache les cubes animés placés derrière lui
for i in range(110):
    a, r, y = R.uniform(0, 6.28), R.uniform(3, 11), R.uniform(102, 121); cube(math.cos(a) * r, y, math.sin(a) * r, .16, .03, .12, R.choice(['pink_concrete', 'pink_wool', 'cherry_leaves[persistent=true]']), 14, quat((.5, .7, .5), R.uniform(0, 6)))

# lumière douce partout, sans source visible : on doit toujours voir où l'on va
for x in range(-18, 19, 5):
    for z in range(-18, 19, 5):
        for y in (103, 109, 115):
            if math.hypot(x, z) < 19: vide(x, y, z, 'light[level=%d]' % (13 if y < 110 else 11))

# le Veilleur : cubes d'un demi-bloc. Le vrai sera un modèle du pack, en quelques pièces animées.
V = {}; U = .58; EL = [
    ('corps', 0, 5.4, -1, 4.8, 5.8, 3.8), ('corps', 0, 9, -1.4, 5.4, 3.2, 3.6), ('ep', -6.6, 9.8, -.4, 2.7, 2.6, 2.7), ('ep', 6.6, 9.8, -.4, 2.7, 2.6, 2.7),
    ('bras', -8.2, 6, 1.4, 1.8, 3.6, 1.9), ('bras', 8.2, 6, 1.4, 1.8, 3.6, 1.9), ('main', -7.8, 2, 3, 2.5, 2.1, 2.6), ('main', 7.8, 2, 3, 2.5, 2.1, 2.6),
    ('pied', -3, 1, 2.2, 2.1, 1.7, 3.2), ('pied', 3, 1, 2.2, 2.1, 1.7, 3.2), ('tete', 0, 13.4, 1, 3.9, 3.3, 3.3)]
for nom, cx, cy, cz, rx, ry, rz in EL:
    for x in range(-12, 13):
        for y in range(0, 19):
            for z in range(-7, 8):
                e = abs((x - cx) / rx) ** 2.4 + abs((y - cy) / ry) ** 2.4 + abs((z - cz) / rz) ** 2.4
                if e < 1: V[(x, y, z)] = (nom, z - cz)
F = {(x, y): max(z for (a, b, z), (n, _) in V.items() if a == x and b == y and n == 'tete') for x, y in {(a, b) for (a, b, _), (n, _) in V.items() if n == 'tete'}}
def matiere(x, y, z, n):
    if n == 'tete':
        if F.get((x, y)) is not None and z >= F[(x, y)] - 1 and z > 1 and 11 <= y <= 16 and abs(x) <= 3 and not (abs(x) == 3 and y in (11, 16)): return 'calcite' if (x + y) % 4 else 'smooth_quartz'      # masque clair
        return 'moss_block' if y > 14 or bruit(x + z, y, 2, 3) > .4 else 'mossy_cobblestone'
    if n in ('ep', 'corps') and y > 8.5 and bruit(x * 1.2, z * 1.2 + y * .4, 3, 8) > .25 or n == 'pied' and y > 1: return 'moss_block'
    if n == 'corps' and z > 1 and abs(x) < 3 and 4 <= y <= 8: return 'stripped_cherry_wood'
    if n == 'bras' and y in (5, 7): return 'stripped_cherry_wood'
    return degrade(['mossy_cobblestone', 'andesite', 'stone', 'calcite', 'andesite'], .45, x + 60, y, z, 1.7)
GY = 101
for (x, y, z), (n, _) in V.items():
    if all((x + a, y + b, z + c) in V for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))): continue
    cube(.5 + x * U, GY + U / 2 + y * U, -1 + z * U, U, U, U, matiere(x, y, z, n), 13)
ZF = -1 + 4.55 * U; YV = GY + 13.6 * U        # visage endormi : deux arcs, deux joues, une petite bouche
for sx in (-1, 1):
    for u, v in ((-.42, .1), (-.25, 0), (-.08, -.05), (.08, -.05), (.25, 0), (.42, .1)): cube(.5 + sx * .98 + u, YV + v, ZF + .02, .19, .1, .06, 'black_concrete', 13)
    cube(.5 + sx * 1.62, YV - .5, ZF - .08, .4, .24, .2, 'pink_concrete', 15)
cube(.5, YV - .55, ZF + .02, .24, .08, .06, 'black_concrete', 13)
clochette(.5, GY + 5.3, 1.75, 1.6, 14)                         # la cloche muette qu'il serre contre lui
for i in range(46):                                              # jeune cerisier et mousse fleurie sur la tête et les épaules
    a, r = R.uniform(0, 6.28), R.uniform(0, 1.5) ** 1; cube(.5 + math.cos(a) * r, GY + 11 + (1.5 - r) * R.uniform(0, .9), -.6 + math.sin(a) * r, .62, .5, .62, FEU, None, quat((0, 1, 0), a))
cube(.5, GY + 10.1, -.6, .3, 1.4, .3, 'cherry_wood')
for sx in (-1, 1):
    for i in range(12): a, r = R.uniform(0, 6.28), R.uniform(.2, 1); cube((.5 + sx * 3.8) + math.cos(a) * r, GY + 7.25, -1.2 + math.sin(a) * r, .42, .22, .42, FEU if i % 3 else 'moss_block', None, quat((0, 1, 0), a))
kitsu(-2.4, 101, 10.8, 2.6); joueur(-.7, 101, 10.6, 178, 15773375); joueur(2.6, 101, 9.4, 165, 16764032, 'iron_sword')

# ==================== 3. Les autres salles ====================
OX = OY = OZ = 0
PIERRE = ['mossy_stone_bricks', 'stone_bricks', 'cracked_stone_bricks', 'tuff_bricks', 'stone_bricks']
def lanterne(x, y, z, repere=True):
    for k, b in enumerate(('polished_andesite', 'andesite_wall', 'pearlescent_froglight', 'deepslate_tile_slab[type=bottom]')): s(x, y + 1 + k, z, b)
    s(x, y, z, 'polished_andesite')
    if repere: REP['lanternes'].append([OX + x, OY + y + 1, OZ + z])
def grotte(cx, y0, cz, r, h, g_, sol, puits=0, roche=ROCHE):
    """Salle ronde aux parois irrégulières. y0 = sol. sol(x, z, d) = bloc du sol, ou None pour un gouffre."""
    q = math.ceil(r) + 7
    for x in range(-q, q + 1):
        for z in range(-q, q + 1):
            d = math.hypot(x, z)
            for y in range(-7, h + 7):
                rr = r + (bruit(x + y * .5, z - y * .6, 4, g_) - .5) * 2.4; e = math.sqrt((d / rr) ** 2 + (max(0, y - h * .35) / (h * .65)) ** 2.4); X, Y, Z = cx + x, y0 + y, cz + z
                if y > 0 and e < 1: CREUX.add((X, Y, Z)); ote(X, Y, Z); continue
                if (X, Y, Z) in CREUX or e >= 1 + 4.2 / r: continue
                if puits and d < puits + (bruit(x, z, 2, 5) - .5) * 1.6 and y > h * .5: CREUX.add((X, Y, Z)); ote(X, Y, Z); continue
                b = sol(x, z, d) if y == 0 and d < rr + 1 else None
                s(X, Y, Z, b or degrade(roche, .15 + .7 * lim(y / h), X, Y, Z, 1.9))
def lianes(cx, y0, cz, r, k=.06, cerisier=0):
    """Ce qui pend du plafond : lianes à baies, cristaux, feuilles de cerisier près du puits de lumière."""
    for (x, y, z) in [p for p in CREUX if abs(p[0] - cx) < r and abs(p[2] - cz) < r and p[1] > y0 + 5 and p in CREUX]:
        if B.get((x, y + 1, z)) is None or (x, y, z) in B or (x, y + 1, z) in CREUX: continue
        q = R.random(); d = math.hypot(x - cx, z - cz)
        if d < cerisier and q < .5:
            for i in range(R.randint(1, 4)): vide(x, y - i, z, FEU)
        elif q < k:
            L = R.randint(2, 6)
            for i in range(L): vide(x, y - i, z, ('cave_vines' if i == L - 1 else 'cave_vines_plant') + '[berries=%s]' % ('true' if R.random() < .5 else 'false'))
        elif q < k + .025: s(x, y + 1, z, 'amethyst_block'); vide(x, y, z, 'amethyst_cluster[facing=down]')
def plantes(cx, y, cz, r, k=.35):
    for x in range(-r, r + 1):
        for z in range(-r, r + 1):
            b = g(cx + x, y, cz + z)
            if b not in ('moss_block', 'grass_block') or g(cx + x, y + 1, cz + z) is not None or (cx + x, y + 1, cz + z) not in CREUX: continue
            q = R.random(); m = bruit(cx + x, cz + z, 4, 33)
            if m > .56 and q < .8: s(cx + x, y + 1, cz + z, 'pink_petals[flower_amount=%d,facing=%s]' % (R.randint(2, 4), R.choice(D4)[2]))
            elif q < k: s(cx + x, y + 1, cz + z, R.choice(['fern', 'short_grass', 'short_grass', 'moss_carpet', 'azalea', 'flowering_azalea', 'lily_of_the_valley', 'pink_tulip']))
def lueurs(cx, y0, cz, r, h, n=12):
    for x in range(-r, r + 1, 4):
        for z in range(-r, r + 1, 4):
            for y in range(3, h, 5):
                p = (cx + x, y0 + y, cz + z)
                if p in CREUX and p not in B: s(*p, 'light[level=%d]' % n)
def couloir(z0, z1, y, x0=0, l=2, h=4, sol='calcite'):
    """Passage droit nord-sud, voûté. Coupe tout ce qui gêne ; la paroi ne bouche jamais une salle."""
    for z in range(min(z0, z1), max(z0, z1) + 1):
        for x in range(-l - 2, l + 3):
            for k in range(-1, h + 3):
                p = (x0 + x, y + k, z); dedans = abs(x) <= l and 1 <= k <= h + (abs(x) < l)
                if dedans: CREUX.add(p); ote(*p)
                elif k == 0 and abs(x) <= l: s(*p, sol if abs(x) < 2 else 'polished_andesite')
                elif p not in CREUX and (B.get(p) is None or abs(x) <= l + 1 and k <= h + 2): s(*p, 'pearlescent_froglight' if abs(x) == l + 1 and k == 3 and z % 5 == 0 else degrade(PIERRE, .4, *p))
def porte(nom, z, y, x0=0, l=2, h=4):
    """Grille de cristal, fermée tant que la salle d'avant n'est pas réussie. Posée par le plugin, pas par le décor."""
    REP['portes'][nom] = [[x0 + x, y + k, z] for x in range(-l, l + 1) for k in range(1, h + 1 + (abs(x) < l))]
    for x in range(-l - 1, l + 2):
        for k in range(0, h + 3):
            if abs(x) == l + 1 or k == h + 1 + (abs(x) < l): s(x0 + x, y + k, z, 'gold_block' if (x, k) == (0, h + 2) else 'stripped_cherry_wood')
# les volumes d'abord, les passages ensuite
YB, YH = 72, 98; ZC, ZP, ZB, ZS, ZV = -46, -77, -111, -143, -178
def sol_carillons(x, z, d):
    if d < 7.6: return fleur(x, z, 7.6)
    if abs(x) < 3: return degrade(['calcite', 'polished_diorite', 'andesite'], .3, x, 0, z)
    if d < 10.4 + (bruit(x, z, 3, 12) - .5) * 2 and abs(x) > 4: return 'water'
    return 'moss_block'
grotte(0, YB, ZC, 13, 15, 21, sol_carillons, 3)
for x in range(-13, 14):
    for z in range(-13, 14):
        if g(x, YB, ZC + z) == 'water': s(x, YB - 1, ZC + z, 'sea_lantern' if R.random() < .25 else 'calcite'); R.random() < .12 and s(x, YB + 1, ZC + z, 'lily_pad')
grotte(0, YB, ZP, 11, 38, 22, lambda x, z, d: 'moss_block', 2.5, ['moss_block', 'stone', 'tuff', 'andesite', 'moss_block', 'stone', 'calcite', 'stone', 'moss_block'])
grotte(0, YH, ZB, 16, 16, 23, lambda x, z, d: 'grass_block' if bruit(x, z, 4, 9) > .35 else 'moss_block', 6)
grotte(0, YH, ZS, 9, 11, 24, lambda x, z, d: fleur(x, z, 8) if d < 8 else 'moss_block', 1.6)
grotte(16, YH, ZS, 4, 7, 25, lambda x, z, d: 'moss_block')
# --- le seuil : l'escalier sous les racines
for z in range(-33, -9):
    y = max(YB, 92 - max(0, -11 - z)); 
    for x in range(-5, 6):
        for k in range(-3, 8):
            p = (x, y + k, z); dedans = abs(x) <= 2 and 1 <= k <= 5 + (abs(x) < 2)
            if dedans: CREUX.add(p); ote(*p)
            elif p not in CREUX and (z < -10 or abs(x) > 3): s(*p, degrade(PIERRE, .4, *p))
    for x in range(-2, 3): s(x, y, z, 'stone_brick_stairs[facing=south,half=bottom,shape=straight]' if y > YB and z <= -12 and abs(x) == 2 else 'polished_diorite_stairs[facing=south,half=bottom,shape=straight]' if y > YB and z <= -12 else 'calcite')
    if z % 6 == 0:
        for x in (-3, 3): s(x, y + 3, z, 'pearlescent_froglight'); s(x, y + 2, z, 'polished_andesite')
couloir(-36, -30, YB); lanterne(-4, YB, ZC + 10); lanterne(4, YB, ZC + 10, False)
# --- les carillons : quatre cloches, quatre hauteurs, quatre couleurs
REP['carillons'] = []
for i, (x, z, coul, k) in enumerate(((-6, -2, 'pink_concrete', 1.0), (-3, -7, 'gold_block', 1.25), (3, -7, 'amethyst_block', 1.5), (6, -2, 'white_concrete', 1.75))):
    h = 3 + i // 2
    for u in (-1, 1): s(x + u, YB + 1, ZC + z, 'polished_andesite'); [s(x + u, YB + 1 + v, ZC + z, 'stripped_cherry_log[axis=y]') for v in range(1, h + 1)]
    for u in (-2, -1, 0, 1, 2): s(x + u, YB + h + 2, ZC + z, 'stripped_cherry_log[axis=x]'); s(x + u, YB + h + 3, ZC + z, 'deepslate_tile_slab[type=bottom]')
    s(x, YB, ZC + z, coul); clochette(x + .5, YB + h + 2, ZC + z + .5, k, 13); REP['carillons'].append([x, YB + 1, ZC + z, h])
s(0, YB + 1, ZC, 'chiseled_quartz_block'); s(0, YB + 2, ZC, 'amethyst_cluster[facing=up]')
couloir(-68, -57, YB); porte('carillons', -62, YB)
# --- le puits : une spirale de racines au-dessus des nuages
for x in range(-13, 14):
    for z in range(-13, 14):
        for y in range(YB - 7, YB + 1):
            p = (x, y, ZP + z)
            if math.hypot(x, z) < 10.6 + (bruit(x, z, 4, 22) - .5) * 2: CREUX.add(p); ote(*p)
            elif math.hypot(x, z) < 15 and p not in CREUX: vide(*p, degrade(ROCHE, .4, *p))
        if math.hypot(x, z) < 12.5: s(x, YB - 8, ZP + z, 'white_wool'); R.random() < .4 and math.hypot(x, z) < 10 and s(x, YB - 7, ZP + z, R.choice(['white_wool', 'snow_block', 'pink_wool']))
for x in range(-4, 5):      # corniche du bas
    for z in range(6, 12):
        if math.hypot(x, z) < 11.8:
            for k in range(3 - abs(x) // 2): s(x, YB - k, ZP + z, 'moss_block' if k == 0 and abs(x) > 1 else 'calcite' if k == 0 else 'cherry_wood')
            for k in range(1, 5): ote(x, YB + k, ZP + z); CREUX.add((x, YB + k, ZP + z))
N, TOURS = 25, 2.5; REP['puits'] = []
for i in range(1, N + 1):
    a = math.radians(90 + 360 * TOURS * i / (N + 1)); y = YB + i; grand = i % 8 == 0; q = 6.9; cx, cz = math.cos(a) * q, math.sin(a) * q; REP['puits'].append([round(cx, 1), y + 1, round(ZP + cz, 1)])
    mur_ = (math.cos(a + .25) * 12, y - 2.2, ZP + math.sin(a + .25) * 12); tube([mur_, (math.cos(a + .1) * 9.5, y - 1.3, ZP + math.sin(a + .1) * 9.5), (cx, y - 1, ZP + cz)], 1.1, .6, 'cherry_wood')
    ray = 2.1 if grand else 1.35
    for x in range(-12, 13):
        for z in range(-12, 13):
            if math.hypot(x - cx, z - cz) < ray:
                s(x, y, ZP + z, 'moss_block' if grand or math.hypot(x - cx, z - cz) < .8 else 'stripped_cherry_wood')
                for k in range(1, 5): ote(x, y + k, ZP + z); CREUX.add((x, y + k, ZP + z))
    if i % 2: s(round(cx), y - 1, ZP + round(cz), 'pearlescent_froglight')      # chaque marche éclaire la précédente
    if grand: lanterne(round(math.cos(a) * 8.6), y, ZP + round(math.sin(a) * 8.6))
for x in range(-4, 5):      # corniche du haut
    for z in range(-12, -6):
        if math.hypot(x, z) < 12.2:
            for k in range(3 - abs(x) // 2): s(x, YH - k, ZP + z, 'moss_block' if k == 0 and abs(x) > 1 else 'calcite' if k == 0 else 'cherry_wood')
            for k in range(1, 5): ote(x, YH + k, ZP + z); CREUX.add((x, YH + k, ZP + z))
couloir(-98, -87, YH); porte('puits', -92, YH); REP['chute'] = YB - 5
# --- la clairière des brumes
lanterne(-4, YH, ZB + 13); lanterne(4, YH, ZB + 13, False)
tube([(-9, YH, ZB - 6), (-9.6, YH + 4, ZB - 6.5), (-8, YH + 8, ZB - 5)], 1.4, .8, 'cherry_wood'); plateau(-8, YH + 8, ZB - 5, 4.4, .5)
for a, q in ((.4, 11), (2.0, 12), (3.5, 11.5), (5.3, 12)): nuage(round(math.cos(a) * q), YH + 1, ZB + round(math.sin(a) * q), 3.2, 2.2, 2)
REP['brumes'] = [[round(math.cos(a) * 8.5, 1), YH + 1, round(ZB + math.sin(a) * 8.5, 1)] for a in (.2, 1.4, 2.7, 3.9, 5.1)]
couloir(-138, -125, YH); porte('brumes', -130, YH)
# --- la chambre des souvenirs : fresque à l'ouest, passage caché derrière les lianes à l'est
FR = ['cccccccccccccc', 'cooccccppppccc', 'cooccppppppppc', 'ccccppppppppcc', 'cwwccppbbppccc', 'wwwwcccbbcccoc', 'cccccccbbccooo', 'ccgggggggggggc', 'cccgggggggggcc', 'cccccgggggcccc']
COUL = dict(c='white_terracotta', o='gold_block', w='white_concrete', p='pink_concrete', b='stripped_dark_oak_wood', g='lime_terracotta')
for j, l in enumerate(FR):
    for i, c in enumerate(l):
        z = ZS + 6 - i; y = YH + 10 - j
        for x in (-10, -9, -8): s(x, y, z, COUL[c] if x == -8 else 'stone_bricks'); CREUX.discard((x, y, z))
        for x in (-7, -6): CREUX.add((x, y, z)); ote(x, y, z)
REP['souvenirs'] = []
for i, (x, z) in enumerate(((-4, -5), (-1, -6.4), (4, -5), (5.4, -2), (-4, 5), (4, 5))):
    x, z = round(x), round(z); s(x, YH + 1, ZS + z, 'polished_diorite'); s(x, YH + 2, ZS + z, 'cherry_slab[type=bottom]'); REP['souvenirs'].append([x, YH + 2, ZS + z])
    cube(x + .5, YH + 2.72, ZS + z + .5, .34, .34, .34, ['gold_block', 'amethyst_block', 'pink_concrete', 'cherry_wood', 'pearlescent_froglight', 'calcite'][i], 14, quat((.5, .7, .5), .8))
for x in range(7, 15):
    for z in (-1, 0, 1):
        for k in range(0, 4):
            p = (x, YH + k, ZS + z)
            if z == 0 and k in (1, 2): CREUX.add(p); ote(*p)
            elif p not in CREUX: s(*p, 'moss_block' if k == 0 else degrade(ROCHE, .4, *p))
for k in (1, 2): s(9, YH + k, ZS, 'azalea_leaves[persistent=true]')       # le secret : on traverse en frappant le feuillage
REP['secret'] = [[9, YH + 1, ZS], [9, YH + 2, ZS]]; s(17, YH + 1, ZS, 'amethyst_block'); s(17, YH + 2, ZS, 'amethyst_cluster[facing=up]'); s(16, YH + 1, ZS + 2, 'pearlescent_froglight')
# --- entrée chez le Veilleur
couloir(-164, -151, YH, h=5); porte('souvenirs', -153, YH)
for x in range(-2, 3):
    for z in range(-168, -156):
        for k in range(1, 6): p = (x, YH + k, z); CREUX.add(p); 'cherry' in (B.get(p) or '') and ote(*p)
for z in (-166, -161, -157):
    for x in (-3, 3): s(x, YH + 3, z, 'pearlescent_froglight')
REP['lanternes'].append([-4, YH + 1, ZV + 15]); REP['veilleur'] = [0, YH + 1, ZV]; REP['cloches'] = [[-9, YH + 1, ZV + 2], [9, YH + 1, ZV + 2], [0, YH + 1, ZV - 8]]; REP['depart'] = [.5, 101, 24.5]
for cx, y, cz, r, h, c in ((0, YB, ZC, 13, 15, 4), (0, YB, ZP, 11, 38, 4), (0, YH, ZB, 16, 16, 8), (0, YH, ZS, 9, 11, 3)): lianes(cx, y, cz, r, .06, c); lueurs(cx, y, cz, r, h, 15 if h > 30 else 13)
plantes(0, YB, ZC, 13); plantes(0, YH, ZB, 16, .3); plantes(0, YH, ZS, 9, .3); lueurs(16, YH, ZS, 4, 6, 9)

# ---------- écriture ----------
BIOME = {'has_precipitation': False, 'temperature': .5, 'downfall': .8, 'carvers': [], 'features': [], 'spawners': {}, 'spawn_costs': {}, 'attributes': {'minecraft:visual/sky_color': '#e79fd0', 'minecraft:visual/fog_color': '#ffd3c4'}, 'effects': {'water_color': '#7fc6e8', 'grass_color': '#a9cf6b', 'foliage_color': '#a9cf6b'}}
if __name__ == '__main__':
    json.dump(REP, open(os.path.dirname(os.path.abspath(__file__)) + '/../chapitre1.json', 'w'), indent=0)
    out = sys.argv[1]; D = out + '/data/maquette/function'; os.makedirs(D, exist_ok=True)
    json.dump({'pack': {'description': 'Maquette du donjon', 'min_format': 94, 'max_format': 99}}, open(out + '/pack.mcmeta', 'w'))
    b = out + '/data/maquette/worldgen/biome'; os.makedirs(b, exist_ok=True)       # le ciel d'aube, à toute heure
    json.dump(BIOME, open(b + '/aube.json', 'w'))
    L, vu = [], set(); LIE = ('wall', '_vine')
    for (x, y, z), b in sorted(B.items(), key=lambda q: (q[0][1], q[0][2], q[0][0])):
        if (x, y, z) in vu: continue
        n = x
        while B.get((n + 1, y, z)) == b and n - x < 200: n += 1; vu.add((n, y, z))
        L.append(f'fill {x} {y} {z} {n} {y} {z} {b} strict' if not b.endswith('_wall') else f'setblock {x} {y} {z} {b}')
    k = 20000; parts = [L[i:i + k] for i in range(0, len(L), k)]
    for i, p in enumerate(parts): open(f'{D}/b{i}.mcfunction', 'w').write('\n'.join(p) + '\n')
    open(f'{D}/entites.mcfunction', 'w').write('kill @e[tag=maquette]\n' + '\n'.join(ENT) + '\n')
    print(len(B), 'blocs', len(L), 'lignes', len(parts), 'parties', len(ENT), 'décors')
