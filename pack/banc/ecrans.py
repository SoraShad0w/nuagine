"""Tous les écrans du jeu, ouverts et remplis pour de vrai dans le vrai client, à deux échelles en même temps.
    python3 pack/banc/ecrans.py <jeu> <dossier avec paper.jar> <pack.zip> <dossier des photos> [échelles, 2,3] [écrans, tous]
Même remarque que scene.py : EULA acceptée pour l'essai local, photos jamais dans le dépôt.
"""
import os, re, shutil, subprocess, sys, time, zipfile
import jeu
J, SRV, PACK, OUT = map(os.path.abspath, sys.argv[1:5]); ECH = [int(n) for n in (sys.argv[5] if len(sys.argv) > 5 else '2,3').split(',')]; VOULU = sys.argv[6].split(',') if len(sys.argv) > 6 else None; os.makedirs(OUT, exist_ok=True)
shutil.copy(PACK, SRV + '/essai.zip'); PACK = SRV + '/essai.zip'
with zipfile.ZipFile(PACK, 'a') as z:                                                          # le pack du plugin n'a pas de description : c'est Nuagine qui l'ajoute
    if 'pack.mcmeta' not in z.namelist(): z.writestr('pack.mcmeta', '{"pack":{"description":"essai","min_format":75,"max_format":75}}')
