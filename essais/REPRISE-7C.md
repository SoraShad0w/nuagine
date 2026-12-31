# Qualité 7C : où reprendre

**En pause**, à la demande de la personne. Ne rien relancer avant le message « Reprise » de Coordination. Aucun essai ni serveur en marche.

## Réussi
Grande mise à jour (9ea7f08, maintenant sur `main`) : **feu vert rendu** pour ma part, testée sur les 13 fichiers exacts.
- Mise à jour et retour à la 0.5.0 : 24. Boutique : 9. Activité du jour : 19. Minuit : 8.
- Métiers : 11. Points : 8. Améliorations : 19. Niveaux : 10. Générateur : 7. Clics : 300 sur 300.
- Objets liés : 83, plus 10 morts. Essais de l'auteur : 522 blocs, 123 créatures ; `paliers.js` 24 + 3, `hauts.js` 26 + 4.

## Raté
- `152-limite` : 17 sur 18. Cas connu et mineur, détails donnés à la 7 par message.
- `hauts.js`, « mort : rien par terre » : rate parfois. L'essai fait tomber une lanterne du décor en nettoyant le terrain ; le plugin n'y est pour rien.

## Interrompu
Rien.

## Restant
Prochaine sortie : contrôler Métiers 2cb0471 (branche `claude/zen-lovelace-ufscr1`), numéros des trophées revus, quand la 7E a fini avec la Forge. Pas commencé.
1. Fusionner `main` et `qualite`, compiler ce commit.
2. Rejouer `metiers points lies lies-betes lies-coffres lies-coupure lies-etagere lies-mort`, puis les essais de l'auteur (`metiers/essais`).
3. Regarder de près : mise à jour avec des trophées déjà pris ou posés en 1.1.0, un seul exemplaire à la fois, coupure pendant une reprise.

## Pas contrôlé par moi
Apparence dans un vrai client, métier Aventurier, charge et 20 joueurs, Vie du serveur avec la grande mise à jour (7B).

## À savoir
- Scénarios 150 à 168, gestes communs dans `aide-7c.js` et `lies-7c.js`. Le 167 n'est pas dans le dépôt.
- `154-minuit` demande gcc. `159-vingt` se lance seul.
- Pas plus de trois serveurs à la fois sur 4 cœurs. Lancer les longs lots en vraie tâche de fond, sinon ils s'arrêtent en route.
- Compter les objets côté serveur (`clear NOM objet 0`) : le sac vu par le robot peut garder un objet fantôme.
