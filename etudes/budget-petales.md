# Budget des pétales

Calculs et hypothèses de quantités par heure : rien n'est testé en jeu. Lu dans `etape-4` (18e69dd), `etape-5` (0d9c8c5) et le Grand Nuage (ce72036).

## Cibles par heure active (validées par Coordination)

| ✿ par heure | Débutant | Régulier | Avancé |
|---|---|---|---|
| Mine, prix actuels | 1 400 | 5 400 | 42 100 |
| Mine, prix version 2 | 1 200 | 3 600 | 20 800 |
| Verrue, prix version 2 | 800 | 5 400 | 27 800 |
| **Cible** | **1 500** | **4 000** | **10 000** |

Validé aussi : butin doublé à 10 % au plus ; dernier générateur COAL 9, COPPER 4, IRON 9, REDSTONE 3, GOLD 3, LAPIS 1, DIAMOND 0.4, EMERALD 0.3 ; cadeau quotidien de 100 à 300.

## Hors boutique

- Étape 5, au plus par joueur et par semaine : cadeau 730, concours 4 × 300, pluie 2 × 100, soit 2 130 (environ 300 par jour). Un joueur régulier (2 h par jour) gagne environ 8 000 par jour à la boutique : ce n'est pas trop.
- Avec les quêtes du jour (1 200 au plus), le total est d'environ 1 500 par jour : c'est le plafond conseillé.

## Limite de vente par île et par jour (simulation : `limite.py`)

**Règle en une phrase :** « Chaque jour, ton île vend 20 000 ✿ au prix normal, plus 4 000 ✿ par coéquipier actif ; au-delà, les prix baissent. »

- Première tranche : 20 000 + 4 000 par coéquipier actif, à 100 %. Deuxième tranche, moitié de la première : 30 %. Ensuite : 10 %.
- Coéquipier actif : membre de l'île depuis au moins 3 jours, ET au moins 400 XP de métier gagnés ce jour-là. Un faux compte devrait donc vraiment miner ou récolter chaque jour, pour 4 000 ✿ de plus au prix normal.
- Le total vendu se compte aussi par joueur : changer d'île ne remet pas la limite à zéro.

**Décision de Coordination : limite acceptée, hausse des améliorations refusée.** La proposition ci-dessous est gardée pour mémoire.

**La limite seule ne suffit pas.** Quatre réguliers sans limite finissent déjà toutes les améliorations au jour 19 : quatre avancés ne peuvent pas être plus lents sans gêner les réguliers. Il faut aussi monter le dernier palier des grandes améliorations, sans toucher aux premiers : 160 000 → 260 000, 150 000 → 260 000, 80 000 → 135 000, 75 000 → 130 000. Total : 713 500 → 1 033 500 ✿.

| Profil | Fin des améliorations | Jours limités | Gain perdu | Gain par heure et par joueur |
|---|---|---|---|---|
| Débutant 1 h | plus de 199 jours | 0 | 0 % | 1 500 |
| Régulier 2 h | jour 109 | 0 | 0 % | 4 000 |
| Avancé 4 h | jour 43 | 40 | 28 % | 6 000 |
| Quatre réguliers 2 h | jour 27 | 2 (avant les 3 jours d'ancienneté) | 2 % | 4 000 |
| Quatre avancés 4 h | jour 21 | 21 | 66 % | 3 000 |

Aux prix actuels des améliorations, la même limite donne le jour 15 pour quatre avancés. Un avancé seul garde 6 000 ✿ par heure en moyenne, sous la cible de 10 000, qui reste son gain avant la limite.
