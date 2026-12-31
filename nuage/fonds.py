"""Fonds des menus du Grand Nuage : écrit plugin/src/main/resources/pack.zip, réuni au pack par Nuagine (0.5.0 et plus).
    APERCU=apercu.png OUTILS=<outils de Nuagine 0.5.0> INTERFACE=<interface> python3 nuage/fonds.py
Par défaut : ../outils et ../interface. Style : interface/GUIDE.md."""
import os, sys, types
ICI = os.path.dirname(os.path.abspath(__file__)); OUTILS, INTERFACE = (os.path.abspath(os.environ.get(n, f'{ICI}/../{n.lower()}')) for n in ('OUTILS', 'INTERFACE'))
sys.path[:0] = [OUTILS, INTERFACE]
import textes, voxel
from essai import changer, plate, FLECHE, CROIX
# ---------- réglages d'Interface : titre plus bas, lettres nettes, icônes plates ----------
d = open(OUTILS + '/dessin.py').read()
if 'n,J(40)' in d and '(208,46)' in d:
    d = changer(d, ("(sx,20,32,32)", "(sx,30,32,26)"), ("(x0,4,tw//2*2,56)", "(x0,18,tw//2*2,44)"), ("grad(tw//2*2-4,52,[p['accent'],p['accent2']])", "grad(tw//2*2-4,40,[p['accent'],p['accent2']])"),
        ("text(im,(208,46),n,J(40)", "text(im,(208,50),n,J(40)"), ("2,p['tint']),sx,26)", "1.6,p['tint']),sx,36)"), ("    a=render(v,4,p['tint']);", "    if isinstance(v,Image.Image): return v\n    a=render(v,4,p['tint']);"))
dessin = types.ModuleType('dessin'); dessin.__file__ = OUTILS + '/dessin.py'; sys.modules['dessin'] = dessin; exec(compile(d, 'dessin.py', 'exec'), dessin.__dict__)
textes.TAILLES[40] = 30; dessin.J = textes.Lettres; dessin.fini = lambda im, n: textes.fini(dessin.TEXTES, im, n)
from fonds import *
c4 = lambda h: rgb(h) + (255,)
ICONS['retour'] = lambda p: plate(FLECHE, c4('#f0785a'), c4('#ffb08e'), c4('#8a3a44')); ICONS['cross'] = lambda p: plate(CROIX, c4('#e2505a'), c4('#ff9a9a'), c4('#7a2432'))

# ---------- morceaux ----------
def bouton(c, r, w, lab, sorte='corail'):
    a, b, bord, t = {'corail': ('#d9604a', '#b0403f', '#8a3a44', '#ffffff'), 'vert': ('#4f9950', '#2f7a3a', '#24602e', '#ffffff'), 'gris': ('#efe2dc', '#e0cfc8', '#b99a94', '#6a5460')}[sorte]
    def f(im, p):
        x, y, W, H = slot(c, r, w, 1); panel(im, (x+2, y+2, W-4, H-4), grad(W-8, H-8, [a, b]), p, rgb(bord), 4, mix(rgb(a), (255, 255, 255), .55))
        text(im, (x+W/2, y+H/2+7), lab, J(20), rgb(t), None if sorte == 'gris' else rgb(bord))
    return f
