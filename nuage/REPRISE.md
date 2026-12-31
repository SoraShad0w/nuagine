# État du Grand Nuage

**Rien n'est publié** : ni `distribution/`, ni serveur en ligne.
- **1.0.0** : commit c073a13, remplacée par la 1.0.1.
- **1.0.1** : la suite de cette branche. Enregistrement au point de sauvegarde de Nuagine.

## Reste à faire
1. La 1.0.0 ne sera pas publiée (décision de Coordination).
2. 1.0.1 : relecture de l'Ingénieur, puis Qualité. Signal DON après l'enregistrement : accepté par Coordination. À publier avec ou après la version de Nuagine qui a `auPoint`, avant l'ouverture au public.
3. En attendant cette version sur `main`, la 1.0.1 se compile avec la branche `sauvegarde` : `./gradlew build -Pnuagine=<dossier plugin de cette branche>`.

## 1.0.1 : essayée avec la branche `sauvegarde` (1f9e27b)
Sans échec : `api`, `dons`, `chantier`, `conservation`, `menu-perime`, `ensemble`, `recolte`, `redemarrage`, reprise d'un fichier de la 1.0.0, arrêt propre avec Nuagine 0.5.0.
`coupure` : bon à 200, 4000, 7600, 8300 et 9500 ms et avec un arrêt normal. À 8000 ms, le don manquait : `nuage.json` s'écrit après le joueur et le monde, environ 0,15 s plus tard (`fenetre`, 4 mesures, un seul joueur ; plus long si le disque est chargé). Limite assumée, acceptée par Coordination ; chaque don est noté dans le journal.
Pas refait : `week-end`, vrai client.

## 1.0.0 : essayée avec les versions publiées
Nuagine 0.5.0, NuagineSpawn 1.2.1 et NuagineEquilibre 1.0.0, sur un monde existant et un monde neuf : `api`, `dons`, `conservation`, `chantier`. `api` demande un petit plugin de test qui écrit « ACTION joueur type nombre » dans le journal à chaque `ActionEvent`.

## 1.0.0 : essayée avec les plugins de l'étape 4
Niveaux, améliorations, métiers et quêtes ensemble (`ensemble`, plus `api`, `recolte`, `dons`, `conservation`, `menu-perime`, `chantier`). Lancer `api` en premier sur un serveur qui vient de démarrer : il lit tout le journal.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), clic sur le cœur. Menus illustrés aux échelles 2 et 4, et sans le pack : les deux vœux, tous les vœux exaucés, l'échoppe. À l'échelle 3 et en 1280 × 720 : le jardin, l'échoppe, les noms. Des dons à la souris à l'échelle 3.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2. `coupure` se lance en deux fois autour d'un redémarrage, avec `dons-par-jour: 1000`. Un point a lieu environ 8 s après un don : les essais l'attendent (`pt`). Un seul essai à la fois par serveur.

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
