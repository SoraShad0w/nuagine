# Grand spawn : reprendre le travail

Version en ligne : **build 1** (`NuagineSpawn` 1.0.0), validée le 31/12/2026. Images dans `apercus/` (lumière et ciel simulés).

## Fichiers
| | |
|---|---|
| `spawn.py` | Tout le build, généré par le code. Même graine, même résultat. |
| `plugin/` | `NuagineSpawn`, qui pose `spawn.bin` une seule fois au démarrage |
| `outils/apercu.sh` | Régénère le build et en fait des images |
| `outils/verifier.py` | Compare le monde d'un serveur de test au build |

## Repères (x, y, z)
Le sol est à y=100. Nord = -z. Zone occupée : (-77, 58, -61) à (78, 142, 56). Les îles des joueurs commencent à 512 blocs.

| Lieu | Position | Dans `spawn.py` |
|---|---|---|
| Arrivée, regard au nord (fixée par Nuagine) | 0.5, 101, 12.5 | `place` |
| Fontaine | 0, 101, 0 | `fontaine` |
| Torii | 0, 100, -15 | `torii(-15,6,11)` |
| Grand cerisier | 1, 106, -29 | `TX,TZ` |
| Boutique (rose) | -22, 102, -15 | `PAV`, `batiment` k=0 |
| Marché (orange) | 22, 102, -15 | k=1 |
| Pagode des quêtes (bleu) | -22, 102, 15 | k=2 |
| Forge des métiers (vert) | 22, 102, 15 | k=3 |
| Porte de départ vers les îles | -60, 108, 0 | `porte de lune` |
| Podium et mur du classement | 57, 101, 0 et 62, 105, 0 | `podium et tableau` |
| Belvédère | 0, 101, 38 | `belvedere` |
| Étang et cascade | -13, 100, 30 | `eau`, `chute` |

Les bâtiments sont des décors : menus, PNJ et textes restent à brancher dans Nuagine.

## À garder en tête
- Le bloc (0, 100, 0) doit rester plein : s'il est vide, Nuagine reconstruit son spawn simple par-dessus.
- Le texte flottant au-dessus de la fontaine (y=108) vient de Nuagine (`Construction.java`), pas du build.
- Une nouvelle version **écrase toute la zone** : ce qui a été construit à la main en jeu est perdu s'il n'est pas repris dans `spawn.py`.
- Ajouter un tirage au hasard (`R.`) au milieu de `spawn.py` déplace les arbres, rochers et nuages qui suivent.

## Publier une modification
1. Modifier `spawn.py`, puis `outils/apercu.sh vue,arrivee,place` pour regarder. Les lignes `acces ...` doivent toutes dire OK.
2. Augmenter `BUILD` dans `NuagineSpawn.java` et la version dans `plugin/build.gradle.kts` **et** `plugin.yml`.
3. `cd plugin && gradle build` (Java 21).
4. Tester sur un serveur Paper 1.21.11 local avec Nuagine, l'arrêter, puis `python3 outils/verifier.py <monde nuagine_iles>`. Quelques `grass_block` devenus `dirt` sont normaux.
5. Sauvegarder le serveur, puis depuis la racine : `python3 outils/publier.py spawn/plugin/build/libs/NuagineSpawn.jar`, commit et push sur `main`.
6. Sur le serveur : `nuagine maj`, puis redémarrer.
