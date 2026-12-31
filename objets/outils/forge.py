"""La Forge de l'aube : un autel de magie. Le socle ne bouge pas ; le cœur, les anneaux et les éclats sont des modèles à part, que le plugin fait flotter et tourner."""
import math, random
from PIL import Image
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def mul(c, k): return tuple(max(0, min(255, round(v * k))) for v in c)
def mix(a, b, t): return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))
T = 256                                                    # points de texture ; 1 unité du jeu = 2 points
class Planche:
    """Range chaque face dans la texture : une matière = une petite fonction qui colore un point."""
    def __init__(s): s.im = Image.new('RGBA', (T, T), (0, 0, 0, 0)); s.x = s.y = s.h = 0; s.vu = {}; s.rnd = random.Random(7)
    def face(s, w, h, mat, haut):
        w, h = max(1, round(w * 2)), max(1, round(h * 2)); k = (w, h, mat, haut)
        if k in s.vu: return s.vu[k]
        if s.x + w > T: s.x = 0; s.y += s.h; s.h = 0
        if s.y + h > T: raise SystemExit('texture pleine')
        for i in range(w):
            for j in range(h): s.im.putpixel((s.x + i, s.y + j), MATIERES[mat](i, j, w, h, haut, s.rnd) + (255,))
        uv = [s.x * 16 / T, s.y * 16 / T, (s.x + w) * 16 / T, (s.y + h) * 16 / T]; s.x += w; s.h = max(s.h, h); s.vu[k] = uv; return uv
def marbre(i, j, w, h, haut, r):
    c = mix(rgb('#fff4e6'), rgb('#f0d8ee'), min(1, max(0, .5 + .5 * math.sin(i * .35 + j * .6 + 1.3 * math.sin(j * .4))) ** 3)); return mul(c, (1.02 if j == 0 else .9 if j == h - 1 and not haut else 1) * r.uniform(.985, 1.01))
def lilas(i, j, w, h, haut, r):
    l = j // 5; joint = j % 5 == 4 or (i + (l % 2) * 4) % 8 == 7; c = rgb(['#d3b4e6', '#cba9e0', '#dcc0ec'][(l * 5 + (i + (l % 2) * 4) // 8 * 2) % 3]); return mul(rgb('#a783c4'), r.uniform(.97, 1.03)) if joint else mul(c, r.uniform(.98, 1.03))
def dore(i, j, w, h, haut, r): return rgb('#fff0b0') if j == 0 else rgb('#d9922f') if j == h - 1 and h > 1 else rgb('#ffcf57') if (i + j) % 7 else rgb('#ffe08a')
CIEL = ['.......##......', '..#...##....#..', '.###.##....###.', '..#..##.....#..', '......##.......', '.......##..#...']      # étoiles, constellation et lune
def rune(i, j, w, h, haut, r):
    if w >= 12 and h >= 6: x, y = i - (w - 15) // 2, j - (h - 6) // 2; on = 0 <= x < 15 and 0 <= y < 6 and CIEL[y][x] == '#'
    else: on = (i + 2 * j) % 5 == 1                            # semis de points sur les petites pièces
    return rgb('#ffe99a') if on else mul(rgb('#6d4794'), 1 + .12 * (j / max(1, h)))
def aube(i, j, w, h, haut, r):
    d = math.hypot(i - w / 2 + .5, j - h / 2 + .5) / (w / 2); return mix(rgb('#fffbe8'), rgb('#ff9fc0'), min(1, d * d)) if (round(d * 6) % 2) else mix(rgb('#ffe9b0'), rgb('#d79af0'), min(1, d * d))
