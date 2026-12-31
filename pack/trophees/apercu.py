"""Planche des modèles seuls, dessinée ici sans le jeu ni aucune image de Mojang : python3 pack/trophees/apercu.py → apercu.png
Deux vues par modèle, de face et de dos. La lumière est simplifiée : le jeu en donne une un peu différente.
"""
import math, os
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from multiprocessing import Pool
from modeles import MODELES, planche
T, S = 300, 2; E = 13.6 * S; TEX = np.asarray(planche(), float)      # taille d'une vue, sur-échantillonnage, points par unité
def tour(x, y, z):
    a, b, c = map(math.radians, (x, y, z)); X = [[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]; Y = [[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]]; Z = [[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]]
    return np.array(Z) @ np.array(Y) @ np.array(X)
FACES = {'up': ((0, 1, 0), 'xz'), 'down': ((0, -1, 0), 'xz'), 'south': ((0, 0, 1), 'xy'), 'north': ((0, 0, -1), 'xy'), 'east': ((1, 0, 0), 'zy'), 'west': ((-1, 0, 0), 'zy')}
def vue(m, lacet):
    N = T * S; im = np.tile(np.array([250, 240, 236.]), (N, N, 1)); prof = np.full((N, N), -1e9); V = tour(24, 0, 0) @ tour(0, lacet, 0); L = np.array([.35, .85, .5]); L /= np.linalg.norm(L)
    for e in m.e:
        a, b = np.array(e['from'], float), np.array(e['to'], float); r = e.get('rotation'); R = tour(r['x'], r['y'], r['z']) if r else np.eye(3); o = np.array(r['origin'] if r else (0, 0, 0), float)
        for nom, (n, axes) in FACES.items():
            nv = V @ R @ np.array(n)
            if nv[2] <= 0: continue
            i, j = 'xyz'.index(axes[0]), 'xyz'.index(axes[1]); k = 3 - i - j; pas = .6 / E
            u, v = np.meshgrid(np.arange(a[i], b[i] + pas, pas).clip(a[i], b[i]), np.arange(a[j], b[j] + pas, pas).clip(a[j], b[j])); p = np.zeros((u.size, 3)); p[:, i], p[:, j], p[:, k] = u.ravel(), v.ravel(), (b if sum(n) > 0 else a)[k]
            s, t = (p[:, i] - a[i]) / (b[i] - a[i]), (p[:, j] - a[j]) / (b[j] - a[j])
            if nom in ('north', 'east'): s = 1 - s
            if nom != 'up': t = 1 - t
            U = e['faces'][nom]['uv']; tx = ((U[0] + (U[2] - U[0]) * s) * 8).clip(U[0] * 8, U[2] * 8 - 1e-6).astype(int); ty = ((U[1] + (U[3] - U[1]) * t) * 8).clip(U[1] * 8, U[3] * 8 - 1e-6).astype(int)
            q = (V @ ((R @ (p - o).T).T + o - [8, 7, 8]).T).T; X = (N / 2 + q[:, 0] * E).astype(int); Y = (N / 2 - q[:, 1] * E).astype(int); ok = (X >= 0) & (X < N) & (Y >= 0) & (Y < N)
            X, Y, z, c = X[ok], Y[ok], q[ok, 2], TEX[ty[ok], tx[ok]]; g = max(.62 + .42 * max(0, float(R @ np.array(n) @ L)), .62 + .025 * e.get('light_emission', 0)); w = np.argsort(z); X, Y, z, c = X[w], Y[w], z[w], c[w]
            d = z > prof[Y, X] + 1e-6; prof[Y[d], X[d]] = z[d]; im[Y[d], X[d]] = (c[d] * g).clip(0, 255)
    return Image.fromarray(im.astype('uint8')).resize((T, T), Image.LANCZOS)
def deux(n): return vue(MODELES[n], -30), vue(MODELES[n], 150)
if __name__ == '__main__':
    noms = list(MODELES); H = T + 26; p = Image.new('RGB', (T * 6, H * (len(noms) // 3)), (250, 240, 236)); d = ImageDraw.Draw(p)
    with Pool(4) as pool: V = pool.map(deux, noms)
    for i, (n, (a, b)) in enumerate(zip(noms, V)): x, y = i % 3 * 2 * T, i // 3 * H; p.paste(a, (x, y + 26)); p.paste(b, (x + T, y + 26)); d.text((x + T, y + 16), n.replace('_', ' '), (122, 50, 70), ImageFont.load_default(18), 'mm')
    p.quantize(256, kmeans=3, dither=0).save(os.path.dirname(os.path.abspath(__file__)) + '/apercu.png', optimize=True)
