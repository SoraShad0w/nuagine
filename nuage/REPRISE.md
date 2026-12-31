# État du Grand Nuage

**Rien n'est publié** : ni `distribution/`, ni serveur en ligne.
- **1.0.0** : commit c073a13, remplacée par la 1.0.1.
- **1.0.1** : la suite de cette branche. Enregistrement au point de sauvegarde de Nuagine.

## Reste à faire
1. La 1.0.0 ne sera pas publiée (décision de Coordination).
2. 1.0.1 : **feu vert de Qualité** sur le commit 90bd371 avec Nuagine 0.6.1 (`sauvegarde` df84741). Attend l'accord de Coordination. Signal DON après l'enregistrement : accepté par Coordination. À publier avec ou après la version de Nuagine qui a `auPoint`, avant l'ouverture au public.
3. En attendant cette version sur `main`, la 1.0.1 se compile avec la branche `sauvegarde` : `./gradlew build -Pnuagine=<dossier plugin de cette branche>`.

## 1.0.1 : essayée
Relue par l'Ingénieur (5e99a28) : rien à corriger. Depuis, seulement la ligne « Don de » au journal.
- **Branche `sauvegarde` fa30f44 (Nuagine 0.6.1)**, sans échec : `api`, `dons`, `chantier` ; avec niveaux, améliorations, métiers et quêtes : `ensemble`, `conservation`, `menu-perime`, `recolte` ; `coupure` à 4000 et 9500 ms. Vrai client, échelle 3 : don, achat refusé avant l'enregistrement, achat après.
- **Branche `sauvegarde` 1f9e27b**, sans échec : `week-end` (`ven` et `dim`), `redemarrage`, `coupure` à 200, 7600 et 8300 ms et avec un arrêt normal, reprise d'un fichier de la 1.0.0. Arrêt propre avec Nuagine 0.5.0.
- **Limite assumée** : une coupure brutale pendant l'enregistrement perd le don (vu à 8000 ms, début du point). `fenetre` : environ 0,1 s entre le joueur et `nuage.json` avec fa30f44, un seul joueur ; 0,15 s avant.
- **Depuis b0847ab** (b447f5a) : ordre d'enregistrement à l'arrêt, et réponse de `/nuage` si le nuage est endormi. Scénarios de Qualité rejoués avec `sauvegarde` df84741 : `nuage-retour` 14 sur 14, `nuage-coupures` 16 sur 18.
- **Les 2 contrôles restants sont des pertes sur coupure brutale** : don puis départ aussitôt (environ 8 s, jusqu'au point suivant), et arrêt interrompu entre les joueurs et les dons. Limite acceptée par Coordination. Le journal donne le total du joueur : marche à suivre dans README.md, essayée une fois.
- **Foule** (Qualité, 21 robots) : 16 sur 16. À surveiller : un tick à 174 ms et un à 492 ms pendant la rafale de dons, cause non prouvée ; Qualité fera une mesure à part.
- **Pas essayé** : beaucoup de vrais joueurs, serveur en ligne, mise à jour automatique.

## 1.0.0 : essayée avec les versions publiées
Nuagine 0.5.0, NuagineSpawn 1.2.1 et NuagineEquilibre 1.0.0, sur un monde existant et un monde neuf : `api`, `dons`, `conservation`, `chantier`. `api` demande un petit plugin de test qui écrit « ACTION joueur type nombre » dans le journal à chaque `ActionEvent`.

## 1.0.0 : essayée avec les plugins de l'étape 4
Niveaux, améliorations, métiers et quêtes ensemble (`ensemble`, plus `api`, `recolte`, `dons`, `conservation`, `menu-perime`, `chantier`). Lancer `api` en premier sur un serveur qui vient de démarrer : il lit tout le journal.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), clic sur le cœur. Menus illustrés aux échelles 2 et 4, et sans le pack : les deux vœux, tous les vœux exaucés, l'échoppe. À l'échelle 3 et en 1280 × 720 : le jardin, l'échoppe, les noms. Des dons à la souris à l'échelle 3.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2. `coupure` se lance en deux fois autour d'un redémarrage, avec `dons-par-jour: 1000`. Un point a lieu environ 8 s après un don : les essais l'attendent (`pt`). Un seul essai à la fois par serveur.

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
