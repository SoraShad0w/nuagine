"""Écrans du jeu aux couleurs de Yunori, entièrement dessinés ici : python3 pack/ecrans.py <A|B> <pack.zip de départ> <pack.zip écrit> [apercu.png]
A : aube crème et corail, comme les menus. B : aube violette, rose et or, comme la Forge.
Un point de l'image = un point d'interface : net à toutes les échelles. Les places des cases sont celles du jeu.
"""
import io, sys, zipfile
from PIL import Image, ImageDraw
STYLES = {
 'A': dict(bord2='#b4565e', bord='#e98a86', reflet='#fffdf8', haut='#fff8ee', bas='#ffdfd4', case='#f3d6cc', case2='#c08585', trait='#a8646c', lueur='#fffaf2', clou='#d9604a', clou2='#ffb09a', or_='#e8a53a', icone='#a8646c',
           ciel=('#7fb4ee', '#a3bdee', '#c9c3e6', '#ecc6d8', '#ffcbcf', '#ffd9c4', '#ffe6bf'), nuage='#ffffff', nuage2='#ffe9ec', bouton='#fff8ee', bouton2='#ffdfd4', survol='#ffe9a8'),
 'B': dict(bord2='#5a3486', bord='#a874d6', reflet='#ffe9a8', haut='#fdf0fb', bas='#efd3f0', case='#dcbfe6', case2='#8d68b0', trait='#6b4596', lueur='#fff6ff', clou='#f2b632', clou2='#fff0a8', or_='#f2b632', icone='#6b4596',
           ciel=('#4a3a86', '#6a4a9c', '#8f5cb0', '#b974c0', '#e08fc4', '#ffacc4', '#ffd0b4'), nuage='#fbe6ff', nuage2='#e6bdf0', bouton='#fdf0fb', bouton2='#e3c2ea', survol='#ffe9a8')}
