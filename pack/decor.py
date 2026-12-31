"""Dessine le décor de Nuagine (écran, ciel, blocs du thème, pétale, sons) dans plugin/src/main/resources/pack.zip.
Tout est créé ici, point par point : aucune image ni aucun son de Mojang n'est lu ni copié.
    python3 pack/decor.py            demande Pillow, numpy et ffmpeg (sons) ; dessine aussi apercu.png, la planche de toutes les images
"""
import io, json, math, os, random, subprocess, sys, zipfile
import numpy as np
from PIL import Image, ImageDraw
import ecrans
ICI = os.path.dirname(os.path.abspath(__file__)); F = {}
MC = 'assets/minecraft/'; HUD = MC + 'textures/gui/sprites/hud/'; NS = 'assets/nuagine_decor/'
PRUNE, SOIR, ROSE, CLAIR, CREME, OR, CREUX = '#5a2a3c', '#3a1a2a', '#ff9fc0', '#ffd3e0', '#fff4e6', '#ffd45e', '#5a3345'

def rgb(c, a=255): return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (a,)
def mix(a, b, t): return '#' + ''.join('%02x' % round(x + (y - x) * t) for x, y in zip(rgb(a)[:3], rgb(b)[:3]))
def png(n, im): b = io.BytesIO(); im.save(b, 'PNG', optimize=True); F[n] = b.getvalue()
def js(n, o): F[n] = json.dumps(o, ensure_ascii=False, separators=(',', ':')).encode()
def vide(w, h, c=(0, 0, 0, 0)): return Image.new('RGBA', (w, h), c)
def grille(l, pal):
    im = vide(len(l[0]), len(l))
    for y, r in enumerate(l):
        for x, c in enumerate(r):
            if c in pal: im.putpixel((x, y), rgb(pal[c]))
    return im

# ---------- barre d'objets : cases foncées (les nombres du jeu sont blancs), bord rose ----------
def cadre(w, h):
    im = vide(w, h); d = ImageDraw.Draw(im)
    d.rectangle([1, 0, w - 2, h - 1], fill=rgb(PRUNE)); d.rectangle([0, 1, w - 1, h - 2], fill=rgb(PRUNE))
    d.rectangle([1, 1, w - 2, h - 2], fill=rgb('#d9809a')); d.line([2, 1, w - 3, 1], fill=rgb(CLAIR)); return im
def case(d, x, y): d.rectangle([x, y, x + 17, y + 17], fill=rgb(SOIR, 175)); d.line([x, y, x + 17, y], fill=rgb('#2a101e', 200)); d.line([x, y, x, y + 17], fill=rgb('#2a101e', 200))
def barre():
    im = cadre(182, 22); d = ImageDraw.Draw(im)
    for k in range(9): case(d, 2 + 20 * k, 2)
    png(HUD + 'hotbar.png', im)
    s = vide(24, 23); d = ImageDraw.Draw(s)                        # case choisie : cadre crème et or
    d.rectangle([1, 0, 22, 22], outline=rgb(PRUNE)); d.rectangle([0, 1, 23, 22], outline=rgb(PRUNE))
    for k, c in ((1, CREME), (2, OR)): d.rectangle([k, k, 23 - k, 23 - k], outline=rgb(c))
    for x, y in ((0, 0), (23, 0)): s.putpixel((x, y), (0, 0, 0, 0))
    d.line([1, 22, 22, 22], fill=rgb(PRUNE)); png(HUD + 'hotbar_selection.png', s)
    for cote, x in (('left', 0), ('right', 7)):                    # seconde main : case de 22, du bon côté de l'image de 29
        o = vide(29, 24); q = cadre(22, 22); case(ImageDraw.Draw(q), 2, 2); o.paste(q, (x, 1)); png(HUD + f'hotbar_offhand_{cote}.png', o)

