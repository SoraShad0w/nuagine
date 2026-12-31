#!/usr/bin/env python3
"""Contrôle positions.yml contre le build : place libre, sol, regard, portée du clic, accès à pied, textes visibles et bien adossés.
Usage : python3 spawn.py && python3 outils/verifier_positions.py   (il faut PyYAML)"""
import json,math,os,re,sys,yaml
ici=os.path.dirname(os.path.abspath(__file__))+'/..'; P=yaml.safe_load(open(ici+'/positions.yml'))
W={tuple(q[:3]):q[3] for q in json.load(open(ici+'/spawn.json'))['blocks']}
faux=[]; n=0
def dit(nom,v,plus=''):
    global n; n+=1
    if not v: faux.append(nom); print('NON',nom,plus)
VIDE=re.compile(r'^(light\[|short_|fern|tall_|.*tulip|allium|lily_of|oxeye|cornflower|azure|pink_petals|vine|.*_roots|dandelion|water|.*button|iron_chain|lightning_rod)')
def boites(x,y,z):
    b=W.get((x,y,z))
    if not b or VIDE.match(b): return []
    o=lambda *q:(x+q[0],y+q[1],z+q[2],x+q[3],y+q[4],z+q[5])
    if 'carpet' in b: return [o(0,0,0,1,.0625,1)]
    if 'lantern' in b and 'sea' not in b: return [o(.3,.0,.3,.7,.65,.7)]
    if b.startswith('potted'): return [o(.3,0,.3,.7,.4,.7)]
    if '_pane' in b or '_fence' in b:
        l,h=(.0625,1) if '_pane' in b else (.125,1.5); r=[o(.5-l,0,.5-l,.5+l,h,.5+l)]
        for c,q in(('west',(0,0,.5-l,.5,h,.5+l)),('east',(.5,0,.5-l,1,h,.5+l)),('north',(.5-l,0,0,.5+l,h,.5)),('south',(.5-l,0,.5,.5+l,h,1))):
            if c+'=true' in b: r.append(o(*q))
        return r
    if 'type=bottom' in b: return [o(0,0,0,1,.5,1)]
    if 'type=top' in b: return [o(0,.5,0,1,1,1)]
    if 'trapdoor' in b: return [o(0,0,0,1,1,1) if 'open=true' in b else o(0,.8,0,1,1,1) if 'half=top' in b else o(0,0,0,1,.2,1)]
    return [o(0,0,0,1,1,1)]             # escaliers et reste : comptés pleins, par prudence
def touche(a):                         # blocs qui entrent dans un volume
    e=1e-4; r=range
    return [(x,y,z,W[(x,y,z)]) for x in r(math.floor(a[0]),math.floor(a[3])+1) for y in r(math.floor(a[1])-1,math.floor(a[4])+1) for z in r(math.floor(a[2]),math.floor(a[5])+1)
        for q in boites(x,y,z) if q[0]<a[3]-e and q[3]>a[0]+e and q[1]<a[4]-e and q[4]>a[1]+e and q[2]<a[5]-e and q[5]>a[2]+e]
def ligne(a,b,t=0):                    # rien entre deux points, en s'arrêtant t blocs avant
    d=math.dist(a,b); k=max(1,int((d-t)/.05))
    for i in range(k+1):
        p=[a[j]+(b[j]-a[j])*i*.05/d for j in range(3)]; g=[math.floor(v) for v in p]
        if any(q[0]<p[0]<q[3] and q[1]<p[1]<q[4] and q[2]<p[2]<q[5] for y in(g[1],g[1]-1) for q in boites(g[0],y,g[2])): return (tuple(g),W.get(tuple(g)))
def debout(nom,p,l=.6,h=1.95):
    x,y,z=p; v=touche((x-l/2,y,z-l/2,x+l/2,y+h,z+l/2)); dit(nom+' : place libre',not v,v[:3])
    dit(nom+' : sol plein sous les pieds',any(abs(q[4]-y)<1e-6 and q[0]<=x<=q[3] and q[2]<=z<=q[5] for k in(0,1) for q in boites(math.floor(x),math.floor(y-1e-6),math.floor(z))))
# ---------- à pied depuis l'arrivée ----------
def haut(x,y,z): return max((q[4] for q in boites(x,y,z)),default=None)
def pieds(x,z,h):
    for y in range(math.floor(h+1.25),math.floor(h)-4,-1):
        H=haut(x,y,z)
        if H and H<=h+1.25 and H-y<=1 and not touche((x+.2,H,z+.2,x+.8,H+1.8,z+.8)): return H
