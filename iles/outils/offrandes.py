"""Valeur et rythme des offrandes de l'Arbre-cœur : python3 iles/outils/offrandes.py
Prix de VENTE version 2, lus dans la branche de l'Économie. Tout est calculé, rien n'est mesuré en jeu."""
import re, subprocess, os
Y=subprocess.run(['git','show','origin/claude/zen-lovelace-ufscr1:etudes/boutique-proposee.yml'],cwd=os.path.dirname(os.path.abspath(__file__)),stdout=subprocess.PIPE,text=True,check=True).stdout
PRIX={m[0]:int(m[2]) for m in re.findall(r'([A-Z_]+) (\d+) (\d+)',Y)}
PETALES=[100,500,1500,3000,4500,6000]          # panier de pétales, pour passer de l'âge n à l'âge n+1
PANIERS={                                      # OAK_LOG = toutes les bûches, WHITE_WOOL = toutes les laines
 'Mineur':['COAL 32','IRON_INGOT 64 COAL 64','IRON_INGOT 160 COPPER_INGOT 160 COAL 128','IRON_INGOT 256 GOLD_INGOT 96 COPPER_INGOT 256 COAL 128','IRON_INGOT 320 GOLD_INGOT 192 DIAMOND 10 COAL 320','IRON_INGOT 512 GOLD_INGOT 256 DIAMOND 16 COAL 256'],
 'Bûcheron':['OAK_LOG 32','OAK_LOG 160','OAK_LOG 448 APPLE 16','OAK_LOG 896 APPLE 32','OAK_LOG 1344 APPLE 48','OAK_LOG 1792 APPLE 64'],
 'Fermier':['WHEAT 32','WHEAT 96 BEETROOT 64','BREAD 96 BEETROOT 128 NETHER_WART 128','BREAD 192 BEETROOT 256 NETHER_WART 256','BREAD 288 BEETROOT 384 NETHER_WART 384','BREAD 384 BEETROOT 512 NETHER_WART 512'],
 'Éleveur':['WHITE_WOOL 24','WHITE_WOOL 64 LEATHER 24','WHITE_WOOL 128 LEATHER 48 COOKED_BEEF 48','WHITE_WOOL 192 LEATHER 96 COOKED_BEEF 96','WHITE_WOOL 288 LEATHER 144 COOKED_BEEF 144','WHITE_WOOL 384 LEATHER 192 COOKED_BEEF 192'],
 'Chasseur':['BONE 16 STRING 8','BONE 32 STRING 32 GUNPOWDER 8','BONE 64 STRING 64 GUNPOWDER 32 ENDER_PEARL 2','BONE 128 STRING 96 GUNPOWDER 64 ENDER_PEARL 4','BONE 192 STRING 160 GUNPOWDER 96 ENDER_PEARL 6','BONE 256 STRING 224 GUNPOWDER 128 ENDER_PEARL 8'],
 'Pêcheur':['COD 12','COD 32 SALMON 16','COD 80 SALMON 24 PUFFERFISH 5','COD 160 SALMON 48 PUFFERFISH 13','COD 240 SALMON 72 PUFFERFISH 21','COD 320 SALMON 96 PUFFERFISH 32']}
def facteur(i,n): return 1+(0,0,0,0,.25,.5)[i]*(min(n,4)-1)      # passages aux âges 6 et 7, selon le nombre de joueurs actifs (4 au plus comptés)
def vaut(s): m=s.split(); return sum(PRIX[a]*int(n) for a,n in zip(m[::2],m[1::2]))
if __name__=='__main__':
    V={k:[vaut(s) for s in l] for k,l in PANIERS.items()}; V['Pétales']=PETALES
    for k,l in V.items(): print('%-9s'%k,l,'total',sum(l))
    T=[sorted(V[k][i] for k in V) for i in range(6)]; cher=[sum(t[-3:]) for t in T]; doux=[sum(t[:3]) for t in T]
    print('trois paniers les plus chers ',cher,sum(cher)); print('trois paniers les moins chers',doux,sum(doux))
    for nom,n,gain,part in (('débutant, 1 h par jour',1,1500,.2),('régulier, 2 h par jour',1,8000,.125),('2 réguliers',2,16000,.125),('4 réguliers',4,32000,.125)):
        j=[]; c=0
        for i,x in enumerate(cher): c+=x*facteur(i,n); j.append(max(1,-(-c//int(gain*part))))
        print('%s, %d %% de ses gains : âges 2 à 7 aux jours'%(nom,part*100),j,'total',round(c))
