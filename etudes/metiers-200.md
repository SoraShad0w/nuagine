# Métiers jusqu'au niveau 200

**Validé par la personne le 31 décembre 2026** (réponse transmise par Coordination) : récompenses, pouvoirs et titres Apprenti, Maître, Légende. Courbe, primes et ordre de sortie acceptés par Coordination.

Remplace le barème de `pouvoirs-metiers.md` ; les pouvoirs du niveau 25 y sont détaillés. Calculs dans `niveaux-metiers.py`. Rien n'est programmé ni testé en jeu.

## Courbe, primes et butin doublé

| Niveau | Temps d'un joueur régulier | Primes reçues en tout | Butin doublé |
|---|---|---|---|
| 5 | 20 min | 350 ✿ | 1,6 % |
| 10 | 2 h | 1 350 ✿ | 2,2 % |
| 25 | 11 à 14 h | 5 100 ✿ | 3,5 % |
| 50 | 37 à 44 h | 11 350 ✿ | 5 % |
| 75 | 72 à 85 h | 17 600 ✿ | 6,1 % |
| 100 | 114 à 135 h | 23 850 ✿ | 7,1 % |
| 125 | 165 à 195 h | 30 100 ✿ | 7,9 % |
| 150 | 224 à 265 h | 36 350 ✿ | 8,7 % |
| 175 | 292 à 344 h | 42 600 ✿ | 9,4 % |
| 200 | 367 à 434 h | 48 850 ✿ | 10 % |

- **Points du niveau n au suivant :** 24 × n^1,5 jusqu'à 25, puis 3 000 + 45 × (n − 25).
- **Prime :** 25 × niveau, 250 ✿ au plus.
- **XP :** Éleveur et Chasseur × 3, Pêcheur × 2, cultures du Fermier 3 au lieu de 2.
- **Frein anti-ferme :** au-delà de 4 000 XP par heure dans un métier, l'XP compte pour un quart.

## Les dix paliers

| Niveau | Récompense | Règle |
|---|---|---|
| 5 | Petit lot utile | Une fois. Revente du lot : 50 ✿ au plus |
| 10 | Titre d'apprenti | Un seul titre affiché, au choix |
| 25 | Pouvoir | Voir `pouvoirs-metiers.md` |
| 50 | Titre de maître | |
| 75 | Trophée à poser sur son île | Lié au joueur, jamais vendable. Perdu : à reprendre dans le menu |
| 100 | Pouvoir amélioré, annonce au serveur | |
| 125 | Effet visuel discret pendant le travail | Se coupe dans le menu ; visible à 16 blocs au plus |
| 150 | Décor rare | Lié au joueur, jamais vendable |
| 175 | Trophée doré | Remplace l'apparence du premier, au choix |
| 200 | Titre légendaire, nom sur le mur des légendes | Le nom, le métier et la date restent pour toujours |

Entre deux paliers, tous les 10 niveaux : un petit feu d'artifice, sans objet. Il se passe ainsi toujours quelque chose bientôt.

## Récompenses par métier

| Niveau | Mineur | Bûcheron | Fermier |
|---|---|---|---|
| 5 | 32 torches, 8 charbons | 4 pousses de cerisier, 8 poudres d'os | 16 poudres d'os, 4 graines de melon |
| 10 | Apprenti mineur | Apprenti bûcheron | Apprenti fermier |
| 25 | Poches profondes | Vent d'automne | Pas de champ |
| 50 | Maître mineur | Maître bûcheron | Maître fermier |
| 75 | Trophée : pioche plantée dans la pierre | Trophée : hache dans une souche | Trophée : gerbe de blé nouée |
| 100 | Choisis un bloc que tes poches ne ramassent plus (il disparaît) | Une pousse de ton inventaire est replantée toute seule | La vitesse marche aussi sur les chemins de ton île |
| 125 | Poussière d'étoile sur les blocs minés | Feuilles roses qui tombent | Pollen doré |
| 150 | Géode lumineuse | Bonsaï de cerisier | Épouvantail |
| 175 | Pioche dorée | Hache dorée | Gerbe dorée |
| 200 | Légende de la mine | Légende des forêts | Légende des moissons |

| Niveau | Éleveur | Chasseur | Pêcheur |
|---|---|---|---|
| 5 | 2 laisses, 16 blés, 1 étiquette | 16 flèches, 3 pains | 1 canne avec Appât I, 4 nénuphars |
| 10 | Apprenti éleveur | Apprenti chasseur | Apprenti pêcheur |
| 25 | Rassemblement | Second souffle | Fil solide |
| 50 | Maître éleveur | Maître chasseur | Maître pêcheur |
| 75 | Trophée : cloche de troupeau | Trophée : arc sur son socle | Trophée : poisson sur planche |
| 100 | Rassemblement à 24 blocs, 40 animaux | Second souffle éteint aussi le feu et le poison | Une clochette sonne quand ça mord |
| 125 | Petits cœurs autour des animaux nourris | Étincelles bleues au coup final | Bulles et reflets sur l'eau |
| 150 | Panier où dort un petit animal | Lanterne de chasse bleue | Aquarium de table |
| 175 | Cloche dorée | Arc doré | Poisson doré |
| 200 | Légende des troupeaux | Légende de la nuit | Légende des eaux |

## Effets sur l'économie
- Primes : 48 850 ✿ par métier sur environ 400 h, soit 120 ✿ par heure. C'est 3 % des gains d'un joueur régulier.
- Pouvoirs du niveau 100 : aucun gain direct. Replanter les pousses fait seulement gagner du temps au Bûcheron.
- Décors et trophées : la boutique refuse déjà les objets renommés ; il faudra aussi les bloquer au marché entre joueurs.
- Second souffle reste coupé dans les donjons, sauf accord du pôle Aventure.

## Travail à prévoir
- 18 modèles à dessiner : 6 trophées, 6 trophées dorés, 6 décors.
- Un mur des légendes au spawn, prévu pour s'allonger.
- **Première sortie conseillée :** la courbe, les primes et les paliers 5 à 50. Le régulier le plus rapide atteint le niveau 75 après 72 h dans un seul métier : le reste a le temps d'arriver. Les récompenses manquées seront données à la connexion suivante.
