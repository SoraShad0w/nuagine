# Pack de textures de Yunori

Un joueur reçoit un seul pack. Au démarrage, Nuagine réunit le `pack.zip` de chaque plugin qui dépend de lui. Le décor (écran, ciel, blocs du thème, sons) est dans son propre petit plugin, `NuagineDecor` : le retirer rend au jeu son apparence d'origine, sans rien casser.

Statut : **1.1.0 en ligne** depuis le 31 décembre 2026, avec l'aube rose (la 1.0.0, sans aube, est au commit 6d1c35e).

## État des lieux (31 décembre 2026)
Mesuré sur `etape-5` (Nuagine 0.5.0 et tous ses plugins) + `objets` + ce décor :

| | |
|---|---|
| Contenu | 22 fonds de menus, chiffres, icônes, infobulle, 10 modèles d'objets, décor |
| Poids | 1 754 Ko, dont Nuagine 1 112, décor 35 et objets 44. Limite fixée ici : 5 Mo |
| Versions | Minecraft 1.21.11 (format 75) et plus. Les versions plus anciennes le refusent ; elles ne peuvent pas entrer sur le serveur non plus |
| Vrai client | chargé sans aucune erreur de plus que le jeu seul |
| Conflits | aucun aujourd'hui |

Risques trouvés :
- **Même nom de fichier** : Nuagine garde le premier plugin lu et ignore l'autre, avec un simple avertissement. D'où les noms réservés ci-dessous.
- **Mêmes caractères** : chaque fond a sa propre police depuis l'étape 4, donc `E100` peut servir partout. Seule la police du jeu (`minecraft:default`) est commune : personne n'y ajoute rien, sauf le décor pour ✿.
- **Fichiers du jeu** : deux plugins qui changent le même se gênent. Un seul propriétaire par fichier.
- **278 Ko en double** : des morceaux de fonds identiques sont copiés dans chaque menu. Sans danger, à alléger dans `outils/fonds.py`.

## Règles
**Noms.** Un plugin = un espace de noms, minuscules et `_` seulement : `nuagine` + `_` + nom du dossier. Réservés : `nuagine`, `nuagine_decor`, `nuagine_arbre`, `nuagine_ambiance`, `nuagine_objets`, `nuagine_niveaux`, `nuagine_ameliorations`, `nuagine_metiers`, `nuagine_quetes`, `nuagine_aventure`, `nuagine_cadeau`, `nuagine_reglages`, `nuagine_evenements`, `nuagine_chat`, `nuagine_tableau`, `nuagine_nuage`, `nuagine_spawn`, `nuagine_equilibre`. Un nouveau : l'ajouter ici et dans `RESERVE` de `controle.py`.

