#!/usr/bin/env python3
"""Zone du Grand Nuage dans un monde arrêté. zone.py NuagineNuage.jar monde sortie.json : garde les blocs hors air et dit ceux que le nuage recouvre.
Avec un quatrième argument (sortie d'un relevé précédent) : dit aussi ce qui a changé hors du nuage. Lecture du monde d'après nuage/verifier.py."""
import glob,gzip,json,struct,sys,zipfile,zlib
jar,monde,sortie=sys.argv[1:4]; d=gzip.decompress(zipfile.ZipFile(jar).read('nuage.bin')); o=4
for _ in range(struct.unpack_from('>i',d)[0]): n,=struct.unpack_from('>H',d,o); o+=2+n
n,=struct.unpack_from('>i',d,o); o+=4; E={struct.unpack_from('>3h',d,o+10*i) for i in range(n)}
def lire(b,o,t):
    def s(o): n,=struct.unpack_from('>H',b,o); return b[o+2:o+2+n].decode('utf8','replace'),o+2+n
    if t in(1,2,3,4,5,6): f='bhiqfd'[t-1]; return struct.unpack_from('>'+f,b,o)[0],o+struct.calcsize(f)
    if t==8: return s(o)
    if t in(7,11,12): n,=struct.unpack_from('>i',b,o); f={7:'b',11:'i',12:'q'}[t]; return struct.unpack_from(f'>{n}{f}',b,o+4),o+4+n*struct.calcsize(f)
    if t==9:
        k=b[o]; n,=struct.unpack_from('>i',b,o+1); o+=5; l=[]
        for _ in range(n): v,o=lire(b,o,k); l.append(v)
        return l,o
    r={}
    while b[o]: k=b[o]; n,o=s(o+1); r[n],o=lire(b,o,k)
    return r,o+1
W={}; lus=0
for x in(-1,0):
    for z in(0,):
        try: R=open(f'{monde}/region/r.{x}.{z}.mca','rb').read()
        except FileNotFoundError: continue
        for i in range(1024):
            q=int.from_bytes(R[i*4:i*4+3],'big')*4096
            if not q: continue
            c,_=lire(zlib.decompress(R[q+5:q+4+int.from_bytes(R[q:q+4],'big')]),3,10); lus+=1
            if not(-48<=c['xPos']*16<48 and 0<=c['zPos']*16<144): continue
            for S in c['sections']:
                if 'block_states' not in S: continue
                P=S['block_states']['palette']; D=S['block_states'].get('data'); w=max(4,(len(P)-1).bit_length()); m=64//w
                if len(P)==1 and P[0]['Name']=='minecraft:air': continue
                for p in range(4096):
                    v=P[(D[p//m]>>(p%m*w))&((1<<w)-1) if D else 0]
                    if v['Name']!='minecraft:air': W[f"{c['xPos']*16+(p&15)},{S['Y']*16+(p>>8)},{c['zPos']*16+(p>>4&15)}"]=v['Name'][10:]+str(sorted(v.get('Properties',{}).items()))
json.dump(W,open(sortie,'w')); C=lambda p:tuple(map(int,p.split(',')))
r={'morceaux':lus,'blocs':len(W),'nuage':len(E),'recouverts':[[p,W[p]] for p in W if C(p) in E]}
if len(sys.argv)>4: A=json.load(open(sys.argv[4])); r['changes']=[[p,A.get(p,'air'),W.get(p,'air')] for p in A.keys()|W.keys() if A.get(p)!=W.get(p) and C(p) not in E]
r['nb_recouverts']=len(r['recouverts']); r['recouverts']=r['recouverts'][:12]
if 'changes' in r: r['nb_changes']=len(r['changes']); r['changes']=r['changes'][:12]
print(json.dumps(r))
