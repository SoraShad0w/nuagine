#!/usr/bin/env python3
"""Commandes du jeu pour banc.sh : le décor, puis les vues (nom|attente|commande)."""
import math, sys
def quat(x, y, z):                                            # même ordre que rendu.js : X·Y·Z
    a = [math.radians(v) / 2 for v in (x, y, z)]; (cx, cy, cz), (sx, sy, sz) = map(math.cos, a), map(math.sin, a)
    return [round(v, 4) for v in (sx*cy*cz + cx*sy*sz, cx*sy*cz - sx*cy*sz, cx*cy*sz + sx*sy*cz, cx*cy*cz - sx*sy*sz)]
def item(base, k): return f'{base}[custom_model_data={{strings:["nuagine:{k}"]}}]'
BASE = dict(pioche='diamond_pickaxe', pioche_spectacle='diamond_pickaxe', houe='diamond_hoe', hache='diamond_axe', canne='fishing_rod', eclat='amethyst_shard', soie='feather', petale='nautilus_shell')
FORGES = dict(sobre=[('forge_sobre_active', 0, (0, 0, 0), 1), ('forge_coeur_active', .72, (0, 20, 0), .85)],
  spectacle=[('forge_spectacle_active', 0, (0, 0, 0), 1), ('forge_coeur_active', .74, (0, 20, 0), 1), ('forge_anneau', .74, (18, 25, 12), .8), ('forge_anneau', .74, (-52, 10, 28), .66), ('forge_eclats', .74, (0, 15, 0), .82)])
def forge(nom, x, y, z):
    for m, h, r, t in FORGES[nom]:
        q = quat(*r); yield f'summon item_display {x+.5} {y+.5} {z+.5} {{item:{{id:"minecraft:blast_furnace",count:1,components:{{"minecraft:custom_model_data":{{strings:["nuagine:{m}"]}}}}}},item_display:"fixed",brightness:{{sky:15,block:{6 if h == 0 else 13}}},Rotation:[180f,0f],transformation:{{translation:[0f,{h}f,0f],scale:[{t}f,{t}f,{t}f],left_rotation:[{",".join(f"{v}f" for v in q)}],right_rotation:[0f,0f,0f,1f]}}}}'
    yield f'setblock {x} {y} {z} barrier'
def decor():
    yield from ('gamerule advance_time false', 'gamerule advance_weather false', 'gamerule spawn_mobs false', 'gamerule random_tick_speed 0', 'gamerule send_command_feedback false', 'time set 1500', 'difficulty peaceful', 'defaultgamemode creative', 'forceload add -16 -16 31 31', 'setworldspawn 0 101 6')
    for y, r in ((100, 8), (99, 8), (98, 7), (97, 5), (96, 3)):
        for z in range(-r, r + 1): w = int(math.sqrt(r * r + .5 - z * z)); yield f'fill {-w} {y} {z} {w} {y} {z} {"grass_block" if y == 100 else "dirt" if y > 97 else "stone"}'
    for _ in range(4): yield 'place feature cherry -4 101 -4'       # l'arbre peut refuser de pousser ; une fois là, les essais suivants échouent
    for x, z, b in ((5, -2, 'pink_tulip'), (-3, 4, 'allium'), (3, -4, 'lantern'), (0, -4, 'crafting_table'), (-1, -4, 'cherry_planks'), (4, 3, 'pink_petals[flower_amount=4]'), (-5, 2, 'pink_petals[flower_amount=3]'), (6, 1, 'short_grass')): yield f'setblock {x} 101 {z} {b}'
    yield from forge('sobre', -1, 101, 0); yield from forge('spectacle', 3, 101, 0)
def vues():
    P = 'Aube'; tp = lambda x, y, z, a, b: f'tp {P} {x} {y} {z} {a} {b}'; main = lambda k: f'item replace entity {P} weapon.mainhand with {item(BASE[k], k)}'
    yield '', 0, f'effect clear {P}'
    yield 'touche', 0, 'F1'; yield '', 0, f'gamemode spectator {P}'
    yield '', 0, f'clear {P}'
    yield 'forges', 3, tp(1.5, 101.5, 4.6, 180, 12)
    yield 'sobre', 1.5, tp(.9, 101, 2.4, 151, 18)
    yield 'spectacle', 1.5, tp(4.9, 101, 2.4, 151, 14)
    yield 'ile', 2.5, tp(7.5, 104, 9, 142, 17)
    yield 'travail_0', 1, tp(1.5, 101.6, 3.6, 180, 14)
    for x in (-.5, 3.5):                                      # en travail : quelques points par seconde
        for q in ('minecraft:enchant ~ ~ ~ .5 .5 .5 .4 10', 'minecraft:end_rod ~ ~ ~ .35 .4 .35 .01 3', 'minecraft:dust_color_transition{from_color:[1.0,0.84,0.6],to_color:[0.75,0.55,0.95],scale:0.9} ~ ~ ~ .5 .3 .5 0 6'): yield '', 0, f'execute positioned {x} 102.4 .5 run particle {q}'
    yield 'travail', .35, 'time query daytime'
    yield 'attente', 2.5, 'time query daytime'
    for x in (-.5, 3.5):                                      # objet prêt : une seule fois
        yield '', 0, f'execute positioned {x} 102.3 .5 run particle minecraft:end_rod ~ ~ ~ 0 0 0 .09 24'
        yield '', 0, f'execute positioned {x} 102.6 .5 run particle minecraft:dust_color_transition{{from_color:[1.0,0.75,0.88],to_color:[1.0,0.9,0.55],scale:1.3}} ~ ~ ~ .5 .5 .5 0 20'
        yield '', 0, f'execute positioned {x} 103 .5 run particle minecraft:cherry_leaves ~ ~ ~ .5 .2 .5 0 10'
    yield 'pret', .35, 'time query daytime'
    yield 'nuit', 2.5, 'time set 16500'
    yield '', 0, 'time set 1500'
    yield '', 0, f'gamemode creative {P}'; yield 'touche', 0, 'F1'
    yield '', 0, tp(1.2, 101, 4.4, 178, 8)
    for k in ('pioche', 'pioche_spectacle', 'houe', 'hache', 'canne', 'eclat'): yield 'main_' + k, 1.4, main(k)
    yield 'touche', 0, 'F5'; yield 'touche', 0, 'F5'
    for k in ('pioche', 'pioche_spectacle', 'hache'): yield 'joueur_' + k, 1.4, main(k)
    yield 'touche', 0, 'F5'
    for i, k in enumerate(BASE): yield '', 0, f'item replace entity {P} hotbar.{i} with {item(BASE[k], k)}{" 12" if i > 4 else ""}'
    yield '', 0, f'item replace entity {P} hotbar.8 with {item("blast_furnace", "forge_sobre_objet")}'; yield '', 0, f'item replace entity {P} inventory.0 with {item("blast_furnace", "forge_spectacle_objet")}'
    for i, k in enumerate(('diamond_pickaxe', 'fishing_rod', 'amethyst_shard', 'feather', 'nautilus_shell', 'blast_furnace')): yield '', 0, f'item replace entity {P} inventory.{i+1} with {k}'
    yield '', 0, f'gamemode survival {P}'; yield 'touche', 0, 'e'
    yield 'inventaire', 2, 'time query daytime'
if len(sys.argv) > 1:
    for v in vues(): print(*v, sep='|')
else: print('\n'.join(decor()))
