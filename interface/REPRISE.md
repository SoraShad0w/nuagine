# Reprise du pôle Interface
En pause le 31 décembre, à la demande de la personne. Ne rien commencer avant le message « Reprise » de Coordination.

## Fait
- Menus : premier et deuxième lots, titre « Yunori », pages de métier. Règles dans `GUIDE.md`, contrat dans `plugin/API.md`.
- Trophées et décors de métier (eaa8b61) : les 21 vus au vrai client, posés, en main et dans le sac, avec et sans le pack. Rien à corriger.
- Écrans du Pack, NuagineDecor 1.2.0 (9c7b92a) : 26 menus contrôlés, accord donné ; feu vert de la 7F.
- Cases du sac remontées d'un pixel dans tous les menus (05f40ba, `outils/dessin.py`). **Pas dans la grande mise à jour** : sortie suivante.

## En cours
Rien.

## Reste
1. Quand Coordination le demande : partir de `main`, y prendre 05f40ba, puis relancer `outils/pack.py` et chaque `fonds.py` (Quêtes, Niveaux, Améliorations, Métiers, Ambiance, Cadeau, Réglages, Grand Nuage) pour régénérer toutes les images en une fois. En cas de conflit sur un `pack.zip` : relancer les scripts, ne pas choisir un côté.
2. Contrôler le résultat au vrai client (`banc/README.md`), échelles 2, 3, 4 et sans le pack.

## À savoir
- Grand Nuage a besoin de `auPoint` et `demanderPoint` de Nuagine (branche `sauvegarde`).
- Pas vus : interrupteur d'une ambiance débloquée, pages d'options du jeu en rose, reprise d'un trophée posé.
- Les captures contiennent des images de Mojang : jamais dans le dépôt.
