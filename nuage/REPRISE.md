# État du Grand Nuage

Prêt côté nuage, **pas publié** : ni `distribution/`, ni serveur en ligne.

## Reste à faire
1. L'API de Nuagine sur `main` : le bouton est prêt et essayé avec `etape-4` (6136c9d). Rejouer `essais/api.js` avec la version publiée (il lui faut un petit plugin qui écrit « ACTION joueur type nombre » dans le journal à chaque `ActionEvent`).
2. L'accord de Coordination pour publier.
3. Les fonds illustrés des menus, si le pôle Interface les retient. Aujourd'hui : coffres classiques.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), menu, échoppe, liste des noms, clic sur le cœur, un don à la souris.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2, `plantage-apres` suit `plantage-avant` (qui lit `java.pid`).

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
