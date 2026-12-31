# Reprise (pause du 31/12/2026)

## Fait
- Grand spawn, build 1 (`NuagineSpawn` 1.0.0) : en ligne et validé.
- Build du Grand Nuage : `claude/grand-nuage-build`, commit 5e5deb8, validé par Coordination. Pas en ligne, pas vu par un vrai joueur.
- `positions.yml` : emplacements des six PNJ, des enseignes, du podium, du mur du classement et de la porte des îles, avec regard et place libre.
- `outils/verifier_positions.py` : 125 contrôles sur 125 réussis. Trois positions faussées exprès dans une copie ont bien été signalées.

## En cours
Projet confié par Coordination : préparer ces emplacements pour les plugins. Aucun changement du build, aucun code de PNJ.

## Pas vérifié
Les positions sont calculées à partir du build. Aucun PNJ ni texte n'a été posé dans le jeu : tailles et lisibilité des textes à confirmer sur un serveur de test.

## Prochaine étape, une fois la reprise annoncée
1. Ajouter dans `README.md` un tableau des emplacements qui renvoie à `positions.yml`, et la commande de contrôle dans « Publier une modification ».
2. Poser des PNJ et des textes d'essai sur un serveur de test local et regarder le résultat en image.
3. Proposer à Coordination, en quelques lignes, quel plugin porte les PNJ et combien de travail cela représente.
