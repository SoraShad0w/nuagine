#!/usr/bin/env python3
"""Maquette du premier donjon, « Le sanctuaire sous les racines ». Écrit un datapack : donjon.py <dossier du datapack>
Deux décors à l'échelle 1 : l'entrée autour de (0, 100, 0), la salle du gardien autour de (400, 100, 0). Même graine, même résultat.
C'est une maquette pour les images, pas encore le donjon jouable."""
import math, random, sys, os, json
R = random.Random(4207); B = {}; ENT = []; OX = 0
D4 = [(1, 0, 'east'), (-1, 0, 'west'), (0, 1, 'south'), (0, -1, 'north')]
def s(x, y, z, b): B[(OX + x, y, z)] = b
def g(x, y, z): return B.get((OX + x, y, z))
def vide(x, y, z, b):
    if g(x, y, z) is None: s(x, y, z, b)
def ote(x, y, z): B.pop((OX + x, y, z), None)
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
    ENT.append(f'summon block_display {OX + x:.3f} {y:.3f} {z:.3f} {{Tags:["maquette"],view_range:4f,block_state:{{{et}}},' + (f'brightness:{{sky:{lum},block:{lum}}},' if lum is not None else '') + f'transformation:{{translation:{f(t)},left_rotation:{f(q)},scale:{f([sx, sy, sz])},right_rotation:[0f,0f,0f,1f]}}}}')
def rayon(x, y, z, l, h, argb, yaw=0, pen=0):
    """Rai de lumière : un texte vide au fond coloré transparent. (x, y, z) = milieu du bas."""
    # fond d'un texte « espace » : environ 0.1 x 0.25 bloc à l'échelle 1
    for d in (0, 180):
        ENT.append(f'summon text_display {OX + x:.3f} {y:.3f} {z:.3f} {{Tags:["maquette"],view_range:4f,Rotation:[{yaw + d}f,{pen if d == 0 else -pen}f],text:" ",background:{argb},brightness:{{sky:15,block:15}},transformation:{{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],scale:[{l / .125:.2f}f,{h / .275:.2f}f,1f],right_rotation:[0f,0f,0f,1f]}}}}')
def clochette(x, y, z, k, lum=None):
    """Petite cloche dorée ; (x, y, z) = son sommet, k = sa taille."""
    for h, r, b in ((-.06, .16, 'stripped_cherry_wood'), (-.2, .42, 'gold_block'), (-.42, .56, 'gold_block'), (-.68, .66, 'gold_block'), (-.9, .84, 'raw_gold_block')): cube(x, y + h * k, z, r * k, (.14 if r < .2 else .26 if r < .8 else .16) * k, r * k, b, lum)
    cube(x, y - 1.04 * k, z, .2 * k, .2 * k, .2 * k, 'polished_blackstone', lum)
def kitsu(x, y, z, a, k=1.0):
    """Kitsu, modèle à nous : assis, grosse tête, grelot d'or, bout de queue en cristal. (x, y, z) = le sol, regard vers l'angle a (0 = sud)."""
    c, d = math.cos(a), math.sin(a); r = quat((0, 1, 0), a)
    def m(u, v, w, su, sv, sw, b, lum=14, pen=0, axe=(0, 0, 1)):
        q = r
        if pen:
            e = quat(axe, pen); q = [r[3] * e[0] + r[0] * e[3] + r[1] * e[2] - r[2] * e[1], r[3] * e[1] - r[0] * e[2] + r[1] * e[3] + r[2] * e[0], r[3] * e[2] + r[0] * e[1] - r[1] * e[0] + r[2] * e[3], r[3] * e[3] - r[0] * e[0] - r[1] * e[1] - r[2] * e[2]]
        cube(x + (u * c + w * d) * k, y + v * k, z + (-u * d + w * c) * k, su * k, sv * k, sw * k, b, lum, q)
    P, W, N, I = 'orange_concrete_powder', 'white_wool', 'brown_concrete', 'pink_concrete_powder'
    m(0, .24, -.12, .4, .42, .42, P); m(0, .42, 0, .34, .4, .3, P); m(0, .36, .14, .24, .36, .08, W)                      # corps, poitrail
    for u in (-.1, .1): m(u, .16, .15, .11, .32, .11, P); m(u, .04, .17, .12, .09, .15, N); m(u * 2, .09, -.08, .14, .18, .32, P); m(u * 2.1, .04, .06, .13, .08, .16, N)
    m(0, .84, .06, .56, .42, .44, P); m(0, .74, .1, .6, .2, .38, W); m(0, .75, .33, .24, .15, .14, W); m(0, .8, .405, .09, .06, .03, 'black_concrete', 12)        # tête, joues, museau, truffe
    for g in (-1, 1):
        m(g * .16, .885, .285, .075, .13, .02, 'black_concrete', 12); m(g * .143, .915, .298, .026, .04, .01, 'white_concrete', 15); m(g * .245, .775, .292, .08, .045, .015, 'pink_concrete', 15)     # yeux, joues roses
        for h, l in ((0, .2), (.1, .15), (.19, .09)): m(g * (.2 + h * .12), 1.1 + h, .02, l, .11, .1, P if h < .15 else N)
        m(g * .205, 1.12, .072, .1, .13, .02, I); m(g * .18, 1.03, .285, .1, .025, .015, W)
    m(0, .97, .287, .05, .1, .02, 'gold_block', 15); m(0, .985, .295, .1, .03, .015, 'gold_block', 15)                                       # petite marque dorée au front
    m(0, .575, .06, .42, .07, .38, 'pink_wool', 14); m(0, .5, .24, .14, .13, .11, 'gold_block', 15); m(0, .47, .3, .03, .07, .01, 'black_concrete', 12); m(0, .57, .24, .06, .05, .05, 'gold_block', 15)      # collier et grelot muet
    for i, (u, v, w, t, b) in enumerate(((.1, .1, -.36, .2, P), (.22, .16, -.42, .27, P), (.33, .28, -.42, .32, P), (.4, .44, -.38, .33, P), (.42, .6, -.33, .29, W), (.4, .74, -.28, .2, 'pink_wool'))): m(u, v, w, t, t, t, b, 14, .25 * i)
    m(.39, .9, -.25, .13, .22, .13, 'amethyst_block', 15, .2); m(.49, .84, -.25, .08, .15, .08, 'pink_stained_glass', 15, -.5); m(.3, .85, -.24, .08, .14, .08, 'amethyst_block', 15, .7)         # cristaux
