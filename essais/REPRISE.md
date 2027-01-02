# État du pôle Qualité

- **Lire d'abord** : `README.md` (lancer), `PIEGES.md` (écrire et chercher).
- **Organisation** : un seul pôle, branche `pole/qualite`. Les anciennes branches `qualite` à `qualite-6` restent en lecture.
- **Contrôlé et publié** : Nuagine 0.5.0, NuagineSpawn 1.2.1 puis 1.3.0, NuagineDecor 1.1.0.
- **Charge** (`lancer.sh charge`, 5, 10 puis 20 robots) : passée avec ces versions, 7,8 ms par tick en moyenne à 20.
- **Lot 9ea7f08** (13 plugins) : verdict commun FEU VERT, en ligne depuis le 31 décembre.
- **Prochaine sortie**, `ingenierie` a6d8ef5 (15 plugins) avec le complément privé : **contrôle terminé le 2 janvier 2027**, verdict envoyé au Chef de projet.
  - Assembler : `node essais/assembler.js a6d8ef5 --remplace <chemin>=<fichier> --sans ambiance`, puis `lancer.sh --distribution`. Comparer deux lots : `essais/crc.sh <dossier>`.
  - Suite complète, mises à jour depuis la version en ligne (`publie`, `maj-spawn`, `vieille-config`, `monde-vivant`, et `maj-riche` : joueurs avancés, connectés pendant l'arrêt), retour arrière, coupures avec tout ensemble, charge à 20 (15,3 ms par tick), menus de la Forge et du Nuage en vrai client : réussis.
  - Ratés expliqués, tous dans l'essai : `publie` et `maj-spawn` lisaient l'annonce avant ses 8 à 10 s d'enregistrement ; `monde-vivant` perdait un bloc parce que la neige proche de la lanterne fond, comme dans le jeu.
  - Pas joué : vrai compte Minecraft, CoreProtect, Bedrock, serveur en ligne.
- **Prochains contrôles** : Spawn 1.5.0, Arbre-cœur 0.3.2 et ambiances, Houe, donjon. Réunir alors les scénarios restants de `qualite-2` à `qualite-6` : seuls ceux utiles à cette sortie sont sur `pole/qualite`.
- **Ensuite** : l'ensemble de tout ce qui est publié, avec la charge, avant l'ouverture.
- **À reprendre** : les contrôles de `ouverture/tests/parcours.js` (branche `etape-6`) qui ne sont pas encore couverts ici.
- Les défauts trouvés sont envoyés par message, pas écrits ici.
