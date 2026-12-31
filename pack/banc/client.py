import json,urllib.request,os,sys,concurrent.futures as cf
def get(u,p):
    if os.path.exists(p): return
    os.makedirs(os.path.dirname(p) or '.',exist_ok=True)
    for i in range(4):
        try: d=urllib.request.urlopen(u,timeout=60).read(); open(p,'wb').write(d); return
        except Exception as e: err=e
    print('KO',u,err)
m=json.load(urllib.request.urlopen('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'))
u=[v['url'] for v in m['versions'] if v['id']=='1.21.11'][0]; get(u,'v.json'); v=json.load(open('v.json'))
get(v['downloads']['client']['url'],'client.jar'); get(v['assetIndex']['url'],f"assets/indexes/{v['assetIndex']['id']}.json")
jobs=[]; cp=['client.jar']
for l in v['libraries']:
    n=l['name']
    if any(r.get('os',{}).get('name') not in (None,'linux') for r in l.get('rules',[])): continue
    if 'arm64' in n or 'aarch' in n: continue
    a=l['downloads']['artifact']; jobs.append((a['url'],'libs/'+a['path'])); cp.append('libs/'+a['path'])
idx=json.load(open(f"assets/indexes/{v['assetIndex']['id']}.json"))
for k,o in idx['objects'].items():
    if k.endswith('.ogg') and not ('note/' in k or 'random/orb' in k or 'ui/' in k): continue
    h=o['hash']; jobs.append((f'https://resources.download.minecraft.net/{h[:2]}/{h}',f'assets/objects/{h[:2]}/{h}'))
with cf.ThreadPoolExecutor(24) as ex: list(ex.map(lambda j:get(*j),jobs))
open('cp.txt','w').write(':'.join(cp)); print(len(jobs),v['mainClass'],v['assetIndex']['id'],v['javaVersion'])
