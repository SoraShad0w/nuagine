# État du Grand Nuage

Prêt côté nuage, **pas publié** : ni `distribution/`, ni serveur en ligne.

## Reste à faire
1. Le contrôle de Qualité (Interface a donné son avis, ses remarques sont faites).
2. L'accord de Coordination pour publier.
3. Version 1.0.1, avant l'ouverture au public : écrire au point de sauvegarde commun de l'API quand il existera. Voir Coordination.

## Essayé avec les versions publiées
Nuagine 0.5.0, NuagineSpawn 1.2.1 et NuagineEquilibre 1.0.0, sur un monde existant et un monde neuf : `api`, `dons`, `conservation`, `chantier`. `api` demande un petit plugin de test qui écrit « ACTION joueur type nombre » dans le journal à chaque `ActionEvent`.

## Essayé avec les plugins de l'étape 4
Niveaux, améliorations, métiers et quêtes ensemble (`ensemble`, plus `api`, `recolte`, `dons`, `conservation`, `menu-perime`, `chantier`). Lancer `api` en premier sur un serveur qui vient de démarrer : il lit tout le journal.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), clic sur le cœur. Menus illustrés aux échelles 2 et 4, et sans le pack : les deux vœux, tous les vœux exaucés, l'échoppe. À l'échelle 3 et en 1280 × 720 : le jardin, l'échoppe, les noms. Des dons à la souris à l'échelle 3.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2, `plantage-apres` suit `plantage-avant` (qui lit `java.pid`). Avec l'argument `vite` pour les deux : plantage juste après un don, avant l'écriture. Un seul essai à la fois par serveur.

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
