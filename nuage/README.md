# Le Grand Nuage

Île de nuage au sud du spawn, réveillée par les dons de tout le serveur. **Pas encore publiée** : rien dans `distribution/`.

| | |
|---|---|
| `nuage.py` | Le build, généré par le code. Écrit `plugin/src/main/resources/nuage.bin` |
| `plugin/` | `NuagineNuage`, plugin séparé : dons, gouttes, échoppe, noms. Ne modifie ni Nuagine ni NuagineSpawn |
| `apercu.sh 0 600 1000 2000` | Images du nuage à ces moments, dans `.cache/` (outils de `spawn/`) |

## Le principe du build
Chaque bloc a un ou plusieurs **moments** : `s(x, y, z, bloc, moment)`. 0 = nuage endormi, 1 à 1000 = étape 1 (le jardin), 1001 à 2000 = étape 2 (le moulin). À 62 % du jardin, le plugin montre le moment 620.

## Ce que le plugin attend du build
| Repère | Position |
|---|---|
| Arrivée, regard au sud | 0.5, 101, 74.5 (sol plein en dessous à tous les moments) |
| Cœur cliquable | x -2 à 2, y 101 à 107, z 82 à 86 |
| Texte au-dessus du cœur | 0.5, 108.6, 84.5 |
| Tableaux des noms, face au nord | étape 1 : x -12 à -8, y 101 à 103, z 80 ; étape 2 : x 8 à 12, z 80 |
| Zone du nuage | x -45 à 45, z 44 à 130, y 60 à 160 |

La passerelle ouvre la barrière du belvédère en (-1 à 1, 101, 43). Le plugin répare le build toutes les 10 minutes.

## Commandes
`/nuage`, `/nuage aller`, `/nuage boutique`, `/nuage noms`. Administration : `/nuage admin avancer [%]`, `redessiner`, `zero`.
