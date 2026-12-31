"""Photos de modèles posés, en main et en case, dans le vrai client.
    python3 pack/banc/objets.py <jeu> <dossier avec paper.jar> <pack.zip> <dossier des photos> nuagine_metiers:modele ...
Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import os, re, subprocess, sys, time
import jeu
J, SRV, PACK, OUT = map(os.path.abspath, sys.argv[1:5]); M = sys.argv[5:]; os.makedirs(OUT, exist_ok=True)
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25596\nlevel-name=objets\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=5\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\nallow-flight=true\n')
s = subprocess.Popen(['java', '-Xmx2G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); c = None
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=40):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
def photo(n, t=2.5): time.sleep(t); subprocess.run(['import', '-display', ':96', '-window', 'root', f'{OUT}/{n}.png'])
try:
    attendre(r'Done \('); dire('gamerule advance_time false', 'gamerule advance_weather false', 'gamerule spawn_mobs false', 'gamerule send_command_feedback false', 'time set 3000', 'forceload add -16 -16 16 16')
    c = jeu.lancer(J, SRV + '/client-objets', PACK, 96, ['--quickPlayMultiplayer', '127.0.0.1:25596'], nom='Photo', numero=9, options=['fov:-0.5', 'bobView:false']); attendre('Photo joined the game')
    dire('gamemode creative Photo', 'fill -8 100 -4 8 100 9 grass_block', 'kill @e[type=item_display]', 'kill @e[type=item]', 'item replace entity Photo hotbar.8 with air')
    dire('fill -6 101 5 6 101 5 cherry_planks', 'fill -6 101 6 6 103 6 white_wool')
    dire('tp Photo 0.5 101.6 -.8 0 12'); time.sleep(12)
    for g in range(0, len(M), 7):      # sept à la fois : ensemble de jour et de nuit, puis chacun de près
        L = M[g:g + 7]; dire('gamemode creative Photo', 'kill @e[type=item_display]', 'time set 3000', 'clear Photo', 'tp Photo 0.5 101.6 -.8 0 12'); X = [1.6 * ((len(L) - 1) / 2 - i) + .5 for i in range(len(L))]
        for i, m in enumerate(L): dire(f'summon item_display {X[i]} 102.5 5.5 {{item_display:"fixed",Rotation:[{180 + 25}f,0f],item:{{id:"minecraft:paper",count:1,components:{{"minecraft:item_model":"{m}"}}}}}}', f'item replace entity Photo hotbar.{i} with paper[item_model="{m}"]')
        photo(f'poses_{g // 7}', 2.5); dire('time set 18000'); photo(f'nuit_{g // 7}', 1.2); dire('time set 3000', 'gamemode spectator Photo')
        for i in range(len(L)): dire(f'tp Photo {X[i]} 101.7 3.4 0 20'); photo(f'pres_{g + i:02}', .8)
    print([l[:200] for l in jeu.problemes(jeu.journal(SRV + '/client-objets')) if 'nuagine' in l])
finally:
    if c: c[1].kill(); c[1].wait(); c[0].terminate()
    dire('stop'); s.wait(30)
