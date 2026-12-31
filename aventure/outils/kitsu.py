#!/usr/bin/env python3
"""Kitsu : modèle en cubes, texture et animations, tout dessiné ici. 16 unités = 1 bloc.
kitsu.py            écrit ../pack (modèles, texture) et ../kitsu.json (poses prêtes pour le plugin)
kitsu.py planche    écrit aussi ../apercus/kitsu.png et kitsu.gif, avec notre propre rendu (aucune image du jeu)
Repère : x = sa gauche, y = haut, z = devant. Pour changer une couleur : C ; une taille : PIECES ; un mouvement : anime()."""
import json, math, os, random, sys
from PIL import Image, ImageDraw, ImageFont
import numpy as np
ICI = os.path.dirname(os.path.abspath(__file__)); AV = ICI + '/..'; NS = 'nuagine_aventure'
C = dict(roux='#f58a3c', roux2='#ec7f33', creme='#fff3e4', creme2='#f3dccb', brun='#5a2f2b', rose='#f58fb4', rose2='#d9608f', or_='#ffcf57', or2='#e09a2e', nuit='#2c1a2b', violet='#a55fe0', violet2='#d3a2ff', violet3='#7a3bb8', blanc='#ffffff', oreille='#ffb6c9')
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)); mul = lambda c, k: tuple(max(0, min(255, round(v * k))) for v in c)
def poil(a, b):     # poils : taches douces, plus sombre vers le bas
    return lambda i, j, w, h, f, r: mul(rgb(C[a]) if r.random() > .09 else rgb(C[b]), (1.03 if f == 'up' else 1.02 - .1 * j / max(1, h)) * r.uniform(.985, 1.015))
def uni(a, b): return lambda i, j, w, h, f, r: rgb(C[b]) if (j == h - 1 and h > 1) or (i == w - 1 and w > 2) else rgb(C[a])
def cristal(i, j, w, h, f, r): return rgb(C['violet2' if (i + j) % 5 == 0 or i == 0 else 'violet3' if i == w - 1 else 'violet'])
def bas_brun(i, j, w, h, f, r): return rgb(C['brun']) if f == 'down' or (f != 'up' and j > h * .55) else poil('roux', 'roux2')(i, j, w, h, f, r)
def visage(i, j, w, h, f, r):
    """Devant de la tête : 18 x 13 points. Yeux, sourcils, petite marque dorée."""
    x = min(i, w - 1 - i); c = poil('roux', 'roux2')(i, j, w, h, f, r)
    if f != 'south': return c
    if (i, j) in ((8, 1), (9, 1), (8, 4), (9, 4)) or (j in (2, 3) and 7 <= i <= 10): return rgb(C['or_'])
    if j == 4 and x in (3, 4): return rgb(C['creme'])
    if 6 <= j <= 9 and x in (3, 4): return rgb(C['blanc']) if j == 6 and i in (4, w - 4) else rgb(C['nuit'])
    if j >= 7 and x < 2: return rgb(C['creme'])
    return c
def joue(i, j, w, h, f, r): return rgb(C['rose']) if f == 'south' and j in (0, 1) and min(i, w - 1 - i) in (1, 2, 3) else poil('creme', 'creme2')(i, j, w, h, f, r)
def museau(i, j, w, h, f, r):
    if f == 'south' and j <= 1 and 2 <= i <= w - 3 or f == 'up' and j >= h - 1 and 2 <= i <= w - 3: return rgb(C['nuit'])
    if f == 'south' and (j == 3 and i in (3, 4) or j == 4 and i in (2, 5)): return rgb(C['brun'])
    return poil('creme', 'creme2')(i, j, w, h, f, r)
