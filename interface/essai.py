"""Pack d'essai des améliorations proposées, sans toucher à outils/ : python3 interface/essai.py <dossier outils> <pack.zip à créer>

1. Textes nets (textes.py).  2. Titre plus bas, jamais coupé.  3. Retour, fermer et pages : icônes plates.
4. Métiers et Quêtes : niveau, nom de la quête et avancée écrits en clair, barre d'un seul tenant (demande java.patch).  5. Boutons verts et corail plus foncés.
"""
import os, sys, json
from PIL import Image, ImageDraw
import textes
NOMS = dict(MINER='Pierre', BOIS='Bûches', RECOLTE='Récolte', CHASSE='Monstres', VENTE='Vente', MINERAI='Minerais', PECHE='Pêche', ELEVAGE='Élevage', CUISSON='Four')   # noms courts des quêtes du jour
LIGNES = (0, 2); BARRES = (59, 95, 77)                     # haut des barres : cartes du haut, cartes du bas, aventure (pixels d'interface)

def changer(s, *paires):
    for a, b in paires: assert s.count(a) == 1, a; s = s.replace(a, b)
    return s
def plate(rows, c, clair, bord):                           # icône de face, contour foncé, reflet en haut
    w, h = len(rows[0]) + 2, len(rows) + 2; im = Image.new('RGBA', (w, h)); p = lambda x, y: 0 <= y < len(rows) and 0 <= x < len(rows[0]) and rows[y][x] != '.'
    for y in range(-1, h-1):
        for x in range(-1, w-1):
            if p(x, y): im.putpixel((x+1, y+1), clair if not p(x, y-1) else c)
            elif any(p(x+a, y+b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))): im.putpixel((x+1, y+1), bord)
    return im.resize((w*2, h*2), Image.NEAREST)
FLECHE = ["...G....", "..GG....", ".GGGGGGG", "GGGGGGGG", ".GGGGGGG", "..GG....", "...G...."]
CROIX = ["GG...GG", "GGG.GGG", ".GGGGG.", "..GGG..", ".GGGGG.", "GGG.GGG", "GG...GG"]

