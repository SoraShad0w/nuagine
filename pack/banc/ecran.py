"""Écran du jeu aux échelles 2 et 4, et cœurs spéciaux, dans le vrai client.
    python3 pack/banc/ecran.py <jeu> <dossier avec paper.jar> <pack.zip> <dossier des photos>
Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import os, re, subprocess, sys, time
import jeu
J, SRV, PACK, OUT = map(os.path.abspath, sys.argv[1:5]); os.makedirs(OUT, exist_ok=True)
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25595\nlevel-name=ecran\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=4\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\nallow-flight=true\n')
s = subprocess.Popen(['java', '-Xmx2G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); clients = []
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=40):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
E = ((2, (1280, 720)), (4, (1920, 1080)))
def photo(nom, t=1.5):
    time.sleep(t)
    for k, (e, _) in enumerate(E): subprocess.run(['import', '-display', f':{97 + k}', '-window', 'root', f'{OUT}/{nom}-{e}.png'])
try:
    attendre(r'Done \('); dire('gamerule advance_time false', 'gamerule spawn_mobs false', 'gamerule natural_health_regeneration false', 'gamerule show_advancement_messages false', 'difficulty easy', 'time set 6000', 'forceload add -16 -16 16 16', 'fill -8 100 -8 8 100 8 grass_block')
    for k, (e, t) in enumerate(E): clients.append(jeu.lancer(J, f'{SRV}/client-ecran{e}', PACK, 97 + k, ['--quickPlayMultiplayer', '127.0.0.1:25595'], t, nom=f'Echelle{e}', numero=7 + k, options=[f'guiScale:{e}', 'renderDistance:4']))
    for e, _ in E: attendre(f'Echelle{e} joined the game')
    dire('gamemode creative @a', 'tp Echelle2 -3.5 101 0.5 0 40', 'tp Echelle4 4.5 101 0.5 0 40'); time.sleep(2)
    dire('gamemode survival @a', 'xp set @a 7 levels', 'xp set @a 9 points', 'item replace entity @a hotbar.0 with bread 12', 'item replace entity @a hotbar.4 with cherry_leaves 64', 'item replace entity @a weapon.offhand with torch 3', 'damage Echelle2 5', 'damage Echelle4 5'); photo('normal', 12)      # assez long pour les messages d'arrivée ; à deux, la barre des joueurs proches remplace l'expérience
    dire('gamerule locator_bar false', 'effect give @a absorption 60 1 true', 'effect give @a hunger 60 0 true'); photo('absorption-faim')
    dire('effect clear @a', 'effect give @a poison 60 0 true'); photo('poison')
    dire('effect clear @a', 'effect give @a wither 60 0 true'); photo('wither')
    dire('effect clear @a', 'effect give @a instant_health 1 1 true', 'setblock -4 101 0 powder_snow', 'setblock 4 101 0 powder_snow', 'setblock -4 102 0 powder_snow', 'setblock 4 102 0 powder_snow'); photo('gel', 9)
    dire('fill -4 101 0 4 102 0 air', *[f'summon horse {x} 101 3.5 {{Tame:1b,equipment:{{saddle:{{id:"minecraft:saddle",count:1}}}},Tags:["{n}"]}}' for x, n in ((-3.5, 'a'), (4.5, 'b'))], 'ride Echelle2 mount @e[tag=a,limit=1]', 'ride Echelle4 mount @e[tag=b,limit=1]'); time.sleep(1)
    P = [subprocess.Popen(['xdotool', 'keydown', 'space', 'sleep', '0.6', 'keyup', 'space'], env={**os.environ, 'DISPLAY': f':{97 + k}'}) for k in (0, 1)]; time.sleep(.4); photo('cheval', 0); [p.wait() for p in P]
finally:
    for e, c in clients: c.kill(); c.wait(); e.terminate()
    dire('stop'); s.wait(30)
