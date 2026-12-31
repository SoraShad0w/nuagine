"""Pack de Nuagine : ses menus, les chiffres, les icônes et l'infobulle. Les autres plugins ont leur propre fonds.py ; Nuagine réunit tout au démarrage du serveur."""
from fonds import *
pack=Pack('nuagine'); NS=pack.ns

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
def cadre(c,r):                  # petite case vide, l'icône est posée par le plugin
    def f(im,p): x,y,W,H=slot(c,r,1,1); panel(im,(x+2,y+2,W-4,H-4),grad(W-8,H-8,p['card']),p,rgb(p['edge']),4,mix(rgb(p['card'][0]),(255,255,255),.45))
    return f
RAYONS=dict(blocs='Blocs',nature='Nature',cultures='Cultures',minerais='Minerais',creatures='Créatures',deco='Déco')      # clés de boutique.yml ; un autre rayon s'appelle « Boutique »
ILE=[('maison',0,2,3,2),('team',3,2,3,2),('porte',6,2,3,2),('drapeau',0,4,3,1),('panneau',3,4,3,1),('poubelle',6,4,3,1),*BAS]
MENUS={
 'principal':(None,LAY['nuagine']+[cadre(4,5),solde]),
 'creation':('Choisis ton île',[cart_ile('cerisier',0),cart_ile('dune',3),cart_ile('givre',6),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'gestion':('Mon île',[heros(0,0,6,2),bandeau(0,1,6,'Niveau'),('haut',6,0,3,2),*ILE]),
 'gestion_ambiance':('Mon île',[heros(0,0,3,2),bandeau(0,1,3,'Niveau'),('ambiance',3,0,3,2),('haut',6,0,3,2),*ILE]),
 'equipe':('Équipe',[zone(1,1,7,3),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'visites':('Visites',[zone(0,0,9,4),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'inviter':('Inviter',[zone(0,0,9,4),*BAS]),
 'droits':('Droits',[ligne(0,'Ouvrir les portes'),ligne(1,'Boutons et leviers'),ligne(2,'Ouvrir les coffres'),ligne(3,'Animaux et villageois'),ligne(4,'Ramasser les objets'),('retour',0,5,1,1),('cross',8,5,1,1)]),
 'confirmer':('Tu es sûr ?',[heros(0,0,9,3),('oui',0,3,4,2),('cross_grand',5,3,4,2)]),
 'boutique':('Boutique',[('bloc',0,0,3,2),('pousse',3,0,3,2),('ble',6,0,3,2),('gemme',0,2,3,2),('oeuf',3,2,3,2),('lanterne',6,2,3,2),bt(0,4,9,'Vendre mes objets'),*BAS,solde]),
 'rayon':('Boutique',[zone(0,0,9,5),*BAS,solde]),
 **{'rayon_'+k:(t,[zone(0,0,9,5),*BAS,solde]) for k,t in RAYONS.items()},
 'quantite':('Acheter ou vendre',[vitrine,bandeau(3,0,6,'Acheter'),bt(3,1,2,'1',True),bt(5,1,2,'16',True),bt(7,1,2,'64',True),bandeau(3,2,6,'Vendre'),bt(3,3,2,'1'),bt(5,3,2,'16'),bt(7,3,2,'Tout'),*BAS,solde]),
 'vente':('Vendre mes objets',[zone(0,0,9,4),bt(0,4,9,'Tout vendre',True),*BAS,solde]),
 'marche':('Marché',[zone(0,0,9,4),bt(0,4,3,'Vendre',True),bt(3,4,3,'Mes ventes'),bt(6,4,3,'Trier'),*BAS,solde]),
 'mesventes':('Mes ventes',[zone(0,0,9,4),bt(0,4,9,'Vendre un objet',True),*BAS,solde]),
 'mise':('Mettre en vente',[vitrine,bandeau(3,0,6,'Prix'),bt(3,1,2,'+1',True),bt(5,1,2,'+10',True),bt(7,1,2,'+100',True),bt(3,2,2,'-1'),bt(5,2,2,'-10'),bt(7,2,2,'-100'),bt(3,3,6,'Écrire le prix'),bt(0,4,9,'Mettre en vente',True),*BAS,solde]),
 'activites':('Activités',[zone(0,0,9,5),*BAS]),
}
for m,(t,c) in MENUS.items(): pack.fond(m,t,c)
# ---------- chiffres écrits par le plugin (largeurs reprises dans Menu.java) ----------
prov=[{"type":"space","advances":{"\uE002":-1,**{chr(0xE010+k):1<<k for k in range(8)}}}]
for j,(c,w) in enumerate(zip('0123456789 ,Md✿',(6,)*10+(3,3,9,6,9))):
    q=Image.new('RGBA',(w*N,10*N),(0,0,0,0)); d=ImageDraw.Draw(q)
    if c=='✿':
        for a in range(5):
            x,y=w*N/2-4+15*math.cos(a*math.tau/5-math.pi/2),5*N-4+15*math.sin(a*math.tau/5-math.pi/2); d.ellipse([x-11,y-11,x+11,y+11],fill='#ff9fc0')
        x,y=w*N/2-4,5*N-4; d.ellipse([x-8,y-8,x+8,y+8],fill='#ffe08a')
    elif c!=' ': textes.chiffre(q,w,N,c)
    if not q.getpixel((w*N-1,0))[3]: q.putpixel((w*N-1,0),(255,255,255,1))
    pack.png(f'{NS}textures/font/c_{j}.png',q)
    for k,y in enumerate((145,40,76,58,112)): prov.append({"type":"bitmap","file":f"nuagine:font/c_{j}.png","height":10,"ascent":31-y,"chars":[chr(0xE800+k*32+j)]})
# nombres foncés et barres des cartes, une hauteur par rangée de cases (Dessin.java)
for j,c in enumerate('0123456789%'):
    pack.png(f'{NS}textures/font/n_{j}.png',textes.mot(' %' if c=='%' else c,18,11 if c=='%' else 6,12,9,rgb(P['ink']),N))
    for r in range(6): prov.append({"type":"bitmap","file":f"nuagine:font/n_{j}.png","height":12,"ascent":31-45-18*r,"chars":[chr(0xEB00+r*16+j)]})
for e in range(6):           # 32 pixels au plus : le jeu n'affiche pas une image de plus de 256 points
    w=N<<e; q=Image.new('RGBA',(w,5*N),rgb('#6fbf5c')+(255,)); d=ImageDraw.Draw(q); d.rectangle([0,0,w,N-1],fill=rgb('#b5e6a2')+(255,)); d.rectangle([0,4*N,w,5*N],fill=rgb('#4f9a4a')+(255,)); pack.png(f'{NS}textures/font/b_{e}.png',q)
    for r in range(6): prov.append({"type":"bitmap","file":f"nuagine:font/b_{e}.png","height":5,"ascent":31-41-18*r,"chars":[chr(0xED00+r*8+e)]})
pack.png(f'{NS}textures/font/voile.png',Image.new('RGBA',(18*N,18*N),rgb('#fdeee3')+(158,)))      # bouton éteint : une case pâlie
for r in range(6): prov.append({"type":"bitmap","file":"nuagine:font/voile.png","height":18,"ascent":31-35-18*r,"chars":[chr(0xEE00+r)]})
pack.js(NS+'font/chiffres.json',{"providers":prov})
# ---------- icônes ----------
pack.js(NS+'items/vide.json',{"model":{"type":"minecraft:empty"}})
for n in ('on','off','prec','suiv','plus','oui','cross','maison'):
    a=fit(ICONS[n](P),P,30,30,3); q=Image.new('RGBA',(32,32),(0,0,0,0)); q.alpha_composite(a.crop((0,0,32,32)),(max(0,(32-a.width)//2),max(0,(32-a.height)//2)))
    pack.icone(n,q)
q=Image.new('RGBA',(32,32),(0,0,0,0)); d=ImageDraw.Draw(q)            # nuage : contour, ombre rose, puis lumière
for m,dy,c in ((2,0,'#b4567e'),(0,0,'#ffb0cb'),(0,-3,'#ffffff')):
    for x,y,r in ((8,19,5),(14,14,7),(22,17,6),(26,20,3)): d.ellipse([x-r-m,max(y-r-m+(dy and 1),0),x+r+m-1,y+r+m-1+dy],fill=c)
    d.rectangle([8-m,18,26+m-1,23+m+dy],fill=c)
pack.icone('nuage',q); pack.icone('nuage_pale',Image.composite(Image.blend(q,Image.new('RGBA',q.size,rgb('#fdeee3')+(255,)),.6),Image.new('RGBA',q.size,(0,0,0,0)),q.getchannel('A')))
CADENAS=["...GGGG...","..G....G..","..G....G..",".OOOOOOOO.",".OHHHHHHO.",".OOOKKOOO.",".OOOKKOOO.",".OOOOOOOO."]
q=Image.new('RGBA',(32,32),(0,0,0,0)); a=plate(CADENAS,'#cdb5b2','#f3e6e0','#6a5460'); q.alpha_composite(a,((32-a.width)//2,(32-a.height)//2)); pack.icone('cadenas',q)
# ---------- barres de progression : gauche, milieu, droite × 0 à 4 quarts ----------
for b in 'gmd':
    for n in range(5):
        q=Image.new('RGBA',(64,64),(0,0,0,0)); d=ImageDraw.Draw(q); a,z=(6 if b=='g' else 0),(57 if b=='d' else 63)
        d.rectangle([a,20,z,43],fill=rgb(P['ink'])+(255,)); a+=4*(b=='g'); z-=4*(b=='d'); d.rectangle([a,24,z,39],fill=rgb('#a8707f')+(255,))
        if n: e=a+round((z-a+1)*n/4)-1; d.rectangle([a,24,e,39],fill=rgb('#7cc46a')+(255,)); d.rectangle([a,24,e,28],fill=rgb('#b5e6a2')+(255,))
        pack.icone(f'barre_{b}{n}',q,deborde=True,display={"gui":{"scale":[1.125,1.125,1]}})
# ---------- infobulle ----------
S=48; bg=Image.new('RGBA',(S,S),(0,0,0,0)); fr=bg.copy(); d=ImageDraw.Draw(bg); d.rectangle([9,9,S-10,S-10],fill=(44,16,32,255))
f=ImageDraw.Draw(fr); a,b=8,S-9; o=rgb('#f08a92')+(255,); g=rgb('#ffd9a8')+(255,)
for r in ([a+2,a,b-2,a],[a+2,b,b-2,b],[a,a+2,a,b-2],[b,a+2,b,b-2]): f.rectangle(r,fill=o)
for x in (a,b-1):
    for y in (a,b-1): f.rectangle([x,y,x+1,y+1],fill=g)
for n,q in (('background',bg),('frame',fr)):
    pack.png(f'{NS}textures/gui/sprites/tooltip/nuagine_{n}.png',q); pack.js(f'{NS}textures/gui/sprites/tooltip/nuagine_{n}.png.mcmeta',{"gui":{"scaling":{"type":"nine_slice","width":S,"height":S,"border":12,"stretch_inner":True}}})
pack.js('pack.mcmeta',{"pack":{"description":{"text":"Yunori","color":"#ff9fc0"},"min_format":75,"max_format":999}})
ic=scene(128,128,P,5,1); paste(ic,fit(island(P,4,6,False),P,104,110),64,64); pack.png('pack.png',ic.convert('RGB'))
pack.ecrire(os.path.dirname(os.path.abspath(__file__))+'/../plugin/src/main/resources/pack.zip')
