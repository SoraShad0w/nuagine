# État du pôle Qualité

- **Lire d'abord** : `README.md` (lancer), `PIEGES.md` (écrire et chercher).
- **Organisation** : la discussion 7 tient le banc (`qualite`) ; 7B à 7F écrivent leurs scénarios sur `qualite-2` à `qualite-6`, avec leurs propres numéros.
- **Contrôlé et publié** : Nuagine 0.5.0, NuagineSpawn 1.2.1 puis 1.3.0, NuagineDecor 1.1.0.
- **Charge** (`lancer.sh charge`, 5, 10 puis 20 robots) : passée avec ces versions, 7,8 ms par tick en moyenne à 20.
- **EN PAUSE** (31 décembre, 12 h 16 UTC) : ne rien relancer avant le message « Reprise » de Coordination.
- **Lot final** : branche `publication-060`, commit 9ea7f08, dossier `distribution/` (13 plugins). Rejouer avec `lancer.sh --distribution <chemin>/distribution`.
  - **Réussi** : suite complète, 213 contrôles dont 4 ratés venus des essais eux-mêmes ; `moments` (12/12) et `habitants` (25/25) corrigés et rejoués. Mise à jour avec le premier config.yml, coupures en pleine activité, pendant l'arrêt, pendant la création et après la suppression d'une île, retour à la 0.5.0 puis de nouveau à la 0.6.1.
  - **Feux verts reçus** : 7F (passage visuel), pôle Pack.
  - **Attendu** : verdict de la 7C (aucun défaut bloquant vu à 12 h 14, objets liés en cours) et de la 7B (terrain à un et à vingt joueurs, charge, chat et événements 1.0.1).
  - **Restant** : réunir le tout en un seul verdict pour Coordination, avec les CRC des 13 jars.
  - Un défaut rare, non bloquant, a été transmis par message à la discussion Base.
- **Ensuite** : l'ensemble de tout ce qui est publié, avec la charge, avant l'ouverture.
- **À reprendre** : les contrôles de `ouverture/tests/parcours.js` (branche `etape-6`) qui ne sont pas encore couverts ici.
- Les défauts trouvés sont envoyés par message, pas écrits ici.
