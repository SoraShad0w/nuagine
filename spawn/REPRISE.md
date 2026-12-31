# Point de reprise

## Fait
- Build 1 en ligne (`NuagineSpawn` 1.0.0).
- `NuagineSpawn` 1.1.0 sur la branche `spawn` : quatre personnages cliquables, enseignes, podium et mur du classement. Pas publié.
- `NuagineSpawn` 1.2.0 sur la branche `spawn-statues` (part de `spawn`) : statues des trois premiers sur le podium.

- 1.2.1, même branche : un clic gauche sur un personnage n'affiche plus « Tu ne peux pas faire ça ici » (défaut trouvé par Qualité). Les robots jouent maintenant sans être opérateurs et lisent aussi la barre d'action.

## Testé pour la 1.2.0
- Avec `etape-4` (ab4d4fb) : trois statues dans l'ordre, nouvel ordre après un changement de niveau, place vide après une île supprimée, clic sans effet ni message.
- Avec Nuagine 0.4.0 : aucune statue, clics et solidité inchangés.
- Skin d'un vrai compte chargé en vrai client à partir de l'identifiant seul.
- Pas de double après `kill -9` avec les statues.

## Testé pour la 1.1.0 (Paper 1.21.11 local, robots et vrai client)
- Avec Nuagine 0.4.0 et NuagineEquilibre 1.0.0 : boutique et marché s'ouvrent, quêtes et métiers répondent « Bientôt disponible », podium et mur vides.
- Avec `etape-4` (6136c9d) : les quatre menus s'ouvrent, podium et mur suivent de vraies îles.
- Un clic = un menu, sans message de refus. Invulnérables, remis en place si tués, déplacés ou mis dans une barque, sans objet par terre.
- Pas de double après déchargement du spawn, redémarrage, plantage (`kill -9` après une sauvegarde), retrait puis nouvelle pose.
- Texte le plus long possible (dix pseudos de 16 lettres larges) : tient dans le panneau.

## Pas testé
- Serveur en ligne, plusieurs dizaines de joueurs, tablette et téléphone (Bedrock).

## Ensuite
1. Coordination saute la 1.1.0 et publie directement la version avec les statues, seule ou avec Nuagine 0.5.0. `BUILD` reste à 1 : rien n'est reposé.
2. Avant, quand l'API est sur `main` : remplacer `plugin/src/api/` par `includeBuild` et utiliser `RANG` s'il existe, sur les deux branches.
3. Kitsu : place gardée dans `positions.yml` (`kitsu`), posé par le pôle Aventure.
4. Idées, à décider par Coordination : porte des îles active.
