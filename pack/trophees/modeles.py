"""Trophées et décors des métiers, en cubes (format du jeu 1.21.11), dans pack/trophees/pack. Couleurs du pôle Objets : rose, or, crème et prune.
    python3 pack/trophees/modeles.py
Chaque modèle tient dans un bloc (0 à 16). Une seule petite image de couleurs pour tous.
"""
import json, os, random, shutil
from PIL import Image
ICI = os.path.dirname(os.path.abspath(__file__)); SORTIE = ICI + '/pack/assets/nuagine_metiers'
C = {  # matière : deux tons proches et un accent rare ; 16 matières au plus, 16 × 16 points chacune
 'creme': ('#fff6ea', '#f7e6e2', '#ecd3d6'), 'pierre': ('#cdb4c4', '#bfa3b6', '#a98ca2'), 'roche': ('#a58a9e', '#957a90', '#7d6379'), 'prune': ('#7a3246', '#6d2b3e', '#8f3b55'),
 'or': ('#ffd45e', '#f8c24c', '#ffe9a0'), 'or_fonce': ('#d9923a', '#c98232', '#f2ac3c'), 'cristal': ('#ff9fc0', '#ff8fb5', '#ffd3e2'), 'cristal_clair': ('#ffe3ec', '#ffd3e2', '#ffffff'),
 'bois': ('#8a4c34', '#74402f', '#a5603f'), 'ecorce': ('#5f3b4b', '#4a2c3a', '#7d5264'), 'terre': ('#6b4038', '#5c352f', '#7d4d42'), 'mousse': ('#8fc46f', '#7fb562', '#a9d987'),
 'feuille': ('#ffa9c7', '#ff9fc0', '#ffc6da'), 'feuille_claire': ('#ffcfe0', '#ffc0d6', '#fff0f5'), 'feuille_ombre': ('#e888aa', '#dc7a9e', '#f29cba'), 'rune': ('#fff0a8', '#ffe9a0', '#ffffff')}
