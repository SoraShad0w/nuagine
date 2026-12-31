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
def bloc(p):
    v=Vox(); rnd=random.Random(2)
    for x in range(10):
        for y in range(10):
            for z in range(10):
                if max(x,y,z)==9: v.put(x,y,z,rnd.choice(p['grass'] if y>7 or (y==7 and rnd.random()<.5) else p['dirt']))
    return v
def lanterne(p):
    v=Vox(); v.box(1,0,1,7,1,7,'#4a4458'); v.box(2,2,2,6,8,6,'#ffd45e',True); v.box(1,9,1,7,10,7,'#4a4458'); v.box(2,11,2,6,11,6,'#5d566e'); v.box(4,12,4,4,14,4,'#7d7690')
    for x in (1,7):
        for z in (1,7): v.box(x,2,z,x,8,z,'#5d566e')
    return v
POUSSE=["..PP..PP..",".PQQPPQQP.","PQPPQPPQPP","PPQPPPQPPP",".PPPQPPPP.","..PPTPPP..","....TT....","....TT....","...GTTG...","..GGGGGG.."]
BLE=["..J..J..J.",".JYJJYJJYJ",".JYJJYJJYJ",".YJYYJYYJY","..J..J..J.","..V..V..V.","..V.VV..V.","..VV.V.VV.","...VVVVV..","....VVV..."]
GEMME=["..BBBBBB..",".BWWMMMMB.","BWWMMMMMDB","BWMMMMMMDB",".BMMMMMDB.","..BMMMDB..","...BMDB...","....BB...."]
OEUF=["...WWW....","..WWWWW...",".WWPPWWWW.",".WWPPWWWW.","WWWWWWWPPW","WWWWWWWPPW","WWPPWWWWWW",".WPPWWWWS.",".WWWWWWSS.","...SSSS..."]
ICONS.update(bloc=bloc,lanterne=lanterne,pousse=lambda p:sprite(POUSSE,{'P':'#ff9fc0','Q':'#ffc6da','T':'#7a4d2a','G':'#83c571'}),ble=lambda p:sprite(BLE,{'J':'#ffce5a','Y':'#e0a030','V':'#7fae4a'}),
  gemme=lambda p:sprite(GEMME,{'B':'#3f9fc0','W':'#ffffff','M':'#8fe0ee','D':'#5fc0da'},3),oeuf=lambda p:sprite(OEUF,{'W':'#fff3e4','P':'#ff9fc0','S':'#e2c9bd'},4))
LAB.update(bloc='Blocs',pousse='Nature',ble='Cultures',gemme='Minerais',oeuf='Créatures',lanterne='Déco')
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
def bt(c,r,w,lab,vert=False):
    def f(im,p):
        x,y,W,H=slot(c,r,w,1); a,b=('#7cc46a','#4f9a4a') if vert else (p['accent'],p['accent2']); bord='#3a7a3c' if vert else p['edge2']
        panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,[a,b]),p,rgb(bord),4,mix(rgb(a),(255,255,255),.55)); text(im,(x+W/2,y+H/2+7),lab,J(20),(255,255,255),rgb(bord))
    return f
def bandeau(c,r,w,lab):          # étiquette à gauche, nombre écrit par le plugin à droite
    def f(im,p):
        x,y,W,H=slot(c,r,w,1); panel(im,(x+2,y+2,W-4,H-4),p['ink'],p,rgb(p['edge2']),4); text(im,(x+14,y+H/2+7),lab,J(20),(255,255,255),None,'ls')
    return f
def vitrine(im,p):               # grand cadre de l'objet choisi, case en (1,1)
    x,y,W,H=slot(0,0,3,4); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,p,21,.7),p,rgb(p['edge']),6)
    x,y,W,H=slot(1,1,1,1); panel(im,(x-10,y-10,W+20,H+20),'#fff8ee',p,rgb(p['edge2']),6)
def solde(im,p): panel(im,(190,288,180,24),p['ink'],p,rgb(p['edge2']),4)
def carte_metier(c,r,lab):       # objet en haut à gauche, barre posée par le plugin en dessous
    def f(im,p):
        x,y,W,H=slot(c,r,3,2); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),6,(255,255,255)); a,b,A,B=slot(c,r,1,1)
        panel(im,(a+5,b+5,A-6,B-6),'#fff8ee',p,rgb(p['slotb']),2); n=20
        while J(n).getlength(lab)>W-A-14: n-=1
        text(im,(x+A+6,y+B/2+9),lab,J(n),rgb(p['ink']),None,'ls')
    return f
