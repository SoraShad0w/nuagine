# Point de reprise
**Pause le 2 janvier 2027, demandée par le Chef de projet. Reprise à son message (dimanche après 17 h).** Branche `pole/dev` : `ingenierie` a6d8ef5 + Arbre-cœur 0.3.2 (5977cbb) + NuagineAmbiance 1.0.0. Aucun code de plugin changé, aucun défaut trouvé pour l'instant.

**Fait**, 17 plugins ensemble, banc de Qualité, essais de `tests/banc/` (sans niveau d'île demandé) :
- `arbre-ambiances` 29 sur 29 : ambiances aux âges 2, 4, 5 et 6, choix gardé après un redémarrage et après une coupure, île effacée.
- `arbre-tous-partis` 21 sur 21 : cadeau gardé quand tout le monde part, par un achat ou par des offrandes, et si le serveur s'arrête pendant l'animation.
- `arbre-maj` 38 sur 38 : mise à jour depuis a6d8ef5, trois îles avec 0, 8 et 18 améliorations, rien de perdu ; retour en arrière sans l'arbre.

**En cours** : `arbre-coupures`, arrêté avant tout résultat. Le premier lancement a raté par la faute de l'essai (achats avant la plantation), corrigé mais pas rejoué.

**Reste** :
1. Jouer `arbre-coupures` seul (trois serveurs). Lancement : voir README.
2. Images en vrai client, échelle 3 : `tests/banc/vue.js`, jamais lancé. Il faut `mc/` (`client.py` et `joue.sh` de la branche `interface`, dossier `interface/banc`, distance de vue 10, particules 0). `Q=<essais> V=<dossier avec mc/ et img/> LOT=<lot> node vue.js`.
3. Un seul message au Chef de projet : commit, essais réussis et non joués, images.

# Avant la pause du 31 décembre 2026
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
