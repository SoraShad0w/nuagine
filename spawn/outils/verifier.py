"""Compare le monde d'un serveur de test (arrete) au build. Usage : python3 verifier.py chemin/vers/nuagine_iles"""
import struct,zlib,glob,json,re,sys,math,os
D=json.load(open(os.path.dirname(os.path.abspath(__file__))+'/../spawn.json')); W={}
def rd(b,o,t):
    u=lambda f:struct.unpack_from('>'+f,b,o)[0]
    if t in(1,2,3,4,5,6): f,n={1:('b',1),2:('h',2),3:('i',4),4:('q',8),5:('f',4),6:('d',8)}[t]; return u(f),o+n
    if t==8: n=u('H'); return b[o+2:o+2+n].decode('utf8','replace'),o+2+n
    if t in(7,11,12): n=u('i'); f,z={7:('b',1),11:('i',4),12:('q',8)}[t]; return struct.unpack_from(f'>{n}{f}',b,o+4),o+4+n*z
    if t==9:
        k=b[o]; n=struct.unpack_from('>i',b,o+1)[0]; o+=5; l=[]
        for _ in range(n): v,o=rd(b,o,k); l.append(v)
        return l,o
    d={}
    while b[o]:
        k=b[o]; n,o=rd(b,o+1,8); d[n],o=rd(b,o,k)
    return d,o+1
mn=D['min'];mx=[mn[i]+D['size'][i]-1 for i in range(3)]
for f in glob.glob(sys.argv[1]+'/region/r.*.mca'):
    b=open(f,'rb').read()
    for i in range(1024):
        o=int.from_bytes(b[i*4:i*4+3],'big')*4096
        if not o: continue
        n=int.from_bytes(b[o:o+4],'big'); c,_=rd(zlib.decompress(b[o+5:o+4+n]),3,10)
        X,Z=c['xPos']*16,c['zPos']*16
        if X>mx[0] or X+15<mn[0] or Z>mx[2] or Z+15<mn[2]: continue
        for s in c['sections']:
            if 'block_states' not in s: continue
            p=[q['Name'][10:]+('['+','.join(f'{k}={v}' for k,v in sorted(q['Properties'].items()))+']' if 'Properties' in q else '') for q in s['block_states']['palette']]
            if len(p)==1 and p[0]=='air': continue
            d=s['block_states'].get('data'); bits=max(4,(len(p)-1).bit_length()); per=64//bits
            for k in range(4096):
                v=(d[k//per]>>(k%per*bits))&((1<<bits)-1) if d else 0
                if p[v]!='air': W[(X+(k&15),s['Y']*16+(k>>8),Z+(k>>4&15))]=p[v]
err=0;ex={}
E={tuple(b[:3]):b[3] for b in D['blocks']}
for p,b in E.items():
    m=re.match(r'([^[]+)(?:\[(.*)\])?',b); w=W.get(p,'air'); n=w.split('[')[0]; pr=set(re.findall(r'[\w]+=\w+',w))
    if n!=m[1] or not set((m[2] or '').split(',') if m[2] else [])<=pr: err+=1; ex.setdefault((b,w),p)
print('attendus',len(E),'dans le monde',len(W),'differents',err,'en trop',len(set(W)-set(E)),list(ex.items())[:8])
