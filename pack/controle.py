"""Contrôle du pack complet, assemblé comme le fait Nuagine au démarrage (Pack.java).
    python3 pack/controle.py [--jeu dossier] [--client] [--sortie pack.zip] pack.zip|plugin.jar|dossier ...
--jeu : dossier créé par pack/banc/client.py ; vérifie aussi que les fichiers du jeu remplacés existent en 1.21.11.
--client : charge en plus le pack dans le vrai client (Xvfb), et échoue s'il signale une erreur absente sans le pack.
Code de sortie : 0 = bon, 1 = au moins une erreur.
"""
import argparse, collections, hashlib, io, json, os, re, struct, sys, zipfile
from PIL import Image
Image.MAX_IMAGE_PIXELS = 4096 * 4096
FORMAT = 75; MAX_KO = 5120; MAX_IMAGE_KO = 256; DECOR = 'nuagine_decor'
RESERVE = {'nuagine', 'nuagine_decor', 'nuagine_arbre', 'nuagine_ambiance', 'nuagine_objets', 'nuagine_niveaux', 'nuagine_ameliorations', 'nuagine_metiers', 'nuagine_quetes', 'nuagine_aventure', 'nuagine_cadeau', 'nuagine_reglages',
           'nuagine_evenements', 'nuagine_chat', 'nuagine_tableau', 'nuagine_nuage', 'nuagine_spawn', 'nuagine_equilibre'}
# fichiers du jeu qu'un plugin peut remplacer : à déclarer ici, un seul plugin par fichier, et l'objet ordinaire garde son dessin (vérifié avec --jeu) ; tout le reste d'assets/minecraft/ est au décor
PERMIS = {'nuagine_objets': {f'assets/minecraft/items/{x}.json' for x in 'diamond_pickaxe diamond_axe diamond_hoe fishing_rod amethyst_shard feather nautilus_shell blast_furnace'.split()},
          'nuagine_arbre': {'assets/minecraft/items/cherry_log.json', 'assets/minecraft/items/cherry_leaves.json'},
          'nuagine_metiers': {f'assets/minecraft/items/{x}.json' for x in '''amethyst_cluster bell bow brown_bed carved_pumpkin cherry_sapling cod glowstone goat_horn golden_axe golden_pickaxe hay_block iron_axe iron_pickaxe lantern map
              pufferfish soul_lantern spectral_arrow tropical_fish_bucket wheat'''.split()}}
LIMITE = re.compile(r'[a-z0-9_.-]+(/[a-z0-9_.-]+)*')
erreurs, avis = [], []
def ko(*a): erreurs.append(' '.join(map(str, a)))
def attention(*a): avis.append(' '.join(map(str, a)))
def cle(v, dossier, ext, defaut='minecraft'):
    e, _, n = v.rpartition(':'); return f'assets/{e or defaut}/{dossier}/{n}{ext}'
def unique(paires):
    d = {}
    for k, v in paires:
        if k in d: raise ValueError(f'clé « {k} » écrite deux fois')
        d[k] = v
    return d

def lire(chemin):
    """Contenu du pack d'un plugin : zip, jar contenant pack.zip, ou dossier contenant assets/."""
    if os.path.isdir(chemin): return {os.path.relpath(os.path.join(d, x), chemin).replace(os.sep, '/'): open(os.path.join(d, x), 'rb').read() for d, _, l in os.walk(chemin) for x in l}
    z = zipfile.ZipFile(chemin)
    if chemin.endswith('.jar'):
        if 'pack.zip' not in z.namelist(): return None
        z = zipfile.ZipFile(io.BytesIO(z.read('pack.zip')))
    n = [i.filename for i in z.infolist() if not i.is_dir()]
    for x, k in collections.Counter(n).items():
        if k > 1: ko(chemin, ': fichier présent', k, 'fois :', x)
    return {x: z.read(x) for x in n}
def sources(args):
    for a in args:
        if os.path.isdir(a + '/assets'): yield a             # pack non compressé
        elif os.path.isdir(a):
            for d, sous, f in os.walk(a):
                sous[:] = [s for s in sous if s not in ('.git', 'build', 'node_modules', '.gradle')]
                if 'pack.zip' in f and d.replace(os.sep, '/').endswith('src/main/resources'): yield os.path.join(d, 'pack.zip')
        else: yield a
def assembler(chemins):
    packs = [(c, f) for c in chemins if (f := lire(c)) is not None]
    base = [p for p in packs if 'pack.mcmeta' in p[1]]
    if len(base) != 1: ko('il faut un seul pack avec pack.mcmeta (celui de Nuagine), trouvé :', len(base))
    tout, venu = {}, {}
    for c, f in base[:1] + sorted(p for p in packs if p not in base[:1]):
        noms = {n.split('/')[1] for n in f if n.startswith('assets/') and n.count('/') > 1}
        for e in noms - RESERVE - {'minecraft'}: ko(c, ": espace de noms non réservé dans pack/README.md :", e)
        permis = set().union(*(PERMIS.get(e, ()) for e in noms))
        for n in f:
            if n.startswith('assets/minecraft/') and DECOR not in noms and n not in permis: ko(c, ': seul le décor (pack/) remplace des fichiers du jeu :', n)
        for e, l in PERMIS.items():
            if DECOR in noms and l & f.keys(): ko(c, ': fichiers réservés à', e, ':', *sorted(l & f.keys()))
        for n, b in f.items():
            if (c, f) != base[0] if base else True:
                if not n.startswith('assets/'): attention(c, ': ignoré par Nuagine :', n); continue
            if n in tout: ko('conflit :', n, 'fourni par', venu[n], 'et', c); continue
            tout[n] = b; venu[n] = c
    return tout, venu