# ---------- cœurs ----------
COEUR = ["..NN.NN..", ".NBCNCCN.", "NBBCCCCCN", "NBCCCCCCN", "NCCCCCCDN", ".NCCCCDN.", "..NCCDN..", "...NDN...", "....N...."]
def coeur(c, clair, fonce, bord, moitie=False):
    im = grille(COEUR, {'N': bord, 'B': clair, 'C': c, 'D': fonce})
    if moitie: im.paste((0, 0, 0, 0), (5, 0, 9, 9))
    return im
def coeurs():
    vide_ = {'N': '#2a101e', 'B': CREUX, 'C': CREUX, 'D': CREUX}
    png(HUD + 'heart/container.png', grille(COEUR, vide_)); png(HUD + 'heart/container_blinking.png', grille(COEUR, {**vide_, 'N': '#ffffff'}))
    for n, c in dict(full='#f0506e', poisoned_full='#8fae3a', withered_full='#8c8496', absorbing_full='#f2b632', frozen_full='#6fc8ea').items():
        for m in (0, 1):
            nom = n.replace('full', 'half') if m else n
            png(HUD + f'heart/{nom}.png', coeur(c, mix(c, '#ffffff', .65), mix(c, '#3a1a2a', .3), PRUNE, m))
            b = mix(c, '#ffffff', .4); png(HUD + f'heart/{nom}_blinking.png', coeur(b, '#ffffff', c, '#ffffff', m))

    c = '#d9824a'; pal = (c, mix(c, '#ffffff', .6), mix(c, '#3a1a2a', .3), PRUNE)          # monture : caramel
    png(HUD + 'heart/vehicle_container.png', grille(COEUR, vide_)); png(HUD + 'heart/vehicle_full.png', coeur(*pal)); m = coeur(*pal); m.paste((0, 0, 0, 0), (0, 0, 4, 9)); png(HUD + 'heart/vehicle_half.png', m)

# ---------- faim : un pilon doré, bien différent des cœurs ----------
PILON = ["...NNN...", "..NBCCN..", ".NBCCCCN.", ".NCCCCDN.", ".NCCCDDN.", "..NCDDN..", ".NWNNN...", "NWWN.....", ".NN......"]
def faim():
    for suffixe, c in (('', '#e89a4a'), ('_hunger', '#9aa84a')):
        pal = {'N': PRUNE, 'B': mix(c, '#ffffff', .55), 'C': c, 'D': mix(c, '#5a2a1c', .35), 'W': CREME}
        p = grille(PILON, pal); m = grille(PILON, {k: CREUX if k != 'N' else '#2a101e' for k in pal})
        png(HUD + f'food_full{suffixe}.png', p); png(HUD + f'food_empty{suffixe}.png', m)
        h = p.copy(); h.paste((0, 0, 0, 0), (0, 0, 3, 9)); png(HUD + f'food_half{suffixe}.png', h)      # la moitié droite, comme le jeu

# ---------- expérience : vert tendre, car le nombre du niveau est vert et le pack ne peut pas le changer ----------
def tube(w, plein=None):
    im = vide(w, 5); d = ImageDraw.Draw(im); d.rectangle([1, 0, w - 2, 4], fill=rgb(PRUNE)); d.rectangle([0, 1, w - 1, 3], fill=rgb(PRUNE))
    d.rectangle([1, 1, w - 2, 3], fill=rgb('#4a2838'))
    if plein:
        for x in range(1, w - 1):
            c = mix(*plein, x / w)
            for y, t in ((1, mix(c, '#ffffff', .5)), (2, c), (3, mix(c, PRUNE, .25))): im.putpixel((x, y), rgb(t))
    return im
def experience():
    png(HUD + 'experience_bar_background.png', tube(182)); png(HUD + 'experience_bar_progress.png', tube(182, ('#7cc46a', '#c9ec7e')))
    png(HUD + 'jump_bar_background.png', tube(182)); png(HUD + 'jump_bar_progress.png', tube(182, ('#f0785a', '#ffd45e'))); png(HUD + 'jump_bar_cooldown.png', tube(182, ('#b4565e', '#b4565e')))
    png(HUD + 'locator_bar_background.png', tube(12))              # remplace la barre d'expérience quand d'autres joueurs sont là
    js(HUD + 'locator_bar_background.png.mcmeta', {"gui": {"scaling": {"type": "nine_slice", "width": 12, "height": 5, "border": {"left": 5, "right": 5, "top": 1, "bottom": 1}}}})

