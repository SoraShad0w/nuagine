"""Trophées et décors des métiers, en cubes (format du jeu 1.21.11), dans pack/trophees/pack. Couleurs du pôle Objets : rose, or, crème et prune.
    python3 pack/trophees/modeles.py
Chaque modèle tient dans un bloc (0 à 16). Une seule petite image de couleurs pour tous.
"""
import json, os, random, shutil
from PIL import Image
ICI = os.path.dirname(os.path.abspath(__file__)); SORTIE = ICI + '/pack/assets/nuagine_metiers'
C = {  # matière : deux tons proches et un accent rare ; 64 matières au plus, 16 × 16 points chacune
 'creme': ('#fff6ea', '#f7e6e2', '#ecd3d6'), 'pierre': ('#cdb4c4', '#bfa3b6', '#a98ca2'), 'roche': ('#a58a9e', '#957a90', '#7d6379'), 'prune': ('#7a3246', '#6d2b3e', '#8f3b55'),
 'or': ('#ffd45e', '#f8c24c', '#ffe9a0'), 'or_fonce': ('#d9923a', '#c98232', '#f2ac3c'), 'cristal': ('#ff9fc0', '#ff8fb5', '#ffd3e2'), 'cristal_clair': ('#ffe3ec', '#ffd3e2', '#ffffff'),
 'bois': ('#8a4c34', '#74402f', '#a5603f'), 'ecorce': ('#5f3b4b', '#4a2c3a', '#7d5264'), 'terre': ('#6b4038', '#5c352f', '#7d4d42'), 'mousse': ('#8fc46f', '#7fb562', '#a9d987'),
 'feuille': ('#ffa9c7', '#ff9fc0', '#ffc6da'), 'feuille_claire': ('#ffcfe0', '#ffc0d6', '#fff0f5'), 'feuille_ombre': ('#e888aa', '#dc7a9e', '#f29cba'), 'rune': ('#fff0a8', '#ffe9a0', '#ffffff'),
 'bois_clair': ('#d9a273', '#cc9465', '#e8b98c'), 'ble': ('#ecc983', '#e0b86d', '#f8dfa6'), 'cuivre': ('#d68a63', '#c97b56', '#e9a680'), 'bleu': ('#7fa8dc', '#7099d0', '#a5c6ee'), 'bleu_clair': ('#b9dcff', '#a5cffa', '#ffffff'), 'bleu_fonce': ('#4d6fa8', '#44639a', '#6286be'),
 'sable': ('#f3ddb8', '#e9d0a6', '#fff0d2'), 'corail': ('#ff8a7a', '#f67c6d', '#ffb0a2'), 'herbe': ('#6fa858', '#62994c', '#86bd6c'), 'verre': ('#e4f2fa', '#d6e9f5', '#ffffff'), 'flamme': ('#4f9dff', '#3f8df5', '#86c0ff'), 'nuit': ('#3d1a2a', '#3d1a2a', '#4a2233'), 'fourrure': ('#fff3e4', '#fbe8d6', '#f3dccb')}