def oreille(i, j, w, h, f, r): return rgb(C['oreille']) if f == 'south' and 0 < i < w - 1 and j > 0 else poil('roux', 'roux2')(i, j, w, h, f, r)
def grelot(i, j, w, h, f, r):
    if f == 'south' and (j == h - 2 and 0 < i < w - 1 or j == h - 1 and i in (w // 2, w // 2 - 1)): return rgb(C['nuit'])
    return rgb(C['blanc']) if (i, j) == (0, 0) else rgb(C['or2'] if j == h - 1 else 'or_' and C['or_'])
R, W, B = poil('roux', 'roux2'), poil('creme', 'creme2'), uni('brun', 'nuit')
# pièce : (parent, pivot, [(de, à, matière, tourne z)])
PIECES = {
 'corps': (None, (0, 5.5, -1), [((-3, 3, -5.5), (3, 8, 3.5), R), ((-2.2, 2.6, 1), (2.2, 7, 4), W), ((-3.4, 7, .6), (3.4, 8.4, 4.4), uni('rose', 'rose2')), ((-1.5, 4, 3.6), (1.5, 6.9, 6), grelot)]),
 'tete': ('corps', (0, 8, 2.5), [((-4.5, 8, -.5), (4.5, 14.5, 6), visage), ((-5, 7.8, 0), (5, 9.9, 6.3), joue), ((-2, 7.9, 5.8), (2, 10.4, 8.4), museau)]),
 'oreille_g': ('tete', (3, 14.2, 2.5), [((1.3, 14, 1.8), (4.7, 16.2, 3.6), oreille), ((2, 16.2, 1.9), (4.6, 17.8, 3.5), oreille), ((2.9, 17.8, 2), (4.5, 19, 3.4), B)]),
 'oreille_d': ('tete', (-3, 14.2, 2.5), [((-4.7, 14, 1.8), (-1.3, 16.2, 3.6), oreille), ((-4.6, 16.2, 1.9), (-2, 17.8, 3.5), oreille), ((-4.5, 17.8, 2), (-2.9, 19, 3.4), B)]),
 'queue': ('corps', (0, 6, -5), [((-1.3, 4.8, -7.5), (1.3, 7.4, -4.8), R), ((-2, 5.2, -10.5), (2, 9.2, -6.8), R), ((-2.5, 7.4, -12.4), (2.5, 12.4, -7.6), R), ((-2.2, 12, -12), (2.2, 15, -8), W), ((-1.5, 14.6, -11.3), (1.5, 16.4, -8.7), uni('rose', 'rose2')), ((-.9, 16, -10.9), (.9, 20.4, -9.1), cristal), ((.7, 15.6, -10.3), (2.1, 18.4, -8.9), cristal), ((-2, 15.6, -11.2), (-.7, 17.8, -9.9), cristal)]),
 'patte_ag': (None, (1.8, 4.5, 2.2), [((.7, 0, 1.1), (2.9, 4.8, 3.3), bas_brun)]), 'patte_ad': (None, (-1.8, 4.5, 2.2), [((-2.9, 0, 1.1), (-.7, 4.8, 3.3), bas_brun)]),
 'patte_rg': (None, (1.8, 4.5, -4), [((.6, 0, -5.4), (3.1, 5, -2.8), bas_brun)]), 'patte_rd': (None, (-1.8, 4.5, -4), [((-3.1, 0, -5.4), (-.6, 5, -2.8), bas_brun)])}
# ---------- texture et modèles ----------
T = 128; PT = 2      # deux points par unité
class Planche:
    def __init__(s): s.im = Image.new('RGBA', (T, T)); s.x = s.y = s.h = 0; s.rnd = random.Random(11)
    def face(s, w, h, mat, f):
        w, h = max(1, round(w * PT)), max(1, round(h * PT))
        if s.x + w > T: s.x = 0; s.y += s.h; s.h = 0
        assert s.y + h <= T, 'texture pleine'
        for i in range(w):
            for j in range(h): s.im.putpixel((s.x + i, s.y + j), mat(i, j, w, h, f, s.rnd) + (255,))
        z = (s.x, s.y, w, h); s.x += w; s.h = max(s.h, h); return z
pl = Planche(); FACES = {}
for nom, (_, piv, cubes) in PIECES.items():
    FACES[nom] = []
    for a, b, m in cubes:
        dx, dy, dz = (b[k] - a[k] for k in range(3)); FACES[nom].append((a, b, {f: pl.face(*t, m, f) for f, t in (('south', (dx, dy)), ('north', (dx, dy)), ('east', (dz, dy)), ('west', (dz, dy)), ('up', (dx, dz)), ('down', (dx, dz)))}))
def ecrire_pack():
    b = f'{AV}/pack/assets/{NS}'; [os.makedirs(f'{b}/{d}', exist_ok=True) for d in ('items/kitsu', 'models/kitsu', 'textures/item')]; pl.im.save(f'{b}/textures/item/kitsu.png', optimize=True); opp = dict(south='north', north='south', east='west', west='east', up='up', down='down'); q = 16 / T
    for nom, (_, p, _c) in PIECES.items():
        el = []
        for a, z, fs in FACES[nom]:       # le jeu tourne l'objet affiché d'un demi-tour : le modèle regarde donc au nord
            fr = [8 - (z[0] - p[0]), 8 + a[1] - p[1], 8 - (z[2] - p[2])]; to = [8 - (a[0] - p[0]), 8 + z[1] - p[1], 8 - (a[2] - p[2])]
            el.append({'from': [round(v, 3) for v in fr], 'to': [round(v, 3) for v in to], 'faces': {opp[f]: dict(uv=[x * q, y * q, (x + w) * q, (y + h) * q], texture='#0', **({'rotation': 180} if f in ('up', 'down') else {})) for f, (x, y, w, h) in fs.items()}})
        json.dump({'textures': {'0': f'{NS}:item/kitsu', 'particle': f'{NS}:item/kitsu'}, 'elements': el}, open(f'{b}/models/kitsu/{nom}.json', 'w'), separators=(',', ':'))
        json.dump({'model': {'type': 'minecraft:model', 'model': f'{NS}:kitsu/{nom}'}}, open(f'{b}/items/kitsu/{nom}.json', 'w'))
    json.dump({'pack': {'description': 'Yunori, aventure', 'pack_format': 75, 'min_format': 75, 'max_format': 75}}, open(f'{AV}/pack/pack.mcmeta', 'w'))
# ---------- animations ----------
def qe(x, y, z):    # degrés, ordre x puis y puis z
    q = (0, 0, 0, 1)
    for ax, a in ((0, x), (1, y), (2, z)): m = [0, 0, 0, math.cos(math.radians(a) / 2)]; m[ax] = math.sin(math.radians(a) / 2); q = qm(m, q)
    return q
def qm(a, b): x, y, z, w = a; X, Y, Z, W_ = b; return (w * X + x * W_ + y * Z - z * Y, w * Y - x * Z + y * W_ + z * X, w * Z + x * Y - y * X + z * W_, w * W_ - x * X - y * Y - z * Z)
def qv(q, v): r = qm(qm(q, (*v, 0)), (-q[0], -q[1], -q[2], q[3])); return r[:3]
ASSIS = {'corps': ((0, .8, -.6), (-30, 0, 0)), 'tete': ((0, .9, .2), (30, 0, 0)), 'queue': ((0, -1, .6), (22, 24, 0)), 'patte_ag': ((0, 0, .6), (0, 0, 0)), 'patte_ad': ((0, 0, .6), (0, 0, 0)), 'patte_rg': ((.9, -3, .6), (-80, 10, 0)), 'patte_rd': ((-.9, -3, .6), (-80, -10, 0))}
def anime(nom, t):
    """Pose à l'instant t (0 à 1) : pièce -> (décalage, rotation en degrés)."""
    s = lambda k=1, d=0: math.sin(2 * math.pi * (k * t + d)); P = {}
    if nom == 'marcher':
        for p, g in (('patte_ag', 1), ('patte_rd', 1), ('patte_ad', -1), ('patte_rg', -1)): P[p] = ((0, max(0, g * s(1, .25)) * .7, 0), (-g * 34 * s(), 0, 0))
        P.update(corps=((0, .35 * abs(s()), 0), (0, 0, 2 * s())), tete=((0, 0, 0), (3 * s(2), 0, -2 * s())), queue=((0, 0, 0), (-12, 12 * s(), 0)), oreille_g=((0, 0, 0), (4 * s(2), 0, 0)), oreille_d=((0, 0, 0), (4 * s(2), 0, 0)))
    elif nom == 's_asseoir':   # de debout (0) à assis (1)
        e = t * t * (3 - 2 * t); P = {p: (tuple(v * e for v in d), tuple(v * e for v in r)) for p, (d, r) in ASSIS.items()}
    elif nom == 'assis': P = dict(ASSIS)      # immobile
    elif nom == 'oreilles':    # assis, une oreille puis l'autre, tête penchée
        P = dict(ASSIS); g = lambda a, b: math.sin(math.pi * (t - a) / (b - a)) if a < t < b else 0
        P['oreille_g'] = ((0, 0, 0), (0, 0, -26 * abs(math.sin(math.pi * 4 * t)) * (t < .5))); P['oreille_d'] = ((0, 0, 0), (0, 0, 26 * abs(math.sin(math.pi * 4 * t)) * (t >= .5)))
        P['tete'] = ((0, .9, .2), (30, 0, 12 * g(0, 1))); P['queue'] = ((0, -1, .6), (22, 24 + 12 * s(), 0))
    elif nom == 'joie':        # petit bond, la queue remue
        h = math.sin(math.pi * lim(t / .6)); d = lim((t - .6) / .4)
        P.update({p: ((0, 6 * h, 0), (g * 38 * h, 0, 0)) for p, g in (('patte_ag', -1), ('patte_ad', -1), ('patte_rg', 1), ('patte_rd', 1))})
        P.update(corps=((0, 6 * h - .8 * math.sin(math.pi * d), 0), (-14 * h, 0, 0)), tete=((0, 0, 0), (-8 * h, 0, 8 * s(2))), queue=((0, 0, 0), (-10 * h, 30 * s(3), 0)), oreille_g=((0, 0, 0), (-18 * h, 0, -10 * h)), oreille_d=((0, 0, 0), (-18 * h, 0, 10 * h)))
    return P
lim = lambda v: max(0, min(1, v))
def monde(P):
    """Pose finale de chaque pièce, parents compris : position du pivot (unités) et rotation."""
    out = {}
    for nom, (par, piv, _) in PIECES.items():
        d, r = P.get(nom, ((0, 0, 0), (0, 0, 0))); q = qe(*r); pos = tuple(piv[k] + d[k] for k in range(3))
        if par: pp, pq = out[par]; o = PIECES[par][1]; v = qv(pq, tuple(pos[k] - o[k] for k in range(3))); pos = tuple(pp[k] + v[k] for k in range(3)); q = qm(pq, q)
        out[nom] = (pos, q)
    return out
ANIMS = {'marcher': (12, 8, True), 's_asseoir': (10, 5, False), 'oreilles': (32, 16, True), 'joie': (20, 10, False), 'assis': (2, 1, False)}     # durée en ticks, images clés, en boucle
def ecrire_poses():
    f = lambda t: [round(v, 4) + 0 for v in t]; o = {'taille': 1.15, 'pieces': list(PIECES), 'animations': {}}
    for n, (ticks, k, boucle) in ANIMS.items(): o['animations'][n] = dict(ticks=ticks, boucle=boucle, cles=[{'t': round(ticks * i / k, 2), 'poses': {p: [f(v / 16 for v in a), f(q)] for p, (a, q) in monde(anime(n, i / k)).items()}} for i in range(k + 1)])
    json.dump(o, open(AV + '/kitsu.json', 'w'), separators=(',', ':'))
def invocations(x, y, z, yaw, pose, taille=1.15, tag='maquette'):
    """Commandes qui montrent une pose dans le jeu (maquette)."""
    f = lambda l: '[' + ','.join('%.4ff' % v for v in l) + ']'
    return [f'summon item_display {x} {y} {z} {{Tags:["{tag}"],view_range:4f,Rotation:[{yaw}f,0f],item:{{id:"minecraft:paper",components:{{"minecraft:item_model":"{NS}:kitsu/{n}"}}}},item_display:"none",transformation:{{translation:{f([v * taille / 16 for v in a])},left_rotation:{f(q)},scale:{f([taille] * 3)},right_rotation:[0f,0f,0f,1f]}}}}' for n, (a, q) in monde(pose).items()]
# ---------- notre rendu, pour la planche ----------
def rendu(P, cote, yaw=35, pen=14, k=11):
    N = cote * 2; img = np.zeros((N, N, 4), np.uint8); zb = np.full((N, N), -1e9); tex = np.array(pl.im); cy, sy, cp, sp = (f(math.radians(a)) for a in (yaw, pen) for f in (math.cos, math.sin)); L = (.35, .8, .5)
    for nom, (pos, q) in monde(P).items():
        o = PIECES[nom][1]; cols = [np.array(qv(q, e)) for e in ((1, 0, 0), (0, 1, 0), (0, 0, 1))]; M = np.stack(cols, 1)
        for a, b, fs in FACES[nom]:
            a, b = np.array(a, float), np.array(b, float); dx, dy, dz = b - a
            for f, (tx, ty, w, h) in fs.items():
                org, U, V, n = {'south': ((a[0], b[1], b[2]), (dx, 0, 0), (0, -dy, 0), (0, 0, 1)), 'north': ((b[0], b[1], a[2]), (-dx, 0, 0), (0, -dy, 0), (0, 0, -1)), 'east': ((b[0], b[1], b[2]), (0, 0, -dz), (0, -dy, 0), (1, 0, 0)), 'west': ((a[0], b[1], a[2]), (0, 0, dz), (0, -dy, 0), (-1, 0, 0)), 'up': ((a[0], b[1], a[2]), (dx, 0, 0), (0, 0, dz), (0, 1, 0)), 'down': ((a[0], a[1], b[2]), (dx, 0, 0), (0, 0, -dz), (0, -1, 0))}[f]
                nm = M @ np.array(n, float); v = nm[0] * -sy * cp + nm[1] * sp + nm[2] * cy * cp
                if v <= 0: continue
                nu, nv = (max(2, int(np.linalg.norm(t) * k * 2.3)) for t in (U, V)); u_, v_ = np.meshgrid((np.arange(nu) + .5) / nu, (np.arange(nv) + .5) / nv)
                p = np.array(org)[:, None, None] + np.array(U)[:, None, None] * u_ + np.array(V)[:, None, None] * v_ - np.array(o)[:, None, None]; p = np.tensordot(M, p, 1) + np.array(pos)[:, None, None]
                X = p[0] * cy + p[2] * sy; Z = -p[0] * sy + p[2] * cy; Y = p[1] * cp - Z * sp; D = p[1] * sp + Z * cp
                ix = np.clip((N / 2 + X * k * 2 * .5 * 2 / 2).astype(int), 0, N - 1); iy = np.clip((N * .9 - Y * k * 2 * .5 * 2 / 2).astype(int), 0, N - 1)
                e = .78 + .32 * max(0, float(nm @ np.array(L))); c = tex[ty + np.minimum((v_ * h).astype(int), h - 1), tx + np.minimum((u_ * w).astype(int), w - 1)].copy(); c[..., :3] = np.clip(c[..., :3] * e, 0, 255)
                ordre = np.argsort(D.ravel()); ix, iy, d, c = ix.ravel()[ordre], iy.ravel()[ordre], D.ravel()[ordre], c.reshape(-1, 4)[ordre]; ok = d > zb[iy, ix]; img[iy[ok], ix[ok]] = c[ok]; zb[iy[ok], ix[ok]] = d[ok]
    return Image.fromarray(img).resize((cote, cote), Image.LANCZOS)
def planche():
    fo = lambda t: ImageFont.truetype(AV + '/../outils/fonts/fredoka-bold.ttf', t); W_, H = 1500, 900; im = Image.new('RGB', (W_, H), '#ffe9df'); d = ImageDraw.Draw(im)
    def carte(x, y, w, h, titre): d.rounded_rectangle((x, y, x + w, y + h), 18, '#f9c9d6'); d.text((x + 20, y + 12), titre, '#3d2436', fo(26))
    for x, y, w, titre, poses in ((20, 20, 720, 'Kitsu', [('s_asseoir', 1, a) for a in (0, 40, 200)]), (760, 20, 720, 'Marcher', [('marcher', t, 65) for t in (.25, .5, .75)]), (20, 460, 460, "S'asseoir", [('s_asseoir', t, 60) for t in (0, 1)]), (500, 460, 460, 'Remuer les oreilles', [('oreilles', t, 15) for t in (.375, .625)]), (980, 460, 500, 'Joie', [('joie', t, 50) for t in (.3, .8)])):
        carte(x, y, w, 420, titre)
        for i, (n, t, a) in enumerate(poses): r = rendu(anime(n, t), 340, a, 12, 17); im.paste(r, (x + round(w * (i + .5) / len(poses)) - 170, y + 70), r)
    im.save(AV + '/apercus/kitsu.png', optimize=True); G = []
    for i in range(24):
        g = Image.new('RGB', (1120, 330), '#f9c9d6'); e = ImageDraw.Draw(g)
        for j, (n, ti) in enumerate((('marcher', 'Marcher'), ('s_asseoir', "S'asseoir"), ('oreilles', 'Oreilles'), ('joie', 'Joie'))):
            T_ = i / 24; t = (T_ * 3) % 1 if n == 'marcher' else (lim(T_ * 4) if T_ < .6 else lim((1 - T_) * 4)) if n == 's_asseoir' else T_ if n == 'oreilles' else (T_ * 2) % 1; r = rendu(anime(n, t), 300, 45, 12, 14); g.paste(r, (j * 280 - 10, 25), r); e.text((j * 280 + 140, 14), ti, '#3d2436', fo(24), anchor='ma')
        G.append(g.quantize(64))
    G[0].save(AV + '/apercus/kitsu.gif', save_all=True, append_images=G[1:], duration=80, loop=0, optimize=True)
if __name__ == '__main__':
    ecrire_pack(); ecrire_poses(); print(len(PIECES), 'pièces,', sum(len(c) for _, _, c in PIECES.values()), 'cubes, texture utilisée jusqu\'à', pl.y + pl.h, 'sur', T)
    if 'planche' in sys.argv: planche()
