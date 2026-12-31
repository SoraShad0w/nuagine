# Qualité 7C : où reprendre

- **Mission** : contrôler la deuxième sortie (Nuagine 0.6.0 et quatre plugins, `etape-4`). La branche `sauvegarde` est passée à la 7.
- **Scénarios** : 150 à 159 (`vingt` se lance seul), gestes communs dans `aide-7c.js`. `154-minuit` demande gcc (`horloge-7c.c` décale l'heure du serveur).
- **Fait** : premier passage complet sur c038d6d. Seuls ratés : deux contrôles du banc qui attendent l'ancien prix du blé (signalé à la 7).
- **Passé** sur 657dd7b (Métiers, avant fusion) : points de métier, niveau d'île, générateur (30 720 blocs par palier). Clics : 600 sur 600 sur eaa8b61.
- **En attente** : le commit final (Nuagine 0.6.1 et les quatre plugins), donné par la discussion 1. Ma part : progression, métiers, objets liés, limite de vente, boutique. La 7 a la mise à jour, les coupures, la création d'îles et la charge.
- **Ensuite** : fusionner `main`, compiler ce commit, tout rejouer sur ma part, puis verdict à Coordination avec copie à la 7 et les CRC des jars. Points nouveaux : limite liée à l'activité du jour, œuf de villageois retiré, magnétite à 10 points.
- Pas plus de trois serveurs à la fois sur 4 cœurs : au-delà, les délais faussent les essais.
- Les défauts trouvés partent par message, pas ici.
