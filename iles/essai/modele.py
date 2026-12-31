"""Essai technique : l'arbre et l'esprit en item_display. python3 iles/essai/modele.py <dossier du pack> <dossier du datapack>
Sans le pack, chaque pièce est une bûche ou des feuilles de cerisier étirées : l'échelle est choisie pour ce cas, et le modèle du pack en tient compte."""
import sys, os, json, random
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))+'/../outils')
from images import arbre, parer, fleur_max, esprit, ROSES, TRONC, rgb, mul
from PIL import Image
NS='nuagine_iles'; T=256; PX=8; ROSE={rgb(c) for c in ROSES}; BOIS={rgb(c) for c in TRONC}|{rgb('#7a4d2a')}
im=Image.new('RGBA',(T,T)); rnd=random.Random(2); teintes={}
def tuile(ox,oy,cols,n=8):                # n×n cubes de 8 points, chacun d'une teinte, avec un grain et un bord plus sombre
    for i in range(n):
        for j in range(n):
            c=rgb(rnd.choice(cols))
            for x in range(PX):
                for y in range(PX): im.putpixel((ox+i*PX+x,oy+j*PX+y),mul(c,rnd.uniform(.95,1.03)*(.96 if x==PX-1 or y==PX-1 else 1))+(255,))
tuile(0,0,ROSES); tuile(64,0,TRONC)
def zone(c,w,h,g):                        # (x, y, largeur, hauteur) dans la texture
    w,h=round(w*PX),round(h*PX)
    if c in ('rose','bois'): a=0 if c=='rose' else 64; return a+g[0]%9*PX%(65-w)//PX*PX,g[1]%9*PX%(65-h)//PX*PX,w,h
    if c not in teintes:
        k=len(teintes); x,y=k%8*32,64+k//8*32; assert y<T; teintes[c]=(x,y)
        for i in range(32):
            for j in range(32): im.putpixel((x+i,y+j),mul(c,rnd.uniform(.96,1.02))+(255,))
    x,y=teintes[c]; return x,y,min(w,32),min(h,32)
def mat(c): return 'rose' if c in ROSE else 'bois' if c in BOIS else c
def boites(v,tout):
    m={k:mat(c[0]) for k,c in v.items()}; vu=set(); vois=((1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1))
    for k in sorted(m):
        if k in vu or all((k[0]+a,k[1]+b,k[2]+c) in tout for a,b,c in vois): continue
        a,b=list(k),list(k); ok=lambda a,b:all((x,y,z) not in vu and m.get((x,y,z))==m[k] for x in range(a[0],b[0]+1) for y in range(a[1],b[1]+1) for z in range(a[2],b[2]+1))
        for ax in (2,0,1):
            while b[ax]-a[ax]<7:
                n=b[:]; n[ax]+=1; s=a[:]; s[ax]=n[ax]
                if not ok(s,n): break
                b=n
        vu|={(x,y,z) for x in range(a[0],b[0]+1) for y in range(a[1],b[1]+1) for z in range(a[2],b[2]+1)}; yield m[k],a,b
def ecrire(chemin,o): os.makedirs(os.path.dirname(chemin),exist_ok=True); json.dump(o,open(chemin,'w'),separators=(',',':'))
cas={'cherry_log':[],'cherry_leaves':[]}; total={}
def modele(nom,v,tout,base,cube,plein=.85):
    """Écrit le modèle ; renvoie (objet, nom, centre, échelle) en blocs. cube = taille d'un petit cube en blocs."""
    lo=[min(k[i] for k in v) for i in range(3)]; hi=[max(k[i] for k in v)+1 for i in range(3)]
    C=[(lo[i]+hi[i])/2 for i in range(3)]; S=[(hi[i]-lo[i])*plein for i in range(3)]; el=[]; faces=0
    if base=='cherry_log': S[0]*=.42; S[1]/=plein; S[2]*=.42                        # sans le pack : un tronc mince, sans compter les racines
    f=[k for k,c in v.items() if mat(c[0])=='rose']
    if '/' in nom and base=='cherry_leaves' and len(f)>12:              # sans le pack : le cube suit le feuillage, pas ce qui pend dessous
        a=[min(k[i] for k in f) for i in range(3)]; b=[max(k[i] for k in f)+1 for i in range(3)]; C=[(a[i]+b[i])/2 for i in range(3)]; S=[(b[i]-a[i])*plein for i in range(3)]
    S=[max(S[i],(hi[i]-C[i])/1.49,(C[i]-lo[i])/1.49) for i in range(3)]      # un modèle va au plus de -16 à 32 : une fois et demie le cube de chaque côté
    for c,a,b in boites(v,tout):
        b=[q+1 for q in b]; F={}
        for f,ax,s in (('south',2,1),('north',2,-1),('east',0,1),('west',0,-1),('up',1,1),('down',1,-1)):
            u,w=((0,1) if ax==2 else (2,1) if ax==0 else (0,2)); e=b[ax] if s>0 else a[ax]-1; vis=False
            for i in range(a[u],b[u]):
                for j in range(a[w],b[w]):
                    q=[0]*3; q[ax]=e; q[u]=i; q[w]=j; vis|=tuple(q) not in tout
            if vis: x,y,W,H=zone(c,b[u]-a[u],b[w]-a[w],(a[0]+a[2]*3+40*3,a[1]+a[0]+40*3)); k=16/T; F[dict(south='north',north='south',east='west',west='east').get(f,f)]={'uv':[x*k,y*k,(x+W)*k,(y+H)*k],'texture':'#0'}
        if not F: continue
        p=lambda q,i:(q-C[i])/S[i]*16
        el.append({'from':[round(8-p(b[0],0),4),round(8+p(a[1],1),4),round(8-p(b[2],2),4)],'to':[round(8-p(a[0],0),4),round(8+p(b[1],1),4),round(8-p(a[2],2),4)],'faces':F}); faces+=len(F)
        assert all(-16<=q<=32 for q in el[-1]['from']+el[-1]['to']),nom
    ecrire(f'{PACK}/assets/{NS}/models/{nom}.json',{'textures':{'0':f'{NS}:item/arbre','particle':f'{NS}:item/arbre'},'elements':el}); cas[base].append(nom); total[nom]=(len(el),faces)
    return base,nom,[(C[0]-.5)*cube,(C[1]-1)*cube,(C[2]-.5)*cube],[q*cube for q in S]