**Fichiers du jeu** (`assets/minecraft/`) : seulement `nuagine_decor`, sauf huit fichiers `items/` réservés à `nuagine_objets` (pioche, hache, houe en diamant, canne à pêche, éclat d'améthyste, plume, coquille de nautile, haut fourneau) et deux réservés à `nuagine_arbre` (`cherry_log`, `cherry_leaves`), et vingt et un réservés à `nuagine_metiers` (les objets qui portent ses trophées et décorations, liste dans `controle.py`). Règle : le fichier est déclaré dans `PERMIS` (`controle.py`), un seul plugin par fichier, et l'objet ordinaire garde le dessin du jeu en `fallback` ; `controle.py --jeu` le vérifie, `banc/objets_ordinaires.py` le compare dans le vrai client. Qui a besoin d'un cas de plus dans l'un de ces fichiers le demande à son propriétaire. Le modèle de secours reste celui du jeu.

**Caractères** (dans la police de son propre plugin, jamais dans celle du jeu) :

| Plage | Usage |
|---|---|
| `E000`–`E00F` | décalages des fonds |
| `E010`–`E0FF` | décalages des chiffres |
| `E100`–`E11D` | les 30 tuiles d'un fond |
| `E800`–`E8FF` | chiffres et pétale des menus (`nuagine:chiffres`) |
| `EB00`–`EB5F`, `ED00`–`ED2F` | nombres foncés et barres, seulement dans `nuagine:chiffres` (Interface) |
| depuis `E100` | mots d'un plugin, dans sa police `<espace>:mots` |
| `EA00`–`EAFF` | Objets |
| `EB00`–`EBFF` | Aventure |
| `EC00`–`ECFF` | Vie du serveur (chat, grades, tableau) |
| `ED00`–`EDFF` | Spawn et Grand Nuage |
| `F000`–`F0FF` | Décor |
| `✿` (`273F`) | pétale, partout |

Une même plage peut servir dans deux polices différentes ; seule la police du jeu est commune. Un caractère de plus de 256 points de côté disparaît en jeu sans message : `controle.py` le refuse.

**Images** : objets et blocs carrés, en multiples de 16, 64 points au plus sauf bonne raison. Écran du jeu en taille d'origine (1 point = 1 point du jeu), net à toutes les échelles.

**Origine** : dessiné ou calculé par le code, ou libre de droits avec la licence notée. Jamais d'image ni de capture contenant des images de Mojang.

**Sans le pack**, tout doit rester compréhensible :
- un texte n'utilise un caractère privé que si le joueur a le pack ; ✿ est permis partout, le jeu en a déjà un ;
- `item_model` seulement si le joueur a le pack, sinon l'objet devient un cube violet et noir. Pour un objet gardé par le joueur : `custom_model_data`, qui montre l'objet normal sans le pack ;
- un son du pack est muet sans lui : il accompagne un message, il ne le remplace pas.

## Le décor
`python3 pack/decor.py` dessine tout et écrit `plugin/src/main/resources/pack.zip` ; `apercu.png` montre toutes les images. Compiler : `cd pack/plugin && gradle build`.

| Changé | Détail |
|---|---|
| Barre d'objets, seconde main | bord rose, cases foncées pour garder les nombres lisibles, choix crème et or |
| Cœurs | framboise ; poison, absorption et gel gardent leur couleur, wither en gris, monture en caramel |
| Faim | pilon doré, vidé en prune |
| Expérience | vert tendre : le nombre du niveau est vert et un pack ne peut pas le changer |
| Pétale ✿ | dessiné, prend la couleur du texte |
| Soleil, lune (8 phases), nuages | ronds, halo rose ou lilas ; nuages plus arrondis |
| Blocs | cerisier (feuilles, planches, bûches) et laine blanche ; mêmes teintes générales |
| Sons | `nuagine_decor:petales`, `nuagine_decor:reussite` (à écouter dans `sons/`). Aucun plugin ne les joue encore |

## Les écrans du jeu (1.2.0)
`ecrans.py` dessine l'inventaire et tous les écrans courants en crème et corail, comme nos menus (choix de la personne) : coffres, tonneau, Shulker, établi, fours, enclume, enchantement, alambic, meule, table de forge, tailleur de pierre, métier à tisser, cartographie, entonnoir, distributeur, fabricateur, villageois, balise, cheval, créatif, livre de recettes, effets, bulles d'aide. `decor.py` les range dans le pack. `ecrans.png` montre les fonds.

Règles : fond clair sous les titres, que le jeu écrit en gris foncé ; cases plus foncées en bas, où il écrit les quantités en blanc ; plaque prune sous les textes clairs ; aucune case déplacée ; un point d'image = un point d'interface. `generic_54.png` est dessiné par le jeu en deux morceaux : le dégradé commence donc sous la ligne 126.

`python3 pack/banc/ecrans.py <jeu> <dossier avec paper.jar> <pack.zip> <photos> [2,3] [coffre,etabli…]` ouvre et remplit chaque écran dans le vrai client. Photos jamais dans le dépôt.

`widgets()` : boutons, curseurs, cases à cocher, champs de texte et barres de défilement du jeu entier, donc aussi le menu Échap et les options (choix de la personne). `banc/boutons.py` les photographie : normal, survolé, désactivé, options, écran de mort.

Pas changés : le survol des cases, le papier des cartes, les silhouettes autres que l'armure et le bouclier, les onglets des statistiques.

## L'aube rose (1.1.0)
Un pack ne peut pas changer la couleur du ciel : en 1.21.11 elle vient du serveur. `NuagineDecor` s'en charge, donc même un joueur sans pack la voit.

- **Où** : seulement le monde des îles (`monde` dans la configuration de Nuagine). Les autres gardent leur type d'origine.
- **Quand** : lever et coucher roses, matin rosé. Midi et la nuit ne changent pas.
- **Comment** : `python3 pack/aube.py` écrit les couleurs dans `plugin/src/main/resources/aube/`, un type de monde identique à celui du jeu sauf le ciel. Le plugin le donne au monde des îles en mémoire, à chaque démarrage : ni les blocs, ni les biomes, ni le type des mondes ne sont modifiés sur le disque.
- **Revenir en arrière** : `aube: false` dans `plugins/NuagineDecor/config.yml`, ou retirer le plugin, puis redémarrer.
- **Autre version de Minecraft** : Paper n'offre pas ce réglage, le plugin passe par l'intérieur du serveur, et un type de monde que le jeu refuse empêche **tout le serveur de démarrer**. L'aube ne s'active donc qu'en 1.21.11 (`VERSION` dans `Amorce.java`) ; ailleurs, un avertissement et le ciel normal, le reste du décor marche. À chaque nouvelle version : vérifier `aube/data/` sur un serveur de test, puis changer `VERSION`.
- **Ce qui reste dans les fichiers** : tant que l'aube est active, le jeu inscrit le nom du paquet, `NuagineDecor/aube`, dans le `level.dat` de chaque monde. Une fois le plugin retiré, ce nom y reste jusqu'au premier démarrage et à l'enregistrement qui suit (un peu plus longtemps dans la copie `level.dat_old`). Ce démarrage écrit une fois `Missing data pack NuagineDecor/aube` au journal. Ce n'est qu'un nom dans une liste : sans danger, ni blocs ni biomes ne sont touchés.
- **`paper-plugin.yml`** : la dépendance à Nuagine doit avoir `join-classpath: true`. Sinon Paper ne la déclare pas et Nuagine ne réunit pas le `pack.zip` du plugin, sans aucun message.

Preuve, sur la copie jetable d'un serveur : `python3 pack/banc/monde_intact.py <copie>` compare blocs et biomes avant, avec l'aube, puis sans le plugin. `temoin` à la fin refait les mêmes étapes sans l'aube : on y voit les mêmes petits changements naturels (herbe, lianes). Photos : `banc/aube.py` (`--meteo` pour la pluie et l'orage).