COEUR = ["..RR...RR..", ".RHHR.RRRR.", "RHHRRRRRRRR", "RHRRRRRRRRD", "RRRRRRRRRRD", ".RRRRRRRRD.", "..RRRRRRD..", "...RRRRD...", "....RRD....", ".....D....."]
def nuage(coeur):                                        # petit nuage plat, bord doux, cœur au milieu
    def f(im, cx, cy, u):
        o = Image.new('RGBA', im.size); q = ImageDraw.Draw(o)
        for dx, dy, w, h, k in ((-15, 2, 30, 8, '#ffd3de'), (-15, 0, 30, 8, '#ffffff'), (-11, -5, 12, 10, '#ffffff'), (-3, -9, 13, 14, '#ffffff'), (7, -3, 6, 8, '#ffffff')):
            q.rectangle([cx+dx*u, cy+dy*u, cx+(dx+w)*u-1, cy+(dy+h)*u-1], fill=c4(k)); q.rectangle([cx+(dx+1)*u, cy+(dy-1)*u, cx+(dx+w-1)*u-1, cy+dy*u], fill=c4(k))
        im.alpha_composite(o); t = max(2, u-2 if u > 4 else u-1); im_ = Image.new('RGBA', (11, 10))
        for y, l in enumerate(COEUR):
            for x, k in enumerate(l):
                if k != '.': im_.putpixel((x, y), c4({'R': '#ff7f9f', 'H': '#ffd0dc', 'D': '#d9557a'}[k] if coeur else {'R': '#a9a2ae', 'H': '#c9c4cd', 'D': '#8b8492'}[k]))
        im_ = im_.resize((11*t, 10*t), Image.NEAREST); im.alpha_composite(im_, (int(cx-11*t/2), int(cy-10*t/2)))
    return f