NOMS = list(C)
def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
def planche():
    im = Image.new('RGB', (128, 128))
    for k, n in enumerate(NOMS):
        r = random.Random(k); a = [rgb(c) for c in C[n]]
        for x in range(16):
            for y in range(16): im.putpixel((k % 8 * 16 + x, k // 8 * 16 + y), r.choices(a, (6, 4, 1))[0])
    return im
class Modele:
    def __init__(s): s.e = []; s.tour = None
    def boite(s, m, x0, y0, z0, x1, y1, z1, lum=0):
        """Le dessin suit la place du cube dans le bloc : deux cubes qui se touchent se raccordent, sans scintiller."""
        k = NOMS.index(m); ox, oy = k % 8 * 2, k // 8 * 2; f = lambda a, b, c, d: [round(ox + a / 8, 4), round(oy + b / 8, 4), round(ox + c / 8, 4), round(oy + d / 8, 4)]
        for v in (x0, y0, z0, x1, y1, z1): assert 0 <= v <= 16, (m, x0, y0, z0, x1, y1, z1)
        F = {'up': f(x0, z0, x1, z1), 'down': f(x0, 16 - z1, x1, 16 - z0), 'south': f(x0, 16 - y1, x1, 16 - y0), 'north': f(16 - x1, 16 - y1, 16 - x0, 16 - y0), 'west': f(z0, 16 - y1, z1, 16 - y0), 'east': f(16 - z1, 16 - y1, 16 - z0, 16 - y0)}
        o = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {n: {'uv': u, 'texture': '#t'} for n, u in F.items()}}
        if s.tour: o['rotation'] = s.tour
        if lum: o['light_emission'] = lum
        s.e.append(o); return s
    def centre(s, m, x, y0, y1, z, l, p=None, lum=0): p = p or l; return s.boite(m, x - l / 2, y0, z - p / 2, x + l / 2, y1, z + p / 2, lum)
    def tourner(s, origine=None, x=0, y=0, z=0): s.tour = {'origin': origine, 'x': x, 'y': y, 'z': z} if origine else None; return s

def socle(m, dore=False):
    """Doré : prune et or, liseré et quatre lampes qui brillent même la nuit, pour se reconnaître de loin."""
    if dore:
        m.centre('or', 8, 0, 1.2, 8, 14.4).centre('rune', 8, 1.2, 1.6, 8, 12.8, lum=15).centre('prune', 8, 1.6, 3, 8, 11.4).centre('or', 8, 3, 3.6, 8, 12)
        for x in (2.2, 13.8):
            for z in (2.2, 13.8): m.centre('or', x, 1.2, 4.1, z, 1.9).centre('rune', x, 4.1, 5.5, z, 1.3, lum=15).centre('or', x, 5.5, 5.9, z, .7)
        for a, b in ((13.6, 13.9), (2.1, 2.4)): m.boite('creme', 5.5, 1.7, a, 10.5, 2.9, b).boite('or', 7.3, 1.8, a - .1, 8.7, 2.8, b + .1, 10)
        return
    m.centre('creme', 8, 0, 1.2, 8, 13).centre('creme', 8, 1.2, 3, 8, 11).centre('or', 8, 3, 3.6, 8, 11.6)
    for a, b, c, d in ((5.5, 13.4, 10.5, 13.7), (5.5, 2.3, 10.5, 2.6)): m.boite('prune', a, 1.5, b, c, 2.7, d); m.boite('rune', 7.4, 1.7, b - .1, 8.6, 2.5, d + .1, 10)      # plaque et signe d'or, devant et derrière
def cristal(m, x, z, y, h, l, ang=(0, 0, 0), mat='cristal'):
    m.tourner([x, y, z], *ang); m.centre(mat, x, y, y + h * .7, z, l, lum=6).centre('cristal_clair', x, y + h * .7, y + h, z, l * .55, lum=9).tourner()
def mineur(dore=False):
    """Une pioche plantée dans la pierre."""
    m = Modele(); socle(m, dore); lame, clair, manche = ('or', 'rune', 'or_fonce') if dore else ('cristal', 'cristal_clair', 'bois')
    m.centre('roche', 8, 3.6, 5.4, 8, 8.4, 7.6).centre('pierre', 7.4, 5.4, 6.8, 8, 5.8, 5.6).centre('roche', 11, 3.6, 4.8, 10.4, 3, 3).centre('pierre', 4.6, 3.6, 4.6, 9.6, 2.6, 3)
    cristal(m, 11, 10.4, 4.4, 4.2, 1.7, (8, 20, -16)); cristal(m, 4.6, 10, 4.2, 3.6, 1.5, (6, 30, 18)); cristal(m, 10, 5, 4.6, 3.4, 1.4, (-14, 10, -10))
    m.tourner([7.6, 6, 8], z=-14)                                                    # la pioche penche un peu
    m.centre(manche, 7.6, 5.6, 14.6, 8, 1.1).centre('or' if not dore else 'prune', 7.6, 8.2, 8.8, 8, 1.4).centre('creme', 7.6, 8.8, 10, 8, 1.3).centre('or' if not dore else 'prune', 7.6, 10, 10.6, 8, 1.4)
    m.centre('or', 7.6, 12.6, 14.2, 8, 2.2, 1.9).centre('cristal_clair', 7.6, 12.9, 13.9, 8, 1.3, 2.3, 10)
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

def fleurs(m, *p):
    for x, z, c in p: m.centre('herbe', x, 3.6, 4.6, z, .4).centre(c, x, 4.6, 5.3, z, 1.1).centre('rune', x, 5.3, 5.5, z, .5)
def bucheron(dore=False):
    """Une hache plantée dans une souche."""
    m = Modele(); socle(m, dore); lame, clair, manche, lien = ('or', 'rune', 'or_fonce', 'prune') if dore else ('cristal', 'cristal_clair', 'bois', 'or')
    m.centre('ecorce', 8, 3.6, 7.4, 8, 7.8, 5).centre('ecorce', 8, 3.6, 7.3, 8, 5, 7.8).centre('bois_clair', 8, 7.4, 7.7, 8, 6.8, 4.4).centre('bois_clair', 8, 7.3, 7.65, 8, 4.4, 6.8).centre('bois', 8, 7.7, 7.85, 8, 3.4).centre('bois_clair', 8, 7.85, 8, 8, 1.8)
    m.centre('ecorce', 12, 3.6, 4.8, 7.2, 1.6, 2).centre('ecorce', 4, 3.6, 5, 9, 1.4, 2.2).centre('ecorce', 9, 3.6, 4.7, 12.1, 2, 1.4).centre('mousse', 5.2, 5.6, 6.5, 10.8, 1.8, 1.4).centre('mousse', 11.4, 4.8, 5.5, 5.9, 1.8, 1.6)
    m.centre('creme', 11.6, 3.6, 5, 11.4, .8).centre('cristal', 11.6, 5, 5.8, 11.4, 2).centre('cristal_clair', 11.6, 5.8, 6.1, 11.4, 1)
    m.tourner([6.6, 10, 8], y=-20, z=34)
    m.boite(manche, 7.6, 9.4, 7.5, 14.6, 10.5, 8.5).boite(lien, 13.4, 9.2, 7.3, 14.2, 10.7, 8.7).boite(lien, 8.6, 9.2, 7.3, 9.3, 10.7, 8.7)
    m.boite('or' if not dore else 'prune', 5.4, 8.6, 6.9, 7.8, 11.3, 9.1).boite(lame, 5, 7.2, 7.2, 8.2, 8.6, 8.8, 4).boite(lame, 4.3, 6.2, 7.4, 8.9, 7.2, 8.6, 4).boite(clair, 3.8, 5.2, 7.6, 9.4, 6.2, 8.4, 8).boite(lame, 5.9, 11.3, 7.2, 7.3, 12.4, 8.8, 4)
    return m.tourner()
def fermier(dore=False):
    """Une gerbe de blé nouée d'un ruban."""
    m = Modele(); socle(m, dore); epi, tige, ruban = ('or', 'or_fonce', 'prune') if dore else ('ble', 'bois_clair', 'cristal')
    for k, (a, b) in enumerate(((0, 0), (-28, 0), (28, 0), (0, -24), (0, 24), (-17, -17), (17, 17), (-17, 17), (17, -17))):
        x, z, h = 8 + a / 22, 8 + b / 22, 12.4 - abs(a) / 14 - abs(b) / 14 + k % 2 * .5
        m.tourner([8, 7.6, 8], x=b, z=-a).centre(tige, x, 3.7, h, z, 1.2).centre(epi, x, h - 1.4, h + 1.8, z, 2, lum=5 * dore).centre(epi, x, h + 1.8, h + 2.8, z, 1.1, lum=5 * dore)
    m.tourner().centre(ruban, 8, 6.8, 8.4, 8, 4.4).centre('or' if not dore else 'creme', 8, 7, 8.2, 10.3, 1.2, .8)
    for s, a in ((-1, 18), (1, -18)): x0, x1 = sorted((8 + s * .5, 8 + s * 2.6)); m.tourner([8, 7.6, 10.3], z=-a).boite(ruban, x0, 6.9, 10, x1, 8.5, 10.6).tourner([8, 7.4, 10.3], z=-a * 1.2).boite(ruban, 8 + s * .7 - .45, 4.6, 10.05, 8 + s * .7 + .45, 7.1, 10.45)
    fleurs(m.tourner(), (4, 11.4, 'corail'), (12, 11, 'cristal'), (11.8, 4.6, 'corail'), (4.4, 4.8, 'creme')); return m
def eleveur(dore=False):
    """La cloche du troupeau, pendue à son portique."""
    m = Modele(); socle(m, dore); c, bande, bois = ('or', 'prune', 'or_fonce') if dore else ('cuivre', 'cristal', 'bois')
    for x in (3.6, 12.4): m.centre(bois, x, 3.6, 13.4, 8, 1.4).centre('creme', x, 3.6, 4.6, 8, 2.2).centre('or', x, 10.6, 11.3, 8, 1.7)
    m.boite(bois, 1.8, 13.4, 7.2, 14.2, 14.7, 8.8).boite('or', 1.4, 13.2, 7, 2.2, 14.9, 9).boite('or', 13.8, 13.2, 7, 14.6, 14.9, 9)
    m.tourner([8, 13.4, 8], z=7).centre('prune' if not dore else 'creme', 8, 12, 15, 8, 1.5, 2.1).centre(c, 8, 11.2, 12, 8, 2.8, lum=5 * dore).centre(c, 8, 8, 11.2, 8, 4.8, lum=5 * dore).centre(bande, 8, 8.7, 9.6, 8, 5.2).centre(c, 8, 6.6, 8, 8, 6, lum=5 * dore).centre(c, 8, 6, 6.6, 8, 6.8, lum=5 * dore).centre('or_fonce', 8, 4.9, 6, 8, 1.5)
    m.boite('rune', 7.4, 8.8, 10.5, 8.6, 9.5, 10.8, 10).tourner(); fleurs(m, (5.4, 11.4, 'cristal'), (10.8, 11.8, 'creme'), (11, 4.8, 'cristal'), (4.8, 5, 'creme'))
    return m
def chasseur(dore=False):
    """Un arc bandé, debout sur sa pierre."""
    m = Modele(); socle(m, dore); arc, bout, fleche = ('or', 'rune', 'prune') if dore else ('cristal', 'cristal_clair', 'bois')
    m.centre('roche', 8, 3.6, 4.7, 8, 7, 5).centre('pierre', 8, 4.7, 5.4, 8, 5, 3.4)
    for s in (-1, 1):
        for x, dy, l, a, e, mat in ((4.9, 2, 2.4, -14, 1.3, arc), (6, 3.9, 2.3, -40, 1.1, arc), (7.7, 5.2, 2.1, -64, .95, arc), (9.2, 5.7, 1.1, -80, .8, bout)):
            y = 9.7 + s * dy; m.tourner([x, y, 8], z=s * a).centre(mat, x, y - l / 2, y + l / 2, 8, e, e, 5)
    m.tourner().centre('prune' if not dore else 'creme', 4.6, 8.7, 11.1, 8, 1.5).centre('or', 4.6, 11.1, 11.6, 8, 1.7).centre('or', 4.6, 8.2, 8.7, 8, 1.7).boite('creme', 9.2, 4.2, 7.85, 9.5, 15.2, 8.15)
    m.boite(fleche, 2.8, 9.7, 7.75, 12.6, 10.2, 8.25).boite(bout, 1.2, 9.3, 7.5, 2.8, 10.6, 8.5, 8).boite(bout, .5, 9.65, 7.75, 1.2, 10.25, 8.25, 8).boite('cristal_clair', 11.2, 10.2, 7.85, 13.2, 11, 8.15).boite('cristal_clair', 11.2, 8.9, 7.85, 13.2, 9.7, 8.15)
    fleurs(m, (12, 11.2, 'cristal'), (4.2, 11.6, 'creme')); return m
def pecheur(dore=False):
    """La plus belle prise, sur sa planche."""
    m = Modele(); socle(m, dore); corps, clair, nageoire, planche_ = ('or', 'rune', 'or_fonce', 'prune') if dore else ('bleu', 'bleu_clair', 'bleu_fonce', 'bois')
    m.tourner([8, 3.6, 7], x=-8).boite(planche_, 1.6, 4.6, 6, 14.4, 13.4, 7.2).boite(planche_, 2.6, 3.7, 6.1, 13.4, 14.4, 7.1)
    for x, y in ((2.3, 5.4), (13.1, 5.4), (2.3, 12.2), (13.1, 12.2)): m.boite('or' if not dore else 'creme', x - .1, y, 7.2, x + .7, y + .8, 7.5)
    m.boite(corps, 4.6, 7.4, 7.2, 10.8, 10.8, 9.4, 4).boite(corps, 5.4, 10.8, 7.4, 9.6, 11.5, 9, 4).boite(clair, 5, 6.7, 7.4, 9.8, 7.4, 9.1, 4).boite(corps, 3.3, 7.9, 7.4, 4.6, 10.3, 9.1, 4).boite(clair, 2.8, 8.2, 7.6, 3.3, 9.1, 8.8, 4)
    m.boite(corps, 10.8, 8.2, 7.6, 11.7, 10, 8.8, 4).boite(nageoire, 11.7, 9.2, 7.8, 13.4, 11.4, 8.5).boite(nageoire, 11.7, 6.9, 7.8, 13.4, 9.1, 8.5).boite(nageoire, 6.4, 11.5, 7.8, 9, 12.5, 8.4).boite(nageoire, 7, 7.9, 9.4, 8.7, 9.2, 9.8)
    m.boite('creme', 4.2, 9.1, 9, 5.2, 10.1, 9.6).boite('nuit', 4.4, 9.3, 9.2, 5, 9.9, 9.75).boite(clair, 9.2, 8.6, 9.2, 9.9, 9.9, 9.55, 4).tourner()
    m.tourner([8, 6, 5.4], x=24).boite(planche_, 6.8, 3.4, 3.6, 9.2, 10.4, 4.6).tourner()
    m.centre('pierre', 4, 3.6, 4.7, 10.8, 2, 1.7).centre('roche', 11.8, 3.6, 4.5, 11, 1.8).centre('cristal', 9.6, 3.6, 4.2, 11.6, 1.3); return m
def lampe(m, x, z, y, l, toit, verre, coeur, lien='or'):
    """Lanterne : fond, verre qui brille, quatre montants, toit."""
    m.centre(toit, x, y, y + .7, z, l + .8).centre(verre, x, y + .7, y + .7 + l * 1.15, z, l - .3, lum=15).centre(coeur, x, y + 1.2, y + 2.2 + l * .4, z, l - .1, lum=15); h = y + .7 + l * 1.15
    for a in (-1, 1):
        for b in (-1, 1): m.centre(lien, x + a * l / 2, y + .7, h, z + b * l / 2, .6)
    return m.centre(toit, x, h, h + .7, z, l + 1.2).centre(toit, x, h + .7, h + 1.4, z, l * .6).centre(lien, x, h + 1.4, h + 2, z, .8)
def aventurier(dore=False):
    """Une lanterne pendue à un bâton de marche."""
    m = Modele(); socle(m, dore); baton, toit, verre, coeur = ('or_fonce', 'or', 'rune', 'or') if dore else ('ecorce', 'prune', 'rune', 'cristal')
    m.centre('roche', 4.8, 3.6, 5.4, 8, 4.4).centre('pierre', 4.6, 5.4, 6.1, 7.8, 3).centre('mousse', 6.2, 5.4, 5.8, 9.2, 1.6).centre('pierre', 11.6, 3.6, 4.5, 5.4, 2.4)
    m.tourner([4.6, 5, 8], z=5).centre(baton, 4.6, 5, 15.4, 8, 1.1).centre('or' if not dore else 'prune', 4.6, 8.4, 9.1, 8, 1.5).centre('cristal' if not dore else 'creme', 4.6, 9.1, 10.3, 8, 1.4).centre('or' if not dore else 'prune', 4.6, 10.3, 11, 8, 1.5).tourner()
    m.boite(baton, 3.4, 14.4, 7.5, 11, 15.4, 8.5).boite(baton, 10.4, 13.4, 7.6, 11.2, 14.7, 8.4).boite('or', 5.2, 14.2, 7.3, 5.9, 15.6, 8.7).centre('or', 10.6, 12.6, 13.4, 8, .5)
    lampe(m, 10.6, 8, 6.6, 3.2, toit, verre, coeur); fleurs(m, (8.2, 11.6, 'cristal'), (12.2, 11.6, 'creme')); return m
def pied(m, mat='prune', l=12, p=12):
    for x in (-1, 1):
        for z in (-1, 1): m.centre('or_fonce', 8 + x * (l / 2 - 1.2), 0, .8, 8 + z * (p / 2 - 1.2), 1.5)
    m.centre(mat, 8, .8, 2, 8, l, p).centre('or', 8, 2, 2.6, 8, l + .8, p + .8); return m
def geode():
    """Une pierre ouverte, pleine de cristaux qui éclairent."""
    m = Modele(); pied(m, 'prune', 11.6, 10)
    for y0, y1, w, e in ((2.6, 4.2, 3.6, .2), (4.2, 6.2, 5, 1), (6.2, 10.4, 5.8, .4), (10.4, 12.4, 4.9, 0), (12.4, 13.8, 3.3, -.45)):      # un oeuf de pierre, tranche par tranche
        m.boite('roche', 8.6 - w, y0, 3.6 - w / 12, 7.4 + w, y1, 6)
        if w < 4: m.boite('roche', 8 - w, y0, 5.4, 8 + w, y1, 10 + e); continue
        for s in (-1, 1): a, b = sorted((8 + s * w, 8 + s * (w - 1.5))); m.boite('roche', a, y0, 5.4, b, y1, 10 + e + s * .3); a, b = sorted((8 + s * (w - 1.45), 8 + s * (w - 2.1))); m.boite('creme', a, y0 - .1, 5.6, b, y1 + .1, 9.7 + e + s * .3)
    m.boite('creme', 5.4, 4.2, 5.9, 10.6, 4.7, 10).boite('creme', 5.6, 11.9, 5.9, 10.4, 12.4, 9.3).boite('cristal', 4.4, 4.6, 6, 11.6, 12, 6.6, 9)
    for x, y, z, h, l, a in ((8, 8.4, 6.4, 5.6, 2, (84, 0, 0)), (6.2, 9.8, 6.4, 3.6, 1.5, (72, 0, 26)), (9.9, 9.7, 6.4, 3.8, 1.5, (74, 0, -24)), (8.2, 11, 6.4, 2.8, 1.2, (62, 0, 0)), (6, 4.7, 8.2, 4, 1.5, (14, 0, 12)), (10, 4.7, 8.2, 3.4, 1.4, (18, 0, -14)), (8, 4.7, 9, 2.6, 1.3, (30, 0, 0)), (10.4, 7.2, 6.4, 3, 1.2, (88, 0, -30)), (5.6, 7.4, 6.4, 3, 1.2, (88, 0, 28))):
        m.tourner([x, y, z], *a).centre('cristal', x, y, y + h * .72, z, l, lum=11).centre('cristal_clair', x, y + h * .72, y + h, z, l * .55, lum=15).tourner()
    m.centre('mousse', 6, 13.8, 14.2, 7, 1.8, 2.4).centre('mousse', 3.2, 10.3, 10.9, 7.4, 1.6, 2.6).centre('pierre', 12, 2.6, 3.8, 10.8, 1.8).centre('cristal', 3.8, 2.6, 3.7, 11.2, 1.1, lum=8).centre('mousse', 12.4, 2.6, 3.1, 6, 2, 2.6); return m
def epouvantail():
    """Un gentil épouvantail dans son carré de blé."""
    m = Modele(); pied(m, 'prune', 10.6, 9); m.centre('terre', 8, 2.6, 2.9, 8, 10, 8.4)
    m.centre('bois', 8, 2.9, 7, 7.6, 1).boite('bois', 2, 8.6, 7.2, 14, 9.4, 8)
    m.centre('cristal', 8, 5.8, 9.8, 7.6, 4, 2.6).centre('prune', 8, 5.2, 5.8, 7.6, 4.4, 3).boite('cristal', 3.4, 8, 6.7, 6, 9.9, 8.5).boite('cristal', 10, 8, 6.7, 12.6, 9.9, 8.5).boite('or', 6.6, 6.6, 8.9, 7.8, 7.8, 9.1).boite('creme', 8.4, 7.8, 8.9, 9.4, 8.8, 9.1)
    for a, b in ((2.2, 3.4), (12.6, 13.8)): m.boite('ble', a, 8.2, 6.9, b, 9.7, 8.3)
    m.centre('creme', 8, 9.8, 10.5, 7.6, 3.4, 3).boite('creme', 9, 8, 9.05, 9.9, 10, 9.4)
    m.tourner([8, 10.4, 7.6], z=-6).centre('ble', 8, 10.4, 13.4, 7.6, 3.6).boite('nuit', 6.7, 11.7, 9.3, 7.4, 12.6, 9.6).boite('nuit', 8.6, 11.7, 9.3, 9.3, 12.6, 9.6).boite('cristal', 6.35, 11, 9.3, 7, 11.5, 9.55).boite('cristal', 9, 11, 9.3, 9.65, 11.5, 9.55).boite('prune', 7.4, 11, 9.3, 8.6, 11.3, 9.55)
    m.centre('bois_clair', 8, 13.4, 13.9, 7.6, 6.6).centre('cristal', 8, 13.9, 14.5, 7.6, 3.9).centre('bois_clair', 8, 14.5, 15.4, 7.6, 3.4).centre('bois_clair', 8, 15.4, 16, 7.6, 1.8).tourner()
    for x, z, h in ((4.2, 5, 3.4), (5.6, 10.6, 2.6), (11.4, 5, 3), (11.6, 10.4, 3.4), (4, 9, 2.8), (9.6, 11, 2.2)): m.centre('herbe', x, 2.9, 2.9 + h * .6, z, .5).centre('ble', x, 2.9 + h * .6, 2.9 + h, z, 1)
    return m
def panier():
    """Un petit lapin qui dort dans son panier."""
    m = Modele(); m.centre('bois', 8, 0, 1, 8, 11, 9).centre('bois_clair', 8, 1, 2, 8, 12, 10)
    for y, d, c in ((2, 0, 'bois'), (3.2, .5, 'bois_clair'), (4.4, .8, 'bois')):
        for s in (-1, 1): a, b = sorted((8 + s * (4.4 + d), 8 + s * (5.4 + d))); m.boite(c, 2 - d, y, a, 14 + d, y + 1.2, b); a, b = sorted((8 + s * (5 + d), 8 + s * (6 + d))); m.boite(c, a, y, 3.6 - d, b, y + 1.2, 12.4 + d)
    m.boite('or', 7.2, 3.3, 13.8, 8.8, 4.8, 14.4).centre('cristal', 8, 2, 4, 8, 10, 8.8).centre('cristal_clair', 8, 4, 4.4, 8, 8.8, 7.6)
    m.centre('fourrure', 9, 4.4, 7.8, 7.6, 6, 4.8).centre('fourrure', 9.4, 7.8, 8.7, 7.4, 4.2, 3.4).centre('fourrure', 9, 4.8, 7, 7.6, 6.8, 3.6).centre('creme', 12.6, 5.4, 6.8, 7.6, 1.5)
    m.centre('fourrure', 5.4, 4.6, 7.8, 9.4, 3.8, 3.6).boite('nuit', 4.1, 6, 11.2, 5, 6.3, 11.35).boite('nuit', 5.8, 6, 11.2, 6.7, 6.3, 11.35).boite('feuille', 5.1, 5.4, 11.2, 5.7, 5.8, 11.5).boite('feuille', 3.7, 5.2, 11.2, 4.3, 5.7, 11.3).boite('feuille', 6.5, 5.2, 11.2, 7.1, 5.7, 11.3)
    for x, a in ((4.5, 14), (6.4, -10)): m.tourner([x, 7.6, 8.4], x=-58, z=a).boite('fourrure', x - .7, 7.4, 7.9, x + .7, 11.4, 8.9).boite('feuille', x - .35, 7.9, 8.9, x + .35, 10.9, 9).tourner()
    m.boite('cristal_clair', 7, 4.4, 10, 8.6, 5.2, 11.6).boite('cristal', 6.6, 5.6, 5, 12.3, 7.95, 10.15).boite('creme', 6.5, 5.5, 4.9, 7.4, 8.05, 10.25); return m
def lanterne_chasse():
    """Une lanterne à flamme bleue, pour les nuits de chasse."""
    m = Modele(); pied(m, 'bleu_fonce', 9.6, 9.6)
    m.centre('prune', 8, 2.6, 3.6, 8, 7.6).centre('or', 8, 3.6, 4, 8, 6.6)
    for a in (-1, 1):
        for b in (-1, 1): m.centre('prune', 8 + a * 2.9, 4, 10.4, 8 + b * 2.9, .9)
    for y in (6.9,):
        for s in (-1, 1): m.centre('or', 8, y, y + .5, 8 + s * 2.9, 5, .5).centre('or', 8 + s * 2.9, y, y + .5, 8, .5, 5)
    m.centre('ecorce', 8, 4, 4.8, 8, 3).centre('flamme', 8, 4.8, 8, 8, 3.4, lum=15).tourner([8, 7, 8], y=45).centre('flamme', 8, 5.4, 9, 8, 2.5, lum=15).tourner().centre('bleu_clair', 8, 8.6, 10, 8, 1.2, lum=15).boite('bleu_clair', 7.2, 5, 6.1, 8.8, 6.8, 9.9, 15).boite('bleu_clair', 6.1, 5, 7.2, 9.9, 6.8, 8.8, 15)
    m.centre('or', 8, 10.4, 10.8, 8, 7).centre('prune', 8, 10.8, 11.6, 8, 7.8).centre('prune', 8, 11.6, 12.5, 8, 5.6).centre('prune', 8, 12.5, 13.3, 8, 3.2).centre('or', 8, 13.3, 13.8, 8, 1.6)
    for x in (6.4, 9.6): m.centre('or', x, 13, 15, 8, .6)
    m.centre('or', 8, 15, 15.6, 8, 3.8, .7)
    return m
def aquarium():
    """Un aquarium de table : le verre est si clair qu'on ne voit que ses bords."""
    m = Modele(); m.centre('or_fonce', 8, 0, .6, 8, 12.8, 9.2).centre('prune', 8, .6, 1.6, 8, 14, 10.4).centre('sable', 8, 1.6, 2.8, 8, 13, 9.4)
    for x in (1.4, 14.6):
        for z in (3.2, 12.8): m.centre('or', x, 1.6, 13, z, .8)
    for y, c, e in ((13, 'or', .8), (11.4, 'bleu_clair', .35)):
        for z in (3.2, 12.8): m.boite(c, 1.8, y, z - e / 2, 14.2, y + e, z + e / 2)
        for x in (1.4, 14.6): m.boite(c, x - e / 2, y, 3.6, x + e / 2, y + e, 12.4)
    for x, z in ((1.4, 3.2), (14.6, 3.2), (1.4, 12.8), (14.6, 12.8)): m.centre('or', x, 13, 14, z, 1.2)
    for x, z, h, a in ((3.4, 5.4, 6.4, 6), (4.6, 4.8, 4.6, -8), (12.8, 9.8, 5.4, -6), (3.2, 9.8, 3.4, 8)): m.tourner([x, 2.8, z], z=a).centre('herbe', x, 2.7, 2.8 + h * .6, z, .9).centre('mousse', x + .3, 2.8 + h * .6, 2.8 + h, z, .7).tourner()
    m.centre('corail', 11.4, 2.8, 5.6, 5.6, 1.3).centre('corail', 12.4, 4.2, 6.6, 5.6, .9).centre('corail', 10.4, 4.4, 7, 5.6, .9).centre('pierre', 7.4, 2.8, 4.2, 5.4, 2.8, 2).centre('roche', 8.8, 2.8, 3.5, 6.8, 1.6).centre('cristal', 6.6, 2.8, 3.4, 10.4, 1.3)
    def poisson(x, y, z, a, c, d):
        m.tourner([x, y, z], y=a).boite(c, x - 1.6, y - 1, z - .6, x + 1.4, y + 1, z + .6, 6).boite(d, x - .4, y - 1.05, z - .65, x + .3, y + 1.05, z + .65, 6).boite(c, x + 1.4, y - .5, z - .3, x + 2, y + .5, z + .3, 6).boite(d, x + 2, y - 1, z - .2, x + 2.9, y + 1, z + .2, 6).boite(d, x - .7, y + 1.05, z - .2, x + .8, y + 1.6, z + .2, 6).boite('nuit', x - 1.3, y + .1, z - .7, x - .8, y + .6, z + .7).tourner()
    poisson(6.8, 8.8, 8.6, 14, 'or', 'creme'); poisson(10.2, 6.2, 9.2, 200, 'cristal', 'cristal_clair')
    for x, y, z in ((4.6, 9.4, 8), (4.9, 10.5, 8.3), (12.6, 8.6, 7)): m.centre('verre', x, y, y + .6, z, .6, lum=8)
    return m
def carte_relief():
    """La carte des sanctuaires : le cerisier géant, la rivière, un portail et les lanternes du chemin."""
    m = Modele(); pied(m, 'bois', 14, 11.6); m.centre('creme', 8, 2.6, 3, 8, 13.4, 11).centre('mousse', 5.4, 3, 3.7, 6, 6.6, 5).centre('mousse', 11.6, 3, 3.6, 10, 4.4, 4.4).centre('herbe', 4.8, 3.7, 4.6, 5.2, 4.4, 3.2)
    for a, b, c, d in ((8.9, 2.9, 10.3, 6.4), (7.7, 6.4, 9.5, 9.2), (6.4, 9.2, 8.3, 13.2)): m.boite('bleu', a, 3, b, c, 3.3, d)
    m.centre('roche', 12.6, 3, 5.4, 4.8, 3.6, 3).centre('roche', 12.4, 5.4, 7.2, 4.6, 2.2, 2).centre('creme', 12.3, 7.2, 8.2, 4.5, 1.2)
    m.centre('ecorce', 4.8, 4.6, 8.4, 5.2, 1.2); houppe(m, 4.8, 7.6, 5.4, 3, 3.8)
    for x in (10.4, 13): m.centre('prune', x, 3.6, 6.8, 10, .7)
    m.boite('prune', 9.5, 6.8, 9.6, 13.9, 7.4, 10.4).boite('or', 9.8, 7.4, 9.7, 13.6, 7.7, 10.3).boite('prune', 10.2, 5.8, 9.75, 13.2, 6.2, 10.25).centre('rune', 11.7, 3.6, 4.6, 10, .9, lum=15)
    for x, z in ((3, 11.8), (4.6, 10.8), (6, 9.6), (8.9, 9.8)): m.centre('or', x, 3, 3.25, z, .8)
    for x, z in ((3, 9.4), (9.8, 12.4)): m.centre('bois', x, 3, 4.4, z, .4).centre('rune', x, 4.4, 5.3, z, .9, lum=15).centre('prune', x, 5.3, 5.6, z, 1.2)
    m.centre('creme', 9.6, 9.8, 10.6, 4.4, 3, 1.4).centre('creme', 9.2, 10.6, 11.2, 4.4, 1.6, 1.1).centre('or_fonce', 9.6, 3, 9.8, 4.4, .25); return m

def pose(r, t, s): return {'rotation': r, 'translation': t, 'scale': [s] * 3}
# le devant regarde le joueur dans l'inventaire ; posé, il regarde du côté où l'item_display est tourné
VUES = {'gui': pose([24, 330, 0], [0, 0, 0], .74), 'ground': pose([0, 0, 0], [0, 3, 0], .4), 'fixed': pose([0, 180, 0], [0, 0, 0], 1), 'head': pose([0, 0, 0], [0, 14, 0], .8),
        'thirdperson_righthand': pose([75, 45, 0], [0, 2.5, 0], .45), 'firstperson_righthand': pose([0, 25, 0], [0, 2, 0], .36), 'firstperson_lefthand': pose([0, 25, 0], [0, 2, 0], .36)}
METIERS = {'mineur': (mineur, geode), 'bucheron': (bucheron, bonsai), 'fermier': (fermier, epouvantail), 'eleveur': (eleveur, panier), 'chasseur': (chasseur, lanterne_chasse), 'pecheur': (pecheur, aquarium), 'aventurier': (aventurier, carte_relief)}
MODELES = {k: v for n, (t, d) in METIERS.items() for k, v in ((f'trophee_{n}', t()), (f'trophee_{n}_or', t(True)), (d.__name__, d()))}
def cachee_par(m, a, b, k, c):
    """La zone commune est-elle entièrement contre un autre cube de même inclinaison ?"""
    p = [j for j in range(3) if j != k]; lo, hi = [max(a['from'][j], b['from'][j]) for j in p], [min(a['to'][j], b['to'][j]) for j in p]; v = a[c][k] + (.03 if c == 'to' else -.03)
    return any(e.get('rotation') == a.get('rotation') and e['from'][k] <= v <= e['to'][k] and all(e['from'][j] <= lo[n] + .01 and e['to'][j] >= hi[n] - .01 for n, j in enumerate(p)) for e in m.e)
def scintille(m):
    """Faces de deux matières différentes, au même endroit et du même côté : elles scintilleraient en jeu."""
    o = []
    for i, a in enumerate(m.e):
        for b in m.e[:i]:
            if a.get('rotation') != b.get('rotation') or a['faces']['up']['uv'][0] // 2 == b['faces']['up']['uv'][0] // 2 and a['faces']['up']['uv'][1] // 2 == b['faces']['up']['uv'][1] // 2: continue
            for k in range(3):
                p, q = [j for j in range(3) if j != k]
                if min(a['to'][p], b['to'][p]) - max(a['from'][p], b['from'][p]) > .01 and min(a['to'][q], b['to'][q]) - max(a['from'][q], b['from'][q]) > .01:
                    for c in ('from', 'to'):
                        if abs(a[c][k] - b[c][k]) < .02 and not cachee_par(m, a, b, k, c): o.append((a['from'], a['to'], b['from'], b['to'], 'xyz'[k], c))
    return o
if __name__ == '__main__':
    shutil.rmtree(ICI + '/pack', ignore_errors=True)
    def js(n, o): os.makedirs(os.path.dirname(f'{SORTIE}/{n}'), exist_ok=True); open(f'{SORTIE}/{n}', 'w').write(json.dumps(o, separators=(',', ':')))
    for n, m in MODELES.items():
        for e in m.e: e['from'], e['to'] = [round(v, 3) for v in e['from']], [round(v, 3) for v in e['to']]
        js(f'models/block/{n}.json', {'textures': {'t': 'nuagine_metiers:block/metiers', 'particle': 'nuagine_metiers:block/metiers'}, 'display': VUES, 'elements': m.e}); js(f'items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'nuagine_metiers:block/{n}'}})
        print(n, len(m.e), 'cubes', *('\n   SCINTILLE ' + str(x) for x in scintille(m)))
    os.makedirs(SORTIE + '/textures/block', exist_ok=True); planche().save(SORTIE + '/textures/block/metiers.png', optimize=True)