## Dessiner un modèle ou un personnage
Règles communes, tirées du décor, des trophées et de Kitsu :
- **Taille** : 1 point = 1 unité du modèle (16 unités = 1 bloc), jamais plus fin. Une seule image par modèle ou par famille : 64 points pour un objet, 128 pour une famille d'objets. Un personnage peut avoir 2 points par unité, comme Kitsu, et une image de 128 points, 256 s'il le faut (60 Ko au plus).
- **Couleurs** : rose `#ff9fc0`, or `#f8c24c`, crème `#fff6ea`, prune `#7a3246`, bois `#8a4c34`. Deux tons proches par matière et un accent rare. Le violet est réservé à la magie (cristaux des objets magiques, queue de Kitsu).
- **Contours** : aucun trait noir ni bord foncé tout autour. Une forme se détache par sa couleur et son relief ; le plus foncé est un prune ou un brun, pas du noir.
- **Ombres** : le jeu ombre déjà chaque face. Ne pas peindre de lumière venant d'un côté ; au plus 10 % plus sombre vers le bas. `light_emission` seulement pour ce qui brille vraiment.
- **Cubes** : deux faces au même endroit scintillent, les décaler d'au moins 0,1 (`python3 pack/banc/scintille.py <pack>` les trouve). Environ 50 cubes par objet, 65 au plus.
- **Visage** : yeux de 2 points de large avec un reflet, lisibles à 5 blocs.

