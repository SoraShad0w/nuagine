# Reprise du pôle Pack de textures

## Fait et vérifié
- Décor dessiné par le code (`decor.py`), plugin `NuagineDecor` 1.0.0 compilé.
- Contrôle automatique (`controle.py`) et ses essais (`essais.py`) : tous bons.
- Pack complet (étape 5 + objets + décor) chargé dans le vrai client 1.21.11, sans erreur de plus que le jeu seul.
- Serveur local avec les plugins d'`etape-5` et le décor (sans objets) : un joueur accepte et voit décor et menus, un autre refuse et garde barre, cœurs, ✿, tableau et menu classiques, lisibles.

- Style de référence des objets magiques (rose, or et prune, branche `objets`, 2c7dd89) : mêmes couleurs que le décor.
- **Récompenses de métier : les 21 modèles** (`trophees/modeles.py`, planche `trophees/apercu.png`), vus dans le vrai client posés, en main et en case, de jour et de nuit. Contrôle avec tout le pack : bon. Espace `nuagine_metiers` ; noms, pose et objets pour joueur sans pack dans le README. Pas encore dans le pack de NuagineMetiers : la discussion 1 ou son remplaçant les y met.
- Kitsu (branche `aventure`) contrôlé avec tout le pack dans le vrai client : aucun conflit, aucune erreur, couleurs accordées.

- **NuagineDecor 1.0.0 final**, vu dans le vrai client : échelles d'interface 2, 3 et 4 ; cœurs normaux, dorés, poison, wither, gel et monture ; barre de saut ; barre des joueurs proches (vide) ; spawn 1.1.0 et Grand Nuage (jardin) avec et sans le pack.
- Contrôle avec etape-5 b31ba85, spawn 4e438dc et Grand Nuage 13b1fa6 : aucun conflit, aucune erreur du client.

- **Aube rose, NuagineDecor 1.1.0**, vue dans le vrai client avec le pack : lever, matin, midi, coucher, nuit. Sur la copie d'un serveur déjà créé, 1 715 morceaux comparés avant, avec, puis plugin retiré : aucun biome changé, aucun morceau perdu, seulement la pousse naturelle (herbe, lianes), présente aussi sans l'aube. Le nom du paquet reste dans les `level.dat` jusqu'au premier démarrage sans le plugin (remarque de Qualité), sans danger ; Overworld, Nether et End gardent leur type.
- Piège trouvé : avec `paper-plugin.yml`, `join-classpath: true` est obligatoire, sinon Nuagine ne réunit plus le `pack.zip`.

- Aube, essais de panne : champ interne introuvable, autre version de Minecraft, et `aube: false` avec un fichier d'aube illisible : le serveur démarre à chaque fois, ciel normal. Sans la garde de version, ce fichier illisible empêchait le démarrage.
- Aube sous la pluie et l'orage (lever, midi, nuit) : le rose s'assombrit, midi et nuit comme sans l'aube.

## Pas vérifié
- Aube : joueur sur Bedrock.
- Sons jamais écoutés par nous ; la personne les a acceptés. Aucun plugin ne les joue.
- Après leur dernière retouche de couleur, le bois écorcé, les cœurs du wither et ceux des montures n'ont pas été revus en jeu, seulement chargés.
- Phases de lune autres que pleine, vues seulement en image. Joueur sur téléphone (Bedrock).

## En attente
1. Rien pour le décor : NuagineDecor 1.1.0 est en ligne, sans erreur (Coordination, 31 décembre).
2. Avis de la personne sur les 21 modèles.
3. Demandes à transmettre par Coordination : voir plus bas.

## Demandes
| À qui | Quoi |
|---|---|
| Base | `Pack.java` : « Nuagine » devient « Yunori » dans la question du pack, et dire « menus et décor » ; `pack.py` : même nom dans `pack.mcmeta` et le titre du menu principal |
| Base | `fonds.py` : ne ranger qu'une fois les tuiles identiques (278 Ko de moins) |
| Base, Vie du serveur | jouer `nuagine_decor:petales` et `nuagine_decor:reussite`, si les sons plaisent |

## PAUSE (31 décembre, demandée par la personne)
Ne rien commencer avant le message « Reprise » de Coordination.
- Fait : 1.2.0 validée (9c7b92a) ; pack de la grande mise à jour contrôlé, bon.
- En cours : rien.
- Reste : contrôle et sortie de la 1.2.1 ; contrôle du pack à refaire si un jar change ; points ci-dessous.

## Ensuite
0. **NuagineDecor 1.2.0 = commit 9c7b92a** (écrans et boutons) : « bon » d'Interface, feu vert de 7F. Publication par Coordination.
   Lot de la grande mise à jour (`publication-060`, 9ea7f08, 13 jars) contrôlé : bon, 3 525 Ko servis, décor identique à 9c7b92a. À refaire si un jar change.
   **1.2.1**, à la suite sur la branche : flèche du fabricateur ; `controle.py` accepte les 21 `items/` des Métiers (dessin d'origine gardé pour les objets ordinaires, vérifié un par un) ; bancs réparés pour un monde neuf, avec haut fourneau, fumoir et nautile. Pas urgent : à joindre à une prochaine sortie, après contrôle.
1. Modèles demandés par les discussions 9 (Objets), 12 (Aventure) et 13 (Arbre).
2. Retouches éventuelles des modèles.
3. Personnages du spawn (discussion 5, 7baedd3) contrôlés avec tout le pack : bon, petits coins qui scintillent signalés. À refaire si leur forme change.
