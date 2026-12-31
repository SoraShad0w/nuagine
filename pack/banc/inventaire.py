"""L'inventaire du joueur, rempli de vrais objets, dans le vrai client, aux échelles 2 et 3.
    python3 pack/banc/inventaire.py <jeu> <dossier avec paper.jar> <dossier des photos> <nom>=<pack.zip> ...
Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import os, re, subprocess, sys, time
import jeu
J, SRV, OUT = map(os.path.abspath, sys.argv[1:4]); PACKS = [a.split('=', 1) for a in sys.argv[4:]]; os.makedirs(OUT, exist_ok=True)
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25594\nlevel-name=ecran\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\n')
s = subprocess.Popen(['java', '-Xmx1G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); C = []
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=60):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
SAC = ['cherry_log 64', 'cherry_planks 64', 'oak_log 32', 'cobblestone 64', 'white_wool 48', 'iron_ingot 23', 'gold_ingot 12', 'diamond 7', 'emerald 16', 'wheat 64', 'carrot 40', 'pumpkin 9', 'cooked_beef 18', 'golden_apple 3', 'salmon 11', 'redstone 64', 'lapis_lazuli 27',
       'amethyst_shard 14', 'snow_block 64', 'quartz_block 20', 'glass 33', 'chest 5', 'water_bucket', 'enchanted_book', 'potion[potion_contents="healing"]', None, None]
BARRE = ['diamond_sword[enchantments={sharpness:3}]', 'iron_pickaxe[damage=120]', 'stone_axe[damage=60]', 'bread 24', 'torch 64', 'cherry_sapling 8', 'pink_petals 12', None, 'compass']
try:
    attendre(r'Done \('); dire('gamerule send_command_feedback false', 'gamerule show_advancement_messages false', 'gamerule advance_time false', 'time set 6000', 'fill -8 100 -8 8 100 8 grass_block')
    for k, (n, z, e) in enumerate((n, z, e) for n, z in PACKS for e in (2, 3)): C.append((n, e, f'Photo{k}', 80 + k, *jeu.lancer(J, f'{SRV}/client-inv{k}', z, 80 + k, ['--quickPlayMultiplayer', '127.0.0.1:25594'], nom=f'Photo{k}', numero=k + 1, options=[f'guiScale:{e}', 'renderDistance:2'])))
    for c in C: attendre(c[2] + ' joined the game')
    dire('gamemode survival @a', *[f'tp {c[2]} {k * 3 - 4} 101 0 0 10' for k, c in enumerate(C)], 'clear @a', 'item replace entity @a armor.head with iron_helmet', 'item replace entity @a armor.chest with leather_chestplate[dyed_color=16752576]', 'item replace entity @a armor.legs with iron_leggings',
         *[f'item replace entity @a inventory.{i} with {x}' for i, x in enumerate(SAC) if x], *[f'item replace entity @a hotbar.{i} with {x}' for i, x in enumerate(BARRE) if x]); time.sleep(16)      # le temps que les messages d’arrivée disparaissent ; au premier passage, les « progrès » du jeu cachent encore la droite : relancer
    def tous(*a): [p.wait() for p in [subprocess.Popen(['xdotool', *map(str, a)], env={**os.environ, 'DISPLAY': f':{c[3]}'}) for c in C]]
    def photo(n): [p.wait() for p in [subprocess.Popen(['import', '-display', f':{c[3]}', '-window', 'root', f'{OUT}/{c[0]}-{c[1]}-{n}.png']) for c in C]]
    tous('key', 'e'); time.sleep(1.5); dire('item replace entity @a player.crafting.0 with cherry_log 3'); tous('mousemove', 60, 700); time.sleep(2); photo('inventaire')
    for c in C:
        g, h = (1280 // c[1] - 176) // 2, (720 // c[1] - 166) // 2; subprocess.run(['xdotool', 'mousemove', str((g + 8 + 18 * 4 + 8) * c[1]), str((h + 84 + 18 + 8) * c[1])], env={**os.environ, 'DISPLAY': f':{c[3]}'})
    time.sleep(1); photo('bulle')
finally:
    for c in C: c[5].kill(); c[5].wait(); c[4].terminate()
    dire('stop'); s.wait(40)
