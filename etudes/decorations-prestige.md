# Décorations de prestige : proposition

Pour après l'ouverture. **Rien n'est codé.** Les prix sont calculés avec `simulation-30-jours.py`, à revoir après deux semaines de vrais chiffres.

**Le besoin :** quatre joueurs avancés finissent toutes les améliorations vers le jour 13, puis gardent environ 1 million ✿ au jour 30, sans but.

**La règle :** seulement du beau. Aucun gain, aucun point d'île, aucun classement des dépenses. Rien ne se vend, ne s'échange ni ne se rembourse.

## Trois idées qui se complètent

### 1. La Constellation de l'île : la dépense sans fin
Au-dessus de l'île, un ciel vide. On y allume des étoiles une par une ; elles dessinent des figures du thème : pétale, nuage, lanterne, cerisier, renard.
- **Prix :** 5 000 ✿ la première, puis 250 ✿ de plus à chaque étoile, 50 000 ✿ au maximum.
- **Sans fin :** une figure compte 12 étoiles. Une fois les cinq figures finies, elles reprennent dans une autre couleur. Le ciel montre une figure à la fois, au choix du chef : jamais plus de 12 étoiles affichées.
- **Pour les visiteurs :** ils voient la figure et son nom, jamais le prix payé.

### 2. Le Jardin céleste : six belles pièces, une fois chacune
| Pièce | Prix |
|---|---|
| Lanternes flottantes, qui s'allument la nuit | 25 000 ✿ |
| Carillon de nuage, qui tinte quand on passe | 40 000 ✿ |
| Bassin de lune, avec son reflet | 60 000 ✿ |
| Torii d'aube | 90 000 ✿ |
| Pont de brume | 130 000 ✿ |
| Renard céleste endormi | 180 000 ✿ |

Total : 525 000 ✿. Choisies au menu, posées sur l'île, déplacées autant qu'on veut.

### 3. La Fête des lanternes : dépenser ensemble
Au Grand Nuage, chacun peut lâcher une lanterne à 1 000 ✿, avec son pseudo. Elle monte et disparaît. Cent lanternes lâchées par tout le serveur lancent un ciel de lanternes pour tous pendant dix minutes. Accessible aux petits joueurs, et sans fin.

## Est-ce que ça suffit ?
| Île | Après 30 jours de plus | Après 90 jours de plus |
|---|---|---|
| Quatre avancés (1 million ✿ de côté, 55 000 par jour) | Jardin fini et 112 étoiles | Jardin fini et 189 étoiles |
| Un avancé seul (24 000 par jour) | 58 étoiles | 113 étoiles |
| Deux réguliers (14 000 par jour) | 41 étoiles | 82 étoiles |

Dans ce calcul, l'île dépense tout ; seuls les quatre avancés achètent d’abord le Jardin, les autres vont droit aux étoiles. Il reste toujours une étoile à allumer.

## Pour le coder
- **Liées à l'île, jamais des objets.** Rien à dupliquer, à perdre ni à vendre. Seul le chef achète, avec une confirmation.
- Le retrait des pétales et l'achat s'écrivent en une seule fois : une coupure ne peut ni faire payer deux fois ni donner gratuitement.
- Île supprimée : tout part avec elle, et la confirmation le dit. Un membre qui part n'emporte rien.
- Une étoile et une pièce sont des affichages du jeu, sans bloc ni collision, visibles avec et sans le pack.

## Ordre conseillé
La Constellation d'abord : elle règle le problème à elle seule. Puis la Fête des lanternes, petite. Le Jardin ensuite, car il demande six modèles à dessiner.
