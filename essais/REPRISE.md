# État du pôle Qualité

- **Lire d'abord** : `README.md` (lancer), `PIEGES.md` (écrire et chercher).
- **Organisation** : la discussion 7 tient le banc (`qualite`) ; 7B à 7F écrivent leurs scénarios sur `qualite-2` à `qualite-6`, avec leurs propres numéros.
- **Contrôlé et publié** : Nuagine 0.5.0, NuagineSpawn 1.2.1 puis 1.3.0, NuagineDecor 1.1.0.
- **Charge** (`lancer.sh charge`, 5, 10 puis 20 robots) : passée avec ces versions, 7,8 ms par tick en moyenne à 20.
- **Lot final** : branche `publication-060`, commit 9ea7f08, dossier `distribution/` (13 plugins). Rejouer avec `lancer.sh --distribution <chemin>/distribution`.
  - **Réussi** : suite complète, 213 contrôles dont 4 ratés venus des essais eux-mêmes ; `moments` (12/12) et `habitants` (25/25) corrigés et rejoués. Mise à jour avec le premier config.yml, coupures en pleine activité, pendant l'arrêt, pendant la création et après la suppression d'une île, retour à la 0.5.0 puis de nouveau à la 0.6.1.
  - **Verdict commun : FEU VERT** (7, 7B, 7C, 7F et pôle Pack), envoyé à Coordination le 31 décembre.
  - Un défaut rare, non bloquant, a été transmis par message à la discussion Base.
- **Ensuite** : l'ensemble de tout ce qui est publié, avec la charge, avant l'ouverture.
- **À reprendre** : les contrôles de `ouverture/tests/parcours.js` (branche `etape-6`) qui ne sont pas encore couverts ici.
- Les défauts trouvés sont envoyés par message, pas écrits ici.
