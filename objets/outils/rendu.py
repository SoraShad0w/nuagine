"""Images des objets : python3 objets/outils/rendu.py  -> objets/apercus/. Il faut node, Playwright et les images du jeu (voir README)."""
import base64, glob, json, os, subprocess
from PIL import Image, ImageDraw, ImageFont
ICI = os.path.dirname(os.path.abspath(__file__)); os.chdir(ICI); C = '.cache'
def charger(pack, ns='nuagine_objets'):
    m, t = {}, {}; v = f'{C}/assets/minecraft'
    for base, pre in ((v, ''), (f'{pack}/assets/{ns}', ns + ':')):
        for f in glob.glob(base + '/models/**/*.json', recursive=True): m[pre + os.path.relpath(f, base + '/models')[:-5]] = json.load(open(f))
    D = {'models': {}, 'tex': {}}
    for k, x in m.items():
        if k.startswith(ns): D['models'][k] = x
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
NS = 'nuagine_objets:item/'; OUT = ['pioche', 'pioche_spectacle', 'houe', 'hache', 'canne']; MAT = ['eclat', 'soie', 'petale']; FORGE = ['sobre', 'spectacle']
if __name__ == '__main__':
    os.makedirs(C + '/r', exist_ok=True)
    V = [[o, 'objet', 520, 520, NS + o, -32] for o in OUT + MAT] + [['c_' + o, 'case', 128, NS + o] for o in OUT + MAT] + [['c_forge_' + f, 'case', 128, f'nuagine_objets:block/forge_{f}_objet'] for f in FORGE] + [['main_' + o, 'main', 1280, 720, NS + o, 'spectacle' if 'spectacle' in o else 'sobre'] for o in OUT]
    for f, o in zip(FORGE, ('pioche', 'pioche_spectacle')): V += [['forge_' + f, 'objet', 800, 800, f, -30, 20, 2.15, -.85], ['ile_' + f, 'ile', 1600, 1000, f, [5.2, 3.6, 7.6], [-.5, 1.35, 0], 40, NS + o, -1.3, 1.6, 115], ['pres_' + f, 'ile', 1600, 1000, f, [2.4, 1.9, 4], [.9, .95, .2], 44, NS + o, 2.3, .4, 5]]
    lancer(charger('../pack'), V)
