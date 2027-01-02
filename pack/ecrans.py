"""Écrans du jeu aux couleurs de Yunori : crème et corail, comme nos menus. Tout est dessiné ici, aucune image de Mojang.
decor.py appelle tout() et range le résultat dans le pack.  python3 pack/ecrans.py planche.png : tous les fonds sur une image.

Un point de l'image = un point d'interface : net à toutes les échelles. Les places (cases, flèches, barres) sont celles du jeu.
Le jeu écrit par-dessus : titres en gris foncé (donc fond clair), quantités en blanc (cases plus foncées en bas),
coût de l'enclume en vert ou rouge, textes de la balise et de la recherche en clair (donc plaques prune).
"""
import io, sys
from PIL import Image, ImageDraw
P = dict(bord2='#b4565e', bord='#e98a86', reflet='#ffffff', haut='#fff4e6', bas='#ffdfd4', case='#f3d6cc', contenu='#fff8ee', case2='#d29a95', trait='#d9a49e', fort='#a8646c', clou='#f0785a', or_='#a8661c', dore='#fff3c4', dore2='#dcab62',
         prune='#5a2a3c', prune2='#451e2e', encre='#7a3246', pale='#ecc4ba', vide='#ead0c8', vert='#7cc46a', vert2='#b5e6a2', magie='#a874d6', magie2='#7a4a9c', orc='#ffd45e', rouge='#c8283a', icone='#a8646c',
         ciel=('#7fb4ee', '#a3bdee', '#c9c3e6', '#ecc6d8', '#ffcbcf', '#ffd9c4', '#ffe6bf'), nuage='#ffffff', nuage2='#ffe9ec')