# ---------- pétale : le signe ✿ des prix, en blanc et gris pour garder la couleur du texte ----------
PETALE = ["...WW...", "..WWWW..", "WW.WW.WW", "WWWggWWW", ".WWggWW.", "..WWWW..", ".WWW.WWW", ".WW...WW"]
def petale():
    png(NS + 'textures/font/petale.png', grille(PETALE, {'W': '#ffffff', 'g': '#b8a0a8'}))
    js(MC + 'font/default.json', {"providers": [{"type": "bitmap", "file": "nuagine_decor:font/petale.png", "height": 8, "ascent": 7, "chars": ["\u273f"]}]})

# ---------- soleil, lune, nuages du ciel (le noir est invisible : la lumière s'ajoute au ciel) ----------
def rond(coul):
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 255))
    for y in range(32):
        for x in range(32): im.putpixel((x, y), rgb(coul(x - 15.5, y - 15.5, math.hypot(x - 15.5, y - 15.5))))
    return im
def ciel():
    def halo(r, debut, fin, c): t = max(0, 1 - (r - debut) / (fin - debut)); return mix('#000000', c, t * t)
    def soleil(x, y, r):                                                          # disque rond, à peine plus grand que celui du jeu, halo rose
        return '#fffbe8' if r < 3.9 else '#ffe9a8' if r < 4.8 else halo(r, 4.8, 13, '#8a4a50')
    png(MC + 'textures/environment/celestial/sun.png', rond(soleil))
    noms = ['full_moon', 'waning_gibbous', 'third_quarter', 'waning_crescent', 'new_moon', 'waxing_crescent', 'first_quarter', 'waxing_gibbous']
    crateres = ((-1.8, -1.4, 1.2), (1.6, 1.2, 1.5), (-1.2, 2.6, .9))
    for k, n in enumerate(noms):
        def lune(x, y, r):
            if r > 4.8: return '#000000' if k == 4 else halo(r, 4.8, 11, '#3a2c4a')
            bord = math.sqrt(max(0, 23 - y * y)); lim = math.cos(k * math.pi / 4) * bord
            clair = k == 0 or (k != 4 and (x < lim if k < 4 else x > -lim))
            if not clair: return '#1a1628'
            return '#d8c4e2' if any(math.hypot(x - a, y - b) < c for a, b, c in crateres) else '#fff2f6' if x + y < 3 else '#f0dcec'
        png(MC + f'textures/environment/celestial/moon/{n}.png', rond(lune))
    r = random.Random(12); m = np.zeros((256, 256), bool); Y, X = np.mgrid[0:256, 0:256]     # petits paquets arrondis, bords raccordés
    for _ in range(130):
        cx, cy, t = r.randrange(256), r.randrange(256), r.uniform(2.5, 6)
        for _ in range(r.randrange(3, 7)):
            ax, ay, q = cx + r.uniform(-2.2, 2.2) * t, cy + r.uniform(-.8, .8) * t, t * r.uniform(.6, 1.1)
            dx, dy = (X - ax + 128) % 256 - 128, (Y - ay + 128) % 256 - 128; m |= dx * dx + dy * dy < q * q
    im = np.zeros((256, 256, 4), 'uint8'); im[m] = 255; png(MC + 'textures/environment/clouds.png', Image.fromarray(im, 'RGBA'))

# ---------- blocs du thème : même matière et même teinte générale que d'habitude, dessin plus doux ----------
def bruit(g, pal, poids, w=16, h=16):
    r = random.Random(g); im = vide(w, h)
    for y in range(h):
        for x in range(w): im.putpixel((x, y), rgb(r.choices(pal, poids)[0]))
    return im
