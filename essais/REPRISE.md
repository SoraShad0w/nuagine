# Reprise du pôle Qualité

En pause depuis le 31 décembre 2026. Ne reprendre qu'après un « reprise » de Coordination ou de la personne.

## Fait (écrit, **jamais exécuté** : aucun résultat de test pour l'instant)
- `package.json` : mineflayer 4.39.1 figé (Node 22.5 ou plus, pour lire la base SQLite sans dépendance).
- `banc/paper.js` : télécharge Paper 1.21.11 build 133 et vérifie sa somme SHA-256.
- `banc/plugins.js` : jars de `distribution/` contrôlés avec `versions.json`, ancien jar, ou branche compilée dans un arbre séparé.
- `banc/serveur.js` : serveur local dans `.travail/` (hors git) ; démarrer, arrêter, couper net, relever les erreurs de la console, lire la base.
- `banc/robot.js` : joueur non administrateur ; boutons trouvés par leur nom (résiste à un menu réorganisé), pack accepté, refusé, en échec ou sans réponse.
- Lecture complète du code de Nuagine 0.4.0, NuagineEquilibre et NuagineSpawn.

## Pas commencé
- Le lanceur unique (`lancer.sh`), le résumé réussi / raté et `README.md`.
- Tous les scénarios (`scenarios/`) et la mesure de charge.

## Prochaine étape
1. Démarrer un serveur avec les trois plugins et faire entrer un robot, pour valider `banc/`. Revoir la fin de `Robot.entrer()` et le filtre d'erreurs de `Serveur.#lire()`, écrits d'un trait.
2. Écrire `lancer.sh`, puis les scénarios dans cet ordre :
   démarrage et redémarrage ; nouveau joueur ; mise à jour 0.3.1 vers 0.4.0 ; deux joueurs ; mauvais moments ; duplication ; pack ; plugin voisin absent ; charge.
3. Reprendre les contrôles de `ouverture/tests/parcours.js` (branche `etape-6`, confié par « Mise en ligne ») en remplaçant ses cases fixes par les noms des boutons.

## Idées à garder
- La mise à jour se teste par le vrai chemin : `-Dnuagine.maj.test=<adresse>/` fait lire à Nuagine un `versions.json` local.
- La banque d'île n'existe pas en 0.4.0 : à tester avec l'étape 4.
- À vérifier : une île dont la création est interrompue par un arrêt du serveur pourrait rester « en cours de création » (déduit du code, pas reproduit).
- Une faille exploitable non corrigée s'annonce par message, jamais ici.
