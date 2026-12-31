"""Cherche les faces de deux cubes au même endroit et de couleurs différentes : elles scintillent en jeu. python3 pack/banc/scintille.py <dossier du pack>
Les faces cachées par un autre cube sont ignorées. Une seule image par modèle."""
import json,glob,sys,os
from PIL import Image
R=sys.argv[1]; tot=0
ax={'up':('x','z'),'down':('x','z'),'north':('x','y'),'south':('x','y'),'east':('z','y'),'west':('z','y')}; I={'x':0,'y':1,'z':2}
K={'up':(1,'to'),'down':(1,'from'),'south':(2,'to'),'north':(2,'from'),'east':(0,'to'),'west':(0,'from')}
def coul(e,f,p,T):
    F=e['faces'][f]; u,v=F['uv'][:2]; u2,v2=F['uv'][2:]; a,b=[I[c] for c in ax[f]]
    s=(p[a]-e['from'][a])/((e['to'][a]-e['from'][a]) or 1); t=(p[b]-e['from'][b])/((e['to'][b]-e['from'][b]) or 1)
    if f in('north','east'): s=1-s
    if f not in('up',): t=1-t
    W=T.width; return T.getpixel((min(W-1,int((u+(u2-u)*s)*W/16)),min(W-1,int((v+(v2-v)*t)*W/16))))
for fn in sorted(glob.glob(R+'/assets/*/models/**/*.json',recursive=True)):
    m=json.load(open(fn)); E=m.get('elements',[]); 
    if not E: continue
    ns,tx=[v for v in m['textures'].values()][0].split(':'); T=Image.open(f'{R}/assets/{ns}/textures/{tx}.png').convert('RGBA')
    for i,a in enumerate(E):
        for b in E[:i]:
            if a.get('rotation')!=b.get('rotation'): continue
            for f,(k,c) in K.items():
                if f not in a['faces'] or f not in b['faces'] or abs(a[c][k]-b[c][k])>.015: continue
                p=[j for j in range(3) if j!=k]; lo=[max(a['from'][j],b['from'][j]) for j in p]; hi=[min(a['to'][j],b['to'][j]) for j in p]
                if min(hi[0]-lo[0],hi[1]-lo[1])<=.1: continue
                v=a[c][k]+(.03 if c=='to' else -.03); n=d=0
                for x in range(8):
                    for y in range(8):
                        q=[0]*3; q[k]=v; q[p[0]]=lo[0]+(hi[0]-lo[0])*(x+.5)/8; q[p[1]]=lo[1]+(hi[1]-lo[1])*(y+.5)/8
                        if any(e.get('rotation')==a.get('rotation') and all(e['from'][j]<=q[j]<=e['to'][j] for j in range(3)) for e in E): continue
                        n+=1; A,B=coul(a,f,q,T),coul(b,f,q,T); d+=A[3]>10 and B[3]>10 and sum(abs(A[j]-B[j]) for j in range(3))>60
                if d>4: tot+=1; print(os.path.relpath(fn,R+'/assets'),f,'cubes',E.index(b),i,'plan',round(a[c][k],2),'zone',[round(z,1) for z in lo+hi],f'{d}/64')
print(tot,'zones')
