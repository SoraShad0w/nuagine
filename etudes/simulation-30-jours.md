# 30 jours d'économie, tout compris

Calcul fait avec les vrais réglages des branches (31 décembre 2026) : `simulation-30-jours.py`. **Les quantités par heure sont des hypothèses, rien n'est mesuré en jeu.**

## Conclusion
L'économie tient. Aucune boucle d'achat et revente dans les 1 428 recettes lues : au mieux, on récupère 25 % de sa mise. **Deux réglages changés avant l'ouverture**, et une dépense à prévoir ensuite.

| Changé | Où | Pourquoi |
|---|---|---|
| Magnétite (`LODESTONE`) : **60 → 10** points | `niveaux`, `config.yml` | Elle ne coûte plus que 8 pierres taillées et 1 fer. Avec 244 magnétites, soit 2 900 ✿ de matières ou 19 500 ✿ d'achats, une île passe au niveau 40, le plus haut demandé |
| Œuf de villageois : **retiré de la vente** | `boutique.yml` | 15 000 ✿, le plus cher de la boutique, alors que les échanges sont bloqués. Le remettre si les échanges reviennent |

Points d'île vérifiés après le changement : aucun autre bloc n'est aussi avantageux. Atteindre le niveau 40 demande maintenant environ 10 500 blocs récoltés, ou 38 000 ✿ d'achats, avec au moins quatre sortes de blocs.

## Ce que gagne un joueur en 30 jours

| Joueur | Seul | À deux | À quatre | Par heure (seul / à quatre) | Améliorations finies (seul / à quatre) |
|---|---|---|---|---|---|
| Débutant, 1 h par jour | 63 000 | 63 000 | 68 000 | 2 100 / 2 300 | non / non |
| Régulier, 2 h | 213 000 | 219 000 | 224 000 | 3 500 / 3 700 | non / jour 25 |
| Avancé, 4 h | 713 000 | 538 000 | 426 000 | 5 900 / 3 500 | jour 31 / jour 13 |
| Acharné, 8 h, grande ferme | 1 077 000 | 834 000 | 712 000 | 4 500 / 3 000 | jour 21 / jour 9 |

Avec des quantités deux fois plus petites ou une fois et demie plus grandes, l'ordre reste le même : le régulier seul gagne de 2 500 à 4 600 ✿ par heure, et quatre avancés finissent entre les jours 12 et 14.

## D'où viennent les pétales

| Part des gains, joueur seul | Débutant | Régulier | Avancé |
|---|---|---|---|
| Boutique | 31 % | 58 % | 83 % |
| Quêtes du jour | 26 % | 16 % | 5 % |
| Primes de métier | 23 % | 15 % | 7 % |
| Aventure (une seule fois) | 10 % | 5 % | 2 % |
| Cadeau, concours, pluie | 7 % | 2 % | moins de 1 % |
| Donjon | 4 % | 4 % | 2 % |

Hors boutique, ce qui revient chaque jour donne 730, 1 500 et 1 900 ✿. La cible est de 1 500. Les primes de métier et l'aventure ajoutent autant le premier mois, puis s'épuisent : c'est le coup de pouce du départ.

## Rapporte trop
- **Rien pour un joueur normal.** La limite de vente ne touche jamais le débutant ni le régulier.
- **La grande ferme** est bien tenue : 132 000 ✿ de ventes par jour en rapportent 33 000.
- **Quatre avancés** gagnent moins chacun que seuls. C'est voulu : ils partagent une seule fois le prix des améliorations.

## Sert peu
- **Cinquième générateur (160 000 ✿)** : environ 500 h de mine pour le rembourser, 145 h avec Fortune III. C'est un achat de prestige, et la première source régulière de diamants et d'émeraudes. À garder.
- **Places d'équipe (111 000 ✿)** : inutiles à quatre ou moins. Normal.
- **Blé donné au Grand Nuage** : 1 point pour 3 ✿ de blé, contre 2 points pour 2 ✿ de pousses. Le passer à 2 points serait plus juste, sans urgence.
- **Cadeau du jour** : environ 100 ✿, vite négligeable. C'est son rôle : un petit bonjour.

## Ne pas toucher
Prix de la boutique, primes, quêtes, donjon, concours, offrandes de l'arbre (2 à 7 % des gains), Forge (1 500 ✿), prix des améliorations.

## À prévoir après l'ouverture
**Une dépense sans fin.** Une fois les améliorations finies, plus rien ne demande beaucoup de pétales : quatre avancés gardent environ 1 million ✿ au jour 30. Ce n'est pas dangereux, la boutique ne vend rien de puissant, mais ils n'ont plus de but. Proposition : `decorations-prestige.md`. À décider après deux semaines de vrais chiffres.

## À mesurer avec les premiers joueurs
Pétales gagnés par heure, blocs cassés par heure, et jour où la première île finit ses améliorations. Si un régulier dépasse 6 000 ✿ par heure, chercher la cause avant de toucher aux prix.
