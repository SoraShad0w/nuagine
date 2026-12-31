"""Valeur et rythme des offrandes de l'Arbre-cœur : python3 iles/outils/offrandes.py
Prix de VENTE version 2, lus dans la branche de l'Économie. Tout est calculé, rien n'est mesuré en jeu."""
import re, subprocess, os
Y=subprocess.run(['git','show','origin/claude/zen-lovelace-ufscr1:etudes/boutique-proposee.yml'],cwd=os.path.dirname(os.path.abspath(__file__)),stdout=subprocess.PIPE,text=True,check=True).stdout
PRIX={m[0]:int(m[2]) for m in re.findall(r'([A-Z_]+) (\d+) (\d+)',Y)}
PETALES=[100,500,1500,3000,4500,6000]          # panier de pétales, pour passer de l'âge n à l'âge n+1
PANIERS={                                      # OAK_LOG = toutes les bûches, WHITE_WOOL = toutes les laines
 'Mineur':['COAL 32','IRON_INGOT 64 COAL 64','IRON_INGOT 128 GOLD_INGOT 64 COAL 128','IRON_INGOT 256 GOLD_INGOT 96 DIAMOND 24','IRON_INGOT 320 GOLD_INGOT 160 DIAMOND 40','IRON_INGOT 384 GOLD_INGOT 256 DIAMOND 48'],
 'Bûcheron':['OAK_LOG 32','OAK_LOG 160','OAK_LOG 448 APPLE 32','OAK_LOG 896 APPLE 64','OAK_LOG 1344 APPLE 96','OAK_LOG 1792 APPLE 128'],
 'Fermier':['WHEAT 32','WHEAT 96 BEETROOT 64','BREAD 96 BEETROOT 128 NETHER_WART 128','BREAD 192 BEETROOT 256 NETHER_WART 256','BREAD 288 BEETROOT 384 NETHER_WART 384','BREAD 384 BEETROOT 512 NETHER_WART 512'],
 'Éleveur':['WHITE_WOOL 24','WHITE_WOOL 64 LEATHER 24','WHITE_WOOL 128 LEATHER 48 COOKED_BEEF 48','WHITE_WOOL 192 LEATHER 96 COOKED_BEEF 96','WHITE_WOOL 288 LEATHER 144 COOKED_BEEF 144','WHITE_WOOL 384 LEATHER 192 COOKED_BEEF 192'],
 'Chasseur':['BONE 16 STRING 8','BONE 48 STRING 48 GUNPOWDER 16','BONE 128 STRING 128 GUNPOWDER 64 ENDER_PEARL 4','BONE 256 STRING 192 GUNPOWDER 128 ENDER_PEARL 12','BONE 384 STRING 320 GUNPOWDER 192 ENDER_PEARL 20','BONE 512 STRING 448 GUNPOWDER 256 ENDER_PEARL 32'],
 'Pêcheur':['COD 12','COD 32 SALMON 16','COD 80 SALMON 48 PUFFERFISH 8','COD 160 SALMON 96 PUFFERFISH 20','COD 240 SALMON 144 PUFFERFISH 32','COD 320 SALMON 192 PUFFERFISH 48']}
def vaut(s): m=s.split(); return sum(PRIX[a]*int(n) for a,n in zip(m[::2],m[1::2]))
if __name__=='__main__':
    V={k:[vaut(s) for s in l] for k,l in PANIERS.items()}; V['Pétales']=PETALES
    for k,l in V.items(): print('%-9s'%k,l,'total',sum(l))
    T=[sorted(V[k][i] for k in V) for i in range(6)]; cher=[sum(t[-3:]) for t in T]; doux=[sum(t[:3]) for t in T]
    print('trois paniers les plus chers ',cher,sum(cher)); print('trois paniers les moins chers',doux,sum(doux))
    for nom,gain,part in (('débutant, 1 h par jour',1500,.2),('régulier, 2 h par jour',8000,.125),('4 réguliers',32000,.125)):
        j=[]; c=0
        for x in cher: c+=x; j.append(max(1,-(-c//int(gain*part))))
        print('%s, %d %% de ses gains : âges 2 à 7 aux jours'%(nom,part*100),j)
