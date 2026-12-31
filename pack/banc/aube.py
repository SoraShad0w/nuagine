"""Aube rose : preuve que rien n'est écrit dans le monde, et photos. Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
    python3 pack/banc/aube.py <jeu> <dossier serveur avec plugins/ et un monde des îles> <dossier des photos> <avant|apres> [--photos | --meteo]
avant : NuagineDecor présent mais « aube: false » ; apres : « aube: true ». --meteo : mêmes photos sous la pluie et l'orage.
"""
import os, re, subprocess, sys, time
import jeu
J, SRV, OUT, MODE = os.path.abspath(sys.argv[1]), os.path.abspath(sys.argv[2]), os.path.abspath(sys.argv[3]), sys.argv[4]; os.makedirs(OUT, exist_ok=True)
os.makedirs(SRV + '/plugins/NuagineDecor', exist_ok=True); open(SRV + '/plugins/NuagineDecor/config.yml', 'w').write(f'aube: {"true" if MODE == "apres" else "false"}\n')
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25597\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=6\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\n')
s = subprocess.Popen(['java', '-Xmx2G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); c = None
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=40):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log', errors='replace').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
X = {**os.environ, 'DISPLAY': ':92'}
try:
    attendre(r'Done \('); print(*[l for l in open(SRV + '/srv.log', errors='replace') if re.search('Decor|[Aa]ube|datapack', l)], sep='')
    if '--photos' in sys.argv or '--meteo' in sys.argv:
        c = jeu.lancer(J, f'{SRV}/client0', None, 92, ['--quickPlayMultiplayer', '127.0.0.1:25597'], nom='Accepte', numero=5); time.sleep(1)
        for _ in range(30):
            if 'Connecting to' in jeu.journal(f'{SRV}/client0'): break
            time.sleep(.5)
        time.sleep(4); subprocess.run(['xdotool', 'mousemove', '408', '473', 'sleep', '0.3', 'click', '1'], env=X); attendre('Accepte.* logged in with entity id'); dire('gamemode spectator Accepte'); time.sleep(9); subprocess.run(['xdotool', 'key', 'F1'], env=X)
        VUES = [('lever', 23200, '0.5 112 52.5 -90 -2'), ('matin', 200, '0.5 112 52.5 -90 -6'), ('midi', 6000, '0.5 103 14.5 180 0'), ('coucher', 12600, '0.5 112 52.5 90 -4'), ('ouest-aube', 23200, '0.5 103 14.5 180 0'), ('nuit', 18000, '0.5 103 14.5 180 0')]
        for ciel in (('rain', 'thunder') if '--meteo' in sys.argv else ('',)):
            if ciel: dire('gamerule advance_weather false', f'execute in minecraft:nuagine_iles run weather {ciel} 1d'); time.sleep(6)       # la pluie s'installe en 5 s
            for nom, t, pos in (VUES[0], VUES[2], VUES[5]) if ciel else VUES:
                dire(f'execute in minecraft:nuagine_iles run time set {t}', f'time set {t}', f'execute as Accepte at @s run tp @s {pos}'); time.sleep(3.2); subprocess.run(['import', '-display', ':92', '-window', 'root', f'{OUT}/{ciel}{nom}-{MODE}.png'])
        print([l[:200] for l in jeu.problemes(jeu.journal(f'{SRV}/client0')) if 'authlib' not in l and 'player info' not in l])
finally:
    if c: c[1].kill(); c[1].wait(); c[0].terminate()
    dire('stop'); s.wait(30)