def tete(voeu, nom, h=2):                                # scène du haut : nuage à gauche, vœu à droite, place de la barre dessous
    def f(im, p):
        x, y, W, H = slot(0, 0, 9, h); panel(im, (x+2, y+2, W-4, H-4), scene(W-8, H-8, p, 5, 1), p, rgb(p['edge']), 6); nuage(True)(im, x+38, y+H//2+2, 2)
        a, b, A, B = slot(2, 0, 6, 1); panel(im, (a+2, b+6, A-4, B-8), '#fff8ee', p, rgb(p['edge']), 4); text(im, (a+12, b+B/2+8), f'{voeu} : {nom}', J(19), rgb(p['ink']), None, 'ls')
    return f
def don(k, lab):
    def f(im, p):
        x, y, W, H = slot(k*3, 2, 3, 2); panel(im, (x+2, y+2, W-4, H-4), grad(W-8, H-8, p['card']), p, rgb(p['edge']), 6, (255, 255, 255)); panel(im, (x+4, y+4, 32, 32), '#fff8ee', p, rgb(p['slotb']), 2)
        text(im, (x+40, y+26), lab, J(16), rgb(p['ink']), None, 'ls')
    return f
def jour(im, p):                                         # « Dons du jour », la barre est posée par le plugin
    x, y, W, H = slot(1, 5, 7, 1); panel(im, (x+4, y+2, W-8, H-4), '#fff8ee', p, rgb(p['edge']), 4); text(im, (x+14, y+H/2+7), 'Dons du jour', J(17), rgb(p['ink']), None, 'ls')
def gouttes(im, p):                                      # nombre écrit par le plugin, aligné à droite
    panel(im, (190, 288, 180, 24), p['ink'], p, rgb(p['edge2']), 4); text(im, (200, 306), 'Gouttes', J(17), (255, 255, 255), None, 'ls')
def fete(im, p):
    x, y, W, H = slot(0, 0, 9, 4); panel(im, (x+2, y+2, W-4, H-4), scene(W-8, H-8, p, 8, 1.1), p, rgb(p['edge']), 6); nuage(True)(im, x+W//2, y+56, 5)
    panel(im, (x+38, y+H-42, W-76, 32), '#fff8ee', p, rgb(p['edge']), 4); text(im, (x+W/2, y+H-19), 'Tous ses vœux sont exaucés !', J(17), rgb(p['ink']))
def rayon(r, lab):
    def f(im, p):
        x, y, W, H = slot(0, r, 9, 1); panel(im, (x+2, y+2, W-4, H-4), p['ink'], p, rgb(p['edge2']), 4); text(im, (x+14, y+H/2+7), lab, J(19), (255, 255, 255), None, 'ls')
    return f
BASDON = [bouton(0, 4, 3, 'Échoppe'), bouton(3, 4, 3, 'Les noms'), bouton(6, 4, 3, 'Y aller', 'vert'), *BAS]
noms = lambda k: [bouton(0, 0, 4, 'Le jardin', 'corail' if k == 0 else 'gris'), bouton(5, 0, 4, 'Le moulin', 'corail' if k == 1 else 'gris'), zone(0, 1, 9, 4), *BAS]

MENUS = {
    'jardin': ('Le Grand Nuage', [tete('Vœu 1', 'le jardin'), don(0, 'Blé'), don(1, 'Pousses'), don(2, 'Poudre'), *BASDON, jour, gouttes]),
    'moulin': ('Le Grand Nuage', [tete('Vœu 2', 'le moulin'), don(0, 'Pierre'), don(1, 'Bûches'), don(2, 'Pain'), *BASDON, jour, gouttes]),
    'reveille': ('Le Grand Nuage', [fete, *BASDON, gouttes]),
    'echoppe': ('Échoppe', [rayon(0, 'Toujours en vente'), zone(1, 1, 7, 1), rayon(2, 'Débloqué par le jardin'), zone(1, 3, 7, 1), bouton(0, 4, 9, 'Gagner des gouttes'), *BAS, gouttes]),
    'noms0': ('Les noms', noms(0)), 'noms1': ('Les noms', noms(1)),
}
pack = Pack('nuagine_nuage')
for m, (t, c) in MENUS.items(): pack.fond(m, t, c)
CADENAS = [".....KKKKKK.....", "....KLLLLLLK....", "...KLMKKKKMDK...", "...KLK....KDK...", "...KLK....KDK...", "...KLK....KDK...", "..KKKKKKKKKKKK..", ".KHHHHHHHHHHHHK.", ".KHOOOOOOOOOODK.",
    ".KHOOOKKKKOOODK.", ".KHOOOKKKKOOODK.", ".KHOOOOKKOOOODK.", ".KHOOOOKKOOOODK.", ".KHOOOOOOOOOODK.", ".KDDDDDDDDDDDDK.", "..KKKKKKKKKKKK.."]
q = Image.new('RGBA', (16, 16))                          # article pas encore débloqué
for y, l in enumerate(CADENAS):
    for x, k in enumerate(l):
        if k != '.': q.putpixel((x, y), c4({'K': '#6a5460', 'L': '#e9e2e6', 'M': '#cfc4ca', 'D': '#a3929b', 'H': '#f3e6e0', 'O': '#d3c2c0'}[k]))
pack.icone('cadenas', q)
def alleger(b):                                          # même image, en palette, quand elle a 256 couleurs ou moins
    im = Image.open(io.BytesIO(b)).convert('RGBA'); cs = im.getcolors(256)
    if not cs: return b
    couleurs = [c for _, c in cs]; rang = {c: i for i, c in enumerate(couleurs)}; q = Image.new('P', im.size); q.putdata([rang[c] for c in im.getdata()])
    q.putpalette([v for c in couleurs for v in c[:3]]); o = io.BytesIO(); q.save(o, 'PNG', optimize=True, transparency=bytes(c[3] for c in couleurs))
    assert Image.open(io.BytesIO(o.getvalue())).convert('RGBA').tobytes() == im.tobytes(); return min(b, o.getvalue(), key=len)
for n in pack.F:
    if n.endswith('.png'): pack.F[n] = alleger(pack.F[n])
# Les morceaux identiques d'un menu à l'autre (inventaire, bords) ne sont gardés qu'une fois.
vus = {}
for n in sorted(k for k in pack.F if k.endswith('.png')): vus.setdefault(pack.F[n], n)
nom = lambda n: n.split('/font/')[1]
for n in [k for k in pack.F if k.endswith('.png')]:
    premier = vus[pack.F[n]]
    if premier != n:
        for m in MENUS: q = f'{pack.ns}font/{m}.json'; pack.F[q] = pack.F[q].replace(f'font/{nom(n)}"'.encode(), f'font/{nom(premier)}"'.encode())
        del pack.F[n]
pack.ecrire(ICI + '/plugin/src/main/resources/pack.zip')