def rang(r,lab):                 # amélioration : objet, nom, barre de 4 cases, bouton
    def f(im,p):
        x,y,W,H=slot(0,r,8,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4); text(im,(x+40,y+H/2+7),lab,J(19),rgb(p['ink']),None,'ls')
        x,y,W,H=slot(8,r,1,1); panel(im,(x+2,y+2,W-4,H-4),'#fff8ee',p,rgb(p['edge']),4)
    return f
def podium(im,p):
    x,y,W,H=slot(0,0,9,3); panel(im,(x+2,y+2,W-4,H-4),scene(W-8,H-8,p,33,1),p,rgb(p['edge']),6)
    for c,r,n,(a,b) in ((4,0,'1',('#ffd45e','#e0a030')),(2,1,'2',('#e6e2ee','#b9b3c8')),(6,1,'3',('#eab088','#c07c50'))):
        x,y,W,H=slot(c,r,1,1); panel(im,(x-6,y-6,W+12,H+12),'#fff8ee',p,rgb(p['edge2']),6); h=(2-r)*36-10
        panel(im,(x-16,y+H+6,W+32,h),grad(W+28,h-4,[a,b]),p,rgb(p['edge2']),4,(255,255,255)); text(im,(x+W/2,y+H+6+h/2+7),n,J(20),(255,255,255),rgb(p['edge2']))
BAS=[('retour',0,5,1,1),('cross',8,5,1,1)]
def heros(c,r,w,h):
    def f(im,p):
        x,y,W,H=slot(c,r,w,h); x+=2;y+=2;W-=4;H-=4
        panel(im,(x,y,W,H),scene(W-4,H-4,p,9,1.1),p,rgb(p['edge']),6); paste(im,fit(island(p),p,W,H*1.25),x+W/2,y+H/2+16,(x+2,y+2,W-4,H-4))
    return f
