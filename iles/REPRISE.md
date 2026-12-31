# Point de reprise
**En pause depuis le 31 décembre 2026, à la demande de la personne. Ne rien commencer avant le message « Reprise » de Coordination.**
- **Dernier travail fini :** 0.3.1, paniers corrigés selon l'Économie (Mineur, Bûcheron, Chasseur), testés : `offrandes.js` 25 sur 25 deux fois, 3 sur 3 après une coupure brutale. `arbre.js` et `depart.js` ont été joués sur la 0.3.0, pas rejoués sur la 0.3.1.
- **En cours :** rien.
- **Premier geste à la reprise :** prévenir Qualité 7E que la version à contrôler est la 0.3.1 (elle connaît la 0.3.0, e8ed1e8), et l'Économie que ses quantités sont reprises.
- **Choisi :** variante 2, les quatre branches, et Bouton (modèle à garder facile à échanger). Laisser la porte ouverte aux monuments de la variante 3.
- **Fait :** concept, essai, modèles définitifs, plugin NuagineArbre avec les offrandes, robots (`CONCEPT.md`, partie 12).
- **Validé** par la personne, relayé par Coordination : les modèles définitifs (f4ceac2). Les âges ne bougent plus. La bulle reste telle quelle ; la personne la regardera sur son ordinateur.
- **NuagineArbre 0.3.1 :** branché sur `api.ameliorations()` et `AmeliorationEvent` de Nuagine 0.6.2 ; `Voisins.java` n'appelle plus que NuagineAmbiance par son nom. Ne compile pas avec le `plugin/` de cette branche tant que la 0.6.2 n'y est pas (voir README).
- **En attente :** sortie de la 0.6.2, contrôle de Qualité 7E.
- **Ensuite :** relancer `tests/` sur la 0.6.2 publiée ; Bedrock ; vraies quantités avec des joueurs.
- **À savoir :** un `config.yml` plus ancien sans section `envies` prend les paniers par défaut du plugin.
- NuagineAmeliorations reste maître des achats et de leurs effets ; l'arbre les affiche et ouvre l'achat.
- Rien sur main.
