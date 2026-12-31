# Point de reprise
**En pause depuis le 31 décembre 2026, à la demande de la personne. Ne rien commencer avant le message « Reprise » de Coordination.** La 7E et Coordination ont déjà le commit 5977cbb (0.3.2). La 7E doit encore vérifier ce correctif, la charge à vingt joueurs et la mise à jour.
- **Dernier travail fini :** 0.3.2, cadeau d'un âge donné dès la croissance, même si on part pendant l'animation (défaut trouvé par Qualité 7E). Tous les robots rejoués sur la 0.6.2 assemblée, sans correctif (`ingenierie`, 3294b8d) : `arbre.js` 41 et 6, `depart.js` 3 et 2, `cadeau.js` 15, `offrandes.js` 25 et 3. `arbre.js` et `offrandes.js` peuvent tourner ensemble.
- **En cours :** rien.
- **Choisi :** variante 2, les quatre branches, et Bouton (modèle à garder facile à échanger). Laisser la porte ouverte aux monuments de la variante 3.
- **Fait :** concept, essai, modèles définitifs, plugin NuagineArbre avec les offrandes, robots (`CONCEPT.md`, partie 12).
- **Validé** par la personne, relayé par Coordination : les modèles définitifs (f4ceac2). Les âges ne bougent plus. La bulle reste telle quelle ; la personne la regardera sur son ordinateur.
- **NuagineArbre 0.3.2 :** branché sur `api.ameliorations()` et `AmeliorationEvent` de Nuagine 0.6.2 ; `Voisins.java` n'appelle plus que NuagineAmbiance par son nom. Ne compile pas avec le `plugin/` de cette branche tant que la 0.6.2 n'y est pas (voir README).
- **En attente :** publication de la 0.6.2, contrôle de Qualité 7E.
- **Ensuite :** relancer `tests/` sur la 0.6.2 publiée ; Bedrock ; vraies quantités avec des joueurs.
- **À savoir :** un `config.yml` plus ancien sans section `envies` prend les paniers par défaut du plugin.
- NuagineAmeliorations reste maître des achats et de leurs effets ; l'arbre les affiche et ouvre l'achat.
- Rien sur main.
