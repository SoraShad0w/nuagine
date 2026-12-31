"""Génère le pack de ressources Nuagine (images originales) dans plugin/src/main/resources/pack.zip"""
import json, io, zipfile, os, random
from dessin import *
import dessin
P=TH['nuagine']; K='nuagine'; NS='assets/nuagine/'
F={}                                   # fichiers du pack
def png(path,im): b=io.BytesIO(); im.save(b,'PNG',optimize=True); F[path]=b.getvalue()
def js(path,o): F[path]=json.dumps(o,ensure_ascii=False,separators=(',',':')).encode()

# ---------- nouveaux objets ----------
UP=["....GG....","...GGGG...","..GGGGGG..",".GGGGGGGG.","GGGGGGGGGG","...GGGG...","...GGGG...","...GGGG..."]
LEFT=["....G....","...GG....","..GGGGGGG",".GGGGGGGG","..GGGGGGG","...GG....","....G...."]
CHECK=["........GG",".......GGG","......GGG.","GG...GGG..","GGG.GGG...",".GGGGG....","..GGG.....","...G......"]
PLUS=["...GGG...","...GGG...","...GGG...","GGGGGGGGG","GGGGGGGGG","GGGGGGGGG","...GGG...","...GGG...","...GGG..."]
def arrow(c,m=False): return lambda p: sprite([r[::-1] for r in LEFT] if m else LEFT,{'G':c})
def maison(p): v=Vox(); house(v,0,0,0,p); return v
def drapeau(p):
    v=Vox(); v.box(-2,0,-2,2,0,2,'#b9a0b4'); v.box(0,1,0,0,13,0,'#7a4d2a')
    for x in range(1,9): v.box(x,8+(x//3)%2,0,x,12+(x//3)%2,0,p['pop'])
    v.put(0,14,0,'#ffd04a'); return v
def porte(p):
    v=Vox(); v.box(0,0,0,7,13,1,'#b9a0b4'); v.box(1,0,0,6,12,1,'#ffe9a0',True); v.box(1,0,2,1,12,7,'#a86a3c'); v.put(1,6,6,'#ffd04a'); return v
def panneau(p):
    v=Vox(); v.box(5,0,1,6,6,1,'#7a4d2a'); v.box(0,6,1,11,12,2,'#d29a5e')
    for y in (8,10): v.box(2,y,3,9-(y==8)*2,y,3,'#7a4d2a')
    return v
def poubelle(p):
    v=Vox(); v.box(0,0,0,7,8,7,'#e2505a'); v.box(-1,9,-1,8,10,8,'#f07880'); v.box(3,11,3,4,11,4,'#ffc9cc')
    for x in (1,3,5): v.box(x,1,8,x,6,8,'#b43640')
    return v
def inter(on):
    def f(p):
        v=Vox(); v.box(0,0,0,13,2,6,'#6cbf5f' if on else '#d8606a'); x=8 if on else 0; v.box(x,3,0,x+5,5,6,'#ffffff'); return v
    return f
ICONS.update(maison=maison,drapeau=drapeau,porte=porte,panneau=panneau,poubelle=poubelle,oui=lambda p:sprite(CHECK,{'G':'#5fbf5a'},3),
  retour=arrow(P['accent']),prec=arrow(P['accent']),suiv=arrow(P['accent'],True),plus=lambda p:sprite(PLUS,{'G':'#5fbf5a'},2),on=inter(True),off=inter(False))
LAB.update(maison='Rejoindre',drapeau='Arrivée',porte='Visiteurs',panneau='Droits',poubelle='Effacer',oui='Confirmer',retour='',plus='',prec='',suiv='')

# ---------- îles de départ ----------
ILES={'cerisier':('Cerisier',{},4),
 'dune':('Dune',dict(grass=['#efd79a','#f6e2ab','#e6cb8a'],dirt=['#dcb876','#d0a866'],stone=['#c98f5e','#bb8050','#d69e6c'],leaves=['#7fae4a','#91c058','#6f9c3e'],trunk='#8a5a38',flower=['#e98a5a','#f6e2ab']),9),
 'givre':('Givre',dict(grass=['#f4fbff','#e6f3fb','#ffffff'],dirt=['#9fb4cc','#8fa5bf'],stone=['#8390b4','#7683a8','#96a2c4'],leaves=['#3f7f78','#4b9088','#e6f3fb'],trunk='#5b4438',flower=['#bfe6f7','#ffffff']),12)}
def cart_ile(k,c):
    def f(im,p):
        n,o,seed=ILES[k]; x,y,W,H=slot(c,0,3,5); x+=2;y+=2;W-=4;H-=4
        panel(im,(x,y,W,H),scene(W-4,H-4,p,seed,.8),p,rgb(p['edge']),6,(255,255,255))
        paste(im,fit(island(dict(p,**o),seed,8,False),p,W-10,H-46),x+W/2,y+H/2-14,(x+2,y+2,W-4,H-4))
        panel(im,(x+8,y+H-34,W-16,26),grad(W-20,22,[p['accent'],p['accent2']]),p,rgb(p['edge2']),4); text(im,(x+W/2,y+H-14),n,J(20),(255,255,255),rgb(p['edge2']))
    return f
def zone(c,r,w,h):
    def f(im,p):
        x,y,W,H=slot(c,r,w,h); panel(im,(x-4,y-4,W+8,H+8),p['card'][1],p,rgb(p['edge']),6)
        for i in range(w):
            for j in range(h): a,b,A,B=slot(c+i,r+j,1,1); panel(im,(a,b,A,B),'#fff8ee',p,rgb(p['slotb']),2)
    return f
def ligne(r,lab):
    def f(im,p):
        x,y,W,H=slot(0,r,8,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4); text(im,(x+16,y+H/2+7),lab,J(20),rgb(p['ink']),None,'ls')
        x,y,W,H=slot(8,r,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4)
    return f
def heros(c,r,w,h):
    def f(im,p):
        x,y,W,H=slot(c,r,w,h); x+=2;y+=2;W-=4;H-=4
        panel(im,(x,y,W,H),scene(W-4,H-4,p,9,1.1),p,rgb(p['edge']),6); paste(im,fit(island(p),p,W,H*1.25),x+W/2,y+H/2+16,(x+2,y+2,W-4,H-4))
    return f
MENUS={
 'principal':(None,None),
 'creation':('Choisis ton île',[cart_ile('cerisier',0),cart_ile('dune',3),cart_ile('givre',6),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'gestion':('Mon île',[heros(0,0,9,2),('maison',0,2,3,2),('team',3,2,3,2),('porte',6,2,3,2),('drapeau',0,4,3,1),('panneau',3,4,3,1),('poubelle',6,4,3,1),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'equipe':('Équipe',[zone(1,1,7,3),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'visites':('Visites',[zone(0,0,9,4),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'droits':('Droits',[ligne(0,'Ouvrir les portes'),ligne(1,'Boutons et leviers'),ligne(2,'Ouvrir les coffres'),ligne(3,'Animaux et villageois'),ligne(4,'Ramasser les objets'),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'confirmer':('Tu es sûr ?',[heros(0,0,9,3),('oui',0,3,4,2),('cross_grand',5,3,4,2)]),
}
ICONS['cross_grand']=ICONS['cross']; LAB['cross_grand']='Annuler'
# ---------- police des fonds ----------
prov=[{"type":"space","advances":{"\uE000":-24,"\uE001":-208,"\uE002":-1}}]; code=0xE100; apercus={}; N,LIG,COL=6,6,5
for m,(t,c) in MENUS.items():
    im=menu(K,t,c)
    hd=fini(im,N); apercus[m]=hd
    for i in range(LIG*COL):                    # tuiles de 42×40 pixels d'interface, ligne par ligne (256 points au plus par tuile)
        l,k=divmod(i,COL); x,y=k*42*N,l*40*N; q=hd.crop((x,y,min(x+42*N,hd.width),y+40*N)); z=(q.width-1,q.height//2)
        if not q.getpixel(z)[3]: q.putpixel(z,(255,255,255,1))      # fixe la largeur du caractère
        png(f'{NS}textures/font/{m}_{i}.png',q); prov.append({"type":"bitmap","file":f"nuagine:font/{m}_{i}.png","height":40,"ascent":31-40*l,"chars":[chr(code+i)]})
    code+=LIG*COL
js(NS+'font/menu.json',{"providers":prov})
# ---------- icônes ----------
js(NS+'items/vide.json',{"model":{"type":"minecraft:empty"}})
for n in ('on','off','prec','suiv','plus','oui','cross','maison'):
    a=fit(ICONS[n](P),P,30,30,3); q=Image.new('RGBA',(32,32),(0,0,0,0)); q.alpha_composite(a.crop((0,0,32,32)),(max(0,(32-a.width)//2),max(0,(32-a.height)//2)))
    png(f'{NS}textures/item/{n}.png',q); js(f'{NS}models/item/{n}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"nuagine:item/{n}"}}); js(f'{NS}items/{n}.json',{"model":{"type":"minecraft:model","model":f"nuagine:item/{n}"}})
# ---------- infobulle ----------
S=48; bg=Image.new('RGBA',(S,S),(0,0,0,0)); fr=bg.copy(); d=ImageDraw.Draw(bg); d.rectangle([9,9,S-10,S-10],fill=(44,16,32,255))
f=ImageDraw.Draw(fr); a,b=8,S-9; o=rgb('#f08a92')+(255,); g=rgb('#ffd9a8')+(255,)
for r in ([a+2,a,b-2,a],[a+2,b,b-2,b],[a,a+2,a,b-2],[b,a+2,b,b-2]): f.rectangle(r,fill=o)
for x in (a,b-1):
    for y in (a,b-1): f.rectangle([x,y,x+1,y+1],fill=g)
for n,q in (('background',bg),('frame',fr)):
    png(f'{NS}textures/gui/sprites/tooltip/nuagine_{n}.png',q); js(f'{NS}textures/gui/sprites/tooltip/nuagine_{n}.png.mcmeta',{"gui":{"scaling":{"type":"nine_slice","width":S,"height":S,"border":12,"stretch_inner":True}}})
js('pack.mcmeta',{"pack":{"description":{"text":"Nuagine","color":"#ff9fc0"},"min_format":75,"max_format":999}})
ic=scene(128,128,P,5,1); paste(ic,fit(island(P,4,6,False),P,104,110),64,64); png('pack.png',ic.convert('RGB'))
here=os.path.dirname(os.path.abspath(__file__)); out=here+'/../plugin/src/main/resources/pack.zip'
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
    for n in sorted(F): z.writestr(zipfile.ZipInfo(n,(2026,1,1,0,0,0)),F[n],zipfile.ZIP_DEFLATED)
print('pack',os.path.getsize(out)//1024,'Ko')
if __name__=='__main__' and os.environ.get('APERCU'):
    o=Image.new('RGB',(416*4,960),'#444')
    for i,im in enumerate(q.resize((416,480),Image.LANCZOS) for q in apercus.values()): o.paste(im,(416*(i%4),480*(i//4)),im)
    o.save(os.environ['APERCU'])