def rgb(c, a=255): return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (a,)
def mix(a, b, t): return tuple(round(x + (y - x) * t) for x, y in zip(rgb(a), rgb(b)))
class Ecran:
    def __init__(s, w=256, h=256): s.p = P; s.im = Image.new('RGBA', (w, h), (0, 0, 0, 0)); s.d = ImageDraw.Draw(s.im)
    def r(s, x0, y0, x1, y1, c): s.d.rectangle([x0, y0, x1, y1], fill=rgb(c) if isinstance(c, str) else c)
    def coupe(s, x, y, w, h, n, c):
        """Rectangle plein aux coins coupés de n points, en escalier."""
        for k in range(n): s.r(x + n - k, y + k, x + w - 1 - n + k, y + k, c); s.r(x + n - k, y + h - 1 - k, x + w - 1 - n + k, y + h - 1 - k, c)
        s.r(x, y + n, x + w - 1, y + h - 1 - n, c)
    def panneau(s, x, y, w, h, plat=0):
        """Fond et cadre des menus ; plat : hauteur du haut sans dégradé (le coffre est dessiné par le jeu en deux morceaux)."""
        p = s.p; s.coupe(x, y, w, h, 2, p['bord2']); s.coupe(x + 1, y + 1, w - 2, h - 2, 1, p['bord']); s.r(x + 2, y + 2, x + w - 3, y + h - 3, p['bord2']); s.r(x + 5, y + 1, x + w - 6, y + 1, '#ffd9d2')
        for k in range(h - 6): s.r(x + 3, y + 3 + k, x + w - 4, y + 3 + k, mix(p['haut'], p['bas'], round(max(0, k + 3 - plat) / (h - 7 - plat) * 12) / 12 if k + 3 > plat else 0))
        for a in (x, x + w - 5):                                                    # coins corail, comme sur les menus ; le point de l'angle reste transparent
            for b in (y, y + h - 5): s.coupe(a, b, 5, 5, 1, p['bord2']); s.r(a + 1, b + 1, a + 3, b + 3, p['clou']); s.r(a + 1, b + 1, a + 1, b + 1, '#ffffff')
        for a in (x, x + w - 1):
            for b in (y, y + h - 1): s.im.putpixel((a, b), (0, 0, 0, 0))
    def case(s, x, y, w=16, h=16, sorte='case'):
        """Case ; x, y : le coin de l'objet. Plus foncée en bas, là où le jeu écrit la quantité en blanc. sorte : case (joueur), contenu, dore (résultat)."""
        p = s.p; t = p['or_' if sorte == 'dore' else 'trait']; f = p['dore2' if sorte == 'dore' else 'case2']; s.r(x, y - 1, x + w - 1, y + h, t); s.r(x - 1, y, x + w, y + h - 1, t)
        for k in range(h): s.r(x, y + k, x + w - 1, y + k, mix(p[sorte], f, max(0, (k - h * .4) / (h * .6 - 1))))
    def cases(s, x, y, n, m=1, sorte='contenu'): [s.case(x + 18 * i, y + 18 * j, sorte=sorte) for j in range(m) for i in range(n)]
    def sac(s, y, x=8): s.cases(x, y, 9, 3, 'case'); s.cases(x, y + 58, 9, 1, 'case')     # inventaire du joueur, sur presque tous les écrans
    def plaque(s, x, y, w, h): s.coupe(x - 1, y - 1, w + 2, h + 2, 1, s.p['bord2']); s.r(x, y, x + w - 1, y + h - 1, s.p['prune'])     # fond foncé sous un texte clair
    def creux(s, x, y, w, h, c='vide'): s.coupe(x - 1, y - 1, w + 2, h + 2, 1, s.p['fort']); s.r(x, y, x + w - 1, y + h - 1, s.p[c])   # zone d'une liste
    def nuage(s, x, y, l, cadre):
        for dx, dy, w, c in ((2, -2, l // 2, 'nuage'), (l // 3, -4, l // 3, 'nuage'), (0, 0, l, 'nuage'), (1, 2, l - 3, 'nuage2')):
            a, b, e, f = x + dx, y + dy, x + dx + w - 1, y + dy + 1; a, e = max(a, cadre[0]), min(e, cadre[2]); b, f = max(b, cadre[1]), min(f, cadre[3])
            if a <= e and b <= f: s.r(a, b, e, f, s.p[c])
    def fenetre(s, x, y, w, h):
        """Le ciel derrière le personnage."""
        p = s.p; s.coupe(x - 1, y - 1, w + 2, h + 2, 1, p['fort']); n = len(p['ciel'])
        for k in range(h):
            i = k * n // h; s.r(x, y + k, x + w - 1, y + k, p['ciel'][i])
            if i + 1 < n and (k + 1) * n // h > i:                                     # une ligne en damier adoucit chaque marche
                for a in range(0, w, 2): s.r(x + a, y + k, x + a, y + k, p['ciel'][i + 1])
        f = (x, y, x + w - 1, y + h - 1)
        for a, b, l in ((3, 11, 13), (w - 16, 7, 15), (w - 11, 27, 14), (-3, 36, 12)):
            if b < h - 8 and w > 40: s.nuage(x + a, y + b, l, f)
        for a in range(-4, w, 18): s.nuage(x + a, y + h - 4, 24, f)
    def ilot(s, x, y):
        """Petite île au cerisier, 34 × 28."""
        R, C, F, B, B2 = '#ff9fc0', '#ffc6da', '#e07a9e', '#7a4636', '#5a3230'
        for a, b, c, e, k in ((15, 14, 18, 21, B), (15, 14, 15, 21, B2)): s.r(x + a, y + b, x + c, y + e, k)
        for a, b, c, e, k in ((6, 6, 27, 14, F), (9, 3, 25, 13, F), (4, 8, 29, 12, F), (6, 6, 26, 11, R), (9, 2, 24, 10, R), (4, 8, 27, 10, R), (12, 1, 21, 3, C), (9, 3, 15, 5, C), (6, 7, 11, 8, C), (20, 5, 24, 6, C)): s.r(x + a, y + b, x + c, y + e, k)
        for a, b in ((13, 8), (23, 9), (18, 6)): s.r(x + a, y + b, x + a + 1, y + b, C)
        for a, b, c, e, k in ((3, 21, 30, 22, '#8fc46f'), (5, 20, 28, 20, '#a9d987'), (4, 23, 29, 23, '#6ea457'), (6, 24, 27, 24, '#a9714f'), (9, 25, 24, 25, '#8f5c43'), (12, 26, 21, 26, '#8f5c43'), (15, 27, 18, 27, '#74493a')): s.r(x + a, y + b, x + c, y + e, k)
        for a, b in ((8, 19), (24, 19), (27, 20), (11, 20)): s.r(x + a, y + b, x + a, y + b, R)
    def fleche(s, x, y, c='pale', b='trait'):
        """Flèche de fabrication, 22 × 15, à la place de celle du jeu."""
        for k, q in ((0, s.p[b]), (1, s.p[c])):
            s.r(x + k, y + 5 + k, x + 14, y + 9 - k, q)
            for i in range(8 - k): s.r(x + 14 + i, y + i + k, x + 14 + i, y + 14 - i - k, q)
            if k: s.r(x + 13, y + 6, x + 14, y + 8, q)
    def croix(s, x, y, n, c='rouge'):
        for i in range(n): s.r(x + i, y + i, x + i + 1, y + i, s.p[c]); s.r(x + n - 1 - i, y + i, x + n - i, y + i, s.p[c])
    def coche(s, x, y, c='vert'): [s.r(x + i, y + j, x + i, y + j + 2, s.p[c]) for i, j in enumerate((4, 5, 6, 5, 4, 3, 2, 1, 0))]
    def png(s): b = io.BytesIO(); s.im.save(b, 'PNG', optimize=True); return b.getvalue()

ICONES = {  # emplacements vides, 16 × 16 : # trait, + ombre légère
 'helmet': ('', '', '', '....########....', '...#++++++++#...', '..#++++++++++#..', '..#++++++++++#..', '..#++++++++++#..', '..#++######++#..', '..#++#....#++#..', '..#++#....#++#..', '..####....####..'),
 'chestplate': ('', '..####....####..', '.#++++#..#++++#.', '.#+++++##+++++#.', '.#++++++++++++#.', '.####++++++####.', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....########....'),
 'leggings': ('', '...##########...', '...#++++++++#...', '...#++++++++#...', '...#+++##+++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...####..####...'),
 'boots': ('', '', '', '', '...####..####...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '.###++#..#++###.', '.#++++#..#++++#.', '.#++++#..#++++#.', '.######..######.'),
 'shield': ('', '..############..', '..#+++++#++++#..', '..#+++++#++++#..', '..#+++++#++++#..', '..#+++++#++++#..', '..############..', '..#+++++#++++#..', '..#+++++#++++#..', '...#++++#+++#...', '...#++++#+++#...', '....#+++#++#....', '.....#++#+#.....', '......####......')}
def icone(g, c='icone', w=16, h=16):
    e = Ecran(w, h)
    for y, l in enumerate(g):
        for x, k in enumerate(l):
            if k in '#+': e.im.putpixel((x, y), rgb(P[c], 210 if k == '#' else 70))
    return e
def bouton(w, h, fond='haut', fond2='bas', bord='bord', n=1):
    """Bouton crème à bord corail."""
    e = Ecran(w, h); e.coupe(0, 0, w, h, n, P[bord])
    for k in range(h - 2): e.r(1, 1 + k, w - 2, 1 + k, mix(P[fond], P[fond2], k / max(1, h - 3)))
    e.r(1, 1, w - 2, 1, '#ffffff'); return e
def base(h=166, w=176, sac=84, x=8): e = Ecran(); e.panneau(0, 0, w, h); e.sac(sac, x); return e
def livre(survol):
    e = Ecran(20, 18); p = e.p; e.coupe(0, 0, 20, 18, 2, p['bord2']); e.coupe(1, 1, 18, 16, 2, p['bord']); e.coupe(2, 2, 16, 14, 1, '#ffe9a8' if survol else p['haut']); e.r(3, 11, 16, 14, '#ffd98a' if survol else p['bas'])
    e.r(4, 4, 15, 13, p['bord2']); e.r(5, 5, 9, 11, '#ffffff'); e.r(10, 5, 14, 11, '#ffffff'); e.r(9, 5, 10, 12, p['nuage2']); e.r(5, 12, 14, 12, p['clou'])
    for y in (6, 8, 10): e.r(6, y, 8, y, p['fort']); e.r(11, y, 13, y, p['fort'])
    return e
def inventaire():
    e = base(); e.fenetre(26, 8, 49, 70); [e.case(8, 8 + 18 * i) for i in range(4)]; e.case(77, 62); e.cases(98, 18, 2, 2); e.im.alpha_composite(petite(), (135, 29)); e.case(154, 28, sorte='dore'); e.ilot(133, 50); return e
def petite(c='clou', b='bord2'):
    """Flèche courte de l'inventaire, 16 × 13."""
    e = Ecran(16, 13)
    for k, c in ((0, P[b]), (1, P[c])):
        e.r(k, 4 + k, 8, 8 - k, c); [e.r(8 + i, i + k, 8 + i, 12 - i - k, c) for i in range(7 - k)]
    return e.im
def coffre(): e = Ecran(); e.panneau(0, 0, 176, 222, 126); e.cases(8, 18, 9, 6); e.sac(140); return e
def shulker(): e = base(); e.cases(8, 18, 9, 3); return e
def etabli(): e = base(); e.cases(30, 17, 3, 3); e.fleche(90, 35); e.case(120, 31, 24, 24, 'dore'); return e
def flammes(e, x, y, c, b=None):
    """Trois flammes, 14 × 14."""
    for dx, h in ((0, 10), (5, 13), (10, 10)):
        for k, (a, l) in enumerate(((1, 1), (1, 2), (0, 2), (0, 3), (0, 4)) + ((0, 4),) * (h - 6) + ((1, 2),)): e.r(x + dx + a, y + 14 - h + k, x + dx + a + l - 1, y + 14 - h + k, c)
        if b: e.r(x + dx + 1, y + 9, x + dx + 2, y + 12, b)
def four(): e = base(); e.case(56, 17, sorte='contenu'); e.case(56, 53, sorte='contenu'); flammes(e, 57, 36, P['pale']); e.fleche(80, 35); e.case(112, 31, 24, 24, 'dore'); return e
def enclume():
    e = base(); D, G, L = '#4a4452', '#6e6678', '#968ea2'
    for a, b, c, f, k in ((18, 14, 44, 20, D), (16, 15, 18, 17, D), (24, 21, 38, 23, D), (27, 24, 35, 28, D), (22, 29, 40, 34, D), (19, 15, 43, 19, G), (17, 16, 19, 16, G), (25, 20, 37, 22, G), (28, 23, 34, 29, G), (23, 30, 39, 33, G), (19, 15, 43, 16, L), (23, 30, 39, 30, L)): e.r(a, b, c, f, k)
    for a, b in ((30, 7), (36, 9), (25, 9)): e.r(a, b, a, b + 2, P['orc']); e.r(a - 1, b + 1, a + 1, b + 1, P['orc'])
    e.case(27, 47, sorte='contenu'); e.case(76, 47, sorte='contenu'); e.r(57, 49, 61, 61, P['trait']); e.r(53, 53, 65, 57, P['trait']); e.r(58, 50, 60, 60, P['pale']); e.r(54, 54, 64, 56, P['pale']); e.fleche(102, 48); e.case(134, 47, sorte='dore'); e.plaque(100, 67, 68, 12); return e
def enchantement():
    e = base(); e.case(15, 47, sorte='contenu'); e.case(35, 47, sorte='contenu'); e.creux(60, 14, 108, 57)
    for a, b in ((12, 22), (50, 20), (46, 36), (10, 38)): e.r(a, b - 1, a, b + 1, P['magie']); e.r(a - 1, b, a + 1, b, P['magie'])
    return e
def alambic():
    e = base(); T, U = P['fort'], P['pale']
    def tuyau(*l): [e.r(a - 1, b - 1, c + 1, d + 1, T) for a, b, c, d in l]; [e.r(a, b, c, d, U) for a, b, c, d in l]
    tuyau((86, 34, 87, 58), (64, 47, 109, 48), (64, 47, 65, 51), (109, 47, 110, 51), (24, 33, 25, 46), (24, 45, 58, 46)); e.creux(60, 44, 18, 4); e.creux(63, 17, 12, 25)
    e.creux(97, 17, 9, 27); [e.case(*c, sorte='contenu') for c in ((17, 17), (79, 17), (56, 51), (79, 58), (102, 51))]; return e
def meule():
    e = base(); e.r(31, 26, 83, 70, '#8a5a44'); e.r(32, 27, 40, 69, '#b98058'); e.r(74, 27, 82, 69, '#b98058'); e.r(32, 27, 40, 27, '#d9a07a'); e.r(74, 27, 82, 27, '#d9a07a'); e.coupe(41, 16, 33, 45, 2, '#7a6a72'); e.coupe(42, 17, 31, 43, 2, '#cfc3c6'); e.r(41, 61, 73, 70, P['bas']); e.r(41, 61, 73, 61, P['trait'])
    e.case(49, 19, sorte='contenu'); e.case(49, 40, sorte='contenu'); e.fleche(95, 34); e.case(129, 34, sorte='dore'); return e
def forge():
    e = base()
    for i in range(16): e.r(10 + i, 33 - i, 13 + i, 35 - i, '#7a4636'); e.r(11 + i, 33 - i, 12 + i, 33 - i, '#b98058')
    for k, c in ((0, '#4a4452'), (1, '#6e6678')):
        for i in range(k, 13 - k): e.r(17 + i + k, 8 + i, 25 + i - k, 9 + i, c)
    [e.r(20 + i, 10 + i, 21 + i, 10 + i, '#968ea2') for i in range(9)]
    e.cases(8, 48, 3); e.fleche(68, 49); e.case(98, 48, sorte='dore'); e.fenetre(123, 26, 40, 53); return e
def tailleur(): e = base(); e.case(20, 33, sorte='contenu'); e.creux(52, 15, 64, 54); e.creux(119, 15, 12, 54); e.case(139, 29, 24, 24, 'dore'); return e
def tisser():
    e = base(); e.creux(7, 15, 48, 53, 'pale'); [e.r(7, y, 54, y, P['trait']) for y in range(17, 68, 3)]; e.r(5, 14, 56, 16, '#b98058'); e.r(5, 67, 56, 69, '#b98058')
    e.case(13, 26, sorte='contenu'); e.case(33, 26, sorte='contenu'); e.case(23, 45, sorte='contenu'); e.creux(60, 13, 56, 56); e.creux(119, 13, 12, 56); e.plaque(141, 8, 20, 40); e.case(139, 53, 24, 24, 'dore'); return e
def carte(): e = base(); e.case(15, 15, sorte='contenu'); e.case(15, 52, sorte='contenu'); e.r(20, 35, 24, 47, P['trait']); e.r(16, 39, 28, 43, P['trait']); e.r(21, 36, 23, 46, P['pale']); e.r(17, 40, 27, 42, P['pale']); e.fleche(38, 34); e.case(141, 35, 24, 24, 'dore'); return e
def entonnoir(): e = base(133, sac=51); e.cases(44, 20, 5); return e
def distributeur(): e = base(); e.cases(62, 17, 3, 3); return e
def fabricateur(): e = base(); e.cases(26, 17, 3, 3); e.case(130, 31, 24, 24, 'dore'); return e
def cheval(): e = base(); e.fenetre(26, 18, 52, 52); return e
def balise():
    e = base(219, 230, 137, 36); e.plaque(8, 5, 214, 95); e.r(114, 8, 115, 96, P['bord2'])
    def pyramide(x, y, n):
        for k in range(4): e.r(x - 3 - 2 * k, y - 2 + 3 * k, x + 3 + 2 * k, y + 3 * k, P['orc'] if k < n else '#8a5468'); e.r(x - 3 - 2 * k, y + 3 * k, x + 3 + 2 * k, y + 3 * k, '#e09a2e' if k < n else '#6e3c50')
        e.r(x - 1, y - 12, x, y - 3, '#bfe4ff'); e.r(x - 2, y - 5, x + 1, y - 3, '#ffffff')
    for i in range(3): pyramide(26, 31 + 25 * i, i + 1 if i < 2 else 3)
    pyramide(167, 31, 4)
    for x in (36, 58, 80, 102): [e.r(x + 4 - k // 4, 108 + k, x + 4 - k // 4, 108 + k, P['trait']) for k in range(18)]
    e.case(136, 110, sorte='contenu'); return e
def villageois(): e = Ecran(512, 256); e.panneau(0, 0, 276, 166); e.creux(5, 18, 88, 140, 'pale'); e.creux(94, 18, 6, 140); e.case(136, 37, sorte='contenu'); e.case(162, 37, sorte='contenu'); e.fleche(186, 38); e.case(216, 33, 24, 24, 'dore'); e.sac(84, 108); return e
def creatif(genre):
    e = Ecran(); e.panneau(0, 0, 195, 136)
    if genre == 'inventory':
        e.sac(54, 9); [e.case(a, b) for a in (54, 108) for b in (6, 33)]; e.case(35, 20); e.fenetre(73, 6, 32, 43); e.case(173, 112); e.croix(177, 116, 8); return e
    e.cases(9, 18, 9, 5); e.cases(9, 112, 9, 1, 'case'); e.creux(175, 18, 12, 110)
    if genre == 'item_search': e.plaque(81, 5, 88, 10)
    return e
def recettes():
    e = Ecran(); e.panneau(1, 1, 147, 166); e.plaque(25, 13, 82, 14); e.plaque(56, 138, 36, 15)
    for a, b, c, f, k in ((12, 14, 17, 19, P['encre']), (13, 13, 16, 20, P['encre']), (11, 15, 18, 18, P['encre']), (13, 15, 16, 18, '#bfe4ff'), (18, 20, 19, 21, P['encre']), (19, 21, 21, 23, P['encre'])): e.r(a, b, c, f, k)
    return e
def erreur(w=28, h=21): e = Ecran(w, h); e.fleche(3, 3); e.croix(7, 4, 13); e.croix(8, 4, 13); return e
def onglet(haut, choisi, n):
    """Onglet du mode créatif, 26 × 32. Choisi : il s'ouvre sur le panneau."""
    e = Ecran(26, 32); f, g = (P['haut'],) * 2 if choisi else ('#f6cdbf', '#e9b0a4'); t = 0 if choisi else 2
    e.coupe(0, t, 26, 36, 2, P['bord2']); e.coupe(1, t + 1, 24, 36, 1, P['bord']); [e.r(3, y, 22, y, mix(f, g, y / 31)) for y in range(t + 3, 32)]; e.r(4, t + 3, 21, t + 3, '#ffffff'); e.r(2, t + 3, 2, 31, P['bord2']); e.r(23, t + 3, 23, 31, P['bord2']); e.r(3, t + 2, 22, t + 2, P['bord2'])
    if choisi:
        if n > 1: e.r(0, 31, 2, 31, P['haut'])
        if n < 7: e.r(23, 31, 25, 31, P['haut'])
    if not haut: e.im = e.im.transpose(Image.FLIP_TOP_BOTTOM); e.d = ImageDraw.Draw(e.im)
    if not haut and choisi: e.im.paste(Image.new('RGBA', (20, 26), rgb(P['bas'])), (3, 0)); e.r(3, 26, 22, 28, P['bas'])
    return e
def tranches(e, b): return (e, {'gui': {'scaling': {'type': 'nine_slice', 'width': e.im.width, 'height': e.im.height, 'border': b}}})
def bulle(fond, w=48):
    e = Ecran(w, w)
    if fond: e.coupe(9, 9, w - 18, w - 18, 1, '#2c1020'); return e
    e.coupe(8, 8, w - 16, w - 16, 2, '#f08a92'); e.d.rectangle([10, 10, w - 11, w - 11], fill=(0, 0, 0, 0)); e.r(9, 9, w - 10, 9, '#f08a92'); e.r(9, w - 10, w - 10, w - 10, '#f08a92')
    for a in (9, w - 10):
        for b in (9, w - 10): e.r(a, b, a, b, '#ffd9a8')
    return e
def effet(): e = Ecran(32, 32); e.coupe(0, 0, 32, 32, 2, P['bord2']); e.coupe(1, 1, 30, 30, 1, P['bord']); e.r(2, 2, 29, 29, '#2c1020'); return e
def ascenseur(actif, w=12, h=15):
    e = bouton(w, h, *(('haut', 'bas', 'bord2') if actif else ('vide', 'pale', 'trait')))
    [e.r(3 if w > 8 else 2, y, w - 4 if w > 8 else 3, y, P['bord' if actif else 'trait']) for y in range(4, h - 4, 2)]; return e
def niveau(n, actif):
    """Orbe d'expérience et sa petite pastille : un, deux ou trois points."""
    e = Ecran(16, 16); c, d, l = (('#5fae3e', '#3d7a2a', '#d8ff9a') if actif else ('#b09a98', '#8a7270', '#cdbcb8')); e.coupe(3, 2, 10, 9, 3, d); e.coupe(4, 3, 8, 7, 2, c); e.r(6, 4, 7, 5, l)
    [e.r(8 - 2 * n + 4 * i + 0, 12, 8 - 2 * n + 4 * i + 2, 14, P['magie2'] if actif else '#a08888') for i in range(n)]; return e
def ligne(etat):
    """Une proposition d'enchantement, 108 × 19 : runes brunes, coût en vert sur une pastille prune."""
    e = Ecran(108, 19); a, b, c = {'': ('#fff8ee', '#ffe1d2', P['bord']), '_disabled': ('#e6cfc8', '#d8bab2', P['trait']), '_highlighted': ('#9a4658', '#7a3246', P['orc'])}[etat]; e.r(0, 0, 107, 18, c); [e.r(1, k, 106, k, mix(a, b, k / 17)) for k in range(1, 18)]
    if not etat: e.coupe(92, 8, 15, 10, 1, P['prune'])
    return e
def dalle(etat, w, h):
    f = {'': ('haut', 'bas', 'bord'), '_highlighted': ('dore', 'dore2', 'bord2'), '_selected': ('pale', 'case2', 'bord2'), '_disabled': ('vide', 'pale', 'trait')}[etat]; return bouton(w, h, *f)
def filtre(four_, actif, survol):
    e = bouton(26, 16, *(('dore', 'dore2') if survol else ('haut', 'bas')), 'encre' if survol else 'bord2'); e.coche(3, 4) if actif else e.croix(3, 4, 8)
    if four_: e.coupe(14, 2, 10, 12, 1, '#5e5664'); e.coupe(15, 3, 8, 10, 1, '#968ea2'); e.r(16, 4, 21, 5, '#5e5664'); e.r(16, 8, 21, 11, '#5e5664'); e.r(17, 9, 20, 11, '#ff9a3c')
    else: e.coupe(14, 2, 10, 12, 1, '#7a4636'); e.coupe(15, 3, 8, 10, 1, '#d9a07a'); e.r(15, 6, 22, 6, '#7a4636'); e.r(18, 3, 18, 5, '#7a4636'); e.r(16, 8, 18, 10, '#b98058'); e.r(20, 8, 21, 11, '#b98058')
    return e
def tourne(droite, survol):
    e = Ecran(12, 17)
    for k, c in ((0, P['bord2']), (1, P['orc'] if survol else P['clou'])):
        for i in range(9 - k * 1): e.r(1 + k + i, i + 2 * k, 1 + k + i, 16 - i - 2 * k, c) if i + 2 * k <= 16 - i - 2 * k else None
    if not droite: e.im = e.im.transpose(Image.FLIP_LEFT_RIGHT)
    return e
def vignette(four_, actif, survol):
    e = bouton(24, 24, *(('dore', 'dore2') if survol else ('haut', 'bas') if actif else ('pale', 'case2')), 'bord2' if actif else 'rouge', 1)
    if four_: e.r(7, 7, 16, 16, P['trait']); e.r(8, 8, 15, 15, P['contenu'])
    else:
        for i in range(3):
            for j in range(3): e.r(2 + 7 * i, 2 + 7 * j, 7 + 7 * i, 7 + 7 * j, P['trait']); e.r(3 + 7 * i, 3 + 7 * j, 6 + 7 * i, 6 + 7 * j, P['contenu'])
    return e
def recette(plusieurs, possible):
    e = Ecran(25, 25); e.r(0, 0, 24, 24, P['bord2'] if possible else '#cf5f6c'); [e.r(1, k, 23, k, mix(P['contenu'] if possible else '#f2c4bc', P['case2'] if possible else '#cf8a88', max(0, k - 9) / 14)) for k in range(1, 24)]
    if plusieurs: e.r(20, 2, 22, 2, P['bord2']); e.r(21, 1, 21, 3, P['bord2'])
    return e
def signet(choisi):
    e = Ecran(35, 27); f = ('haut', 'bas') if choisi else ('pale', 'case2'); e.coupe(0, 0, 40, 27, 2, P['bord2']); e.coupe(1, 1, 40, 25, 1, P['bord']); e.r(2, 2, 34, 24, P['bord2']); [e.r(3, 3 + k, 34, 3 + k, mix(P[f[0]], P[f[1]], k / 20)) for k in range(21)]; return e
def barre_niveau(sorte):
    e = Ecran(102, 5); e.coupe(0, 0, 102, 5, 1, P['encre'])
    c = {'background': (P['vide'], P['vide']), 'current': (P['vert'], P['vert2']), 'result': (P['orc'], '#fff0a8')}[sorte]; e.r(1, 1, 100, 3, c[0]); e.r(1, 1, 100, 1, c[1]); return e
def champ(actif):
    e = Ecran(110, 16); e.r(0, 0, 109, 15, P['bord2'] if actif else P['trait']); e.r(1, 1, 108, 14, P['prune'] if actif else P['vide']); return e
def plein(w, h, f):
    e = Ecran(w, h); f(e); return e

def widgets():
    """Boutons, curseurs, cases à cocher et champs de texte du jeu entier : villageois et recettes, mais aussi menu Échap et options (choix de la personne). Texte blanc, donc fond foncé ; bord d'or au survol."""
    F = {}
    for n, (a, b, c, d) in {'': ('#b9596a', '#97435a', '#5a2a3c', 3), '_highlighted': ('#c96474', '#a54c62', '#ffd45e', 3), '_disabled': ('#453039', '#3c2832', '#2c1a24', 1)}.items():
        e = Ecran(200, 20); e.r(0, 0, 199, 19, c); [e.r(1, k, 198, k, mix(a, b, k / 18)) for k in range(1, 19)]
        if d == 3: e.r(1, 1, 198, 1, '#e98a86'); e.r(1, 18, 198, 18, '#7a3246')
        F[f'assets/minecraft/textures/gui/sprites/widget/button{n}.png'] = tranches(e, d)
    for n, c in (('', P['bord2']), ('_highlighted', P['orc'])):
        e = Ecran(200, 20); e.r(0, 0, 199, 19, c); e.r(1, 1, 198, 18, P['prune']); F[f'assets/minecraft/textures/gui/sprites/widget/text_field{n}.png'] = tranches(e, 1)
    W = 'assets/minecraft/textures/gui/sprites/widget/'
    for n, c in (('', P['prune']), ('_highlighted', P['orc'])):
        e = Ecran(200, 20); e.r(0, 0, 199, 19, c if n else P['bord2']); [e.r(1, k, 198, k, mix('#5a2a3c', '#6b3448', k / 18)) for k in range(1, 19)]; F[W + f'slider{n}.png'] = tranches(e, 1)
        e = Ecran(8, 20); e.r(0, 0, 7, 19, c if n else P['bord']); [e.r(1, k, 6, k, mix('#b9596a', '#97435a', k / 18)) for k in range(1, 19)]; e.r(1, 17, 6, 18, '#7a3246'); F[W + f'slider_handle{n}.png'] = tranches(e, dict(left=2, top=2, right=2, bottom=3))
        for m in ('', '_selected'):
            e = Ecran(20, 20); e.r(0, 0, 19, 19, P['orc'] if n else P['bord2']); e.r(1, 1, 18, 18, P['prune'])
            if m: [e.r(5 + i, 8 + j, 5 + i, 11 + j, '#ffffff') for i, j in enumerate((0, 1, 2, 3, 2, 1, 0, -1, -2, -3))]
            F[W + f'checkbox{m}{n}.png'] = (e, None)
    e = Ecran(6, 32); e.r(0, 0, 5, 31, P['bord2']); e.r(1, 1, 4, 30, P['bord']); F[W + 'scroller.png'] = tranches(e, 1); e = Ecran(6, 32); e.r(0, 0, 5, 31, P['prune2']); F[W + 'scroller_background.png'] = tranches(e, 1)
    return F
def tout():
    """{chemin dans le pack : (image PNG, réglage de découpe ou None)}"""
    G = 'assets/minecraft/textures/gui/'; S = G + 'sprites/'; C = S + 'container/'; F = {}
    for n, f in dict(inventory=inventaire, generic_54=coffre, shulker_box=shulker, crafting_table=etabli, furnace=four, blast_furnace=four, smoker=four, anvil=enclume, enchanting_table=enchantement, brewing_stand=alambic, grindstone=meule, smithing=forge, stonecutter=tailleur,
                     loom=tisser, cartography_table=carte, hopper=entonnoir, dispenser=distributeur, crafter=fabricateur, horse=cheval, nautilus=cheval, beacon=balise, villager=villageois).items(): F[G + f'container/{n}.png'] = f()
    for n in ('items', 'item_search', 'inventory'): F[G + f'container/creative_inventory/tab_{n}.png'] = creatif(n)
    F[G + 'recipe_book.png'] = recettes()
    for n, g in ICONES.items(): F[C + f'slot/{n}.png'] = icone(g)
    F[C + 'slot.png'] = plein(18, 18, lambda e: e.case(1, 1, sorte='contenu')); F[C + 'horse/chest_slots.png'] = plein(90, 54, lambda e: e.cases(1, 1, 5, 3))
    for n in ('furnace', 'blast_furnace', 'smoker'):
        F[C + n + '/burn_progress.png'] = plein(24, 16, lambda e: e.fleche(1, 1, 'clou', 'bord2')); F[C + n + '/lit_progress.png'] = plein(14, 14, lambda e: flammes(e, 0, 0, '#ff8a3c', '#ffe07a'))
    for n in ('anvil', 'grindstone', 'smithing', 'cartography_table'): F[C + n + '/error.png'] = erreur()
    F[C + 'villager/out_of_stock.png'] = erreur(); F[C + 'loom/error.png'] = plein(26, 26, lambda e: (e.croix(6, 6, 14), e.croix(7, 6, 14)))
    F[C + 'anvil/text_field.png'] = champ(True); F[C + 'anvil/text_field_disabled.png'] = champ(False)
    F[C + 'brewing_stand/fuel_length.png'] = plein(18, 4, lambda e: (e.r(0, 0, 17, 3, P['clou']), e.r(0, 0, 17, 0, '#ffb09a')))
    F[C + 'brewing_stand/brew_progress.png'] = plein(9, 28, lambda e: (e.r(3, 0, 5, 23, P['clou']), [e.r(k, 22 + k, 8 - k, 22 + k, P['clou']) for k in range(5)]))
    F[C + 'brewing_stand/bubbles.png'] = plein(12, 29, lambda e: [(e.coupe(a, b, n, n, 1, P['magie']), e.r(a + 1, b + 1, a + 1, b + 1, '#ffffff')) for a, b, n in ((1, 23, 5), (6, 20, 4), (2, 16, 4), (7, 13, 4), (3, 9, 3), (7, 6, 3), (4, 2, 3))])
    for n, a in (('powered', ()), ('unpowered', ('pale', 'trait'))): F[C + f'crafter/{n}_redstone.png'] = plein(16, 16, lambda e: e.im.alpha_composite(petite(*a), (0, 1)))     # corail quand la redstone l'alimente
    F[C + 'crafter/disabled_slot.png'] = plein(18, 18, lambda e: (e.r(0, 0, 17, 17, P['trait']), e.r(1, 1, 16, 16, P['case2']), e.croix(5, 5, 7, 'fort')))
    for n, e in (('', ''), ('_highlighted', '_highlighted'), ('_selected', '_selected'), ('_disabled', '_disabled')):
        F[C + f'beacon/button{n}.png'] = dalle(e, 22, 22)
        if n != '_disabled': F[C + f'stonecutter/recipe{n}.png'] = dalle(e, 16, 18); F[C + f'loom/pattern{n}.png'] = dalle(e, 14, 14)
        if n != '_selected':
            F[C + f'enchanting_table/enchantment_slot{n}.png'] = ligne(e)
    for n in (1, 2, 3): F[C + f'enchanting_table/level_{n}.png'] = niveau(n, True); F[C + f'enchanting_table/level_{n}_disabled.png'] = niveau(n, False)
    F[C + 'beacon/confirm.png'] = plein(18, 18, lambda e: (e.coche(4, 4), e.coche(4, 5))); F[C + 'beacon/cancel.png'] = plein(18, 18, lambda e: (e.croix(4, 4, 10), e.croix(3, 4, 10)))
    for n in ('stonecutter', 'loom', 'creative_inventory'): F[C + n + '/scroller.png'] = ascenseur(True); F[C + n + '/scroller_disabled.png'] = ascenseur(False)
    F[C + 'villager/scroller.png'] = ascenseur(True, 6, 27); F[C + 'villager/scroller_disabled.png'] = ascenseur(False, 6, 27)
    for n in ('background', 'current', 'result'): F[C + f'villager/experience_bar_{n}.png'] = barre_niveau(n)
    for n in range(1, 8):
        for c in (True, False):
            for h in (True, False): F[C + f"creative_inventory/tab_{'top' if h else 'bottom'}_{'' if c else 'un'}selected_{n}.png"] = onglet(h, c, n)
    for s in (False, True):
        u = '_highlighted' if s else ''; R = S + 'recipe_book/'; F[R + f'button{u}.png'] = livre(s); F[R + f'page_forward{u}.png'] = tourne(True, s); F[R + f'page_backward{u}.png'] = tourne(False, s)
        for a in (True, False):
            F[R + f"filter_{'en' if a else 'dis'}abled{u}.png"] = filtre(False, a, s); F[R + f"furnace_filter_{'en' if a else 'dis'}abled{u}.png"] = filtre(True, a, s)
            for n, q in (('crafting', False), ('furnace', True)): F[R + f"{n}_overlay{'' if a else '_disabled'}{u}.png"] = vignette(q, a, s)
    for m in (True, False):
        for p in (True, False): F[R + f"slot_{'many_' if m else ''}{'' if p else 'un'}craftable.png"] = recette(m, p)
    F[R + 'tab.png'] = signet(False); F[R + 'tab_selected.png'] = signet(True); F[R + 'overlay_recipe.png'] = tranches(plein(32, 32, lambda e: (e.panneau(0, 0, 32, 32))), 5)
    F[C + 'inventory/effect_background.png'] = tranches(effet(), 4); F[C + 'inventory/effect_background_ambient.png'] = tranches(effet(), 4)
    for n, q in (('background', True), ('frame', False)): e = tranches(bulle(q), 12); e[1]['gui']['scaling']['stretch_inner'] = True; F[S + f'tooltip/{n}.png'] = e
    F.update(widgets())
    return {n: (e[0].png(), e[1]) if isinstance(e, tuple) else (e.png(), None) for n, e in F.items()}
def planche(chemin):
    """Tous les fonds, à la taille 2."""
    I = [Image.open(io.BytesIO(d)) for n, (d, _) in tout().items() if '/sprites/' not in n]; o = Image.new('RGBA', (1920, 2300), rgb('#3a2a34')); x = y = 12; h = 0
    for i in sorted((i.crop(i.getbbox()) for i in I), key=lambda i: (i.height, i.width)):
        i = i.resize((i.width * 2, i.height * 2), 0)
        if x + i.width > 1908: x = 12; y += h + 12; h = 0
        o.alpha_composite(i, (x, y)); x += i.width + 12; h = max(h, i.height)
    o.convert('RGB').crop((0, 0, 1920, y + h + 12)).quantize(128, kmeans=3, dither=0).save(chemin, optimize=True)
if __name__ == '__main__': planche(sys.argv[1])
