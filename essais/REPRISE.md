# État du pôle Qualité

- **Fait** : banc d'essai et douze scénarios (voir `lancer.sh --aide`). Les deux derniers : `32-maj-spawn` (le serveur en ligne mis à jour en deux démarrages, plantage, retour arrière) et `75-nom` (le nom affiché est Yunori partout).
- **En cours** : contrôle de Nuagine 0.5.0 (`etape-4`) avec NuagineSpawn 1.2.1 (`spawn-statues`), avant publication.
- **Prochaine étape** : charge avec 5, 10 puis 20 robots (temps par tick, mémoire), en local. Un scénario `aPart: true` est joué seul et seulement sur demande.
- **Ensuite** : Vie du serveur (`etape-5`), Grand Nuage, NuagineDecor (`pack`) ; `--branche` sait les compiler.
- **À reprendre** : les contrôles de `ouverture/tests/parcours.js` (branche `etape-6`) qui ne sont pas encore couverts ici.
- `soldeNet()` d'un robot ignore les récompenses de quête, qui changent chaque jour : l'utiliser pour vérifier un compte exact.
- Les défauts trouvés sont envoyés par message, pas écrits ici.
