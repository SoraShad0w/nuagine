"""Images des objets : python3 objets/outils/rendu.py  -> objets/apercus/. Il faut node, Playwright et les images du jeu (voir README)."""
import base64, glob, json, os, subprocess
from PIL import Image, ImageDraw, ImageFont
ICI = os.path.dirname(os.path.abspath(__file__)); os.chdir(ICI); C = '.cache'
def charger(pack, ns='nuagine_objets'):
    m, t = {}, {}; v = f'{C}/assets/minecraft'
    for base, pre in ((v, ''), (f'{pack}/assets/{ns}', ns + ':')):
        for f in glob.glob(base + '/models/**/*.json', recursive=True): m[pre + os.path.relpath(f, base + '/models')[:-5]] = json.load(open(f))
    faut = {'block/forge': 1}; D = {'models': {}, 'tex': {}}
    for k, x in m.items():
        if k.startswith(ns): D['models'][k] = x; D['models'][k.split(':')[1]] = x if 'forge' in k else D['models'].get(k.split(':')[1])
    def suivre(k):
        k = k.replace('minecraft:', '')
        if k not in D['models'] and k in m: D['models'][k] = m[k]; suivre(m[k].get('parent', ''))
    for k in 'grass_block dirt stone cherry_log cherry_leaves pink_tulip allium short_grass oxeye_daisy cornflower lantern crafting_table'.split(): suivre('block/' + k)
    D['models'] = {k: x for k, x in D['models'].items() if x}
    for x in D['models'].values():
        for q in x.get('textures', {}).values():
            q = (q if isinstance(q, str) else q['sprite']).replace('minecraft:', '')
            if q[0] == '#': continue
            f = f'{pack}/assets/{ns}/textures/{q.split(":")[1]}.png' if ':' in q else f'{v}/textures/{q}.png'; D['tex'][q] = base64.b64encode(open(f, 'rb').read()).decode()
    return D
def lancer(D, vues):
    json.dump({'D': D, 'vues': vues}, open(f'{C}/entree.json', 'w')); subprocess.run(['npx', 'esbuild', 'rendu.js', '--bundle', f'--outfile={C}/b.js', '--log-level=error'], check=True); subprocess.run(['node', 'photo.js'], check=True)
NS = 'nuagine_objets:item/'; OUT = ['pioche', 'houe', 'hache', 'canne']; MAT = ['eclat', 'soie', 'petale']
if __name__ == '__main__':
    os.makedirs(C + '/r', exist_ok=True); F, FA = 'nuagine_objets:block/forge', 'nuagine_objets:block/forge_active'
    for st, pack in (('aube', '../pack'), ('ciel', C + '/ciel')):
        D = charger(pack); V = [[f'{st}_{o}', 'objet', 520, 520, NS + o, -32] for o in OUT + MAT] + [[f'{st}_c_{o}', 'case', 128, NS + o] for o in OUT + MAT] + [[f'{st}_c_forge', 'case', 128, FA]] + [[f'{st}_main_{o}', 'main', 1280, 720, NS + o] for o in OUT]
        V += [[f'{st}_pres2', 'ile', 1600, 1000, FA, [2.2, 1.7, 3.9], [.9, .85, .2], 42, NS + 'canne', 2.2, .4, 20], [f'{st}_forge', 'objet', 700, 700, F, -30, 24, 1.95], [f'{st}_forge_active', 'objet', 700, 700, FA, -30, 24, 1.95], [f'{st}_ile', 'ile', 1600, 1000, FA, [5.2, 3.6, 7.6], [-.5, 1.35, 0], 40, NS + 'pioche', -1.3, 1.6, 115], [f'{st}_pres', 'ile', 1600, 1000, FA, [2.2, 1.7, 3.9], [.9, .85, .2], 42, NS + 'hache', 2.2, .4, 20]]
        lancer(D, V)