open(SRV + '/server.properties', 'w').write('online-mode=false\nserver-port=25594\nlevel-name=ecran\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\nenforce-secure-profile=false\n')
shutil.rmtree(SRV + '/ecran/playerdata', ignore_errors=True)                                           # sinon le joueur revient mort de l'essai précédent
s = subprocess.Popen(['java', '-Xmx1G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=SRV, stdin=subprocess.PIPE, stdout=open(SRV + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True); C = []
def dire(*l): s.stdin.write('\n'.join(l) + '\n'); s.stdin.flush()
def attendre(motif, n=60):
    for _ in range(n * 2):
        if re.search(motif, open(SRV + '/srv.log').read()): return
        time.sleep(.5)
    raise SystemExit('attente dépassée : ' + motif)
def tous(*a): [p.wait() for p in [subprocess.Popen(['xdotool', *map(str, a)], env={**os.environ, 'DISPLAY': f':{c[1]}'}) for c in C]]
def photo(n): time.sleep(.6); [p.wait() for p in [subprocess.Popen(['import', '-display', f':{c[1]}', '-window', 'root', f'{OUT}/{n}-{c[0]}.png']) for c in C]]
def clic(w, h, x, y, maj=False, bouton=1, seul=False):
    """Clic au point (x, y) d'un écran de w × h points, au centre de la fenêtre."""
    P = []
    for e, d in C:
        a, b = ((1280 // e + (1280 % e > 0)) - w) // 2 + x, ((720 // e + (720 % e > 0)) - h) // 2 + y
        P.append(subprocess.Popen(['xdotool', 'mousemove', str(a * e), str(b * e), 'sleep', '0.15'] + ([] if seul else (['keydown', 'shift', 'sleep', '0.1'] if maj else []) + ['click', str(bouton), 'sleep', '0.15'] + (['keyup', 'shift'] if maj else [])), env={**os.environ, 'DISPLAY': f':{d}'}))
    [p.wait() for p in P]; time.sleep(.25)
SAC = ['cherry_log 64', 'cherry_planks 64', 'oak_log 32', 'cobblestone 64', 'white_wool 48', 'iron_ingot 23', 'gold_ingot 12', 'diamond 7', 'emerald 16', 'wheat 64', 'carrot 40', 'pumpkin 9', 'cooked_beef 18', 'golden_apple 3', 'salmon 11', 'redstone 64', 'snow_block 64', 'quartz_block 20', 'glass 33', 'chest 5', 'water_bucket', 'enchanted_book']
I = lambda *l: '{Items:[' + ','.join('{Slot:%db,id:%s,count:%d}' % (a, b, c) for a, b, c in l) + '}'
I = lambda *l, q='': '{Items:[' + ','.join('{Slot:%db,id:%s,count:%d}' % (a, b, c) for a, b, c in l) + ']' + q + '}'
PLEIN = [(k, x, c) for k, x, c in ((0, 'cherry_log', 64), (1, 'snow_block', 64), (2, 'diamond', 12), (4, 'golden_apple', 3), (8, 'quartz_block', 64), (10, 'iron_pickaxe', 1), (13, 'pink_petals', 40), (17, 'bread', 18), (20, 'white_wool', 64), (26, 'gold_ingot', 33))]
# nom : (bloc, objets de la barre, glissés dans l'écran, taille, puis clics)
E = {
 'coffre': ('chest[facing=north]' + I(*PLEIN), [], (176, 168), []), 'tonneau': ('barrel' + I(*PLEIN), [], (176, 168), []), 'shulker': ('pink_shulker_box' + I(*PLEIN), [], (176, 166), []), 'coffre-double': (None, [], (176, 222), []),
 'etabli': ('crafting_table', ['cherry_planks 64', 'stick 20'], (176, 166), 'etabli'), 'four': ('furnace[facing=north,lit=true]' + I((0, 'raw_iron', 32), (1, 'coal', 12), (2, 'iron_ingot', 9), q=',lit_time_remaining:900s,lit_total_time:1600s,cooking_time_spent:100s,cooking_total_time:200s'), [], (176, 166), []),
 'haut-fourneau': ('blast_furnace[facing=north,lit=true]' + I((0, 'raw_iron', 32), (1, 'coal', 12), (2, 'iron_ingot', 9), q=',lit_time_remaining:900s,lit_total_time:1600s,cooking_time_spent:30s,cooking_total_time:100s'), [], (176, 166), []),
 'fumoir': ('smoker[facing=north,lit=true]' + I((0, 'salmon', 32), (1, 'coal', 12), (2, 'cooked_salmon', 9), q=',lit_time_remaining:900s,lit_total_time:1600s,cooking_time_spent:30s,cooking_total_time:100s'), [], (176, 166), []),
 'fabricateur-alimente': ('crafter' + '{triggered:1b,Items:[{Slot:4b,id:cherry_log,count:8}]}', [], (176, 166), []), 'nautile': (None, [], (176, 166), []),
 'enclume': ('anvil', ['diamond_sword[damage=700]', 'diamond 5'], (176, 166), []), 'enchantement': ('enchanting_table', ['diamond_sword', 'lapis_lazuli 24'], (176, 166), 'survol'), 'enchantement-liste': ('enchanting_table', ['diamond_sword', 'lapis_lazuli 24'], (176, 166), []), 'alambic': ('brewing_stand' + I((0, 'potion', 1), (1, 'potion', 1), (3, 'nether_wart', 6), (4, 'blaze_powder', 5), q=',Fuel:14b,BrewTime:200s').replace('id:potion,', 'id:potion,components:{potion_contents:"water"},'), [], (176, 166), []),
 'meule': ('grindstone[face=floor]', ['iron_sword[damage=100]', 'iron_sword[damage=60]'], (176, 166), []), 'forge': ('smithing_table', ['netherite_upgrade_smithing_template 2', 'diamond_chestplate', 'netherite_ingot 3'], (176, 166), []), 'tailleur': ('stonecutter', ['stone 64'], (176, 166), [(60, 24)]),
 'tisser': ('loom', ['white_banner 4', 'pink_dye 16'], (176, 166), [(66, 20)]), 'carte': ('cartography_table', ['filled_map', 'paper 12'], (176, 166), []), 'entonnoir': ('hopper' + I((0, 'cherry_log', 64), (1, 'diamond', 5), (3, 'white_wool', 64)), [], (176, 133), []),
 'distributeur': ('dispenser[facing=north]' + I((0, 'arrow', 64), (4, 'snowball', 16)), [], (176, 166), []), 'fabricateur': ('crafter' + '{disabled_slots:[I;0,2],Items:[{Slot:4b,id:cherry_log,count:8}]}', [], (176, 166), []), 'balise': ('beacon', ['emerald 3'], (230, 219), [(49 + 11, 22 + 11)]),
 'villageois': (None, ['emerald 40', 'wheat 60'], (276, 166), [(40, 28)]), 'cheval': (None, [], (176, 166), []), 'inventaire': (None, [], (176, 166), []), 'recettes': (None, [], (176, 166), []), 'creatif': (None, [], (195, 136), []), 'creatif-recherche': (None, [], (195, 136), [])}
X = lambda k: k * 9                                                                                # jamais négatif : « -5.5 » serait un bloc trop loin
try:
    attendre(r'Done \('); dire('difficulty peaceful', 'forceload add -32 -32 48 32'); time.sleep(3)                       # sinon, sur un monde neuf, le sol n'est pas posé
    dire('gamerule send_command_feedback false', 'gamerule show_advancement_messages false', 'gamerule advance_time false', 'gamerule spawn_mobs false', 'time set 6000', 'kill @e[type=!player]', 'fill -12 99 -8 30 99 8 stone', 'fill -12 100 -8 30 105 8 air')
    for k, e in enumerate(ECH):
        L = jeu.lancer(J, f'{SRV}/client-inv{k}', PACK, 80 + k, ['--quickPlayMultiplayer', '127.0.0.1:25594'], nom=f'Photo{k}', numero=k + 1, options=[f'guiScale:{e}', 'renderDistance:2']); C.append((e, 80 + k)); P = globals().setdefault('LANCES', []); P.append(L)
    for k in range(len(C)): attendre(f'Photo{k} joined the game')
    dire('clear @a', 'xp set @a 40 levels', 'effect give @a haste infinite 1', 'effect give @a saturation infinite 0 true')
    dire(*[f'tp Photo{k} {X(k)}.5 100 0.5 0 0' for k in range(len(C))], 'item replace entity @a armor.head with iron_helmet', 'item replace entity @a armor.legs with iron_leggings', *[f'item replace entity @a inventory.{i} with {x}' for i, x in enumerate(SAC)]); time.sleep(14)
    for n, (bloc, barre, (w, h), suite) in E.items():
        if VOULU and n not in VOULU: continue
        dire('gamemode ' + ('creative' if n.startswith('creatif') else 'survival') + ' @a', 'fill -12 100 -8 30 104 8 air', 'kill @e[type=!player]', *[f'item replace entity @a hotbar.{i} with {barre[i] if i < len(barre) else "air"}' for i in range(3)], *[f'item replace entity @a hotbar.{i} with {x}' for i, x in ((5, 'bread 24'), (6, 'torch 64'), (8, 'compass'))], *[f'item replace entity @a hotbar.{i} with air' for i in (3, 4, 7)])
        for k in range(len(C)):
            x = X(k); dire(f'tp Photo{k} {x}.5 100 0.5 0 {0 if n == "meule" else 15}')
            if bloc: dire(f'setblock {x} 101 2 {bloc}')
            if n == 'coffre-double': dire(f'setblock {x} 101 2 chest[facing=north,type=left]' + I(*PLEIN), f'setblock {x + 1} 101 2 chest[facing=north,type=right]' + I(*PLEIN))
            if n.startswith('enchantement'): dire(*[f'fill {x + a} 101 4 {x + a} 102 4 bookshelf' for a in (-2, -1, 0, 1, 2)], *[f'fill {x + a} 101 {b} {x + a} 102 {b} bookshelf' for a in (-2, 2) for b in (1, 2, 3)])
            if n == 'balise': dire(f'fill {x - 1} 100 1 {x + 1} 100 3 emerald_block')
            if n == 'villageois': dire(f'summon villager {x}.5 100 2 {{NoAI:1b,Rotation:[180f,0f],VillagerData:{{profession:"farmer",level:3,type:"plains"}},Xp:90,Offers:{{Recipes:[' + ','.join('{buy:{id:%s,count:%d},%ssell:{id:%s,count:%d},maxUses:%d,uses:%d,xp:2,rewardExp:1b,priceMultiplier:0.05f,specialPrice:%d,demand:0}' % (a, b, 'buyB:{id:%s,count:%d},' % d if d else '', c, e, m, m * (c == 'cookie'), sp) for a, b, d, c, e, m, sp in (('wheat', 20, None, 'emerald', 1, 16, 0), ('emerald', 5, ('wheat', 10), 'bread', 6, 16, -2), ('emerald', 3, None, 'cookie', 18, 12, 0), ('pumpkin', 6, None, 'emerald', 1, 12, 0), ('emerald', 1, None, 'apple', 4, 16, 0), ('emerald', 4, None, 'golden_carrot', 3, 12, 0), ('melon', 4, None, 'emerald', 1, 12, 0), ('emerald', 1, None, 'cake', 1, 12, 0))) + ']}}')
            if n == 'cheval': dire(f'summon donkey {x}.5 100 2 {{Tame:1b,NoAI:1b,ChestedHorse:1b,Tags:["c{k}"],Items:[{{Slot:0b,id:cherry_log,count:64}},{{Slot:4b,id:diamond,count:5}}],equipment:{{saddle:{{id:saddle,count:1}}}}}}', f'ride Photo{k} mount @e[tag=c{k},limit=1]')
            if n == 'fabricateur-alimente': dire(f'setblock {x + 1} 101 2 redstone_block')
            if n == 'nautile': dire(f'fill {x - 1} 100 1 {x + 1} 102 4 water', f'summon nautilus {x}.5 101 2 {{Owner:[I;1,2,3,4],NoAI:1b,Tags:["c{k}"],equipment:{{saddle:{{id:saddle,count:1}}}}}}', f'ride Photo{k} mount @e[tag=c{k},limit=1]')
        if n == 'balise': time.sleep(4)
        time.sleep(1.2)
        if n in ('cheval', 'nautile', 'inventaire', 'recettes', 'creatif', 'creatif-recherche'): tous('key', 'e')
        else: tous('click', 3)                                                          # sans bouger la souris, qui tournerait la vue
        time.sleep(1)
        for i in range(len(barre)):
            if n != 'villageois': clic(w, h, 16 + 18 * i + (28 if n == 'balise' else 0), h - 16, maj=True)
        if n == 'recettes':
            clic(w, h, 114, 70); time.sleep(.8); photo(n); clic(w + 0, h, 114 + 77, 70); tous('key', 'Escape'); time.sleep(.5); continue
        if n == 'creatif-recherche': clic(w, h, 175, -14)
        if suite == 'survol': clic(w, h, 110, 40, seul=True)
        elif suite == 'etabli':
            clic(w, h, 38, 25, seul=True)                                              # rien à glisser : la grille reste vide, le résultat aussi
        else:
            for a, b in suite: clic(w, h, a, b)
            if n not in ('inventaire',): clic(w, h, 16 + 18 * 3, h - 74, seul=True) if n == 'coffre' else clic(w, h, -60, h + 10, seul=True)
        photo(n)
        tous('key', 'Escape'); time.sleep(.4)
        if n in ('cheval', 'nautile'): dire('kill @e[type=donkey]', 'kill @e[type=nautilus]'); time.sleep(.5)
finally:
    for L in globals().get('LANCES', []): L[1].kill(); L[1].wait(); L[0].terminate()
    dire('stop'); s.wait(40)
