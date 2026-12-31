# État du Grand Nuage

Prêt côté nuage, **pas publié** : ni `distribution/`, ni serveur en ligne.

## Reste à faire
1. Le bouton de `/menu`, fait par la discussion 1, puis un essai des deux plugins ensemble.
2. L'accord de Coordination pour publier.
3. Les fonds illustrés des menus, si le pôle Interface les retient. Aujourd'hui : coffres classiques.

## Vu dans le vrai client 1.21.11
Texte du cœur, tableaux des noms (vides, à moitié et pleins), menu, échoppe, liste des noms, clic sur le cœur, un don à la souris.

## Lancer les essais
`essais/*.js` : robots mineflayer, sur un Paper 1.21.11 local, `online-mode=false`, dont l'entrée est un fifo `in` et la sortie `out.log`. `SRV=<dossier du serveur> PORT=<port> node <essai>.js`. Certains s'enchaînent : `redemarrage` attend l'étape 2, `plantage-apres` suit `plantage-avant` (qui lit `java.pid`).

`week-end` : lancer le serveur avec `faketime` vers 22:55 UTC, la veille du changement ; le démarrage est lent (1 à 2 min). Argument `ven` ou `dim`. Mettre `debut` à plus de 7 jours dans `nuage.json`.
