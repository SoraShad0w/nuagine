# Étape 4 : où reprendre

## Fait
- L'étape 4 est sortie de Nuagine : `niveaux/`, `ameliorations/`, `metiers/`, `quetes/`. API publique `fr.nuagine.api`, expliquée dans `plugin/API.md`.
- Nuagine 0.5.0 : état « en construction » explicite (`Ile.enConstruction`), journal des achats et ventes, nom Yunori, bouton du Grand Nuage, `api.pose`.
- Lot visuel de la branche `interface` fusionné. Menus vus dans le vrai client aux échelles 2 et 3, avant cette fusion pour ma part.
- Tests (`outils/tests/`) passés avec Spawn 1.2.0 et Equilibre 1.0.0 : iles 27, menus 52, economie 27 + 7, progression 35 + 11, coupure 3.
- Lancer `progression.js` seul : avec d'autres suites en même temps, le robot n'a pas le temps de charger le monde.

## Pas testé
- `api.pose`, valeur `RANG`, action `QUETE` depuis un autre plugin ; paliers hauts du générateur ; `installer.sh`.

## Ensuite
1. Publier Nuagine 0.5.0 seul, après contrôle de Qualité et accord de Coordination. Rien de l'étape 4 n'est encore dans `distribution/`.
2. Signatures de la 0.5.1 : `ecrire` avec avis de fin, `gagnerContreObjets`.
3. Les 4 plugins en même temps que la limite de vente, les prix version 2 et les métiers à 200 niveaux (valeurs : `etudes/`, branche `claude/zen-lovelace-ufscr1`).
