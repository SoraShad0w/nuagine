# Offrandes de l'Arbre-cœur : en combien de jours ?

Paniers de la branche `iles` passés dans la simulation (`offrandes-30-jours.py`). **Tout est calculé, rien n'est mesuré en jeu.** Le joueur offre 12,5 % de ses gains, trois envies de valeur moyenne sur sept.

## Conclusion
Le rythme voulu est atteint : quatre âges en 16 jours environ pour un régulier, et l'âge 7 reste un projet d'équipe. **Garder les valeurs et les augmentations par coéquipier.** Changer seulement trois envies, trop longues à réunir pour leur valeur.

## Jour de chaque âge, avec les quantités conseillées
| | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|
| Débutant, 1 h, sans les branches | 2 | 8 | 23 | 54 | 104 | 173 |
| Débutant, avec les branches | 1 | 5 | 16 | 47 | 97 | 166 |
| Régulier, 2 h, sans les branches | 2 | 4 | 9 | 16 | 27 | 43 |
| Régulier, avec les branches | 1 | 3 | 8 | 16 | 27 | 42 |
| Deux réguliers, avec ou sans | 1 | 2 | 5 | 9 | 16 | 27 |
| Quatre réguliers, avec ou sans | 1 | 2 | 3 | 6 | 11 | 20 |
| Quatre avancés, 4 h, avec ou sans | 1 | 1 | 2 | 3 | 6 | 10 |

- Avec les quantités actuelles, presque pareil : régulier seul 2, 4, 9, 17, 29, 45 sans les branches ; quatre réguliers 1, 2, 4, 6, 11, 21.
- Trois envies les moins chères : âge 7 au jour 23 pour un régulier seul. Les plus chères : jour 58. En offrant 20 % des gains au lieu de 12,5 %, il faut environ un tiers de temps en moins.
- **Les branches aident surtout le débutant** (une semaine gagnée). Ailleurs, les offrandes vont plus vite qu'elles.

## Ce qu'il faut changer : le temps, pas la valeur
Hypothèses : 2 000 blocs minés par heure, sans Fortune ; un monstre sur quatre est de la bonne sorte ; une pomme tous les quatre chênes.

| Envie | Problème | Exemple |
|---|---|---|
| **Mineur** | Le diamant n'apparaît qu'au cinquième générateur (60 000 ✿), l'or au quatrième. Un régulier arrive à l'âge 4 avant de l'avoir | 24 diamants : 12 000 ✿ à la boutique, ou environ 12 000 blocs ensuite |
| **Chasseur** | Très long pour peu de valeur | dernier panier : environ 2 100 monstres, pour 2 900 ✿ |
| **Bûcheron** | Seuls les chênes donnent des pommes, il en faut plus que pour les bûches | 128 pommes : environ 510 chênes ; 1 792 bûches : environ 360 arbres |

À copier dans `iles/plugin/src/main/resources/config.yml` :
```yaml
  mineur: [COAL 32, IRON_INGOT 64 COAL 64, IRON_INGOT 160 COPPER_INGOT 160 COAL 128, IRON_INGOT 256 GOLD_INGOT 96 COPPER_INGOT 256 COAL 128, IRON_INGOT 320 GOLD_INGOT 192 DIAMOND 10 COAL 320, IRON_INGOT 512 GOLD_INGOT 256 DIAMOND 16 COAL 256]
  bucheron: [LOGS 32, LOGS 160, LOGS 448 APPLE 16, LOGS 896 APPLE 32, LOGS 1344 APPLE 48, LOGS 1792 APPLE 64]
  chasseur: [BONE 16 STRING 8, BONE 32 STRING 32 GUNPOWDER 8, BONE 64 STRING 64 GUNPOWDER 32 ENDER_PEARL 2, BONE 128 STRING 96 GUNPOWDER 64 ENDER_PEARL 4, BONE 192 STRING 160 GUNPOWDER 96 ENDER_PEARL 6, BONE 256 STRING 224 GUNPOWDER 128 ENDER_PEARL 8]
```
Fermier, Éleveur, Pêcheur et pétales : rien à changer. Le Pêcheur paraît bon marché, mais son dernier panier demande environ 630 prises.

## À mesurer avec les premiers joueurs
Le jour des âges 4 et 5, et les envies choisies. Si une envie n'est presque jamais comblée, elle est encore trop longue.