MENUS={
 'principal':(None,LAY['nuagine']+[solde]),
 'creation':('Choisis ton île',[cart_ile('cerisier',0),cart_ile('dune',3),cart_ile('givre',6),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'gestion':('Mon île',[heros(0,0,6,2),bandeau(0,1,6,'Niveau'),('haut',6,0,3,2),('maison',0,2,3,2),('team',3,2,3,2),('porte',6,2,3,2),('drapeau',0,4,3,1),('panneau',3,4,3,1),('poubelle',6,4,3,1),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'equipe':('Équipe',[zone(1,1,7,3),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'visites':('Visites',[zone(0,0,9,4),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'droits':('Droits',[ligne(0,'Ouvrir les portes'),ligne(1,'Boutons et leviers'),ligne(2,'Ouvrir les coffres'),ligne(3,'Animaux et villageois'),ligne(4,'Ramasser les objets'),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'confirmer':('Tu es sûr ?',[heros(0,0,9,3),('oui',0,3,4,2),('cross_grand',5,3,4,2)]),
 'boutique':('Boutique',[('bloc',0,0,3,2),('pousse',3,0,3,2),('ble',6,0,3,2),('gemme',0,2,3,2),('oeuf',3,2,3,2),('lanterne',6,2,3,2),bt(0,4,9,'Vendre mes objets'),*BAS,solde]),
 'rayon':('Boutique',[zone(0,0,9,5),*BAS,solde]),
 'quantite':('Boutique',[vitrine,bandeau(3,0,6,'Acheter'),bt(3,1,2,'1',True),bt(5,1,2,'16',True),bt(7,1,2,'64',True),bandeau(3,2,6,'Vendre'),bt(3,3,2,'1'),bt(5,3,2,'16'),bt(7,3,2,'Tout'),*BAS,solde]),
 'vente':('Vendre',[zone(0,0,9,4),bt(0,4,9,'Tout vendre',True),*BAS,solde]),
 'marche':('Marché',[zone(0,0,9,4),bt(0,4,3,'Vendre',True),bt(3,4,3,'Mes ventes'),bt(6,4,3,'Trier'),*BAS,solde]),
 'mesventes':('Mes ventes',[zone(0,0,9,4),bt(0,4,9,'Vendre un objet',True),*BAS,solde]),
 'mise':('Vendre',[vitrine,bandeau(3,0,6,'Prix'),bt(3,1,2,'+1',True),bt(5,1,2,'+10',True),bt(7,1,2,'+100',True),bt(3,2,2,'-1'),bt(5,2,2,'-10'),bt(7,2,2,'-100'),bt(3,3,6,'Écrire le prix'),bt(0,4,9,'Mettre en vente',True),*BAS,solde]),
 'metiers':('Métiers',[carte_metier(k%3*3,k//3*2,n) for k,n in enumerate(('Mineur','Bûcheron','Fermier','Éleveur','Chasseur','Pêcheur'))]+[bt(0,4,9,'Comment ça marche ?'),*BAS]),
 'quetes':('Quêtes',[carte_metier(k*3,0,'Du jour') for k in range(3)]+[bandeau(0,2,9,'Aventure'),zone(0,3,9,2),*BAS]),
 'classement':('Classement',[podium,zone(0,3,9,2),bt(2,5,5,'Ma place',True),*BAS]),
 'ameliorations':('Améliorer',[rang(k,n) for k,n in enumerate(('Zone','Équipe','Minerais','Cultures'))]+[bandeau(0,4,9,"Niveau de l'île"),*BAS,solde]),
 'niveau':('Niveau',[zone(0,0,9,4),bt(0,4,9,'Calculer le niveau',True),*BAS]),
}
ICONS['haut']=lambda p:sprite(UP,{'G':'#5fbf5a'},3); LAB['haut']='Améliorer'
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
# ---------- chiffres écrits par le plugin (largeurs reprises dans Menu.java) ----------
prov[0]['advances'].update({chr(0xE010+k):1<<k for k in range(8)})
fch=ImageFont.truetype(dessin.D+'/fonts/fredoka-bold.ttf',56)
for j,(c,w) in enumerate(zip('0123456789 ,Md✿',(6,)*10+(3,3,9,6,9))):
    q=Image.new('RGBA',(w*N,10*N),(0,0,0,0)); d=ImageDraw.Draw(q)
    if c=='✿':
        for a in range(5):
            x,y=w*N/2-4+15*math.cos(a*math.tau/5-math.pi/2),5*N-4+15*math.sin(a*math.tau/5-math.pi/2); d.ellipse([x-11,y-11,x+11,y+11],fill='#ff9fc0')
        x,y=w*N/2-4,5*N-4; d.ellipse([x-8,y-8,x+8,y+8],fill='#ffe08a')
    elif c!=' ': d.text((w*N/2,8*N),c,font=fch,fill='#ffffff',anchor='ms')
    if not q.getpixel((w*N-1,0))[3]: q.putpixel((w*N-1,0),(255,255,255,1))
    png(f'{NS}textures/font/c_{j}.png',q)
    for k,y in enumerate((145,39,75,57,111)): prov.append({"type":"bitmap","file":f"nuagine:font/c_{j}.png","height":10,"ascent":31-y,"chars":[chr(0xE800+k*32+j)]})
js(NS+'font/menu.json',{"providers":prov})
# ---------- icônes ----------
js(NS+'items/vide.json',{"model":{"type":"minecraft:empty"}})
for n in ('on','off','prec','suiv','plus','oui','cross','maison'):
    a=fit(ICONS[n](P),P,30,30,3); q=Image.new('RGBA',(32,32),(0,0,0,0)); q.alpha_composite(a.crop((0,0,32,32)),(max(0,(32-a.width)//2),max(0,(32-a.height)//2)))
    png(f'{NS}textures/item/{n}.png',q); js(f'{NS}models/item/{n}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"nuagine:item/{n}"}}); js(f'{NS}items/{n}.json',{"model":{"type":"minecraft:model","model":f"nuagine:item/{n}"}})
# ---------- barres de progression : gauche, milieu, droite × 0 à 4 quarts ----------
for b in 'gmd':
    for n in range(5):
        q=Image.new('RGBA',(64,64),(0,0,0,0)); d=ImageDraw.Draw(q); a,z=(6 if b=='g' else 0),(57 if b=='d' else 63)
        d.rectangle([a,20,z,43],fill=rgb(P['ink'])+(255,)); a+=4*(b=='g'); z-=4*(b=='d'); d.rectangle([a,24,z,39],fill=rgb('#a8707f')+(255,))
        if n: e=a+round((z-a+1)*n/4)-1; d.rectangle([a,24,e,39],fill=rgb('#7cc46a')+(255,)); d.rectangle([a,24,e,28],fill=rgb('#b5e6a2')+(255,))
        k=f'barre_{b}{n}'; png(f'{NS}textures/item/{k}.png',q); js(f'{NS}models/item/{k}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"nuagine:item/{k}"},"display":{"gui":{"scale":[1.125,1.125,1]}}}); js(f'{NS}items/{k}.json',{"model":{"type":"minecraft:model","model":f"nuagine:item/{k}"}})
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
    o=Image.new('RGB',(416*4,480*((len(apercus)+3)//4)),'#444')
    for i,im in enumerate(q.resize((416,480),Image.LANCZOS) for q in apercus.values()): o.paste(im,(416*(i%4),480*(i//4)),im)
    o.save(os.environ['APERCU'])