def joueur(x, y, z, yaw, coul, main=None):
    e = ','.join(f'{k}:{{id:"minecraft:leather_{v}",components:{{"minecraft:dyed_color":{coul}}}}}' for k, v in (('chest', 'chestplate'), ('legs', 'leggings'), ('feet', 'boots')))
    if main: e += f',mainhand:{{id:"minecraft:{main}"}}'
    ENT.append(f'summon mannequin {OX + x} {y} {z} {{Tags:["maquette"],NoGravity:1b,immovable:1b,hide_description:1b,Rotation:[{yaw}f,0f],equipment:{{{e}}}}}')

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
for x in range(-3, 4):
    for y in range(92, 103):
        s(x, y, -11, 'pearlescent_froglight' if math.hypot(x, y - 96) < 2.4 else 'stone_bricks')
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
kitsu(2.6, 101, 19, .12, 1.15); joueur(-.6, 101, 16.2, 176, 15773375); joueur(.9, 101, 14.4, 185, 16764032)
for x in (-1.6, 1.6): clochette(x, 107.9, PZ + .5, .8, 13)

# ==================== Comparaison : renard du jeu et modèle à nous ====================
OX = 200
for x in range(-9, 10):
    for z in range(-9, 10):
        d = math.hypot(x, z)
        if d > 8.5 + bruit(x, z, 3, 5): continue
        s(x, 100, z, 'moss_block' if bruit(x, z, 3, 9) > .4 else 'grass_block'); s(x, 99, z, 'dirt')
        if z < -1 and R.random() < .6 or d > 5: s(x, 101, z, 'pink_petals[flower_amount=4,facing=%s]' % R.choice(D4)[2])
tube([(-3, 100, -5), (-3.4, 104, -5.4), (-1.5, 108, -6)], 1.3, .8, 'cherry_wood'); plateau(-1.5, 108, -6, 6, .5); plateau(4, 107, -7, 4, .5)
for x in (-1, 1): s(x, 101, 0, 'polished_diorite_slab[type=bottom]')
ENT.append(f'summon fox {OX - .5} 101.5 .5 {{Tags:["maquette"],NoAI:1b,Silent:1b,Sitting:1b,PersistenceRequired:1b,Rotation:[0f,0f]}}'); kitsu(1.5, 101.5, .5, 0)

# ==================== 2. La salle du gardien ====================
OX = 400; RS, HS = 21, 25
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
            for y in range(97, 101): s(x, y, z, 'water')
            s(x, 96, z, 'sea_lantern' if R.random() < .3 else 'prismarine' if R.random() < .5 else 'calcite')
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
for (X, y, z), b in list(B.items()):
    x = X - OX
    if abs(x) > 22 or y < 108: continue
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
kitsu(-2.4, 101, 10.8, 2.6, 1.15); joueur(-.7, 101, 10.6, 178, 15773375); joueur(2.6, 101, 9.4, 165, 16764032, 'iron_sword')

# ---------- écriture ----------
if __name__ == '__main__':
    out = sys.argv[1]; D = out + '/data/maquette/function'; os.makedirs(D, exist_ok=True)
    json.dump({'pack': {'description': 'Maquette du donjon', 'min_format': 94, 'max_format': 99}}, open(out + '/pack.mcmeta', 'w'))
    b = out + '/data/maquette/worldgen/biome'; os.makedirs(b, exist_ok=True)       # le ciel d'aube, à toute heure
    json.dump({'has_precipitation': False, 'temperature': .5, 'downfall': .8, 'carvers': [], 'features': [], 'spawners': {}, 'spawn_costs': {}, 'attributes': {'minecraft:visual/sky_color': '#e79fd0', 'minecraft:visual/fog_color': '#ffd3c4'}, 'effects': {'water_color': '#7fc6e8', 'grass_color': '#a9cf6b', 'foliage_color': '#a9cf6b'}}, open(b + '/aube.json', 'w'))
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
