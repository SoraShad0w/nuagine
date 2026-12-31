# Vie du serveur

Cinq petits plugins indépendants, un dossier chacun. Tous demandent Nuagine et passent par son API (`fr.nuagine.api`).

| Dossier | Plugin | Rôle | Commandes des joueurs |
|---|---|---|---|
| `cadeau/` | NuagineCadeau | Un cadeau par jour, sept cadeaux puis on recommence. Un jour manqué ne fait rien perdre | `/cadeau` |
| `evenements/` | NuagineEvenements | Concours et pluies de pétales, à heures fixes | `/evenement` |
| `chat/` | NuagineChat | Chat, messages privés, grades, règles, modération simple | `/mp`, `/r`, `/ignorer`, `/grade`, `/titre`, `/regles` ; modérateurs : `/muet`, `/parole`, `/exclure`, `/bannir`, `/debannir`, `/chat` |
| `tableau/` | NuagineTableau | Tableau de score à droite, en-tête de la liste des joueurs | `/tableau` |
| `reglages/` | NuagineReglages | Menu où chacun active ou coupe ce qu'il veut voir | `/reglages` |

`commun/` contient deux petites classes recopiées dans chaque plugin à la compilation. `tests/` : les robots.

## Administration
| Commande | |
|---|---|
| `/grade donner [joueur] [grade]`, `/grade retirer [joueur]` | Grades de l'équipe, décrits dans `NuagineChat/config.yml`. Aucun ne rend opérateur |
| `/muet [joueur] [10m, 2h, 1j] [raison]`, `/parole [joueur]` | Empêcher d'écrire, puis rendre la parole |
| `/chat vider`, `/chat pause` | |
| `/evenement lancer [peche, recolte, mine, bois, pluie] [minutes]`, `/evenement arreter` | |

Le texte des règles est dans `NuagineChat/regles.yml`.

`/nuagine recharger` relit aussi les réglages de ces plugins.

## Ce que les plugins s'échangent
Aucun n'a besoin d'un autre : une ligne absente n'est simplement pas affichée.
- **Réglages** : dans les données du joueur, clé `nuagine:reglage_...` (voir `commun/.../Reglage.java`). Absent = activé.
- **Tableau de score** : il lit des « metadata » en mémoire. Sur le joueur : `nuagine_grade` (texte) et `nuagine_cadeau` (vrai si un cadeau attend). Sur le monde des îles : `nuagine_evenement` (liste de lignes).

- **Sons** : si NuagineDecor est installé et que le joueur a le pack, le cadeau et la fin d'un événement jouent `nuagine_decor:petales` ou `nuagine_decor:reussite` ; sinon, le son du jeu (voir `commun/.../Sons.java`).

## Pétales distribués, au maximum et par joueur
- Cadeau : 710 par semaine, soit environ 101 par jour (770 avec la revente des objets).
- Concours : 300 pour la première place, quatre fois par semaine. Une place n'est payée que s'il y a quelqu'un derrière.
- Pluie : 100, deux fois par semaine.
