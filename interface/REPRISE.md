# Reprise du pôle Interface

## Fait
- Menus : premier et deuxième lots, titre « Yunori », pages de métier, en ligne avec la grande mise à jour. Règles dans `GUIDE.md`, contrat dans `plugin/API.md`.
- Trophées, décors de métier et écrans du Pack contrôlés au vrai client.
- **Pour la prochaine sortie**, à partir de main 9ea7f08 : cases du sac remontées d'un pixel (`outils/dessin.py`), toutes les images régénérées, nuage pâle au lieu de la croix dans le classement vide (`niveaux`). Vu au vrai client : 21 menus, échelles 2, 3, 4 et sans le pack.

## Reste
1. Assemblage par l'Ingénieur, puis contrôle par la 7F.
2. Grand Nuage, absent de `main` : relancer `nuage/fonds.py` avec le nouveau `outils/dessin.py` quand il est réuni.

## À savoir
- Conflit sur un `pack.zip` : relancer `outils/pack.py` et le `fonds.py` concerné, ne pas choisir un côté.
- Grand Nuage a besoin de `auPoint` et `demanderPoint` de Nuagine (branche `sauvegarde`).
- Pas vus : interrupteur d'une ambiance débloquée, pages d'options du jeu en rose, reprise d'un trophée posé.
- Les captures contiennent des images de Mojang : jamais dans le dépôt.
