# Grand spawn : reprendre le travail

Version en ligne : **build 1** (`NuagineSpawn` 1.0.0), validée le 31/12/2026. La 1.1.0 ajoute les personnages et les textes, la 1.2.0 les statues du podium, la 1.3.0 les personnages animés, sans toucher au build. La 1.4.0 passe au **build 2** : le mur des légendes en plus. La 1.5.0 passe au **build 4** : quatre intérieurs, pavillon du belvédère, sentier autour de l'île, podium habillé. Images dans `apercus/` (lumière et ciel simulés).

## Fichiers
| | |
|---|---|
| `spawn.py` | Tout le build, généré par le code. Même graine, même résultat. |
| `positions.yml` | Emplacements des personnages, textes, podium, classement et zones. Copié dans le plugin |
| `plugin/` | `NuagineSpawn` : pose `spawn.bin` une seule fois, puis fait vivre les personnages et les textes (`Habitants.java`) |
| `outils/apercu.sh` | Régénère le build et en fait des images |
| `outils/verifier.py` | Compare le monde d'un serveur de test au build |
| `outils/verifier_positions.py` | Contrôle `positions.yml` contre le build : place libre, sol, visibilité, portée du clic, accès à pied |
| `modeles/` | Personnages en 3D : `atelier.py` (outils), `personnages.py` (formes et couleurs), `animations.py` (mouvements ; écrit ce que le plugin embarque, à relancer après tout changement) |
| `outils/tests/charge.js` | Robots : coût des personnages animés pour 20 joueurs |
| `outils/tests/habitants.js` | Robot : clics, solidité, absence de doubles |
| `promenade.json` | Tracé du sentier, écrit par `spawn.py` |
| `outils/tests/marche.js` | Calcul : tour complet sans sauter, et aucun endroit d'où tomber. **À relancer après tout changement du build** |
| `outils/tests/tour.js` | Robot : fait vraiment le tour à pied |
| `outils/tests/vol.js` | Robot : ne peut rien prendre ni casser dans les bâtiments et au podium |
| `outils/tests/classement.js` | Robot : le mur suit `/classement` |
| `outils/tests/podium.js` | Robot : statues et ordre du podium avec de vraies îles |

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
| Mur des légendes, deux stèles | -5 et 5, 101, 18 | `stele` |
| Belvédère et pavillon | 0, 101, 38 | `belvedere`, `pavillon du belvedere` |
| Sentier, boucle de 224 pas | autour de l'île | `promenade` : `ETAPES`, `PONT` |
| Garde-corps | à un pas du vide | `RAIL` |
| Haltes | affichées par `spawn.py` | `haltes du sentier` |
| Intérieurs | dans les quatre bâtiments | `piece(k)` ; objets des étagères dans `ETAGERES` |
| Étang et cascade | -13, 100, 30 | `eau`, `chute` |

## Personnages et textes
Tout se règle dans `positions.yml` (le format est expliqué en haut du fichier), puis `python3 outils/verifier_positions.py`.

| Lieu | Position | Au clic, gauche ou droit |
|---|---|---|
| Boutique | -22.5, 102, -14.5 | `/boutique` |
| Marché | 23.5, 102, -14.5 | `/marche` |
| Quêtes | -22.5, 102, 15.5 | `/quetes` |
| Métiers | 23.5, 102, 15.5 | `/metiers` |
| Kitsu, le renard guide | -2.5, 101, 8.5 | réservé au pôle Aventure (`kitsu`), rien n'y est posé |
| Gardien de la porte, porte des îles | `positions.yml` | réservés, rien n'y est posé |

- Commande absente ou plugin arrêté : le personnage répond « Bientôt disponible ». Rien à changer ici quand le plugin arrive.
- Avec le pack, les personnages sont nos modèles (un `ItemDisplay` par pièce, `Modele.java`). Sans le pack, des `Mannequin` : ni villageois (NuagineEquilibre les bloque), ni vrais joueurs.
- Rien n'est enregistré dans le monde, donc jamais de double. Une ronde, chaque seconde, repose ce qui manque et remet en place ce qui a bougé.
- **Podium et mur** : relus chaque minute. Il faut l'API de Nuagine et un plugin qui fournit `/classement` ; sinon rien n'est affiché. L'ordre suit le niveau, puis l'ancienneté de l'île.
- **Statues** : les chefs des trois meilleures îles, avec leur skin. Le serveur n'envoie que l'identifiant du joueur ; c'est le jeu de chaque client qui charge le skin. Aucun appel réseau côté serveur. Sans compte officiel, un skin par défaut s'affiche.
- `plugin/src/api/` est un extrait de l'API, pour compiler seulement. Quand l'API sera sur `main`, le remplacer par `includeBuild("../../plugin")`.

## À garder en tête
- Le bloc (0, 100, 0) doit rester plein : s'il est vide, Nuagine reconstruit son spawn simple par-dessus.
- Le texte flottant au-dessus de la fontaine (y=108) vient de Nuagine (`Construction.java`), pas du build.
- Une nouvelle version **écrase toute la zone** : ce qui a été construit à la main en jeu est perdu s'il n'est pas repris dans `spawn.py`.
- Ajouter un tirage au hasard (`R.`) au milieu de `spawn.py` déplace les arbres, rochers et nuages qui suivent.

## Publier une modification
1. Modifier `spawn.py`, puis `outils/apercu.sh vue,arrivee,place` pour regarder. Les lignes `acces ...` doivent toutes dire OK.
2. Augmenter `BUILD` (seulement si le build a changé) dans `NuagineSpawn.java`, et la version dans `plugin/build.gradle.kts` **et** `plugin.yml`.
3. `cd plugin && gradle build` (Java 21).
4. Si `positions.yml` ou un bâtiment a changé : `python3 outils/verifier_positions.py`, puis `habitants.js` (passes 1, 2, puis 3 après un redémarrage et après un plantage).
5. Tester sur un serveur Paper 1.21.11 local avec Nuagine, l'arrêter, puis `python3 outils/verifier.py <monde nuagine_iles>`. Quelques `grass_block` devenus `dirt` sont normaux.
6. Sauvegarder le serveur, puis depuis la racine : `python3 outils/publier.py spawn/plugin/build/libs/NuagineSpawn.jar`, commit et push sur `main`.
7. Sur le serveur : `nuagine maj`, puis redémarrer.
