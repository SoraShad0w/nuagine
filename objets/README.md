# Objets et machines

Les outils, matières et machines de Yunori. **Rien n'est installé ni publié.** Le plugin de la Forge, Pioche, Hache et Canne est dans `plugin/`.

| | |
|---|---|
| `CONCEPT.md` | À lire en premier : boucle de jeu, recettes, pouvoirs, effet sur les gains |
| `CAS-LIMITES.md` | Protection, duplication, établi, joueur sans pack |
| `PLAN-TECHNIQUE.md` | Comment le plugin est fait, demandes à l'API, étapes |
| `plugin/`, `fonds.py` | NuagineObjets ; `fonds.py` dessine ses menus et assemble son `pack.zip` |
| `essais/forge.js` | Robots : tout le parcours. Mode d'emploi en tête du fichier |
| `essais/coupures.sh` | Coupures brutales du serveur, puis compte des objets |
| `essais/signaux.sh` | Quêtes, métiers, donjon, maximums, inventaire plein |
| `essais/signaux.sh <dossier> outils.js` | Hache et Canne |
| `essais/signaux.sh <dossier> soie.js` | Soie : dons du Grand Nuage, ou pêche s'il est absent |
| `essais/signaux.sh <dossier> pannes.js` | Base qui refuse une écriture : rien en double |
| `essais/vingt.js`, `essais/photos.sh` | Mesure avec 20 Forges ; photos dans le vrai jeu |
| `apercus/` | Les images. Décor et menu sont des maquettes ; les blocs du décor viennent du jeu |
| `pack/` | Modèles et textures, écrits par le code |
| `outils/modeles.py`, `forge.py` | Dessinent les objets et la Forge |
| `outils/verifier.sh` | Fait lire les modèles par le vrai code du jeu |
| `outils/banc.sh <dossier>`, `scene.py` | Photos dans le vrai client, à garder hors du dépôt (banc décrit dans la branche `interface`, `interface/banc/`) |
| `outils/propositions.py` | Dessins au choix pour la Houe |
| `outils/rendu.py`, puis `planches.py` | Refont les images |
| `outils/effet.py` | Effet des outils sur les gains |

Tout refaire, depuis `objets/outils` (il faut Python avec Pillow, Java 21, Node et Playwright) :
```
npm install && python3 modeles.py && ./verifier.sh && python3 rendu.py && python3 planches.py && cd .. && python3 fonds.py && cd plugin && gradle build
```
Les fichiers du jeu restent dans `outils/.cache`, jamais dans le dépôt.
