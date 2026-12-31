"""Écrit les couleurs de l'aube rose (plugin/src/main/resources/aube). python3 pack/aube.py
Une couche ajoutée par-dessus le ciel normal : transparente la nuit et en pleine journée, rose au lever et au coucher du soleil.
Heures du jeu : 0 = lever du soleil, 6000 = midi, 12000 = coucher, 18000 = minuit. Couleurs : opacité, puis rouge, vert, bleu.
"""
import json, os
D = os.path.dirname(os.path.abspath(__file__)) + '/plugin/src/main/resources/aube'
def js(n, o): os.makedirs(os.path.dirname(f'{D}/{n}'), exist_ok=True); open(f'{D}/{n}', 'w').write(json.dumps(o, indent=1) + '\n')
def piste(points, modifieur=None): return {'keyframes': [{'ticks': t, 'value': c} for t, c in sorted(points.items())], **({'modifier': modifieur} if modifieur else {})}
lueur = {0: '#90ffb3c4', 400: '#4affc4c8', 1100: '#00ffd0d0', 10900: '#00ffc4c8', 11700: '#4affb8c4', 12400: '#c8ff9fb8', 13000: '#e8ff86ac', 13600: '#70e078b0', 14200: '#00b070b0', 21800: '#00b070b0', 22400: '#70e078b0', 23000: '#e8ff86ac', 23500: '#c8ff9fb8'}
ciel = {0: '#70f0a8d0', 500: '#48f0b4d4', 1500: '#00ffc0dc', 10500: '#00ffc0dc', 11700: '#48f0b4d4', 12500: '#78d890c8', 13300: '#40a070b0', 14200: '#00604080', 21800: '#00604080', 22700: '#40a070b0', 23500: '#78d890c8'}
brume = {0: '#90ffd0d8', 500: '#58ffdce0', 1500: '#00ffe4e4', 10500: '#00ffe4e4', 11700: '#58ffd8dc', 12500: '#90f0b0c8', 13300: '#40a07098', 14200: '#00604060', 21800: '#00604060', 22700: '#40a07098', 23500: '#90f0b0c8'}
nuages = {0: '#a0ffd6e2', 500: '#68ffdfe8', 1500: '#00ffe8ee', 10500: '#00ffe8ee', 11700: '#68ffd6e0', 12500: '#a8ffb4cc', 13300: '#58b080a8', 14200: '#00604060', 21800: '#00604060', 22700: '#58b080a8', 23500: '#a8ffb4cc'}
js('data/nuagine_decor/timeline/aube.json', {'period_ticks': 24000, 'tracks': {'minecraft:visual/sunrise_sunset_color': piste(lueur), 'minecraft:visual/sky_color': piste(ciel, 'alpha_blend'), 'minecraft:visual/fog_color': piste(brume, 'alpha_blend'), 'minecraft:visual/cloud_color': piste(nuages, 'alpha_blend')}})
# le monde normal du jeu, avec notre couche en dernier
son = lambda s: {'max_delay': 24000, 'min_delay': 12000, 'sound': 'minecraft:music.' + s}
js('data/nuagine_decor/dimension_type/aube.json', {
 'ambient_light': 0.0, 'coordinate_scale': 1.0, 'has_ceiling': False, 'has_skylight': True, 'height': 384, 'min_y': -64, 'logical_height': 384, 'infiniburn': '#minecraft:infiniburn_overworld',
 'monster_spawn_block_light_limit': 0, 'monster_spawn_light_level': {'type': 'minecraft:uniform', 'min_inclusive': 0, 'max_inclusive': 7},
 'timelines': ['minecraft:villager_schedule', 'minecraft:day', 'minecraft:moon', 'minecraft:early_game', 'nuagine_decor:aube'],
 'attributes': {'minecraft:audio/ambient_sounds': {'mood': {'block_search_extent': 8, 'offset': 2.0, 'sound': 'minecraft:ambient.cave', 'tick_delay': 6000}}, 'minecraft:audio/background_music': {'default': son('game'), 'creative': son('creative')},
  'minecraft:gameplay/bed_rule': {'can_set_spawn': 'always', 'can_sleep': 'when_dark', 'error_message': {'translate': 'block.minecraft.bed.no_sleep'}}, 'minecraft:gameplay/nether_portal_spawns_piglin': True, 'minecraft:gameplay/respawn_anchor_works': False,
  'minecraft:visual/cloud_color': '#ccffffff', 'minecraft:visual/cloud_height': 192.33, 'minecraft:visual/fog_color': '#c0d8ff', 'minecraft:visual/sky_color': '#78a7ff'}})
js('pack.mcmeta', {'pack': {'description': 'Aube rose de Yunori', 'min_format': [94, 1], 'max_format': 999}})
