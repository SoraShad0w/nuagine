# État du pôle Qualité

- **Lire d'abord** : `README.md` (lancer), `PIEGES.md` (écrire et chercher).
- **Organisation** : la discussion 7 tient le banc (`qualite`) ; 7B à 7F écrivent leurs scénarios sur `qualite-2` à `qualite-6`, avec leurs propres numéros.
- **Contrôlé et publié** : Nuagine 0.5.0, NuagineSpawn 1.2.1 puis 1.3.0, NuagineDecor 1.1.0.
- **Charge** (`lancer.sh charge`, 5, 10 puis 20 robots) : passée avec ces versions, 7,8 ms par tick en moyenne à 20.
- **Lot 9ea7f08** (13 plugins) : verdict commun FEU VERT, en ligne depuis le 31 décembre.
- **EN PAUSE** (31 décembre, 16 h 52 UTC) : ne rien relancer avant le message « Reprise » de Coordination.
- **Prochaine sortie** : branche `ingenierie`, 8485ee6 (15 plugins), qui sera remplacée par un commit avec Grand Nuage 1.0.2. Un complément privé, connu de l'Ingénieur, de la 7D et de Coordination, s'ajoute avant les essais ; le demander, ne pas l'écrire ici.
  - Assembler : `node essais/assembler.js origin/ingenierie --remplace <chemin>=<fichier> --sans ambiance`, puis `lancer.sh --distribution`.
  - **Réussi** (Nuagine 0.6.2 et Ameliorations 1.1.0, avec le complément) : achats d'amélioration en rafale, coupés et avec départ ; création d'île coupée (18 joueurs sur 18) ; départs suivis d'une coupure ; coupures au hasard avec déconnexions (8 sur 8).
  - **Interrompu, sans raté** : suite complète sur les 15 plugins (deux premiers scénarios finis). `monde-vivant` (monde déjà joué, mis à jour avec deux coupures) avait passé la mise à jour et les coupures avec la 0.6.2, le reste est à finir et à rejouer avec les 15.
  - **Restant** : suite complète, suppression d'île coupée, coupures pendant l'arrêt avec les 15 plugins, Nuage et Forge compris ; message à la connexion quand un objet attend ; verdicts 7B, 7C, 7D, 7E ; verdict commun avec les CRC.
  - **Reçu** : 7F, feu vert visuel pour Objets 1.1, Grand Nuage 1.0.2, Spawn 1.4.1 et Decor 1.2.1.
- **Ensuite** : l'ensemble de tout ce qui est publié, avec la charge, avant l'ouverture.
- **À reprendre** : les contrôles de `ouverture/tests/parcours.js` (branche `etape-6`) qui ne sont pas encore couverts ici.
- Les défauts trouvés sont envoyés par message, pas écrits ici.
