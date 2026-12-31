# Point de reprise

## Fait
- Build 1 en ligne (`NuagineSpawn` 1.0.0).
- `NuagineSpawn` 1.1.0 sur la branche `spawn` : quatre personnages cliquables, enseignes, podium et mur du classement. Pas publié.
- `NuagineSpawn` 1.2.0 sur la branche `spawn-statues` (part de `spawn`) : statues des trois premiers sur le podium.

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
1. Coordination saute la 1.1.0 et publie directement la 1.2.0 (`spawn-statues`, faeb50a), seule ou avec Nuagine 0.5.0. `BUILD` reste à 1 : rien n'est reposé.
2. Dans une version suivante, quand l'API est sur `main` : remplacer `plugin/src/api/` par `includeBuild` et utiliser `RANG` s'il existe.
3. Kitsu : place gardée dans `positions.yml` (`kitsu`), posé par le pôle Aventure.
4. Idées, à décider par Coordination : porte des îles active.

## Proposition : mur des légendes (pas dans le build, décision attendue)
Joueurs arrivés au niveau 200 d'un métier : nom, métier, date.
- **Lieu** : l'allée sud, entre la place et le belvédère, sur le chemin du Grand Nuage. Stèles face à l'allée, entre les lampes.
- **Quatre places** : centres (-5, 18), (5, 18), (-5, 27), (5, 27). Emprise : x de 4 à 6 et z ± 3 autour du centre, y de 101 à 107. Rien à déplacer aux deux premières ; aux deux autres, quelques rochers et touffes d'herbe.
- **Pour s'allonger** : six noms par stèle, donc 24. Commencer par les deux stèles de z = 18, ajouter les autres quand elles se remplissent. Au-delà, faire tourner les pages sur les stèles pleines.
- **Maquette** : `etudes/legendes.py`, vue en vrai client, noms inventés.
- **Si c'est retenu** : stèles dans `spawn.py` (la zone entière est reposée, `BUILD` à augmenter) et textes dans `Habitants.java`. Il faut que NuagineMetiers garde la liste (joueur, métier, date) et la donne par l'API.
