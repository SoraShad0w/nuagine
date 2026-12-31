# État du Grand Nuage

Prêt côté nuage, **pas publié** : ni `distribution/`, ni serveur en ligne.

## Reste à faire
1. L'API de Nuagine sur `main` : le bouton et les fonds sont prêts et essayés avec `etape-4` (ab4d4fb). Rejouer `essais/api.js` avec la version publiée (il lui faut un petit plugin qui écrit « ACTION joueur type nombre » dans le journal à chaque `ActionEvent`).
2. L'accord de Coordination pour publier.
3. L'avis d'Interface sur les fonds illustrés (`fonds.py`), puis le contrôle de Qualité.
4. Quand `outils/` et `interface/` seront sur `main` avec les réglages d'Interface, `fonds.py` se lance sans variables ; il saute alors les corrections déjà faites.

5. Version 1.0.1, avant l'ouverture au public : écrire au point de sauvegarde commun de l'API quand il existera. Voir Coordination.

## Essayé avec les plugins de l'étape 4
Niveaux, améliorations, métiers et quêtes ensemble (`ensemble`, plus `api`, `recolte`, `dons`, `conservation`, `menu-perime`, `chantier`). Lancer `api` en premier sur un serveur qui vient de démarrer : il lit tout le journal.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), clic sur le cœur. Menus illustrés aux échelles 2 et 4, et sans le pack : les deux vœux, tous les vœux exaucés, l'échoppe. À l'échelle 3 : le jardin, l'échoppe, les noms, des dons à la souris.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2, `plantage-apres` suit `plantage-avant` (qui lit `java.pid`). Avec l'argument `vite` pour les deux : plantage juste après un don, avant l'écriture. Un seul essai à la fois par serveur.

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