NOMS = list(C)
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def planche():
    im = Image.new('RGB', (64, 64))
    for k, n in enumerate(NOMS):
        r = random.Random(k); a = [rgb(c) for c in C[n]]
        for x in range(16):
            for y in range(16): im.putpixel((k % 4 * 16 + x, k // 4 * 16 + y), r.choices(a, (6, 4, 1))[0])
    return im
class Modele:
    def __init__(s): s.e = []; s.tour = None
    def boite(s, m, x0, y0, z0, x1, y1, z1, lum=0):
        """Le dessin suit la place du cube dans le bloc : deux cubes qui se touchent se raccordent, sans scintiller."""
        k = NOMS.index(m); ox, oy = k % 4 * 4, k // 4 * 4; f = lambda a, b, c, d: [round(ox + a / 4, 4), round(oy + b / 4, 4), round(ox + c / 4, 4), round(oy + d / 4, 4)]
        for v in (x0, y0, z0, x1, y1, z1): assert 0 <= v <= 16, (m, x0, y0, z0, x1, y1, z1)
        F = {'up': f(x0, z0, x1, z1), 'down': f(x0, 16 - z1, x1, 16 - z0), 'south': f(x0, 16 - y1, x1, 16 - y0), 'north': f(16 - x1, 16 - y1, 16 - x0, 16 - y0), 'west': f(z0, 16 - y1, z1, 16 - y0), 'east': f(16 - z1, 16 - y1, 16 - z0, 16 - y0)}
        o = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {n: {'uv': u, 'texture': '#t'} for n, u in F.items()}}
        if s.tour: o['rotation'] = s.tour
        if lum: o['light_emission'] = lum
        s.e.append(o); return s
    def centre(s, m, x, y0, y1, z, l, p=None, lum=0): p = p or l; return s.boite(m, x - l / 2, y0, z - p / 2, x + l / 2, y1, z + p / 2, lum)
    def tourner(s, origine=None, x=0, y=0, z=0): s.tour = {'origin': origine, 'x': x, 'y': y, 'z': z} if origine else None; return s

def socle(m):
    m.centre('creme', 8, 0, 1.2, 8, 13).centre('creme', 8, 1.2, 3, 8, 11).centre('or', 8, 3, 3.6, 8, 11.6)
    for a, b, c, d in ((5.5, 13.4, 10.5, 13.7), (5.5, 2.3, 10.5, 2.6)): m.boite('prune', a, 1.5, b, c, 2.7, d); m.boite('rune', 7.4, 1.7, b - .1, 8.6, 2.5, d + .1, 10)      # plaque et signe d'or, devant et derrière
def cristal(m, x, z, y, h, l, ang=(0, 0, 0), mat='cristal'):
    m.tourner([x, y, z], *ang); m.centre(mat, x, y, y + h * .7, z, l, lum=6).centre('cristal_clair', x, y + h * .7, y + h, z, l * .55, lum=9).tourner()
def mineur(dore=False):
    """Une pioche plantée dans la pierre."""
    m = Modele(); socle(m); lame, clair, manche = ('or', 'rune', 'or_fonce') if dore else ('cristal', 'cristal_clair', 'bois')
    m.centre('roche', 8, 3.6, 5.4, 8, 8.4, 7.6).centre('pierre', 7.4, 5.4, 6.8, 8, 5.8, 5.6).centre('roche', 11, 3.6, 4.8, 10.4, 3, 3).centre('pierre', 4.6, 3.6, 4.6, 9.6, 2.6, 3)
    cristal(m, 11, 10.4, 4.4, 4.2, 1.7, (8, 20, -16)); cristal(m, 4.6, 10, 4.2, 3.6, 1.5, (6, 30, 18)); cristal(m, 10, 5, 4.6, 3.4, 1.4, (-14, 10, -10))
    m.tourner([7.6, 6, 8], z=-14)                                                    # la pioche penche un peu
    m.centre(manche, 7.6, 5.6, 14.6, 8, 1.1).centre('or' if not dore else 'prune', 7.6, 8.2, 8.8, 8, 1.4).centre('creme', 7.6, 8.8, 10, 8, 1.3).centre('or' if not dore else 'prune', 7.6, 10, 10.6, 8, 1.4)
    m.centre('or', 7.6, 12.6, 14.2, 8, 2.2, 1.9).centre('cristal_clair', 7.6, 12.9, 13.9, 8, 1.1, 2.3, 10)
    for s in (-1, 1):
        for a, b, y, h, p, c in ((1.1, 3, 12.5, 1.8, 1.5, lame), (3, 4.7, 12, 1.7, 1.3, lame), (4.7, 6, 11.3, 1.5, 1.1, lame), (6, 6.9, 10.6, 1.2, .8, clair)):
            x0, x1 = sorted((7.6 + s * a, 7.6 + s * b)); m.boite(c, x0, y, 8 - p / 2, x1, y + h, 8 + p / 2, 4)
    return m.tourner()
def houppe(m, x, y, z, r, h):
    """Un nuage de fleurs : ombre dessous, clair dessus."""
    for k, (mat, t, a, b) in enumerate((('feuille_ombre', .74, 0, .28), ('feuille', 1, .28, .7), ('feuille_claire', .7, .7, 1))): m.centre(mat, x, y + h * a, y + h * b, z, 2 * r * t, 2 * r * t * .62).centre(mat, x, y + h * a, y + h * b, z, 2 * r * t * .62, 2 * r * t)
def bonsai():
    """Cerisier miniature en pot."""
    m = Modele()
    for x in (4.4, 11.6):
        for z in (5.6, 10.4): m.centre('or_fonce', x, 0, .8, z, 1.4)
    m.centre('prune', 8, .8, 2.6, 8, 9.4, 6.8).centre('or', 8, 2.6, 3.3, 8, 10.4, 7.8).centre('terre', 8, 3.3, 3.5, 8, 9.2, 6.6).centre('mousse', 6, 3.5, 4, 8.6, 3.8, 3.4).centre('mousse', 10.4, 3.5, 3.8, 6.8, 2.6, 2.2)
    m.boite('rune', 7.4, 1.2, 11.35, 8.6, 2.2, 11.5, 10).boite('rune', 7.4, 1.2, 4.5, 8.6, 2.2, 4.65, 10)
    m.centre('ecorce', 7, 3.5, 4.3, 8, 2.8, 2.4)                                      # tronc en S
    m.tourner([7, 4, 8], z=-24).centre('ecorce', 7, 3.8, 7.2, 8, 1.7).tourner([8.4, 6.8, 8], z=30).centre('ecorce', 8.4, 6.5, 10, 8, 1.4).tourner([6.8, 9.6, 8], z=-14).centre('ecorce', 6.8, 9.3, 12, 8, 1.1)
    m.tourner([8.4, 7, 8], z=-62).centre('ecorce', 8.4, 7, 11, 8, .9).tourner([7.6, 8.4, 8], x=52, z=20).centre('ecorce', 7.6, 8.4, 11, 8, .8).tourner()
    houppe(m, 7.4, 11.2, 7.6, 3.4, 3.8); houppe(m, 12.2, 8.2, 8, 2.6, 2.8); houppe(m, 4, 9.2, 8.6, 2.5, 2.8); houppe(m, 7.6, 9, 11.4, 2.1, 2.3)
    for x, z in ((10.8, 9.4), (5, 6.2), (8.8, 5.6)): m.centre('feuille_claire', x, 3.5, 3.75, z, .8, .6)
    return m

def pose(r, t, s): return {'rotation': r, 'translation': t, 'scale': [s] * 3}
VUES = {'gui': pose([24, 215, 0], [0, 0, 0], .74), 'ground': pose([0, 0, 0], [0, 3, 0], .4), 'fixed': pose([0, 0, 0], [0, 0, 0], 1), 'head': pose([0, 0, 0], [0, 14, 0], .8),
        'thirdperson_righthand': pose([75, 45, 0], [0, 2.5, 0], .45), 'firstperson_righthand': pose([0, 25, 0], [0, 2, 0], .36), 'firstperson_lefthand': pose([0, 25, 0], [0, 2, 0], .36)}
MODELES = {'trophee_mineur': mineur(), 'trophee_mineur_or': mineur(True), 'bonsai': bonsai()}
if __name__ == '__main__':
    shutil.rmtree(ICI + '/pack', ignore_errors=True)
    def js(n, o): os.makedirs(os.path.dirname(f'{SORTIE}/{n}'), exist_ok=True); open(f'{SORTIE}/{n}', 'w').write(json.dumps(o, separators=(',', ':')))
    for n, m in MODELES.items():
        for e in m.e: e['from'], e['to'] = [round(v, 3) for v in e['from']], [round(v, 3) for v in e['to']]
        js(f'models/block/{n}.json', {'textures': {'t': 'nuagine_metiers:block/metiers', 'particle': 'nuagine_metiers:block/metiers'}, 'display': VUES, 'elements': m.e}); js(f'items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'nuagine_metiers:block/{n}'}})
        print(n, len(m.e), 'cubes')
    os.makedirs(SORTIE + '/textures/block', exist_ok=True); planche().save(SORTIE + '/textures/block/metiers.png', optimize=True)
