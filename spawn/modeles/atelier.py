"""Atelier des personnages du spawn : pièces en cubes, texture, poses, rendu d'aperçu. Même méthode que Kitsu (aventure/outils/kitsu.py).
Repère : 16 unités = 1 bloc ; x = sa gauche, y = haut, z = devant. Tout est dessiné par le code, aucune image du jeu.
Pièce : nom -> (parent, pivot, [cube]) ; cube : (de, à, matière[, (axe, degrés)]), tourné autour de son centre.
Matière : f(i, j, l, h, face, hasard) -> couleur, i et j en points de texture depuis le coin haut gauche de la face."""
import json, math, os, random
import numpy as np
from PIL import Image
ICI = os.path.dirname(os.path.abspath(__file__)); NS = 'nuagine_spawn'; PT = 2      # deux points par unité, comme Kitsu
OPP = dict(south='north', north='south', east='west', west='east', up='up', down='down')
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
mul = lambda c, k: tuple(max(0, min(255, round(v * k))) for v in c)
mix = lambda a, b, t: tuple(round(a[k] + (b[k] - a[k]) * t) for k in range(3))
lim = lambda v: max(0, min(1, v))

# ---------- rotations (x, y, z, w) ----------
def qm(a, b): x, y, z, w = a; X, Y, Z, W = b; return (w * X + x * W + y * Z - z * Y, w * Y - x * Z + y * W + z * X, w * Z + x * Y - y * X + z * W, w * W - x * X - y * Y - z * Z)
def qe(x, y, z):    # degrés, ordre x puis y puis z
    q = (0, 0, 0, 1)
    for ax, a in ((0, x), (1, y), (2, z)): m = [0, 0, 0, math.cos(math.radians(a) / 2)]; m[ax] = math.sin(math.radians(a) / 2); q = qm(m, q)
    return q
def qv(q, v): return qm(qm(q, (*v, 0)), (-q[0], -q[1], -q[2], q[3]))[:3]

# ---------- matières ----------
def grain(a, b, k=.1, bas=.1):   # poils ou tissu : taches douces, plus sombre vers le bas
    a, b = rgb(a), rgb(b); return lambda i, j, w, h, f, r: mul(a if r.random() > k else b, (1.03 if f == 'up' else .88 if f == 'down' else 1.02 - bas * j / max(1, h)) * r.uniform(.985, 1.015))
def bord(a, b):                  # uni, avec une ombre en bas et à droite
    a, b = rgb(a), rgb(b); return lambda i, j, w, h, f, r: b if (j == h - 1 and h > 1) or (i == w - 1 and w > 2) else mul(a, 1.06) if j == 0 else a
def bois(a, b): a, b = rgb(a), rgb(b); return lambda i, j, w, h, f, r: mix(a, b, (.75 if (j if w >= h else i) % 4 == 3 else .15) + r.uniform(-.1, .1))
def sur(fond, dessins, faces=('south',)):   # dessin en lettres posé au centre d'une face ; dessins : (motif, couleurs, x, y), x et y en fraction
    def m(i, j, w, h, f, r):
        c = fond(i, j, w, h, f, r)
        if f in faces:
            for motif, coul, px, py in dessins:
                L, H = len(motif[0]), len(motif); x, y = i - round((w - L) * px), j - round((h - H) * py)
                if 0 <= x < L and 0 <= y < H and motif[y][x] != '.': c = rgb(coul[motif[y][x]])
        return c
    return m
PETALE = ['...a.a...', '..aaaaa..', 'aa.aaa.aa', 'aaaabaaaa', '.aabcbaa.', '..aabaa..', '.aaabaaa.', '.aaa.aaa.', '..a...a..']
FLEUR = ['.a.a.', 'aabaa', '.bcb.', 'aabaa', '.a.a.']