if __name__ == '__main__':
    outils, sortie = map(os.path.abspath, sys.argv[1:3]); sys.path.insert(0, outils)
    import types, voxel
    d = open(outils + '/dessin.py').read()
    d = changer(d, ("(sx,20,32,32)", "(sx,30,32,26)"), ("(x0,4,tw//2*2,56)", "(x0,18,tw//2*2,44)"), ("grad(tw//2*2-4,52,[p['accent'],p['accent2']])", "grad(tw//2*2-4,40,[p['accent'],p['accent2']])"),
        ("text(im,(208,46),n,J(40)", "text(im,(208,50),n,J(40)"), ("2,p['tint']),sx,26)", "1.6,p['tint']),sx,36)"), ("    a=render(v,4,p['tint']);", "    if isinstance(v,Image.Image): return v\n    a=render(v,4,p['tint']);"))
    dessin = types.ModuleType('dessin'); dessin.__file__ = outils + '/dessin.py'; sys.modules['dessin'] = dessin; exec(compile(d, 'dessin.py', 'exec'), dessin.__dict__)
    textes.TAILLES[40] = 30; dessin.J = textes.Lettres; dessin.fini = lambda im, n: textes.fini(dessin.TEXTES, im, n)
    rgb = voxel.rgb; P = dessin.TH['nuagine']; ENCRE = rgb(P['ink'])

    def piste(im, x, y, w): dessin.panel(im, (x*2, y*2, w*2, 14), '#ead0c8', P, ENCRE, 2)
    def carte(c, r, nom, niveau):
        def f(im, p):
            x, y, W, H = dessin.slot(c, r, 3, 2); dessin.panel(im, (x+2, y+2, W-4, H-4), dessin.grad(W-8, H-8, p['card']), p, rgb(p['edge']), 6, (255, 255, 255)); dessin.panel(im, (x+4, y+4, 32, 32), '#fff8ee', p, rgb(p['slotb']), 2)
            if nom:
                n = 18
                while dessin.J(n).getlength(nom) > W-A: n -= .5
                dessin.text(im, (x+40, y+20), nom, dessin.J(n), ENCRE, None, 'ls')
            if niveau: dessin.text(im, (x+40, y+38), 'Niv.', dessin.J(16), rgb('#a8566a'), None, 'ls')
            piste(im, x//2+5, y//2+23, 44)
        return f
    A = 46
    def aventure(im, p): x, y, W, H = dessin.slot(0, 2, 9, 1); dessin.panel(im, (x+2, y+2, W-4, H-4), p['ink'], p, rgb(p['edge2']), 4); dessin.text(im, (x+14, y+25), 'Aventure', dessin.J(20), (255, 255, 255), None, 'ls'); piste(im, 95, 76, 84)

    def glyphes(prov, png, NS, N):
        def pose(nom, im, code, haut, h): png(f'{NS}textures/font/{nom}.png', im); prov.append({"type": "bitmap", "file": f"nuagine:font/{nom}.png", "height": h, "ascent": 31-haut, "chars": [chr(code)]})
        def mot(t, taille, w, h, base):                    # mot foncé, à gauche, sur w x h pixels d'interface
            q = Image.new('RGBA', (w*N, h*N)); m, (a, b) = textes.masque(taille, t, 0, base*2, N/2); q.paste(Image.new('RGBA', m.size, ENCRE + (255,)), (a, b), m)
            q.putpixel((w*N-1, 0), (255, 255, 255, 1)); return q
        for k, r in enumerate(LIGNES):
            for j, c in enumerate('0123456789%'): pose(f'n{k}_{j}', mot(' %' if c == '%' else c, 18, 11 if c == '%' else 6, 12, 9), 0xEB00 + k*16 + j, 35 + 18*r + 10, 12)
        for j, t in enumerate(NOMS.values()):
            n = 18
            while dessin.J(n).getlength(t) > 108-A: n -= .5
            pose(f'q{j}', mot(t, n, 34, 13, 10), 0xEC00 + j, 35, 13)
        for k, y in enumerate(BARRES):
            for e in range(7):
                w = 1 << e; q = Image.new('RGBA', (w*N, 5*N), rgb('#6fbf5c') + (255,)); ImageDraw.Draw(q).rectangle([0, 0, w*N, N-1], fill=rgb('#b5e6a2') + (255,)); ImageDraw.Draw(q).rectangle([0, 4*N, w*N, 5*N], fill=rgb('#4f9a4a') + (255,)); pose(f'b{k}_{e}', q, 0xED00 + k*8 + e, y, 5)

    s = changer(open(outils + '/pack.py').read(), ("d.text((w*N/2,8*N),c,font=fch,fill='#ffffff',anchor='ms')", 'chiffre(q,w,N,c)'), ("out=here+'/../plugin/src/main/resources/pack.zip'", f'out={sortie!r}'),
        ("retour=arrow(P['accent']),prec=arrow(P['accent']),suiv=arrow(P['accent'],True)", "retour=lambda p:FL,prec=lambda p:FL,suiv=lambda p:FL.transpose(Image.FLIP_LEFT_RIGHT),cross=lambda p:CR"), ("ICONS['cross_grand']=ICONS['cross']", "ICONS['cross_grand']=cross"),
        ("[carte_metier(k%3*3,k//3*2,n) for", "[carte(k%3*3,k//3*2,n,True) for"), ("[carte_metier(k*3,0,'Du jour') for k in range(3)]+[bandeau(0,2,9,'Aventure')", "[carte(k*3,0,None,False) for k in range(3)]+[aventure"),
        ("a,b=('#7cc46a','#4f9a4a') if vert else (p['accent'],p['accent2']); bord='#3a7a3c'", "a,b=('#4f9950','#2f7a3a') if vert else ('#d9604a','#b0403f'); bord='#24602e'"),
        ("js(NS+'font/menu.json'", "glyphes(prov,png,NS,N)\njs(NS+'font/menu.json'"))
    exec(compile(s, 'pack.py', 'exec'), {'__name__': 'pack', '__file__': outils + '/pack.py', 'chiffre': textes.chiffre, 'carte': carte, 'aventure': aventure, 'glyphes': glyphes,
        'FL': plate(FLECHE, rgb('#f0785a') + (255,), rgb('#ffb08e') + (255,), rgb('#8a3a44') + (255,)), 'CR': plate(CROIX, rgb('#e2505a') + (255,), rgb('#ff9a9a') + (255,), rgb('#7a2432') + (255,))})
