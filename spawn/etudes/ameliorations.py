# Maquettes de quatre améliorations du spawn, à choisir par la personne. Écrit un datapack d'essai dans le dossier courant : /function maq:boutique, belvedere, promenade, podium. Lancer spawn.py avant (il écrit spawn.json).
# Pour un serveur de test seulement. « nuaginespawn poser » remet le build d'origine.
import os,json,math,collections
B={tuple(q[:3]):q[3] for q in json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','spawn.json')))['blocks']}
F=collections.defaultdict(list); cur=['']
def s(x,y,z,b): F[cur[0]].append(f'setblock {x} {y} {z} minecraft:{b}')
def n(p): return B.get(p,'air').split('[')[0]
# --- 1. boutique : interieur propre au lieu
cur[0]='boutique'
for x in range(-25,-18):
    for z in range(-18,-11):
        s(x,101,z,'spruce_planks' if x in(-25,-19) or z in(-18,-12) else 'cherry_planks' if (x+z)%2 else 'stripped_cherry_wood')
for z in range(-18,-11):                                      # mur du fond : etageres pleines
    s(-25,102,z,'barrel[facing=east]' if z%2 else 'chiseled_bookshelf[facing=east,slot_0_occupied=true,slot_2_occupied=true,slot_4_occupied=true]')
    if z not in(-17,-13): s(-25,103,z,{-18:'decorated_pot',-16:'pink_candle[candles=4,lit=true]',-15:'cake',-14:'decorated_pot',-12:'white_candle[candles=3,lit=true]'}[z]); s(-25,104,z,'dark_oak_trapdoor[facing=east,half=top,open=false]'); s(-25,105,z,{-18:'potted_cherry_sapling',-16:'potted_allium',-15:'potted_pink_tulip',-14:'potted_azalea_bush',-12:'potted_flowering_azalea_bush'}[z])
    else: s(-25,103,z,'potted_flowering_azalea_bush' if z==-17 else 'potted_cherry_sapling')
for z,f in((-18,'south'),(-12,'north')):                      # cotes : fleurs en caisses, tissus
    for x,b in((-24,'composter[level=7]'),(-23,'barrel[facing=up]'),(-22,'barrel[facing=up]'),(-20,'composter[level=7]')): s(x,102,z,b)
    for x,b in((-24,'peony[half=lower]'),(-23,'potted_red_tulip'),(-22,'pink_candle[candles=3,lit=true]'),(-20,'potted_oxeye_daisy')): s(x,103,z,'flowering_azalea' if 'peony' in b else b)
    for x,c in((-23,'pink'),(-22,'magenta'),(-21,'white')): s(x,105,z,f'{c}_wall_banner[facing={f}]')
for z in range(-17,-12):
    if z!=-15: s(-22,102,z,'pink_carpet')
for x in(-20,-19): s(x,102,-15,'pink_carpet')
for z in(-17,-13): s(-21,103,z,'potted_pink_tulip' if z<-15 else 'cake')
# --- 2. promenade : chemin a 3 blocs du bord, garde-corps, lanternes
cur[0]='promenade'
top={}
for (x,y,z),b in B.items():
    if math.hypot(x,z)<46 and 97<=y<=110 and n((x,y,z)) in('grass_block','moss_block','dirt','coarse_dirt','podzol','polished_andesite','stone_bricks','andesite','polished_diorite','water','stone','mossy_cobblestone','gravel'): top[x,z]=max(y,top.get((x,z),0))
D={c:0 for c in {(x+a,z+b) for x,z in top for a,b in((1,0),(-1,0),(0,1),(0,-1))}-set(top)}; Q=collections.deque(D)
while Q:
    x,z=Q.popleft()
    for a,b in((1,0),(-1,0),(0,1),(0,-1)):
        q=(x+a,z+b)
        if q in top and q not in D: D[q]=D[x,z]+1; Q.append(q)
mou=('grass','fern','petals','tulip','daisy','allium','lily','bluet','cornflower','azalea','leaves','carpet','light','moss_c')
def plante(p): b=n(p); return b=='air' or (any(m in b for m in mou) and b!='grass_block')
ok={c for c,d in D.items() if d in(4,5,6) and c in top and n((c[0],top[c],c[1])) in('grass_block','moss_block','dirt','coarse_dirt') and all(plante((c[0],top[c]+k,c[1])) for k in(1,2,3))}
import random; R=random.Random(3)
for x,z in sorted(ok):
    y=top[x,z]; d=D[x,z]
    for k in(1,2,3):
        if (x,y+k,z) in B: s(x,y+k,z,'air')
    s(x,y,z,'stone_bricks' if d!=5 and R.random()<.45 else R.choice(['gravel','packed_mud','gravel','andesite']) if d==5 else R.choice(['coarse_dirt','gravel','cobblestone','mossy_cobblestone']))
    if any(top.get((x+a,z+b),0)==y+1 and (x+a,z+b) in ok for a,b in((1,0),(-1,0),(0,1),(0,-1))): s(x,y+1,z,'stone_brick_slab')
i=0
for c in sorted((c for c,d in D.items() if d==2 and c in top and n((c[0],top[c],c[1])) in('grass_block','moss_block')),key=lambda c:math.atan2(c[1],c[0])):
    x,z=c; y=top[c]
    if not plante((x,y+1,z)): continue
    i+=1; s(x,y+1,z,'dark_oak_fence')
    if i%9==0: s(x,y+2,z,'dark_oak_fence'); s(x,y+3,z,'lantern[hanging=false]')
    elif i%9 in(3,4,5): s(x,y+1,z,'flowering_azalea_leaves[persistent=true]')
# --- 3. podium
cur[0]='podium'
for x in range(48,56):
    for z in(-1,0,1): s(x,101,z,'pink_carpet' if z else 'white_carpet')
for z0,y,c in((0,104,'yellow'),(-4,103,'light_gray'),(4,102,'orange')):
    F['podium'].append(f'summon armor_stand 57.5 {y} {z0+.5} {{Rotation:[90f,0f],NoGravity:1b,ShowArms:1b,Tags:["maq"],equipment:{{head:{{id:"minecraft:{"golden" if c=="yellow" else "iron" if c=="light_gray" else "copper"}_helmet"}},chest:{{id:"minecraft:{"golden" if c=="yellow" else "iron" if c=="light_gray" else "copper"}_chestplate"}},legs:{{id:"minecraft:{"golden" if c=="yellow" else "iron" if c=="light_gray" else "copper"}_leggings"}},feet:{{id:"minecraft:{"golden" if c=="yellow" else "iron" if c=="light_gray" else "copper"}_boots"}}}}}}')
    s(55,101,z0,'air') if z0==4 else None
for e in(-1,1):
    for x,z in((52,7*e),(56,8*e)):                             # mats et etendards
        s(x,101,z,'chiseled_polished_blackstone')
        for y in range(102,107): s(x,y,z,'dark_oak_fence')
        s(x,107,z,'lantern[hanging=false]'); s(x-1,106,z,'pink_wall_banner[facing=west]'); s(x,105,z-e,f'white_wall_banner[facing={"north" if e>0 else "south"}]')
    for x in(53,54,55): s(x,101,7*e,'flowering_azalea' if x%2 else 'pink_petals[flower_amount=4]')
    for x in(50,51): s(x,101,4*e,f'dark_oak_stairs[facing={"south" if e>0 else "north"}]')     # bancs des spectateurs
    for z in(2*e,6*e): s(59,101,z,'flowering_azalea_leaves[persistent=true]'); s(59,102,z,'cherry_leaves[persistent=true]')
for z in range(-7,8):
    if abs(z)<7 and z%2: s(61,101,z,'flowering_azalea')

# --- 4. belvedere : pavillon ouvert au nord et au sud
cur[0]='belvedere'
for x in range(-1,2): s(x,101,41,'air')
for x in(-2,2): s(x,101,41,'air')
P4=[(-4,35),(4,35),(-4,41),(4,41)]
for x,z in P4:
    s(x,101,z,'polished_blackstone')
    for y in(102,103,104,105): s(x,y,z,'stripped_dark_oak_log[axis=y]')
for x in range(-4,5):
    for z in(35,41): s(x,106,z,'stripped_dark_oak_log[axis=x]')
for z in range(36,41):
    for x in(-4,4): s(x,106,z,'stripped_dark_oak_log[axis=z]')
for x in(-3,3):
    for z in(35,41): s(x,105,z,f'dark_oak_stairs[facing={"west" if x<0 else "east"},half=top]')
for k in range(0,5):                                           # toit a quatre pentes
    x0,x1,z0,z1=-5+k,5-k,34+k,42-k; y=107+k
    if z0>z1: break
    for x in range(x0,x1+1):
        s(x,y,z0,'deepslate_tile_stairs[facing=south]'); s(x,y,z1,'deepslate_tile_stairs[facing=north]')
    for z in range(z0+1,z1):
        s(x0,y,z,'deepslate_tile_stairs[facing=east]'); s(x1,y,z,'deepslate_tile_stairs[facing=west]')
for x in range(-1,2): s(x,111,38,'deepslate_tiles'); 
s(-1,112,38,'deepslate_tile_slab'); s(1,112,38,'deepslate_tile_slab'); s(0,112,38,'gold_block'); s(0,113,38,'lightning_rod')
for x,z in((-5,34),(5,34),(-5,42),(5,42)): s(x,108,z,'deepslate_tile_slab')
for x in(-3,0,3):
    for z in(36,38,40):
        if (x,z)==(0,38): s(0,106,38,'iron_chain[axis=y]'); s(0,107,38,'dark_oak_planks'); s(0,105,38,'lantern[hanging=true]')
        elif x and z==38: s(x,105,z,'lantern[hanging=true]'); s(x,106,z,'dark_oak_planks')
for e in(-1,1):
    for z in(37,38,39): s(3*e,101,z,f'dark_oak_stairs[facing={"west" if e<0 else "east"}]')
    s(3*e,101,36,'potted_cherry_sapling'); s(3*e,101,40,'potted_pink_tulip')
    for z in range(35,42):
        for d in range(1+(z*7+e)%3): s(5*e,106-d,z,'cherry_leaves[persistent=true]')
s(-2,101,42,'polished_blackstone_wall'); s(-2,102,42,'lightning_rod[facing=south]')
s(2,101,42,'polished_blackstone_wall'); s(2,102,42,'lantern[hanging=false]')
os.makedirs('data/maq/function',exist_ok=True)
for f,l in F.items(): open(f'data/maq/function/{f}.mcfunction','w').write('\n'.join(l)+'\n'); print(f,len(l))
json.dump({'pack':{'description':'maquettes','min_format':[94,0],'max_format':[94,1]}},open('pack.mcmeta','w'))
p=sorted(ok,key=lambda c:math.atan2(c[1],c[0])); print(len(ok),[(c,top[c]) for c in p[::25]])
