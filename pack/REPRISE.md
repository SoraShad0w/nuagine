# Reprise du pôle Pack de textures

## Fait et vérifié
- Décor dessiné par le code (`decor.py`), plugin `NuagineDecor` 1.0.0 compilé.
- Contrôle automatique (`controle.py`) et ses essais (`essais.py`) : tous bons.
- Pack complet (étape 5 + objets + décor) chargé dans le vrai client 1.21.11, sans erreur de plus que le jeu seul.
- Serveur local avec les plugins d'`etape-5` et le décor (sans objets) : un joueur accepte et voit décor et menus, un autre refuse et garde barre, cœurs, ✿, tableau et menu classiques, lisibles.

## Pas vérifié
- Sons : ils se chargent et se décodent, mais personne ne les a écoutés.
- Vus seulement à l'échelle d'interface 3. Pas vus en jeu : cœurs spéciaux (poison, wither, absorption, gel), barre de saut, barre des joueurs proches, phases de lune autres que pleine.
- Pas essayé avec le Grand Nuage ni le grand spawn.

## En attente
1. Choix de la personne sur le décor (tout, une partie, ou rien). Chaque partie est une fonction de `decor.py` : la retirer de la dernière boucle suffit.
2. Demandes à transmettre par Coordination : voir plus bas.

## Demandes
| À qui | Quoi |
|---|---|
| Base | `Pack.java` : « Nuagine » devient « Yunori » dans la question du pack, et dire « menus et décor » ; `pack.py` : même nom dans `pack.mcmeta` et le titre du menu principal |
| Base | `fonds.py` : ne ranger qu'une fois les tuiles identiques (278 Ko de moins) |
| Base, Vie du serveur | jouer `nuagine_decor:petales` et `nuagine_decor:reussite`, si les sons plaisent |
| Coordination | qui règle l'aube rose côté serveur (couleur du lever de soleil et des nuages) ? |

## Ensuite
Après le choix : ajuster, revoir en jeu aux échelles 2 et 4, contrôler avec les dernières versions de tous les plugins, puis demander à Coordination avant toute publication.