def ordinaire(x):
    """Le dessin d'un objet du jeu qui ne porte aucune marque de Nuagine (custom_model_data)."""
    if isinstance(x, list): return [ordinaire(v) for v in x]
    if not isinstance(x, dict): return x
    if x.get('property', '').removeprefix('minecraft:') == 'custom_model_data': return ordinaire(x.get('fallback') or x.get('on_false'))
    return {k: ordinaire(v) for k, v in x.items()}

def controler(F, jeu=None):
    J, vu = {}, set(); jn = set(jeu.namelist()) if jeu else None
    def existe(n): return n in F or (jn is None and n.startswith('assets/minecraft/')) or (jn is not None and n in jn)
    def besoin(n, qui):
        vu.add(n)
        if not existe(n): ko(qui, ': fichier manquant :', n)
    for n, b in F.items():
        if n not in ('pack.mcmeta', 'pack.png') and not (n.startswith('assets/') and LIMITE.fullmatch(n)): ko('nom refusé par le jeu (minuscules, chiffres, _ - . seulement) :', n)
        if n.endswith(('.json', '.mcmeta')):
            try: J[n] = json.loads(b.decode('utf-8'), object_pairs_hook=unique)
            except ValueError as e: ko('JSON illisible :', n, ':', e)
        elif n.endswith('.png'):
            try: im = Image.open(io.BytesIO(b)); im.load()
            except Exception as e: ko('image illisible :', n, ':', e); continue
            if im.format != 'PNG': ko('pas un vrai PNG :', n)
            if len(b) > MAX_IMAGE_KO * 1024: attention('image lourde :', n, len(b) // 1024, 'Ko')
            if re.search(r'/textures/(item|block)/', n):
                anime = n + '.mcmeta' in F and b'"animation"' in F[n + '.mcmeta']
                if im.width != im.height and not anime: ko('texture non carrée sans animation :', n, im.size)
                if im.width % 16: attention('texture dont la taille n’est pas un multiple de 16 :', n, im.size)
                if im.width > 64: attention('texture de plus de 64 points :', n, im.size)
        elif n.endswith('.ogg'):
            if b[:4] != b'OggS' or b'\x01vorbis' not in b[:64]: ko('son qui n’est pas en Ogg Vorbis :', n)
        else: ko('type de fichier inconnu :', n)
        if jn is not None and n.startswith('assets/minecraft/') and n not in jn: ko('ce fichier n’existe pas dans le jeu, le remplacer ne fait rien :', n)
        if jn is not None and n.startswith('assets/minecraft/') and n.endswith('.png') and n + '.mcmeta' in jn and n + '.mcmeta' not in F: ko('réglages du jeu perdus, ajouter', n + '.mcmeta')
        if n.endswith('.png.mcmeta') and n[:-7] not in F: ko('réglages sans image :', n)
    m = J.get('pack.mcmeta', {}).get('pack', {})
    if not (m.get('min_format', 9999) <= FORMAT <= m.get('max_format', 0)): ko('pack.mcmeta : le format', FORMAT, '(Minecraft 1.21.11) n’est pas accepté')
    if m.get('min_format', 0) < 65: ko('pack.mcmeta : min_format sous 65, le jeu exige alors aussi supported_formats')
    for n, o in J.items():
        p = n.split('/'); dossier = p[2] if len(p) > 3 else ''
        if dossier == 'font': police(n, o, F, besoin)
        elif dossier == 'models':
            if 'parent' in o and not re.search(r'(^|:)builtin/', o['parent']): besoin(cle(o['parent'], 'models', '.json'), n)
            for t in o.get('textures', {}).values():
                t = t.get('sprite', '') if isinstance(t, dict) else t
                if t and not t.startswith('#'): besoin(cle(t, 'textures', '.png'), n)
        elif dossier == 'items':
            def visiter(x):
                if isinstance(x, dict):
                    if x.get('type', '').removeprefix('minecraft:') == 'model' and isinstance(x.get('model'), str): besoin(cle(x['model'], 'models', '.json'), n)
                    for v in x.values(): visiter(v)
                elif isinstance(x, list): [visiter(v) for v in x]
            if 'model' not in o: ko(n, ': il manque « model »')
            if jn is not None and n.startswith('assets/minecraft/') and n in jn and ordinaire(o) != json.loads(jeu.read(n)): ko(n, ': l’objet ordinaire change d’apparence, garder le modèle du jeu en « fallback »')
            visiter(o)
        elif dossier == 'blockstates':
            for v in re.findall(r'"model"\s*:\s*"([^"]+)"', F[n].decode()): besoin(cle(v, 'models', '.json'), n)
        elif len(p) == 3 and p[2] == 'sounds.json':
            if p[1] == 'minecraft': ko('sounds.json du jeu remplacé : garder les sons du jeu')
            for s, v in o.items():
                for x in v.get('sounds', []):
                    x = x if isinstance(x, str) else x['name'] if x.get('type') != 'event' else None
                    if x: besoin(cle(x, 'sounds', '.ogg'), f'{n} ({s})')
        elif n.endswith('.png.mcmeta') and n[:-7] in F:
            s = o.get('gui', {}).get('scaling', {})
            if s.get('type') == 'nine_slice':
                b = s['border']; g, d, h, bas = (b,) * 4 if isinstance(b, int) else (b['left'], b['right'], b['top'], b['bottom'])
                if g + d >= s['width'] or h + bas >= s['height']: ko(n, ': bords plus grands que l’image')
    copies = collections.defaultdict(list)
    for n, b in F.items():
        if n.endswith(('.png', '.ogg')):
            copies[hashlib.sha1(b).hexdigest()].append(n)
            if n not in vu and n.split('/')[1:2] != ['minecraft'] and n != 'pack.png' and '/gui/sprites/' not in n: attention('jamais utilisé :', n)
    perdu = sum(len(F[c[0]]) * (len(c) - 1) for c in copies.values())
    if perdu > 100 * 1024: attention('images identiques en double :', perdu // 1024, 'Ko qui pourraient être partagés')

def police(n, o, F, besoin):
    pris = {}
    for k, p in enumerate(o.get('providers', [])):
        if p['type'] == 'space': c = list(p['advances'])
        elif p['type'] == 'bitmap':
            f = cle(p['file'], 'textures', ''); besoin(f, n); c = [x for l in p['chars'] for x in l if x != '\0']
            if p.get('ascent', 0) > p.get('height', 8): ko(n, ': ascent plus grand que height, le jeu refuse la police')
            if len({len(l) for l in p['chars']}) != 1: ko(n, ': lignes de caractères de longueurs différentes')
            elif f in F:
                im = Image.open(io.BytesIO(F[f])); w, h = im.width // len(p['chars'][0]), im.height // len(p['chars'])
                if max(w, h) > 256: ko(n, ': caractère de plus de 256 points :', f, (w, h))
        else: c = []
        for x in c:
            if x in pris: ko(n, ': caractère', f'U+{ord(x):04X}', 'défini deux fois')
            pris[x] = k
            if n.startswith('assets/minecraft/') and x != '\u273f': ko(n, ': la police du jeu ne reçoit que ✿, trouvé', f'U+{ord(x):04X}')
            elif not n.startswith('assets/minecraft/') and not 0xE000 <= ord(x) <= 0xF8FF: ko(n, ': caractère hors de la zone privée E000-F8FF :', f'U+{ord(x):04X}')

if __name__ == '__main__':
    a = argparse.ArgumentParser(); a.add_argument('packs', nargs='+'); a.add_argument('--jeu'); a.add_argument('--client', action='store_true'); a.add_argument('--sortie'); a = a.parse_args()
    F, venu = assembler(list(sources(a.packs))); controler(F, zipfile.ZipFile(a.jeu + '/client.jar') if a.jeu else None)
    o = io.BytesIO()
    with zipfile.ZipFile(o, 'w', zipfile.ZIP_DEFLATED) as z:
        for n in sorted(F): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), F[n], zipfile.ZIP_DEFLATED)
    o = o.getvalue(); par = collections.Counter(); nb = collections.Counter()
    for i in zipfile.ZipFile(io.BytesIO(o)).infolist(): par[venu[i.filename]] += i.compress_size; nb[venu[i.filename]] += 1
    for c, t in par.most_common(): print(f'{t // 1024:6} Ko {nb[c]:5} fichiers  {c}')
    print(f'{len(o) // 1024:6} Ko {len(F):5} fichiers  pack complet')
    if len(o) > MAX_KO * 1024: ko('pack trop lourd :', len(o) // 1024, 'Ko, limite', MAX_KO)
    s = a.sortie
    if a.client and not s: import tempfile; s = tempfile.mkdtemp() + '/pack.zip'
    if s: open(s, 'wb').write(o)
    if a.client:
        if not a.jeu: sys.exit('--client demande --jeu')
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'banc')); import jeu
        nouvelles = jeu.comparer(a.jeu, s); [ko('client :', x) for x in nouvelles]
        if not nouvelles: print('Vrai client 1.21.11 : pack chargé, aucune erreur de plus que sans pack.')
    for x in avis: print('À voir :', x)
    for x in erreurs: print('ERREUR :', x)
    print('Bon.' if not erreurs else f'{len(erreurs)} erreur(s).'); sys.exit(bool(erreurs))