## Récompenses de métier
Portées par `NuagineMetiers`, espace `nuagine_metiers`. `python3 pack/trophees/modeles.py` écrit les modèles dans `trophees/pack/`, `python3 pack/trophees/apercu.py` les dessine dans `trophees/apercu.png` sans image du jeu. Les 21 sont faits et vus dans le vrai client, de jour et de nuit ; environ 75 Ko en tout. `modeles.py` signale les faces qui scintilleraient.

- **Noms** : `trophee_<métier>` et `trophee_<métier>_or` (`mineur`, `bucheron`, `fermier`, `eleveur`, `chasseur`, `pecheur`, `aventurier`) ; décors `geode`, `bonsai`, `epouvantail`, `panier`, `lanterne_chasse`, `aquarium`, `carte_relief`.
- **Poser** : un `item_display` en mode `fixed`, à l'échelle 1, son centre à 0,5 au-dessus du sol. Le devant regarde du côté où l'`item_display` est tourné.
- **Doré** : socle prune et or, liseré et quatre lampes qui restent claires la nuit. Elles n'éclairent pas les blocs autour.
- **À livrer** : copier `trophees/pack/assets/nuagine_metiers` dans le `pack.zip` de NuagineMetiers.

Objet normal montré à un joueur sans le pack (`item_model` seulement s'il a le pack) :

| Métier | Trophée (75) | Doré (175) | Décor (150) |
|---|---|---|---|
| Mineur | `iron_pickaxe` | `golden_pickaxe` | géode : `amethyst_cluster` |
| Bûcheron | `iron_axe` | `golden_axe` | bonsaï : `cherry_sapling` |
| Fermier | `wheat` | `hay_block` | épouvantail : `carved_pumpkin` |
| Éleveur | `goat_horn` | `bell` | panier : `brown_bed` |
| Chasseur | `bow` | `spectral_arrow` | lanterne bleue : `soul_lantern` |
| Pêcheur | `cod` | `pufferfish` | aquarium : `tropical_fish_bucket` |
| Aventurier | `lantern` | `glowstone` | carte en relief : `map` |

Ces objets gardent leur usage normal (poser, manger, équiper, tirer) : le plugin doit le bloquer.

## Contrôle automatique
```
python3 pack/banc/client.py                                       # une fois, dans un dossier vide hors du dépôt : télécharge le jeu officiel
python3 pack/controle.py .                                        # rapide : tous les pack.zip du dépôt
python3 pack/controle.py --jeu <jeu> --client . objets/pack       # complet : charge en plus le vrai client, environ 25 s
python3 pack/essais.py                                            # vérifie le contrôle lui-même avec des packs abîmés exprès
```
Il refuse : JSON illisible ou clé écrite deux fois, image, modèle, police ou son manquant, nom refusé par le jeu, fichier fourni par deux plugins, espace non réservé, caractère hors de la zone privée, fichier du jeu inexistant en 1.21.11, pack trop lourd, toute erreur du client absente sans le pack.

Photos : `banc/scene.py` (avant / après), `banc/objets.py` (modèles posés, en main, en case), `banc/ecran.py` (échelles 2 et 4, cœurs spéciaux) et `banc/serveur_complet.py` (un joueur accepte le pack, un autre le refuse ; `--lieux` ajoute le spawn et le Grand Nuage). Il faut Xvfb, xdotool et imagemagick, et une seule de ces commandes à la fois. Ces photos contiennent des images de Mojang : jamais dans le dépôt.
