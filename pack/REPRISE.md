# Reprise du pôle Pack de textures

## Fait et vérifié
- Décor dessiné par le code (`decor.py`), plugin `NuagineDecor` 1.0.0 compilé.
- Contrôle automatique (`controle.py`) et ses essais (`essais.py`) : tous bons.
- Pack complet (étape 5 + objets + décor) chargé dans le vrai client 1.21.11, sans erreur de plus que le jeu seul.
- Serveur local avec les plugins d'`etape-5` et le décor (sans objets) : un joueur accepte et voit décor et menus, un autre refuse et garde barre, cœurs, ✿, tableau et menu classiques, lisibles.

- Style de référence des objets magiques (rose, or et prune, branche `objets`, 2c7dd89) : mêmes couleurs que le décor.
- Récompenses de métier (`trophees/modeles.py`, liste dans `etudes/metiers-200.md` de l'Économie) : trophée du Mineur, sa version dorée et bonsaï, vus posés, en main et en case dans le vrai client (`banc/objets.py`). Planche sans image du jeu : `trophees/apercu.png`. Espace `nuagine_metiers`, porté par NuagineMetiers ; objets pour joueur sans pack dans le README. Pas encore dans le pack de ce plugin.
- Kitsu (branche `aventure`) contrôlé avec tout le pack dans le vrai client : aucun conflit, aucune erreur, couleurs accordées.

- **NuagineDecor 1.0.0 final**, vu dans le vrai client : échelles d'interface 2, 3 et 4 ; cœurs normaux, dorés, poison, wither, gel et monture ; barre de saut ; barre des joueurs proches (vide) ; spawn 1.1.0 et Grand Nuage (jardin) avec et sans le pack.
- Contrôle avec etape-5 b31ba85, spawn 4e438dc et Grand Nuage 13b1fa6 : aucun conflit, aucune erreur du client.

- **Aube rose, NuagineDecor 1.1.0**, vue dans le vrai client avec le pack : lever, matin, midi, coucher, nuit. Sur la copie d'un serveur déjà créé, 1 715 morceaux comparés avant, avec, puis plugin retiré : aucun biome changé, aucun morceau perdu, seulement la pousse naturelle (herbe, lianes), présente aussi sans l'aube. Aucun `level.dat` ne garde de trace ; Overworld, Nether et End gardent leur type.
- Piège trouvé : avec `paper-plugin.yml`, `join-classpath: true` est obligatoire, sinon Nuagine ne réunit plus le `pack.zip`.

- Aube, essais de panne : champ interne introuvable, autre version de Minecraft, et `aube: false` avec un fichier d'aube illisible : le serveur démarre à chaque fois, ciel normal. Sans la garde de version, ce fichier illisible empêchait le démarrage.
- Aube sous la pluie et l'orage (lever, midi, nuit) : le rose s'assombrit, midi et nuit comme sans l'aube.

## Pas vérifié
- Aube : joueur sur Bedrock, et serveur en ligne.
- Sons jamais écoutés par nous ; la personne les a acceptés. Aucun plugin ne les joue.
- Après leur dernière retouche de couleur, le bois écorcé, les cœurs du wither et ceux des montures n'ont pas été revus en jeu, seulement chargés.
- Phases de lune autres que pleine, vues seulement en image. Joueur sur téléphone (Bedrock).

## En attente
1. La personne garde tout le décor (réponse transmise par Coordination). Publication après Nuagine 0.5.0, avec le feu vert de Qualité et de Coordination.
2. Avis de Coordination sur ces trois modèles avant de dessiner les 18 autres.
3. Demandes à transmettre par Coordination : voir plus bas.

## Demandes
| À qui | Quoi |
|---|---|
| Base | `Pack.java` : « Nuagine » devient « Yunori » dans la question du pack, et dire « menus et décor » ; `pack.py` : même nom dans `pack.mcmeta` et le titre du menu principal |
| Base | `fonds.py` : ne ranger qu'une fois les tuiles identiques (278 Ko de moins) |
| Base, Vie du serveur | jouer `nuagine_decor:petales` et `nuagine_decor:reussite`, si les sons plaisent |

## Ensuite
1. NuagineDecor 1.1.0 remise à Qualité, à la place de la 1.0.0 (6d1c35e, sans aube).
2. Les 18 autres modèles des récompenses de métier : géode du Mineur, trophées du Bûcheron, puis les 4 métiers suivants de `etudes/metiers-200.md` et l'Aventurier (`aventure/CONCEPT.md`).
3. Contrôler, à leur demande, les personnages du spawn (discussion 5).
