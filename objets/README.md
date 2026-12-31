# Objets et machines

Le concept des outils, matières et machines de Nuagine. **Rien n'est installé ni publié** : il n'y a pas encore de plugin.

| | |
|---|---|
| `CONCEPT.md` | À lire en premier : boucle de jeu, recettes, pouvoirs, effet sur les gains |
| `CAS-LIMITES.md` | Protection, duplication, établi, joueur sans pack |
| `PLAN-TECHNIQUE.md` | Futur plugin, demandes à l'API, étapes |
| `apercus/` | Les images. Décor et menu sont des maquettes ; les blocs du décor viennent du jeu |
| `pack/` | Modèles et textures, écrits par le code |
| `outils/modeles.py`, `forge.py` | Dessinent les objets et la Forge |
| `outils/verifier.sh` | Fait lire les modèles par le vrai code du jeu |
| `outils/banc.sh <dossier>`, `scene.py` | Photos dans le vrai client, à garder hors du dépôt (banc décrit dans la branche `interface`, `interface/banc/`) |
| `outils/rendu.py`, puis `planches.py` | Refont les images |
| `outils/effet.py` | Effet des outils sur les gains |

Tout refaire, depuis `objets/outils` (il faut Python avec Pillow, Java 21, Node et Playwright) :
```
npm install && python3 modeles.py && ./verifier.sh && python3 rendu.py && python3 planches.py
```
Les fichiers du jeu restent dans `outils/.cache`, jamais dans le dépôt.
