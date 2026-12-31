# Qualité 7C : où reprendre

- **Mission** : contrôler la deuxième sortie (Nuagine 0.6.0 et quatre plugins, `etape-4`). La branche `sauvegarde` est passée à la 7.
- **Scénarios** : 150 à 159 (`vingt` se lance seul), gestes communs dans `aide-7c.js`. `154-minuit` demande gcc (`horloge-7c.c` décale l'heure du serveur).
- **Fait** : premier passage complet sur c038d6d. Seuls ratés : deux contrôles du banc qui attendent l'ancien prix du blé (signalé à la 7).
- **En cours** : la même série sur 300a4f1, en partant de main (Spawn 1.3.0, Decor 1.1.0).
- **Ensuite** : la version finale d'`etape-4` ; fusionner `main` juste avant, pour partir de ce qui est vraiment en ligne (Vie du serveur comprise) ; `vingt` ; puis verdict à Coordination, avec les CRC des cinq jars.
- Pas plus de trois serveurs à la fois sur 4 cœurs : au-delà, les délais faussent les essais.
- Les défauts trouvés partent par message, pas ici.
