"""Boutons, curseurs et champs de texte dans le vrai client : menu Échap, options, écran de mort. Échelles 2 et 3 en même temps.
    python3 pack/banc/boutons.py <jeu> <dossier avec paper.jar> <pack.zip> <dossier des photos>
Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import os, re, shutil, subprocess, sys, time, zipfile
import jeu
J, SRV, PACK, OUT = map(os.path.abspath, sys.argv[1:5]); os.makedirs(OUT, exist_ok=True)
shutil.copy(PACK, SRV + '/essai.zip'); PACK = SRV + '/essai.zip'
with zipfile.ZipFile(PACK, 'a') as z:
    if 'pack.mcmeta' not in z.namelist(): z.writestr('pack.mcmeta', '{"pack":{"description":"essai","min_format":75,"max_format":75}}')
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25594\nlevel-name=ecran\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\n')
shutil.rmtree(SRV + '/ecran/playerdata', ignore_errors=True)                                           # sinon le joueur revient mort de l'essai précédent
s = subprocess.Popen(['java', '-Xmx1G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); C = []; L = []
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=60):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
def tous(*a): [p.wait() for p in [subprocess.Popen(['xdotool', *map(str, a)], env={**os.environ, 'DISPLAY': f':{c[1]}'}) for c in C]]
def touches(*k):
    for a in k: tous('key', a); time.sleep(.15)
def photo(n): time.sleep(.6); [p.wait() for p in [subprocess.Popen(['import', '-display', f':{c[1]}', '-window', 'root', f'{OUT}/{n}-{c[0]}.png']) for c in C]]
try:
    attendre(r'Done \('); dire('difficulty peaceful', 'gamerule show_advancement_messages false', 'gamerule show_death_messages true', 'gamerule immediate_respawn false', 'time set 6000')
    for k, e in enumerate((2, 3)): L.append(jeu.lancer(J, f'{SRV}/client-inv{k}', PACK, 80 + k, ['--quickPlayMultiplayer', '127.0.0.1:25594'], nom=f'Photo{k}', numero=k + 1, options=[f'guiScale:{e}', 'renderDistance:2'])); C.append((e, 80 + k))
    for k in (0, 1): attendre(f'Photo{k} joined the game')
    dire('gamemode survival @a'); time.sleep(12); tous('mousemove', 5, 700)
    touches('Escape'); photo('pause'); touches('Tab', 'Tab'); photo('pause-survol')
    touches('Tab', 'Tab', 'Tab', 'Tab', 'Return'); photo('options')                     # Options
    # chaque page : autant de Tab que son rang, Entrée, photo, Échap
    for rang, n in ((2, 'peau'), (3, 'sons'), (4, 'video'), (5, 'controles'), (6, 'langue'), (7, 'tchat'), (8, 'packs'), (9, 'accessibilite')):
        touches(*['Tab'] * rang, 'Return'); time.sleep(.5); photo('p-' + n); touches('Tab', 'Tab') if n != 'controles' else touches('Tab', 'Return'); photo('p-' + n + '-survol')
        if n == 'controles': touches('Escape')                                           # de la liste des touches aux contrôles
        for _ in range(3): touches('Escape'); time.sleep(.3)                             # page, options, menu Échap : de retour en jeu
        touches('Escape'); time.sleep(.4); touches(*['Tab'] * 6, 'Return'); time.sleep(.5)
    touches('Escape', 'Escape'); time.sleep(.3)
    dire('kill @a'); time.sleep(.35); [p.wait() for p in [subprocess.Popen(['import', '-display', f':{c[1]}', '-window', 'root', f'{OUT}/mort-debut-{c[0]}.png']) for c in C]]; time.sleep(2); photo('mort'); touches('Tab'); photo('mort-survol')
finally:
    for e, c in L: c.kill(); c.wait(); e.terminate()
    dire('stop'); s.wait(40)
