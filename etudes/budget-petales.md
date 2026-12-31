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

Jour où toutes les améliorations (713 500 ✿) sont achetées :

| Réglage | Régulier 2 h | Avancé 4 h | 4 réguliers 2 h | 4 avancés 4 h |
|---|---|---|---|---|
| Sans limite | 75 | 24 | 19 | 6 |
| 20 000 à 100 %, 20 000 à 50 %, puis 15 % | 75 | 28 | 22 | 15 |
| **20 000 à 100 %, 10 000 à 30 %, puis 5 %** | 75 | 31 | 24 | **20** |

Le débutant (1 h par jour) n'a pas fini en 120 jours, et ne touche jamais la limite.

Réglage conseillé : la dernière ligne. C'est le seul essayé, avec 20 000 / 20 000 à 25 % / 5 %, qui tient environ trois semaines pour quatre avancés sans baisser le premier palier.

Points à trancher :
- Une équipe de quatre réguliers dépasse la limite presque chaque jour (23 jours sur 24). Un régulier seul, jamais.
- Un avancé seul garde environ 5 800 ✿ par heure en moyenne sur 4 h, sous la cible de 10 000. Après environ 3 h, vendre ne rapporte presque plus.
- Compter par île ET par joueur, sinon changer d'île remet la limite à zéro.