def arbre_pieces(age,br):
    sep={}; v=arbre(age,br,sep=sep)
    if age>2: parer(v,age,br,sep)
    if age==7:
        fleur_max(v)
        for p in sep.values():
            for k in p: p[k]=v[k]
    return [modele(f'arbre/{age}_{n}',p,v,'cherry_log' if n=='tronc' and age>1 else 'cherry_leaves',.5) for n,p in sep.items()]
def poser(l,x,y,z,tag,k=1,lum='brightness:{sky:15,block:7},',vue=4,sur=0):
    f=lambda q:'['+','.join('%.4ff'%i for i in q)+']'
    return [f'summon item_display {x} {y} {z} {{Tags:["essai","{tag}"],view_range:{vue}f,{lum}item:{{id:"minecraft:{b}",components:{{"minecraft:custom_model_data":{{strings:["{n}"]}}}}}},item_display:"none",transformation:{{translation:{f([q*k for q in c])},left_rotation:[0f,0f,0f,1f],scale:{f([q*k for q in s])},right_rotation:[0f,0f,0f,1f]}}}}' for b,n,c,s in l]
def grandir(l,x,y,z,k,ticks): 
    f=lambda q:'['+','.join('%.4ff'%i for i in q)+']'
    return [f'execute as @e[tag=grandit,nbt={{item:{{components:{{"minecraft:custom_model_data":{{strings:["{n}"]}}}}}}}}] run data merge entity @s {{start_interpolation:0,interpolation_duration:{ticks},transformation:{{translation:{f([q*k for q in c])},scale:{f([q*k for q in s])}}}}}' for b,n,c,s in l]
if __name__=='__main__':
    PACK,DATA=sys.argv[1:3]
    A={1:arbre_pieces(1,None),4:arbre_pieces(4,(1,2,1,2)),7:arbre_pieces(7,(5,3,4,3))}; E={n:[modele(f'esprit/{n}',v,v,'cherry_leaves',.085)] for n in (1,2,3) for v in [esprit('bouton',n)]}
    os.makedirs(f'{PACK}/assets/{NS}/textures/item',exist_ok=True); im.save(f'{PACK}/assets/{NS}/textures/item/arbre.png')
    for b,l in cas.items(): ecrire(f'{PACK}/assets/minecraft/items/{b}.json',{'model':{'type':'minecraft:select','property':'minecraft:custom_model_data','index':0,'cases':[{'when':n,'model':{'type':'minecraft:model','model':f'{NS}:{n}'}} for n in l],'fallback':{'type':'minecraft:model','model':f'minecraft:block/{b}'}}})
    ecrire(f'{PACK}/pack.mcmeta',{'pack':{'description':'Yunori, essai arbre','min_format':75,'max_format':75}}); ecrire(f'{DATA}/pack.mcmeta',{'pack':{'description':'essai','min_format':94,'max_format':99}})
    F={'decor':['kill @e[tag=essai]','fill -14 99 -24 90 99 24 grass_block','fill 58 100 -4 64 103 4 white_terracotta hollow','fill 57 104 -5 65 104 5 dark_prismarine','fill 60 105 -5 62 105 5 dark_prismarine','setblock 58 100 0 air','setblock 58 101 0 air','setblock 58 102 0 lantern'],
       'arbres':['kill @e[tag=essai]']+poser(A[1],0.5,100,.5,'a1')+poser(A[4],22.5,100,.5,'a4')+poser(A[7],52.5,100,.5,'a7')+poser(E[1],2,100.6,2,'e')+poser(E[2],25.5,100.8,3,'e')+poser(E[3],56.5,101,5.5,'e'),
       'naturelle':['kill @e[tag=a7]']+poser(A[7],52.5,100,.5,'a7',lum=''),'forte':['kill @e[tag=a7]']+poser(A[7],52.5,100,.5,'a7',lum='brightness:{sky:15,block:15},'),
       'petit':['kill @e[tag=a7]','kill @e[tag=grandit]']+poser(A[7],52.5,100,.5,'grandit',k=.4),'pousse':grandir(A[7],0,0,0,1,60)}
    for n,l in F.items(): os.makedirs(f'{DATA}/data/essai/function',exist_ok=True); open(f'{DATA}/data/essai/function/{n}.mcfunction','w').write('\n'.join(l)+'\n')
    for n,(a,b) in total.items(): print(f'{n:18} {a:5} cubes {b:5} faces')
    print('pièces :',{k:len(v) for k,v in A.items()},'texture',len(teintes),'teintes ; pack',sum(os.path.getsize(os.path.join(d,f)) for d,_,fs in os.walk(PACK) for f in fs)//1024,'Ko')