vu={(0,12,101)}; f=[(0,12,101)]
while f:
    x,z,h=f.pop()
    for i,j in((1,0),(-1,0),(0,1),(0,-1)):
        if abs(x+i)>76 or abs(z+j)>60: continue
        H=pieds(x+i,z+j,h); q=(x+i,z+j,H)
        if H and q not in vu: vu.add(q); f.append(q)
def acces(nom,c): dit(nom+' : client accessible à pied',(math.floor(c[0]),math.floor(c[2]),c[1]) in vu)
def cap(a,b): return math.degrees(math.atan2(-(b[0]-a[0]),b[2]-a[2]))
def ecart(a,b): return abs((a-b+180)%360-180)
def yeux(p): return (p[0],p[1]+1.62,p[2])
def libre_tournant(nom,t): (x,y,z),(l,h)=t['position'],t['place']; v=touche((x-l/2,y,z-.05,x+l/2,y+h,z+.05))+touche((x-.05,y,z-l/2,x+.05,y+h,z+l/2)); dit(nom+' : texte dégagé',not v,v[:3])
for k,p in P['pnj'].items():
    k='pnj '+k; a,c=p['position'],p['client']; debout(k,a); debout(k+' (client)',c); acces(k,c); libre_tournant(k,p['texte'])
    dit(k+' : regarde le client',ecart(p['regard'][0],cap(a,c))<1 and abs(p['regard'][1]-math.degrees(math.atan2(a[1]-c[1],math.hypot(c[0]-a[0],c[2]-a[2]))))<1)
    l,h=p['clic']; d=max(0,math.hypot(c[0]-a[0],c[2]-a[2])-l/2); dit(k+' : à portée de clic (3 blocs)',d<=2.9,d); dit(k+' : visage visible',not ligne(yeux(c),yeux(a),.3),ligne(yeux(c),yeux(a),.3))
    m=(a[0],a[1]+p['texte']['position'][1]-a[1]+.2,a[2]); dit(k+' : texte visible',not ligne(yeux(c),m),ligne(yeux(c),m))
for i,p in P['podium'].items():
    k=f'podium {i}'; debout(k,p['position']); acces(k,p['client']); libre_tournant(k,p['texte']); dit(k+' : tourné vers le client',ecart(p['regard'][0],cap(p['position'],p['client']))<1); dit(k+' : visible',not ligne(yeux(p['client']),yeux(p['position']),.3))
for groupe,adosse in(('textes',False),('classement',True),('legendes',True)):
    for k,t in P[groupe].items():
        (x,y,z),(l,h),c=t['position'],t['place'],t['client']; r=math.radians(t['regard'][0]); fx,fz=round(-math.sin(r)),round(math.cos(r)); k=f'{groupe} {k}'
        A=[(x+fz*u*l/2,y+v*h,z+fx*u*l/2) for u in(-.98,-.5,0,.5,.98) for v in(.02,.5,.98)]
        v=touche((min(p[0] for p in A)-.03,y,min(p[2] for p in A)-.03,max(p[0] for p in A)+.03,y+h,max(p[2] for p in A)+.03)); dit(k+' : place libre',not v,v[:3])
        if adosse: dit(k+' : adossé partout',all(any(q[0]<=p[0]-fx*.1<=q[3] and q[1]<=p[1]<=q[4] and q[2]<=p[2]-fz*.1<=q[5] for q in boites(math.floor(p[0]-fx*.1),math.floor(p[1]),math.floor(p[2]-fz*.1))) for p in A))
        acces(k,c); debout(k+' (client)',c); dit(k+' : du bon côté',ecart(t['regard'][0],cap((x,y,z),c))<60)
        m=[b for p in A for b in [ligne(yeux(c),(p[0]+fx*.05,p[1],p[2]+fz*.05))] if b]; dit(k+' : visible en entier',not m,m[:3])
for k,z in P['zones'].items():
    a,b=z['min'],z['max']; v=[(x,y,q) for x in range(a[0],b[0]+1) for y in range(a[1],b[1]+1) for q in range(a[2],b[2]+1) if boites(x,y,q)]; dit(f'zone {k} : vide',not v,v[:4]); dit(f'zone {k} : on y entre à pied',any((x,q,a[1]) in vu for x in range(a[0],b[0]+1) for q in range(a[2],b[2]+1)))
print(f'{n-len(faux)} contrôles réussis sur {n}'); sys.exit(bool(faux))
