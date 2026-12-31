"""Photos avant / après dans le vrai client : deux joueurs, un sans pack et un avec, devant deux copies de la même scène.
    python3 pack/banc/scene.py <jeu> <dossier avec paper.jar> <pack.zip> <dossier des photos>
Démarre un Paper local en acceptant l'EULA de Minecraft, comme outils/tests/serveur.sh. Les photos contiennent des images de Mojang : jamais dans le dépôt.
"""
import os, re, subprocess, sys, time
import jeu
J, SRV, PACK, OUT = map(os.path.abspath, sys.argv[1:5]); os.makedirs(OUT, exist_ok=True)
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25598\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=6\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\nallow-flight=true\n')
s = subprocess.Popen(['java', '-Xmx2G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True)
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=40):
    for _ in range(n * 2):
        if any(c.poll() is not None for _, c in clients): break
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
clients = []
try:
    attendre(r'Done \(')
    dire('gamerule advance_time false', 'gamerule advance_weather false', 'gamerule spawn_mobs false', 'gamerule locator_bar false', 'gamerule send_command_feedback false', 'gamerule natural_health_regeneration false', 'difficulty easy', 'time set 6000')
    for k, (n, p) in enumerate((('Avant', None), ('Apres', PACK))):
        clients.append(jeu.lancer(J, f'{SRV}/client{k}', p, 90 + k, ['--quickPlayMultiplayer', '127.0.0.1:25598'], nom=n, numero=k, options=['cloudStatus:true', 'fov:0.0', 'bobView:false']))
    X = {'Avant': 0, 'Apres': 1008}
    for n in X: attendre(n + ' joined the game')
    dire(*[f'forceload add {x - 16} -16 {x + 16} 24' for x in X.values()], 'gamerule immediate_respawn true', 'gamerule show_advancement_messages false'); time.sleep(3)
    B = [('fill', -9, 98, -6, 9, 98, 16, 'dirt'), ('fill', -9, 99, -6, 9, 99, 16, 'grass_block'), ('fill', -8, 100, 9, -4, 103, 9, 'cherry_planks'), ('fill', -8, 100, 8, -8, 103, 8, 'cherry_log'), ('fill', -4, 100, 8, -4, 103, 8, 'stripped_cherry_log'),
         ('fill', 5, 100, 9, 8, 101, 11, 'white_wool'), ('fill', 6, 102, 10, 8, 102, 11, 'white_wool'), ('fill', -3, 103, 14, 3, 106, 18, 'cherry_leaves[persistent=true]')]
    B += [('fill', 0, 100, 16, 0, 103, 16, 'cherry_log'), ('fill', -5, 107, 12, 5, 107, 18, 'air')]
    for i, b in enumerate(('white_wool', 'snow_block', 'quartz_block', 'pink_wool', 'cherry_planks', 'birch_planks', 'cherry_log', 'dark_oak_log', 'cherry_leaves[persistent=true]')): B.append(('fill', 4 - i, 100, 5, 4 - i, 100, 5, b))
    for n, x in X.items():
        for _, a, b, c, d, e, f, m in B: dire(f'fill {x + a} {b} {c} {x + d} {e} {f} {m}')
        dire(f'gamemode creative {n}', f'tp {n} {x}.5 100 0.5 0 8'); time.sleep(1.5)
        dire( f'gamemode survival {n}', f'xp set {n} 12 levels', f'xp set {n} 18 points', f'damage {n} 7', f'effect give {n} hunger 3 140 true', f'item replace entity {n} hotbar.0 with stone_pickaxe', f'item replace entity {n} hotbar.1 with cobblestone 64',
             f'item replace entity {n} hotbar.2 with bread 12', f'item replace entity {n} hotbar.3 with cherry_sapling 5', f'item replace entity {n} hotbar.4 with white_wool 32', f'item replace entity {n} weapon.offhand with torch 40')
    time.sleep(6); dire('tellraw @a [{"text":"Tu reçois ","color":"#ffffff"},{"text":"1 250 ✿","color":"#ffd9a8"},{"text":" : bien joué !","color":"#ffffff"}]')
    def photo(nom, pause=2):
        time.sleep(pause)
        p = [subprocess.Popen(['import', '-display', f':{90 + k}', '-window', 'root', f'{OUT}/{nom}-{n}.png']) for k, n in enumerate(('avant', 'apres'))]; [x.wait() for x in p]
    photo('scene', 7)
    for nom, t, yaw, pitch, y in (('soleil', 1500, -90, -28, 100), ('lune', 14500, -90, -30, 100), ('nuages', 3000, 60, 12, 215), ('aube', 23200, -90, -4, 100)):
        dire(f'time set {t}', 'clear @a', 'gamemode creative @a')
        if y > 150: dire('gamemode spectator @a')
        for n, x in X.items(): dire(f'tp {n} {x}.5 {y} 0.5 {yaw} {pitch}')
        photo(nom, 4)
    for k in (0, 1): print(k, [l[:200] for l in jeu.problemes(jeu.journal(f'{SRV}/client{k}'))])
finally:
    for e, c in clients: c.kill(); c.wait(); e.terminate()
    dire('stop'); s.wait(30)