def nuage(i, j, w, h, haut, r): return rgb('#ffffff') if haut or j < h * .45 else rgb('#fff0f6') if j < h * .75 else rgb('#ecd4f2')
def bois(i, j, w, h, haut, r): return mul(rgb('#8a4c34' if (j // 2 + (i // 9)) % 2 else '#99583b'), r.uniform(.95, 1.05))
def fleur(i, j, w, h, haut, r): return rgb(r.choice(['#ff9fc0', '#ffb4cf', '#ffc6da', '#f788ae']))
CR = ['#fff6c0', '#ffe2b0', '#ffc6b8', '#ffaccd', '#f796dc', '#d98aec', '#b87af4', '#9868ee']         # du haut du cristal vers le bas
def palier(k): return lambda i, j, w, h, haut, r: mul(rgb(CR[k]), 1.04 if haut else 1.0 if i < w * .5 else .91)
MATIERES = dict({f'p{k}': palier(k) for k in range(8)}, marbre=marbre, lilas=lilas, dore=dore, rune=rune, aube=aube, nuage=nuage, bois=bois, fleur=fleur)

class Modele:
    def __init__(s): s.P = Planche(); s.L = []
    def c(s, x0, y0, z0, x1, y1, z1, mat, lum=0, rot=None, sans=()):
        w, h, d = x1 - x0, y1 - y0, z1 - z0; t = dict(north=(w, h), south=(w, h), east=(d, h), west=(d, h), up=(w, d), down=(w, d)); q = lambda l: [round(v, 3) for v in l]
        o = {'from': q([x0, y0, z0]), 'to': q([x1, y1, z1]), 'faces': {k: {'uv': s.P.face(*v, mat, k in ('up', 'down')), 'texture': '#t'} for k, v in t.items() if k not in sans}}
        if rot: o['rotation'] = {'origin': q(rot[0]), 'x': rot[1], 'y': rot[2], 'z': rot[3]}
        if lum: o['light_emission'] = lum
        if lum >= 9 or mat[0] == 'p' and lum: o['shade'] = False              # sans ombre de face, la matière paraît vraiment lumineuse
        s.L.append(o)
    def pointe(s, x, y0, z, r, h, lum, rot=(0, 45, 0), bas=0, pas=1.0, ton=0):
        """Cristal taillé : des paliers fins, larges à la taille, qui se referment en pointe en haut et (si bas > 0) en bas."""
        o = [x, y0, z]; n = max(3, round(h / pas)); m = max(2, round(bas / pas)) if bas else 0; tot = n + m
        L = [(y0 + h * k / n, y0 + h * (k + 1) / n, r * min(1, 1.12 - .92 * (k / (n - 1)) ** 1.25)) for k in range(n)] + [(y0 - bas * (k + 1) / m, y0 - bas * k / m, r * (.86 - .7 * k / max(1, m - 1))) for k in range(m)]
        for a, b, q in L: s.c(x - q, a, z - q, x + q, b, z + q, f'p{min(7, int((1 - ((a + b) / 2 - y0 + bas) / (h + bas)) * 7.99) + ton)}', lum, (o, *rot))

def socle(v, spectacle, active):
    m = v.c; g = lambda a, b: b if active else a
    m(0, 0, 1.5, 16, 1.5, 14.5, 'marbre'); m(1.5, 0, 0, 14.5, 1.5, 16, 'marbre'); m(1.5, 1.5, 1.5, 14.5, 3, 14.5, 'marbre'); m(2.5, 3, 2.5, 13.5, 3.5, 13.5, 'dore')
    m(4, 3.5, 4, 12, 8.5, 12, 'lilas')
    for a in ((4.5, 4.5, 3.6, 11.5, 7.5, 12.4), (3.6, 4.5, 4.5, 12.4, 7.5, 11.5)): m(*a, 'rune', g(5, 12), sans=('up', 'down'))      # runes sur les quatre côtés
    for x in (3.6, 11.4):
        for z in (3.6, 11.4): m(x, 3.5, z, x + 1, 8.5, z + 1, 'dore')
    m(2.5, 8.5, 2.5, 13.5, 9.25, 13.5, 'dore'); m(1.5, 9.25, 2.5, 14.5, 10.75, 13.5, 'marbre'); m(2.5, 9.25, 1.5, 13.5, 10.75, 14.5, 'marbre'); m(3.5, 10.75, 3.5, 12.5, 11, 12.5, 'aube', g(6, 15), sans=('down',))
    for a in ((3, 10.75, 2.5, 13, 11.5, 3.5), (3, 10.75, 12.5, 13, 11.5, 13.5), (2.5, 10.75, 3.5, 3.5, 11.5, 12.5), (12.5, 10.75, 3.5, 13.5, 11.5, 12.5)): m(*a, 'dore')
    # nuages au pied, bouquets de cristaux, branche de cerisier
    for a in ((-.75, 0, 11, 3, 2.5, 16.75), (0, 2.5, 12.5, 2.25, 3.75, 16), (13.5, 0, -.75, 16.75, 2.25, 3.5), (14.25, 2.25, 0, 16.25, 3.25, 2.5), (3, 0, 14.5, 6, 1.75, 17)): m(*a, 'nuage')
    v.pointe(13.8, 1.2, 13.6, 1.1, 5.2, g(6, 11), (0, 30, -8)); v.pointe(15, .8, 11.8, .8, 3.2, g(6, 11), (14, 10, -20), ton=1); v.pointe(11.9, .9, 15, .8, 3.4, g(6, 11), (18, 60, 6), ton=1); v.pointe(2, 1.2, 2.2, 1, 4.2, g(6, 11), (-8, 20, 10), ton=1)
    if spectacle:                                          # croissant de lune dressé derrière le cœur
        cy, R = 19.5, 8.2
        for k in range(-6, 7):
            a = k * 20; e = 1.9 - abs(k) * .17; m(8 - 1.55, cy - R - e / 2, 3.1, 8 + 1.55, cy - R + e / 2, 4.5, 'dore', g(3, 7), ([8, cy, 3.8], 0, 0, a))
            if abs(k) < 6: m(8 - 1.3, cy - R - e / 2 + .35, 2.8, 8 + 1.3, cy - R + e / 2 - .35 + .1, 4.8, 'rune' if k % 2 else 'marbre', g(4, 12), ([8, cy, 3.8], 0, 0, a))
        for a in ((-.75, 0, -.75, 3, 1.75, 1.5), (0, 8.5, 12.5, 2.5, 9.75, 15), (13.6, 8, 11, 16.2, 9.4, 13.6), (15, 9.4, 11.8, 17, 10.4, 14)): m(*a, 'nuage')
        for a in ((1.2, 11.5, 11), (12.8, 11.5, 13), (0, 4.4, 8), (15.4, 6, 6.6), (5, 3.5, 13)): m(a[0], a[1], a[2], a[0] + 1.1, a[1] + .3, a[2] + .9, 'fleur', 4, ([a[0], a[1], a[2]], 14, 30, 10))
    else:
        m(1.3, 1.5, 6.2, 2, 6.5, 6.9, 'bois', 0, ([1.6, 1.5, 6.5], 0, 0, 6)); m(1.1, 6, 6.2, 1.8, 9.4, 6.9, 'bois', 0, ([1.4, 6, 6.5], 24, 0, -4))
        for a in ((.4, 7.6, 7, 2.2, 9.4, 9), (.2, 5.4, 4.8, 1.9, 7, 6.6), (.5, 9.2, 6.2, 2, 10.4, 7.8)): m(*a, 'fleur')
def coeur(v, active):
    l = 15 if active else 9; v.pointe(8, 7.4, 8, 2.5, 7.2, l, bas=5.6); v.pointe(8, 7.4, 8, 2.35, 6.4, l, (0, 0, 0), bas=5, ton=1)
def anneau(v, active):
    R, w = 7.2, .8; l = R * math.tan(math.pi / 12) + .12
    for k in range(12): v.c(8 - l, 7.5, 8 - R - w / 2, 8 + l, 8.5, 8 - R + w / 2, 'rune' if k % 3 == 0 else 'dore', 12 if k % 3 == 0 else 6, ([8, 8, 8], 0, k * 30, 0))
def eclats(v, active):
    for k, (r, y, h) in enumerate(((8.6, 8, 3), (9, 4.6, 2.2), (8.4, 10, 2.4), (9, 6, 2.8))):
        a = math.radians(45 + 90 * k); v.pointe(8 + r * math.cos(a), y, 8 + r * math.sin(a), .75, h, 11, (12, 20 * k, 10), bas=h * .8, pas=.8, ton=k % 2)
def forges(ecrire, NS):
    n = {}; q = lambda ro, tr, sc: {'rotation': ro, 'translation': tr, 'scale': [sc] * 3}
    def sortir(nom, f):
        v = Modele(); f(v); ecrire(f'{NS}/textures/block/{nom}.png', v.P.im); n[nom] = len(v.L)
        ecrire(f'{NS}/models/block/{nom}.json', {'textures': {'t': f'{NS}:block/{nom}', 'particle': f'{NS}:block/{nom}'}, 'gui_light': 'front' if 'objet' in nom else 'side', 'display': {'gui': q([28, 35, 0], [0, -2.6, 0], .56), 'ground': q([0, 0, 0], [0, 3, 0], .3), 'fixed': q([0, 0, 0], [0, 0, 0], 1),
            'thirdperson_righthand': q([75, 45, 0], [0, 2.5, 0], .375), 'firstperson_righthand': q([0, 45, 0], [0, 0, 0], .4)}, 'elements': v.L})
    def decale(v, f, dy):                                   # recopie le cœur au-dessus du socle, pour l'objet dans l'inventaire
        i = len(v.L); f(v, False)
        for e in v.L[i:]:
            for k in (e['from'], e['to'], e['rotation']['origin']): k[1] = round(k[1] + dy, 3)
    for nom, s in (('forge_sobre', False), ('forge_spectacle', True)):
        for a in (False, True): sortir(nom + '_active' * a, lambda v: socle(v, s, a))
        sortir(nom + '_objet', lambda v: (socle(v, s, True), decale(v, coeur, 9)))
    for a in (False, True): sortir('forge_coeur' + '_active' * a, lambda v: coeur(v, a))
    sortir('forge_anneau', lambda v: anneau(v, True)); sortir('forge_eclats', lambda v: eclats(v, True)); return n
