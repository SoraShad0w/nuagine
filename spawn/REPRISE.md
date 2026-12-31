# Point de reprise

## Fait
- Build 1 en ligne (`NuagineSpawn` 1.0.0).
- `NuagineSpawn` 1.1.0 sur la branche `spawn` : quatre personnages cliquables, enseignes, podium et mur du classement. **Pas publié** : accord de Coordination attendu.

## Testé (Paper 1.21.11 local, robots et vrai client)
- Avec Nuagine 0.4.0 et NuagineEquilibre 1.0.0 : boutique et marché s'ouvrent, quêtes et métiers répondent « Bientôt disponible », podium et mur vides.
- Avec `etape-4` (6136c9d) : les quatre menus s'ouvrent, podium et mur suivent de vraies îles.
- Un clic = un menu, sans message de refus. Invulnérables, remis en place si tués, déplacés ou mis dans une barque, sans objet par terre.
- Pas de double après déchargement du spawn, redémarrage, plantage (`kill -9` après une sauvegarde), retrait puis nouvelle pose.
- Texte le plus long possible (dix pseudos de 16 lettres larges) : tient dans le panneau.

## Pas testé
- Serveur en ligne, plusieurs dizaines de joueurs, tablette et téléphone (Bedrock).
- Île supprimée ou classement qui change pendant que le mur est affiché.

## Ensuite
1. Publier la 1.1.0 si Coordination est d'accord. `BUILD` reste à 1 : rien n'est reposé.
2. Quand l'API est sur `main` : supprimer `plugin/src/api/`, voir `README.md`.
3. Kitsu : place gardée dans `positions.yml` (`kitsu`), posé par le pôle Aventure.
4. Idées, à décider par Coordination : statues des trois premiers sur le podium, porte des îles active.
