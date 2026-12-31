"""Maquette du mur des légendes, pour un serveur de test seulement : écrit les commandes à envoyer à la console.
Usage : python3 legendes.py > <serveur>/in      Rien n'est dans le build : si l'idée est retenue, reprendre stele() dans spawn.py.
Les noms sont inventés."""
E='execute in minecraft:nuagine_iles run '; out=lambda c:print(E+c,flush=True)
def stele(X,z0,noms):
    f=1 if X<0 else -1; g='east' if f>0 else 'west'; o='west' if f>0 else 'east'; b=lambda x,y,z,n:out(f'setblock {x} {y} {z} {n}')
    out(f'fill {min(X-f,X+f)} 101 {z0-3} {max(X-f,X+f)} 107 {z0+3} air')
    for z in range(z0-2,z0+3):
        b(X,101,z,'chiseled_polished_blackstone' if z in(z0-2,z0+2) else 'polished_blackstone_bricks')
        for y in(102,103,104): b(X,y,z,'stripped_dark_oak_log[axis=y]' if abs(z-z0)==2 else 'polished_blackstone')
        b(X,105,z,'stripped_dark_oak_log[axis=z]')
    for z in range(z0-3,z0+4):
        b(X+f,106,z,f'deepslate_tile_stairs[facing={o}]'); b(X-f,106,z,f'deepslate_tile_stairs[facing={g}]'); b(X,106,z,'dark_oak_planks'); b(X,107,z,'deepslate_tile_slab')
    for s in(-1,1):
        b(X+f,105,z0+2*s,'lantern[hanging=true]'); b(X+f,101,z0+2*s,'flowering_azalea'); b(X+f,101,z0+s,f'white_candle[candles={3 if s>0 else 2},lit=true]')
    b(X+f,101,z0,'pink_petals[flower_amount=4]')
    def texte(y,t,s): out(f'summon text_display {X+.5+.52*f} {y} {z0+.5} {{Tags:["legendes"],Rotation:[{-90*f}f,0f],background:0,shadow:1b,line_width:1000,brightness:{{sky:15,block:15}},transformation:{{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[{s}f,{s}f,{s}f]}},text:[{t}]}}')
    texte(105.3,'{text:"Mur des légendes",color:"#ffd9a8",bold:true}',1.05)
    l=[]
    for i in range(6):
        n,m,d=noms[i] if i<len(noms) else (' ',' ',' ')
        l.append(f'{{text:"{n}\\n",color:"#ffd24a"}},{{text:"{m}{"  ·  " if d!=" " else ""}{d}{chr(92)+"n"+chr(92)+"n" if i<5 else ""}",color:"#ffffff"}}')
    texte(102.04,','.join(l),.68)
N=[('Mirabelle_du_Lac','Mineur','14/03/2027'),('Tomoe','Pêcheur','02/04/2027'),('Lucas59','Bûcheron','19/04/2027'),('Nuage_Rose','Fermier','27/05/2027'),('Petit_Cerisier42','Éleveur','11/06/2027'),('Hoshi','Chasseur','30/06/2027')]
if __name__=='__main__':
    out('kill @e[tag=legendes]')
    stele(-5,18,N); stele(5,18,[('Yuki_sama','Mineur','08/07/2027'),('Tomoe','Fermier','21/08/2027')]); stele(-5,27,[]); stele(5,27,[])