class Modele:
    def __init__(s, nom, pieces, cote=128, graine=11):
        s.nom, s.pieces, s.T = nom, pieces, cote; s.im = Image.new('RGBA', (cote, cote)); R = random.Random(graine); faces = []; s.faces = {}
        for n, (_, _, cubes) in pieces.items():
            s.faces[n] = []
            for c in cubes:
                a, b, m = c[:3]; d = [b[k] - a[k] for k in range(3)]; assert min(d) > 0, (n, c[:2]); e = (a, b, {}, c[3] if len(c) > 3 else None); s.faces[n].append(e)
                for f, (w, h) in dict(south=(0, 1), north=(0, 1), east=(2, 1), west=(2, 1), up=(0, 2), down=(0, 2)).items(): faces.append((max(1, round(d[h] * PT)), max(1, round(d[w] * PT)), len(faces), f, m, e[2]))
        x = y = ligne = 0
        for h, w, _, f, m, sortie in sorted(faces, key=lambda t: (-t[0], -t[1], t[2])):
            if x + w > cote: x = 0; y += ligne; ligne = 0
            assert y + h <= cote, f'{nom} : texture pleine'
            for i in range(w):
                for j in range(h): s.im.putpixel((x + i, y + j), tuple(m(i, j, w, h, f, R)) + (255,))
            sortie[f] = (x, y, w, h); x += w; ligne = max(ligne, h)
        s.haut = y + ligne
    def ecrire(s, pack):
        b = f'{pack}/assets/{NS}'; q = 16 / s.T
        for d in (f'items/{s.nom}', f'models/{s.nom}', 'textures/item'): os.makedirs(f'{b}/{d}', exist_ok=True)
        s.im.save(f'{b}/textures/item/{s.nom}.png', optimize=True)
        for n, (_, p, _) in s.pieces.items():
            el = []
            for a, z, fs, rot in s.faces[n]:        # le jeu tourne l'objet affiché d'un demi-tour : le modèle regarde donc au nord
                g = [8 - (z[0] - p[0]), 8 + a[1] - p[1], 8 - (z[2] - p[2])]; h = [8 - (a[0] - p[0]), 8 + z[1] - p[1], 8 - (a[2] - p[2])]; assert min(g) >= -16 and max(h) <= 32, (s.nom, n)
                e = {'from': [round(v, 3) for v in g], 'to': [round(v, 3) for v in h], 'faces': {OPP[f]: dict(uv=[round(v * q, 4) for v in (x, y, x + w, y + k)], texture='#0', **({'rotation': 180} if f in ('up', 'down') else {})) for f, (x, y, w, k) in fs.items()}}
                if rot: e['rotation'] = dict(origin=[round((g[k] + h[k]) / 2, 3) for k in range(3)], axis=rot[0], angle=rot[1] if rot[0] == 'y' else -rot[1])
                el.append(e)
            json.dump({'textures': {'0': f'{NS}:item/{s.nom}', 'particle': f'{NS}:item/{s.nom}'}, 'elements': el}, open(f'{b}/models/{s.nom}/{n}.json', 'w'), separators=(',', ':'))
            json.dump({'model': {'type': 'minecraft:model', 'model': f'{NS}:{s.nom}/{n}'}}, open(f'{b}/items/{s.nom}/{n}.json', 'w'))
        json.dump({'pack': {'description': 'Yunori, spawn', 'pack_format': 75, 'min_format': 75, 'max_format': 75}}, open(f'{pack}/pack.mcmeta', 'w'))
    def monde(s, P):
        """Pose finale de chaque pièce, parents compris : position du pivot (unités) et rotation. P : pièce -> (décalage, degrés)."""
        out = {}
        for n, (par, piv, _) in s.pieces.items():
            d, r = P.get(n, ((0, 0, 0), (0, 0, 0))); q = qe(*r); pos = tuple(piv[k] + d[k] for k in range(3))
            if par: pp, pq = out[par]; o = s.pieces[par][1]; v = qv(pq, tuple(pos[k] - o[k] for k in range(3))); pos = tuple(pp[k] + v[k] for k in range(3)); q = qm(pq, q)
            out[n] = (pos, q)
        return out
    def invocations(s, x, y, z, yaw, pose, taille=1, tag='maquette', lumiere=12):
        """Commandes qui montrent une pose dans le jeu (maquette)."""
        f = lambda l: '[' + ','.join('%.4ff' % v for v in l) + ']'
        return [f'summon item_display {x} {y} {z} {{Tags:["{tag}"],view_range:4f,brightness:{{sky:15,block:{lumiere}}},Rotation:[{yaw}f,0f],item:{{id:"minecraft:paper",components:{{"minecraft:item_model":"{NS}:{s.nom}/{n}"}}}},item_display:"none",transformation:{{translation:{f([v * taille / 16 for v in a])},left_rotation:{f(q)},scale:{f([taille] * 3)},right_rotation:[0f,0f,0f,1f]}}}}' for n, (a, q) in s.monde(pose).items()]
    def rendu(s, P, cote=600, yaw=30, pen=10, k=None):
        """Aperçu avec notre propre rendu : k = points par unité."""
        k = (k or cote / 42) * 2; N = cote * 2; img = np.zeros((N, N, 4), np.uint8); zb = np.full((N, N), -1e9); tex = np.array(s.im); cy, sy, cp, sp = (g(math.radians(a)) for a in (yaw, pen) for g in (math.cos, math.sin)); L = np.array((.35, .8, .5))
        for n, (pos, q) in s.monde(P).items():
            o = np.array(s.pieces[n][1], float); mat = lambda q: np.stack([np.array(qv(q, e)) for e in ((1, 0, 0), (0, 1, 0), (0, 0, 1))], 1); M = mat(q)
            for a, b, fs, rot in s.faces[n]:
                a, b = np.array(a, float), np.array(b, float); dx, dy, dz = b - a; ce = (a + b) / 2; Q = mat(qe(*[rot[1] if rot and rot[0] == e else 0 for e in 'xyz'])); G = M @ Q
                for f, (tx, ty, w, h) in fs.items():
                    org, U, V, nn = {'south': ((a[0], b[1], b[2]), (dx, 0, 0), (0, -dy, 0), (0, 0, 1)), 'north': ((b[0], b[1], a[2]), (-dx, 0, 0), (0, -dy, 0), (0, 0, -1)), 'east': ((b[0], b[1], b[2]), (0, 0, -dz), (0, -dy, 0), (1, 0, 0)), 'west': ((a[0], b[1], a[2]), (0, 0, dz), (0, -dy, 0), (-1, 0, 0)), 'up': ((a[0], b[1], a[2]), (dx, 0, 0), (0, 0, dz), (0, 1, 0)), 'down': ((a[0], a[1], b[2]), (dx, 0, 0), (0, 0, -dz), (0, -1, 0))}[f]
                    nm = G @ np.array(nn, float)
                    if nm[0] * -sy * cp + nm[1] * sp + nm[2] * cy * cp <= 0: continue
                    nu, nv = (max(2, int(np.linalg.norm(t) * k * 1.25)) for t in (U, V)); u, v = np.meshgrid((np.arange(nu) + .5) / nu, (np.arange(nv) + .5) / nv)
                    p = (np.array(org) - ce)[:, None, None] + np.array(U)[:, None, None] * u + np.array(V)[:, None, None] * v; p = np.tensordot(Q, p, 1) + (ce - o)[:, None, None]; p = np.tensordot(M, p, 1) + np.array(pos)[:, None, None]
                    X = p[0] * cy + p[2] * sy; Z = -p[0] * sy + p[2] * cy; Y = p[1] * cp - Z * sp; D = p[1] * sp + Z * cp
                    ix = np.clip((N / 2 + X * k).astype(int), 0, N - 1).ravel(); iy = np.clip((N * .93 - Y * k).astype(int), 0, N - 1).ravel(); D = D.ravel()
                    c = tex[ty + np.minimum((v * h).astype(int), h - 1), tx + np.minimum((u * w).astype(int), w - 1)].reshape(-1, 4).copy(); c[:, :3] = np.clip(c[:, :3] * (.74 + .34 * max(0, float(nm @ L))), 0, 255)
                    t = np.argsort(D); ix, iy, D, c = ix[t], iy[t], D[t], c[t]; ok = D > zb[iy, ix]; img[iy[ok], ix[ok]] = c[ok]; zb[iy[ok], ix[ok]] = D[ok]
        return Image.fromarray(img).resize((cote, cote), Image.LANCZOS)
