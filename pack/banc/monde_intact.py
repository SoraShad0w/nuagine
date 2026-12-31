"""Preuve que l'aube rose n'écrit rien dans le monde : python3 pack/banc/monde_intact.py <copie jetable d'un serveur avec plugins/ et ses mondes> [temoin]
1. aube active, un bloc témoin est posé, tout est enregistré ; 2. NuagineDecor retiré, le serveur redémarre.
Compare ensuite blocs et biomes de chaque morceau du monde des îles avant, après 1 et après 2. Avec « temoin », mêmes étapes mais aube: false. Le dossier est modifié : n'utiliser qu'une copie.
"""
import glob, gzip, os, re, shutil, struct, subprocess, sys, time, zlib
D = os.path.abspath(sys.argv[1])
def nbt(b):
    p = 0
    def lire(f, n): nonlocal p; v = struct.unpack_from('>' + f, b, p); p += n; return v[0]
    def nom(): nonlocal p; n = lire('H', 2); s = b[p:p + n]; p += n; return s.decode('utf-8', 'replace')
    def val(t):
        nonlocal p
        if t in (1, 2, 3, 4, 5, 6): return lire(' bhiqfd'[t], (0, 1, 2, 4, 8, 4, 8)[t])
        if t in (7, 11, 12): n = lire('i', 4) * {7: 1, 11: 4, 12: 8}[t]; v = b[p:p + n]; p += n; return v
        if t == 8: return nom()
        if t == 9: k, n = lire('b', 1), lire('i', 4); return [val(k) for _ in range(n)]
        o = {}
        while (k := lire('b', 1)): a = nom(); o[a] = val(k)
        return o
    lire('b', 1); nom(); return val(10)
def monde():
    M = {}
    for f in glob.glob(D + '/nuagine_iles/**/region/*.mca', recursive=True):
        b = open(f, 'rb').read(); rx, rz = map(int, re.findall(r'r\.(-?\d+)\.(-?\d+)', f)[0])
        for i in range(1024 if len(b) else 0):
            o = int.from_bytes(b[i * 4:i * 4 + 3], 'big') * 4096
            if not o: continue
            n, z = struct.unpack_from('>IB', b, o); q = b[o + 5:o + 4 + n]; c = nbt(zlib.decompress(q) if z == 2 else gzip.decompress(q) if z == 1 else q)
            M[c['xPos'], c['zPos']] = {s['Y']: (s.get('block_states'), s.get('biomes')) for s in c['sections'] if 'block_states' in s}
    return M
def serveur(*ordres):
    s = subprocess.Popen(['java', '-Xmx2G', '-Dcom.mojang.eula.agree=true', '-jar', 'paper.jar', 'nogui'], cwd=D, stdin=subprocess.PIPE, stdout=open(D + '/srv.log', 'w'), stderr=subprocess.STDOUT, text=True)
    try:
        for _ in range(100):
            if 'Done (' in open(D + '/srv.log', errors='replace').read(): break
            time.sleep(.5)
        else: raise SystemExit('le serveur ne démarre pas')
        for o in ordres: s.stdin.write(o + '\n'); s.stdin.flush(); time.sleep(1)
    finally: s.stdin.write('stop\n'); s.stdin.flush(); s.wait(40)
    t = open(D + '/srv.log', errors='replace').read(); return [l for l in t.splitlines() if re.search('Aube rose|nuagine_decor|Exception|ERROR(?!.*(EULA|flag|agree))', l)]
def blocs(s):
    s = s or {}; P = [x['Name'][10:] + str(x.get('Properties', '')) for x in s.get('palette', [])]
    if 'data' not in s: return P * 4096
    n = max(4, (len(P) - 1).bit_length()); k = 64 // n
    return [P[(l >> n * i) & (1 << n) - 1] for l in struct.unpack(f">{len(s['data']) // 8}Q", s['data']) for i in range(k)][:4096]
def details(a, b):
    for x, z, y in comparer(a, b):
        A, B = (blocs(m.get((x, z), {}).get(y, (0, 0))[0]) for m in (a, b)); d = [i for i in range(4096) if A[i:i + 1] != B[i:i + 1]]
        if not d: print('  ', (x, z, y), 'mêmes blocs, rangés autrement')
        for i in d[:6]: print('  ', (x * 16 + i % 16, y * 16 + i // 256, z * 16 + i // 16 % 16), A[i:i + 1], '->', B[i:i + 1])
def comparer(a, b): return sorted((*c, y) for c in a.keys() | b.keys() for y in a.get(c, {}).keys() | b.get(c, {}).keys() if a.get(c, {}).get(y) != b.get(c, {}).get(y))
open(D + '/server.properties', 'w').write('online-mode=false\nserver-port=%d\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nview-distance=4\n' % (25595 if 'temoin' in sys.argv else 25594))
c = D + '/plugins/NuagineDecor/config.yml'; os.makedirs(os.path.dirname(c), exist_ok=True); open(c, 'w').write('aube: %s\n' % ('false' if 'temoin' in sys.argv else 'true'))
R = 'execute in minecraft:nuagine_iles run '; a = monde()
print('avec', serveur(R + 'forceload add -48 -48 48 48', R + 'setblock 5 250 5 gold_block', 'save-all flush')); b = monde()
shutil.rmtree(D + '/plugins/NuagineDecor'); os.remove(D + '/plugins/NuagineDecor.jar')
print('sans', serveur(R + 'forceload query', R + 'forceload remove all', 'save-all flush')); d = monde()
print(len(a), 'morceaux avant,', len(b), 'avec,', len(d), 'sans. Tranches de 16 blocs différentes : avant/avec', comparer(a, b), '; avec/sans', comparer(b, d))
print('avant/avec :'); details(a, b); print('avec/sans :'); details(b, d)
print('biomes différents :', [x for x in comparer(a, d) if a.get(x[:2], {}).get(x[2], (0, 0))[1] != d.get(x[:2], {}).get(x[2], (0, 0))[1] and x != (0, 0, 15)])
for f in glob.glob(D + '/*/level.dat'): print(os.path.relpath(f, D), 'nomme encore NuagineDecor/aube' if b'NuagineDecor/aube' in gzip.open(f).read() else 'ne nomme pas NuagineDecor/aube', '; type de monde « nuagine_decor:aube » enregistré :', b'nuagine_decor:aube' in gzip.open(f).read())
