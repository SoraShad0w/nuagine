"""Relie nos modèles aux objets du jeu qui les remplacent sans le pack. À relancer si la version du jeu change : python3 metiers/objets.py client.jar"""
import json, os, sys, zipfile
ICI=os.path.dirname(os.path.abspath(__file__)); SORTIE=ICI+'/pack/assets/minecraft/items'
BASES={'trophee_mineur':'iron_pickaxe','trophee_mineur_or':'golden_pickaxe','geode':'amethyst_cluster','trophee_bucheron':'iron_axe','trophee_bucheron_or':'golden_axe','bonsai':'cherry_sapling',
 'trophee_fermier':'wheat','trophee_fermier_or':'hay_block','epouvantail':'carved_pumpkin','trophee_eleveur':'goat_horn','trophee_eleveur_or':'bell','panier':'brown_bed','trophee_chasseur':'bow','trophee_chasseur_or':'spectral_arrow','lanterne_chasse':'soul_lantern',
 'trophee_pecheur':'cod','trophee_pecheur_or':'pufferfish','aquarium':'tropical_fish_bucket','trophee_aventurier':'lantern','trophee_aventurier_or':'glowstone','carte_relief':'map'}      # les mêmes que Trophees.java
os.makedirs(SORTIE,exist_ok=True)
with zipfile.ZipFile(sys.argv[1]) as z:
    for nom,base in BASES.items():
        assert os.path.exists(f'{ICI}/pack/assets/nuagine_metiers/models/block/{nom}.json'),nom
        d=json.loads(z.read(f'assets/minecraft/items/{base}.json')); d['model']={'type':'minecraft:select','property':'minecraft:custom_model_data','cases':[{'when':'nuagine:'+nom,'model':{'type':'minecraft:model','model':'nuagine_metiers:block/'+nom}}],'fallback':d['model']}
        json.dump(d,open(f'{SORTIE}/{base}.json','w'),separators=(',',':'))
print(len(BASES),'objets')
