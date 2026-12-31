"""Vérifie que controle.py trouve bien les défauts : chaque pack abîmé exprès doit être refusé. python3 pack/essais.py"""
import io, json, os, subprocess, sys, tempfile, zipfile
from concurrent.futures import ThreadPoolExecutor
from PIL import Image
ICI = os.path.dirname(os.path.abspath(__file__))
def image(w=16, h=16): b = io.BytesIO(); Image.new('RGBA', (w, h), '#ff9fc0').save(b, 'PNG'); return b.getvalue()
def j(o): return json.dumps(o).encode()
N = 'assets/nuagine/'; D = 'assets/nuagine_decor/'
BON = {'pack.mcmeta': j({"pack": {"description": "", "min_format": 75, "max_format": 999}}), N + 'items/a.json': j({"model": {"type": "minecraft:model", "model": "nuagine:item/a"}}),
       N + 'models/item/a.json': j({"parent": "minecraft:item/generated", "textures": {"layer0": "nuagine:item/a"}}), N + 'textures/item/a.png': image(),
       N + 'font/m.json': j({"providers": [{"type": "bitmap", "file": "nuagine:font/x.png", "ascent": 7, "chars": ["\ue100"]}]}), N + 'textures/font/x.png': image(8, 8)}
def police(**k): return {N + 'font/m.json': j({"providers": [{"type": "bitmap", "file": "nuagine:font/x.png", "ascent": 7, "chars": ["\ue100"], **k}]})}
PLUME = 'assets/minecraft/items/feather.json'; NORMAL = {"type": "minecraft:model", "model": "minecraft:item/feather"}
def plume(reste, **k): return {PLUME: j({"model": {"type": "minecraft:select", "property": "minecraft:custom_model_data", "cases": [{"when": "nuagine:x", "model": {"type": "minecraft:model", "model": "minecraft:item/stick"}}], **({"fallback": reste} if reste else {})}, **k}), 'assets/nuagine_objets/lang/fr_fr.json': b'{}'}
CAS = {  # nom : (fichiers changés, second pack, morceau du message attendu ; None = doit passer)
 'bon': ({}, None, None), 'json': ({N + 'items/a.json': b'{"model":'}, None, 'JSON illisible'), 'clé double': ({N + 'items/a.json': b'{"model":{},"model":{}}'}, None, 'deux fois'),
 'texture absente': ({N + 'textures/item/a.png': None}, None, 'fichier manquant'), 'modèle absent': ({N + 'models/item/a.json': None}, None, 'fichier manquant'), 'image abîmée': ({N + 'textures/item/a.png': b'rien'}, None, 'image illisible'),
 'majuscule': ({N + 'textures/item/A.png': image()}, None, 'nom refusé'), 'format': ({'pack.mcmeta': j({"pack": {"description": "", "min_format": 80, "max_format": 90}})}, None, 'format'),
 'ascent': (police(ascent=20), None, 'ascent'), 'caractère double': (police(chars=["\ue100\ue100"]), None, 'défini deux fois'), 'caractère normal': (police(chars=["a"]), None, 'zone privée'), 'caractère trop grand': ({N + 'textures/font/x.png': image(300, 40)}, None, '256 points'),
 'espace inconnu': ({'assets/autre/textures/item/a.png': image()}, None, 'non réservé'), 'jeu remplacé': ({'assets/minecraft/textures/block/stone.png': image()}, None, 'seul le décor'),
 'objets permis': ({}, {'assets/minecraft/items/feather.json': j({"model": {"type": "minecraft:model", "model": "minecraft:item/feather"}}), 'assets/nuagine_objets/lang/fr_fr.json': b'{}'}, None),
 'objets de trop': ({}, {'assets/minecraft/items/stone.json': j({"model": {"type": "minecraft:empty"}}), 'assets/nuagine_objets/lang/fr_fr.json': b'{}'}, 'seul le décor'),
 'métiers permis': ({}, {'assets/minecraft/items/bell.json': j({"model": {"type": "minecraft:model", "model": "minecraft:item/bell"}}), 'assets/nuagine_metiers/lang/fr_fr.json': b'{}'}, None),
 'ordinaire gardé': ({}, plume(NORMAL), None), 'ordinaire changé': ({}, plume({"type": "minecraft:model", "model": "minecraft:item/stick"}), 'change d’apparence'), 'ordinaire oublié': ({}, plume(None), 'change d’apparence'),
 'arbre permis': ({}, {'assets/minecraft/items/cherry_log.json': j({"model": {"type": "minecraft:model", "model": "minecraft:block/cherry_log"}}), 'assets/nuagine_arbre/lang/fr_fr.json': b'{}'}, None), 'arbre pris par un autre': ({}, {'assets/minecraft/items/cherry_log.json': j({"model": {"type": "minecraft:model", "model": "minecraft:block/cherry_log"}}), 'assets/nuagine_objets/lang/fr_fr.json': b'{}'}, 'seul le décor'),
 'conflit': ({}, {N + 'textures/item/a.png': image()}, 'conflit'), 'son absent': ({}, {D + 'sounds.json': j({"x": {"sounds": ["nuagine_decor:x"]}})}, 'fichier manquant'), 'faux son': ({}, {D + 'sounds/x.ogg': b'RIFF'}, 'Ogg Vorbis'),
}
def essai(c):
    nom, (change, second, attendu) = c
    with tempfile.TemporaryDirectory() as t:
        for k, f in enumerate(({n: b for n, b in {**BON, **change}.items() if b is not None}, second)):
            if f is None: continue
            with zipfile.ZipFile(f'{t}/{k}.zip', 'w') as z: [z.writestr(n, b) for n, b in f.items()]
        packs = sorted(f'{t}/{x}' for x in os.listdir(t))
        if nom.startswith('ordinaire'):                                                       # un faux jeu, qui ne connaît que la plume
            with zipfile.ZipFile(t + '/client.jar', 'w') as z: z.writestr(PLUME, j({"model": NORMAL})); [z.writestr(f'assets/minecraft/models/item/{x}.json', b'{}') for x in ('feather', 'stick', 'generated')]
            packs += ['--jeu', t]
        r = subprocess.run([sys.executable, ICI + '/controle.py', *packs], capture_output=True, text=True)
        err = [l for l in r.stdout.splitlines() if l.startswith('ERREUR')]
        ok = r.returncode == 0 if attendu is None else r.returncode == 1 and any(attendu in l for l in err)
        return nom, ok, '' if ok else r.stdout[-300:] + r.stderr[-300:]
with ThreadPoolExecutor(4) as ex: R = list(ex.map(essai, CAS.items()))
for n, ok, d in R: print('ok ' if ok else 'KO ', n, d)
sys.exit(not all(r[1] for r in R))