def rgb(c, a=255): return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (a,)
def mix(a, b, t): return tuple(round(x + (y - x) * t) for x, y in zip(rgb(a), rgb(b)))
class Ecran:
    def __init__(s, st, w=256, h=256): s.p = STYLES[st]; s.im = Image.new('RGBA', (w, h), (0, 0, 0, 0)); s.d = ImageDraw.Draw(s.im)
    def r(s, x0, y0, x1, y1, c): s.d.rectangle([x0, y0, x1, y1], fill=rgb(c) if isinstance(c, str) else c)
    def coupe(s, x, y, w, h, n, c):
        """Rectangle plein aux coins coupés de n points, en escalier."""
        for k in range(n): s.r(x + n - k, y + k, x + w - 1 - n + k, y + k, c); s.r(x + n - k, y + h - 1 - k, x + w - 1 - n + k, y + h - 1 - k, c)
        s.r(x, y + n, x + w - 1, y + h - 1 - n, c)
    def panneau(s, x, y, w, h):
        p = s.p; s.coupe(x, y, w, h, 3, p['bord2']); s.coupe(x + 1, y + 1, w - 2, h - 2, 3, p['bord']); s.coupe(x + 3, y + 3, w - 6, h - 6, 1, p['reflet'])
        for k in range(h - 8): s.r(x + 4, y + 4 + k, x + w - 5, y + 4 + k, mix(p['haut'], p['bas'], round(k / (h - 9) * 8) / 8))
        for a in (x + 1, x + w - 5):                                               # quatre clous, comme sur les menus
            for b in (y + 1, y + h - 5): s.r(a, b, a + 3, b + 3, p['bord2']); s.r(a + 1, b + 1, a + 2, b + 2, p['clou']); s.r(a + 1, b + 1, a + 1, b + 1, p['clou2'])
    def case(s, x, y, w=16, h=16, trait=None):
        """Case ; x, y : le coin de l'objet. Plus foncée en bas, là où le jeu écrit la quantité en blanc."""
        p = s.p; t = trait or p['trait']; s.r(x, y - 1, x + w - 1, y + h, t); s.r(x - 1, y, x + w, y + h - 1, t)
        for k in range(h): s.r(x, y + k, x + w - 1, y + k, mix(p['case'], p['case2'], max(0, (k - h * .35) / (h * .65)) ** .8))
        s.r(x, y, x + w - 1, y, mix(p['case'], p['trait'], .35))
        if trait: s.r(x + 1, y - 2, x + w - 2, y - 2, trait); s.r(x + 1, y + h + 1, x + w - 2, y + h + 1, trait); s.r(x - 2, y + 1, x - 2, y + h - 2, trait); s.r(x + w + 1, y + 1, x + w + 1, y + h - 2, trait)
    def cases(s, x, y, n, m=1): [s.case(x + 18 * i, y + 18 * j) for j in range(m) for i in range(n)]
    def sac(s, y): s.cases(8, y, 9, 3); s.cases(8, y + 58, 9)                       # inventaire du joueur, sur presque tous les écrans
    def nuage(s, x, y, l, cadre):
        for dx, dy, w, c in ((2, -2, l // 2, 'nuage'), (l // 3, -4, l // 3, 'nuage'), (0, 0, l, 'nuage'), (1, 2, l - 3, 'nuage2')):
            a, b, e, f = x + dx, y + dy, x + dx + w - 1, y + dy + 1; a, e = max(a, cadre[0]), min(e, cadre[2]); b, f = max(b, cadre[1]), min(f, cadre[3])
            if a <= e and b <= f: s.r(a, b, e, f, s.p[c])
    def fenetre(s, x, y, w, h):
        """Le ciel derrière le personnage."""
        p = s.p; s.coupe(x - 1, y - 1, w + 2, h + 2, 1, p['trait']); n = len(p['ciel'])
        for k in range(h):
            i = k * n // h; s.r(x, y + k, x + w - 1, y + k, p['ciel'][i])
            if i + 1 < n and (k + 1) * n // h > i:                                     # une ligne en damier adoucit chaque marche
                for a in range(0, w, 2): s.r(x + a, y + k, x + a, y + k, p['ciel'][i + 1])
        f = (x, y, x + w - 1, y + h - 1)
        for a, b, l in ((3, 11, 13), (33, 7, 15), (38, 27, 14), (-3, 36, 12)): s.nuage(x + a, y + b, l, f)
        for a, l in ((-4, 22), (13, 26), (33, 24)): s.nuage(x + a, y + h - 4, l, f)
    def ilot(s, x, y):
        """Petite île au cerisier, 34 × 28."""
        R, C, F, B, B2 = '#ff9fc0', '#ffc6da', '#e07a9e', '#7a4636', '#5a3230'
        for a, b, c, e, k in ((15, 14, 18, 21, B), (15, 14, 15, 21, B2)): s.r(x + a, y + b, x + c, y + e, k)
        for a, b, c, e, k in ((6, 6, 27, 14, F), (9, 3, 25, 13, F), (4, 8, 29, 12, F), (6, 6, 26, 11, R), (9, 2, 24, 10, R), (4, 8, 27, 10, R), (12, 1, 21, 3, C), (9, 3, 15, 5, C), (6, 7, 11, 8, C), (20, 5, 24, 6, C)): s.r(x + a, y + b, x + c, y + e, k)
        for a, b in ((13, 8), (23, 9), (18, 6)): s.r(x + a, y + b, x + a + 1, y + b, C)
        for a, b, c, e, k in ((3, 21, 30, 22, '#8fc46f'), (5, 20, 28, 20, '#a9d987'), (4, 23, 29, 23, '#6ea457'), (6, 24, 27, 24, '#a9714f'), (9, 25, 24, 25, '#8f5c43'), (12, 26, 21, 26, '#8f5c43'), (15, 27, 18, 27, '#74493a')): s.r(x + a, y + b, x + c, y + e, k)
        for a, b in ((8, 19), (24, 19), (27, 20), (11, 20)): s.r(x + a, y + b, x + a, y + b, R)
    def fleche(s, x, y):
        """Flèche de fabrication, 16 × 13."""
        for c, k in ((s.p['bord2'], 0), (s.p['clou'] if s.p is STYLES['A'] else s.p['bord'], 1)):
            s.r(x + k, y + 4 + k, x + 8, y + 8 - k, c)
            for i in range(7 - k): s.r(x + 8 + i, y + i + 2 * k * (i == 0) * 0 + k, x + 8 + i, y + 12 - i - k, c)
    def png(s): b = io.BytesIO(); s.im.save(b, 'PNG', optimize=True); return b.getvalue()

ICONES = {  # emplacements vides, 16 × 16 : # trait, + ombre légère
 'helmet': ('', '', '', '....########....', '...#++++++++#...', '..#++++++++++#..', '..#++++++++++#..', '..#++++++++++#..', '..#++######++#..', '..#++#....#++#..', '..#++#....#++#..', '..####....####..'),
 'chestplate': ('', '..####....####..', '.#++++#..#++++#.', '.#+++++##+++++#.', '.#++++++++++++#.', '.####++++++####.', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....#++++++#....', '....########....'),
 'leggings': ('', '...##########...', '...#++++++++#...', '...#++++++++#...', '...#+++##+++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '...####..####...'),
 'boots': ('', '', '', '', '...####..####...', '...#++#..#++#...', '...#++#..#++#...', '...#++#..#++#...', '.###++#..#++###.', '.#++++#..#++++#.', '.#++++#..#++++#.', '.######..######.'),
 'shield': ('', '..############..', '..#+++++#++++#..', '..#+++++#++++#..', '..#+++++#++++#..', '..#+++++#++++#..', '..############..', '..#+++++#++++#..', '..#+++++#++++#..', '...#++++#+++#...', '...#++++#+++#...', '....#+++#++#....', '.....#++#+#.....', '......####......')}
def icone(st, g):
    e = Ecran(st, 16, 16); c = STYLES[st]['icone']
    for y, l in enumerate(g):
        for x, k in enumerate(l):
            if k in '#+': e.im.putpixel((x, y), rgb(c, 210 if k == '#' else 70))
    return e
def bouton_livre(st, survol):
    e = Ecran(st, 20, 18); p = e.p; e.coupe(0, 0, 20, 18, 2, p['bord2']); e.coupe(1, 1, 18, 16, 2, p['survol'] if survol else p['bord']); e.coupe(2, 2, 16, 14, 1, p['bouton'] if not survol else p['survol']); e.r(3, 11, 16, 14, p['bouton2'])
    e.r(4, 4, 15, 13, p['bord2']); e.r(5, 5, 9, 11, '#ffffff'); e.r(10, 5, 14, 11, '#ffffff'); e.r(9, 5, 10, 12, p['nuage2']); e.r(5, 12, 14, 12, p['clou'])
    for y in (6, 8, 10): e.r(6, y, 8, y, p['trait']); e.r(11, y, 13, y, p['trait'])
    return e
def inventaire(st):
    e = Ecran(st); e.panneau(0, 0, 176, 166); e.fenetre(26, 8, 49, 70); [e.case(8, 8 + 18 * i) for i in range(4)]; e.case(77, 62)
    e.cases(98, 18, 2, 2); e.fleche(135, 29); e.case(154, 28, trait=e.p['or_']); e.ilot(133, 50); e.sac(84); return e
def tout(st):
    G = 'assets/minecraft/textures/gui/'; P = G + 'sprites/'; F = {G + 'container/inventory.png': inventaire(st)}
    for n, g in ICONES.items(): F[P + f'container/slot/{n}.png'] = icone(st, g)
    F[P + 'recipe_book/button.png'] = bouton_livre(st, False); F[P + 'recipe_book/button_highlighted.png'] = bouton_livre(st, True); return F
if __name__ == '__main__':
    st, base, sortie = sys.argv[1:4]; F = tout(st)
    with zipfile.ZipFile(base) as a, zipfile.ZipFile(sortie, 'w', zipfile.ZIP_DEFLATED) as z:
        [z.writestr(n, a.read(n)) for n in a.namelist() if n not in F]; [z.writestr(n, e.png()) for n, e in F.items()]
        if 'pack.mcmeta' not in a.namelist(): z.writestr('pack.mcmeta', '{"pack":{"description":"essai","min_format":75,"max_format":75}}')
    if len(sys.argv) > 4: inventaire(st).im.crop((0, 0, 176, 166)).resize((704, 664), 0).save(sys.argv[4])
