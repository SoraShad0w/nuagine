"""Les objets ordinaires gardent-ils leur dessin ? Même coffre vu avec les packs et sans aucun pack, comparé point par point dans le vrai client.
    python3 pack/banc/objets_ordinaires.py <jeu> <dossier avec paper.jar> <dossier des photos> <pack.zip des plugins>...
Deux coffres : objets ordinaires, puis les mêmes marqués (trophées, outils). Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import json, os, re, shutil, subprocess, sys, time, zipfile
from PIL import Image, ImageChops
import jeu
J, SRV, OUT = map(os.path.abspath, sys.argv[1:4]); os.makedirs(OUT, exist_ok=True); ICI = os.path.dirname(os.path.abspath(__file__)); L, F, I = [], {'pack.mcmeta': b'{"pack":{"description":"essai","min_format":75,"max_format":75}}'}, {}
def marques(x):
    if isinstance(x, list): return [m for v in x for m in marques(v)]
    if not isinstance(x, dict): return []
    m = [c['when'] for c in x.get('cases', [])] if x.get('property', '').removeprefix('minecraft:') == 'custom_model_data' else []
    return [v for w in m for v in (w if isinstance(w, list) else [w])] + [w for v in x.values() for w in marques(v)]
for p in sys.argv[4:]:
    z = zipfile.ZipFile(p)
    for n in z.namelist():
        if n.endswith('/') or n == 'pack.mcmeta': continue
        F[n] = z.read(n)
        if n.startswith('assets/minecraft/items/'): I[n[23:-5]] = marques(json.loads(z.read(n)))
O = sorted(I); print(len(O), 'objets du jeu concernés'); assert len(O) <= 54
with zipfile.ZipFile(SRV + '/objets.zip', 'w') as z: [z.writestr(n, b) for n, b in F.items()]
shutil.rmtree(SRV + '/ecran/playerdata', ignore_errors=True)
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25594\nlevel-name=ecran\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\n')
s = subprocess.Popen(['java', '-Xmx1G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True)
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=60):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
def tous(*a): [p.wait() for p in [subprocess.Popen(['xdotool', *map(str, a)], env={**os.environ, 'DISPLAY': f':{80 + k}'}) for k in (0, 1)]]
def photo(n): time.sleep(1.2); [p.wait() for p in [subprocess.Popen(['import', '-display', f':{80 + k}', '-window', 'root', f'{OUT}/{n}-{v}.png']) for k, v in ((0, 'avec'), (1, 'sans'))]]
def cases(n, v): im = Image.open(f'{OUT}/{n}-{v}.png').convert('RGB'); g, h = (427 - 176) // 2, (240 - 222) // 2; return [im.crop(((g + 8 + 18 * (i % 9)) * 3, (h + 18 + 18 * (i // 9)) * 3, (g + 24 + 18 * (i % 9)) * 3, (h + 34 + 18 * (i // 9)) * 3)) for i in range(len(O))]
def pareil(a, b): return [o for o, x, y in zip(O, a, b) if ImageChops.difference(x, y).getbbox() is None]
try:
    attendre(r'Done \('); dire('difficulty peaceful', 'forceload add -32 -32 48 32'); time.sleep(3); dire('gamerule show_advancement_messages false', 'gamerule advance_time false', 'time set 6000', 'fill -12 99 -8 24 99 8 stone', 'fill -12 100 -8 24 105 8 air')
    for k in (0, 1): L.append(jeu.lancer(J, f'{SRV}/client-obj{k}', SRV + '/objets.zip' if k == 0 else None, 80 + k, ['--quickPlayMultiplayer', '127.0.0.1:25594'], nom=f'Photo{k}', numero=k + 1, options=['guiScale:3', 'renderDistance:2']))
    for k in (0, 1): attendre(f'Photo{k} joined the game')
    dire('gamemode adventure @a', 'clear @a'); time.sleep(12)
    for n, m in (('ordinaires', False), ('marques', True)):
        for k in (0, 1):
            x = k * 9; dire(f'tp Photo{k} {x}.5 100 0.5 0 15', f'fill {x} 101 2 {x + 1} 101 2 air', f'setblock {x} 101 2 chest[facing=north,type=left]', f'setblock {x + 1} 101 2 chest[facing=north,type=right]')
            for i, o in enumerate(O):
                c = f'[custom_model_data={{strings:["{I[o][0]}"]}}]' if m and I[o] else ''
                dire(f'item replace block {x + (i < 27)} 101 2 container.{i % 27} with {o}{c}')
        time.sleep(1.5); tous('click', 3); time.sleep(1); tous('mousemove', 20, 700); photo(n); tous('key', 'Escape'); time.sleep(.5)
finally:
    for e, c in L: c.kill(); c.wait(); e.terminate()
    dire('stop'); s.wait(40)
a, b, c, d = (cases(n, v) for n, v in (('ordinaires', 'avec'), ('ordinaires', 'sans'), ('marques', 'avec'), ('marques', 'sans')))
vides = [o for o, x in zip(O, b) if len(x.getcolors(9999) or [0] * 9) < 3]
r = {'ordinaires, avec le pack = sans pack': pareil(a, b), 'marqués, sans pack = objet ordinaire': pareil(d, b)}; ko = bool(vides)
print('cases vides :', vides or 'aucune')
for t, l in r.items(): print(f'{t} : {len(l)} sur {len(O)}', [o for o in O if o not in l] or ''); ko |= len(l) != len(O)
l = pareil(c, a); print('marqués, avec le pack : dessin spécial pour', len(O) - len(l), 'sur', len(O), l or ''); sys.exit(ko)