def blocs():
    B = MC + 'textures/block/'; r = random.Random(5)
    f = bruit(1, ['#e58aae', '#ee9cbc'], [1, 1])                                            # feuilles : petites fleurs sur fond rose, quelques trous
    for _ in range(15): f.putpixel((r.randrange(16), r.randrange(16)), (0, 0, 0, 0))
    for _ in range(9): x, y = r.randrange(16), r.randrange(16); [f.putpixel(((x + a) % 16, (y + b) % 16), rgb('#c9688f')) for a, b in ((0, 0), (1, 0))]
    for x, y in ((6, 3), (6, 4), (13, 5), (4, 8), (11, 10), (12, 10), (5, 14), (14, 14)): f.putpixel((x, y), rgb('#8f9a5a'))     # un peu de vert, comme sur l'arbre d'origine
    for cx, cy in ((3, 3), (11, 2), (7, 7), (14, 9), (2, 11), (9, 13)):
        for a, b, c in ((0, -1, '#ffeaf1'), (-1, 0, '#ffd9e6'), (1, 0, '#ffd9e6'), (0, 1, '#ffc6da'), (0, 0, '#fff0b8')): f.putpixel(((cx + a) % 16, (cy + b) % 16), rgb(c))
    png(B + 'cherry_leaves.png', f); js(B + 'cherry_leaves.png.mcmeta', {"texture": {"mipmap_strategy": "dark_cutout"}})
    p = vide(16, 16)                                                                           # planches : quatre lattes
    for y in range(16):
        l, k = divmod(y, 4); joint = (3, -1, 11, -1)[l]; q = random.Random(40 + y); c = ['#eebdb2', '#e8b2a8', '#e4aba2', '#d8a098'][k]; x = 0
        while x < 16:
            n = q.randrange(3, 8); t = mix(c, '#fff0e8' if q.random() < .5 else '#cf938c', q.choice([0, .15, .3]) if k < 3 else 0)
            for i in range(x, min(16, x + n)): p.putpixel((i, y), rgb(t if i != joint or k == 3 else '#dba199'))
            x += n
    png(B + 'cherry_planks.png', p)
    e = vide(16, 16)                                                                           # écorce : prune, veines verticales et traits clairs du cerisier
    for x in range(16):
        q = random.Random(70 + x); c = ['#4a2c3a', '#573444', '#412632', '#5f3b4b'][q.randrange(4)]
        for y in range(16): e.putpixel((x, y), rgb(mix(c, '#2c1822', .25 if q.random() < .15 else 0)))
    for x, y, n in ((2, 2, 2), (10, 5, 3), (5, 9, 2), (13, 12, 2)):
        for i in range(n): e.putpixel(((x + i) % 16, y), rgb('#674252')); e.putpixel(((x + i) % 16, y + 1), rgb('#3f2632'))
    png(B + 'cherry_log.png', e)
    s = vide(16, 16)                                                                           # bois écorcé : rose uni, veines fines
    for x in range(16):
        q = random.Random(90 + x); c = ['#da949d', '#d7909a', '#dd99a1', '#d38b96'][q.randrange(4)]
        for y in range(16): s.putpixel((x, y), rgb(mix(c, '#ffe0dc' if y % 7 == x % 5 else '#b86f80', .18 if q.random() < .3 else 0)))
    png(B + 'stripped_cherry_log.png', s)
    for n, b in (('cherry_log_top', '#4a2c3a'), ('stripped_cherry_log_top', '#cf8591')):       # cernes
        t = vide(16, 16)
        for y in range(16):
            for x in range(16): a = max(abs(x - 7.5), abs(y - 7.5)); k = int(a + .5); t.putpixel((x, y), rgb(b if k == 8 else ['#e9b3a6', '#d5938f', '#efc0b2'][k // 2 % 3 if k % 2 else 0]))
        png(B + n + '.png', t)
    l = Image.new('RGBA', (16, 16), rgb('#f3f0f4'))                                            # laine blanche : bouclettes rondes comme un nuage
    for cx, cy in ((2, 1), (8, 2), (13, 4), (4, 6), (10, 8), (15, 10), (1, 11), (6, 13), (11, 14)):
        for a in range(-2, 3):
            for b in range(-2, 3):
                if abs(a) + abs(b) < 4: l.putpixel(((cx + a) % 16, (cy + b) % 16), rgb('#ffffff' if a + b < 0 else '#f9f6f9' if a + b < 2 else '#e9e3ec'))
    png(B + 'white_wool.png', l)

# ---------- deux sons doux, calculés (à jouer par les plugins : nuagine_decor:petales et nuagine_decor:reussite) ----------
def son(nom, notes, duree, sous_titre):
    sr = 44100; t = np.arange(int(sr * duree)) / sr; o = np.zeros_like(t)
    for debut, f, v in notes:
        u = np.clip(t - debut, 0, None); on = t >= debut
        for h, a, d in ((1, 1, 5), (2.0, .35, 8), (3.01, .12, 13), (5.4, .05, 22)): o += on * v * a * np.sin(math.tau * f * h * u) * np.exp(-d * u) * np.minimum(1, u / .004)
    k = int(.035 * sr)
    for g in (.25, .12): e = np.zeros_like(o); e[k:] = o[:-k] * g; o = o + e; k = int(k * 2.3)
    o *= np.minimum(1, (duree - t) / .08); o *= .5 / np.abs(o).max(); brut = (o * 32767).astype('<i2').tobytes()
    r = subprocess.run(['ffmpeg', '-v', 'error', '-f', 's16le', '-ar', str(sr), '-ac', '1', '-i', '-', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', '-c:a', 'libvorbis', '-q:a', '3', '-f', 'ogg', '-'], input=brut, capture_output=True, check=True)
    F[NS + f'sounds/{nom}.ogg'] = r.stdout; open(f'{ICI}/sons/{nom}.ogg', 'wb').write(r.stdout)
    return {nom: {"subtitle": f"nuagine_decor.{nom}", "sounds": [f"nuagine_decor:{nom}"]}}, {f"nuagine_decor.{nom}": sous_titre}
def sons():
    S, L = {}, {}
    for a in (('petales', [(0, 1174.7, .8), (.07, 1568, .7)], .7, 'Pétales reçus'), ('reussite', [(0, 587.3, .7), (.11, 740, .7), (.22, 880, .7), (.36, 1174.7, .9)], 1.6, 'Petite réussite')):
        s, l = son(*a); S |= s; L |= l
    js(NS + 'sounds.json', S)
    for g in ('fr_fr', 'en_us'): js(NS + f'lang/{g}.json', L)

for f in (barre, coeurs, faim, experience, petale, ciel, blocs, sons): f()
N = len(F)                                                                                     # la planche ne montre que le décor ; ecrans.png montre les écrans
for n, (d, m) in ecrans.tout().items():                                                         # inventaire, coffres, établi… (1.2.0)
    F[n] = d
    if m: js(n + '.mcmeta', m)
sortie = ICI + '/plugin/src/main/resources/pack.zip'; os.makedirs(os.path.dirname(sortie), exist_ok=True)
with zipfile.ZipFile(sortie, 'w', zipfile.ZIP_DEFLATED) as z:
    for n in sorted(F): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), F[n], zipfile.ZIP_DEFLATED)
print(len(F), 'fichiers,', os.path.getsize(sortie) // 1024, 'Ko')
o = Image.new('RGBA', (1000, 620), rgb('#8ab4e0')); x = y = 8; h = 0
for n in list(F)[:N]:                                                                                    # planche, agrandie 4 fois
    if n.endswith('.png') and 'clouds' not in n:
        i = Image.open(io.BytesIO(F[n])).convert('RGBA'); i = i.resize((i.width * 4, i.height * 4), Image.NEAREST)
        if x + i.width > 992: x = 8; y += h + 8; h = 0
        o.alpha_composite(i, (x, y)); x += i.width + 8; h = max(h, i.height)
o.convert('RGB').crop((0, 0, 1000, y + h + 8)).save(ICI + '/apercu.png', optimize=True)
