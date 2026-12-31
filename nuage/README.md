# Le Grand Nuage

Île de nuage au sud du spawn, réveillée par les dons de tout le serveur. **Pas encore publiée** : rien dans `distribution/`.

| | |
|---|---|
| `nuage.py` | Le build, généré par le code. Écrit `plugin/src/main/resources/nuage.bin` |
| `fonds.py` | Les fonds illustrés des menus. Écrit `plugin/src/main/resources/pack.zip`, réuni au pack par Nuagine |
| `plugin/` | `NuagineNuage`, plugin séparé : dons, gouttes, échoppe, noms. Ne modifie ni Nuagine ni NuagineSpawn |
| `verifier.py [monde moment]` | Contrôle la zone, l'arrivée et l'accès à pied à dix moments ; compare aussi un monde de test (serveur arrêté) |
| `apercu.sh [-v vue,vue] 0 600 1000 2000` | Images du nuage à ces moments, dans `.cache/` (outils de `spawn/`) |

## Le principe du build
Chaque bloc a un ou plusieurs **moments** : `s(x, y, z, bloc, moment)`. 0 = nuage endormi, 1 à 1000 = étape 1 (le jardin), 1001 à 2000 = étape 2 (le moulin). À 62 % du jardin, le plugin montre le moment 620.
Un décor posé sur le nuage remplace le réveil prévu à cet endroit, même s'il arrive avant lui.

- **Nuage :** des bulles fondues ensemble (`touffe`, `bulle`), finies en couches de neige. Creux à l'intérieur. La neige est retirée à moins de 4 blocs d'une lumière, sinon elle fond.
- **Cœur :** il se remplit du bas vers le haut pendant l'étape 1. Les quatre lampes autour s'allument à 25, 50, 75 et 100 % de chaque vœu.
- **Passerelle :** tracé et hauteur dans `trace(z)`. Garde-corps en vitres, un poteau tous les 7 blocs ; `verifier.py` contrôle qu'on ne peut pas tomber en marchant.
- **Jardin (ouest) :** pergola, kiosque en (-20, 101, 85), mare, trois cerisiers, ruches. Gradins face au cœur en z 93 à 97.
- **Moulin (est) :** centre (14, 101, 92), porte à l'ouest, échelle vers la galerie à y=107, champ de blé en (21, 101, 83).

## Ce que le plugin attend du build
| Repère | Position |
|---|---|
| Arrivée, regard au sud | 0.5, 101, 74.5 (sol plein en dessous à tous les moments) |
| Cœur cliquable | x -2 à 2, y 101 à 107, z 82 à 86 |
| Texte au-dessus du cœur | 0.5, 109.2, 84.5 |
| Tableaux des noms, face au nord | étape 1 : x -12 à -8, y 101 à 103, z 80 ; étape 2 : x 8 à 12, z 80 |
| Zone du nuage | x -45 à 45, z 44 à 130, y 60 à 160 |

La passerelle ouvre la barrière du belvédère en (-1 à 1, 101, 43). Le plugin répare le build toutes les 10 minutes.

## Lien avec Nuagine
Il faut une version de Nuagine qui a le point de sauvegarde (`api.auPoint`) ; sinon le nuage reste endormi sans rien modifier : le journal le dit, et `/nuage` répond qu'il se repose. Le nuage ajoute son bouton dans `/menu` (clé « nuage »). Les menus sont dans `Ecran.java` et `Vue.java` : illustrés, ou en icônes simples si le joueur refuse le pack.

`action(joueur, "DON", points)` part une fois le don enregistré, une dizaine de secondes après le clic. Plusieurs dons rapprochés font un seul signal. Si le joueur est parti ou si le serveur s'est arrêté, il part à son retour.

## Enregistrement (`Registre.java`)
| Fichier | Contenu | Écrit |
|---|---|---|
| `nuage.json` | dons, avancée, gouttes gagnées en tout | au point de sauvegarde de Nuagine, avec le monde et les joueurs |
| `depenses.json` | gouttes dépensées | tout de suite, avant de donner l'objet acheté |

Solde = gagnées moins dépensées. Seules les gouttes gagnées déjà écrites se dépensent : sinon, le joueur doit réessayer quelques secondes plus tard. Le fichier de la 1.0.0 se reprend tel quel.
`partie` relie les deux fichiers : elle change à la remise à zéro, et les dépenses d'une autre partie sont ignorées.

## Commandes
`/nuage`, `/nuage aller`, `/nuage boutique`, `/nuage noms`. Administration : `/nuage admin avancer [%]`, `redessiner`, `zero`.

## Ce qui est garanti, et testé
- Un don pris est un don compté, même si l'inventaire change pendant le clic, si deux joueurs finissent un vœu ensemble, ou si le menu est resté ouvert sur l'ancien vœu.
- Le don, l'inventaire et le monde sont enregistrés ensemble. Essayé avec une coupure à plusieurs moments et avec un arrêt normal (`essais/coupure.js`).
- Limite assumée : le joueur et le monde s'écrivent juste avant les dons (environ 0,15 s, plus si le serveur est chargé). Une coupure brutale à cet instant perd le don. Un joueur qui donne puis part aussitôt est enregistré par le jeu avant ses dons : l'intervalle dure alors jusqu'au point suivant, environ 8 s ; de même après un `save-all`. Un arrêt normal mené à son terme ne perd rien.
- Après le dernier vœu, le nuage rêve : blé, bûches et pierre se donnent sans fin, 100 points par jour au plus. La barre commune recommence quand elle est pleine, avec une annonce et un petit feu d'artifice.
- Le week-end, si un vœu dure depuis plus de 7 jours, les dons comptent double, à minuit pile dans le fuseau de `config.yml`.

## Rendre un don perdu après une coupure brutale
1. Dans le journal d'avant la coupure (`logs/`), prendre la dernière ligne « Don de <joueur> … total N » et comparer N aux `points` du joueur dans `nuage.json`, avant qu'il redonne. Égaux : rien n'est perdu. Moins dans le fichier : les derniers dons, jusqu'à cette différence, sont perdus.
2. Chercher ces objets dans son inventaire **et là où il les avait pris** (coffre, baril…) : ils ont pu y revenir avec le monde. Seulement s'ils n'y sont pas, les lui rendre avec `give <joueur> <objet en minuscules> <quantité>`, d'après ces lignes. Il les redonne lui-même au nuage.

Essais : voir `essais/` (robots, serveur local) et `REPRISE.md` pour les lancer. Calcul du week-end : `./gradlew test` dans `plugin/`.
