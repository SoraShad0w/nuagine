# Pièges du banc d'essai

À lire avant d'écrire ou de lancer un scénario. Chaque point a déjà fait perdre du temps à quelqu'un.

## Lancer
1. **Trois serveurs en même temps au plus** sur 4 cœurs, toutes tes commandes comprises. Au-delà, des contrôles ratent sans vrai défaut. Rejoue un raté avec moins de serveurs avant de l'annoncer, et dis que tu l'as rejoué. Une mesure de durée se fait avec **un seul** serveur.
2. Deux lancements à la fois : un `PORT` différent et des scénarios différents. Le port d'un scénario vaut `PORT` + 10 × son rang ; celui du pack, ce port + 1000.
3. `timeout` ou un arrêt brutal du banc laisse les serveurs Java tourner. Cherche-les par `/proc/<pid>/cwd` (`essais/.travail/serveurs/…`) et n'arrête que les tiens. Le java de Gradle est normal.
4. `--branche dossier=branche` compile le bout de la branche : vérifie dans l'en-tête que c'est le commit demandé. `--jar Nom=fichier` veut un chemin complet.
5. Deux compilations du même code ne donnent pas le même sha256 : compare les CRC (`unzip -v`), et donne-les dans le verdict.

## Écrire
6. Clique par **nom** de bouton, jamais par numéro de case. `cliquer` attend un nouveau menu, `appuyer` non.
   Attends toujours la fin de `fermer()` avant la commande suivante : sinon Paper ferme le menu qui vient de s'ouvrir, et le clic reste sans réponse.
   Le sac vu par le robot peut garder un objet fantôme : pour un compte sûr, demande au serveur (`clear Nom objet 0`).
7. Pour un compte de pétales exact : `soldeNet()`. `solde()` contient les récompenses de quêtes, qui changent chaque jour. Le cadeau du jour, les événements et les concours peuvent aussi donner des pétales ou des objets.
   Lu dans la base (`soldeBase`), un gain de vente n'apparaît qu'après 8 à 10 secondes depuis Nuagine 0.6.1.
8. Lis les prix avec `e.prix('wheat')`, ne les écris pas en dur : ils changent d'une version à l'autre.
9. Les refus passent par la barre d'action (`robot.barre`), pas par le chat (`robot.dit`).
10. Parle avec `dire()`, qui garde un rythme humain. Trop de messages d'affilée : le robot est expulsé.
11. Un robot refuse le pack par défaut. Menus illustrés et modèles animés : `{ pack: 'accepte' }`.
12. À partir de Nuagine 0.6.1, une annonce du marché n'est visible des autres qu'après 8 à 10 secondes : utilise `e.offre(robot, 'diamond')`.
13. Au premier démarrage, le grand spawn se pose encore pendant une minute environ. `e.ile()` l'attend.

    Même chose pour lire `offres()` dans la base : attends que l'annonce y soit avant de prendre une photo de départ.
14. Pour comparer les blocs d'une île avant et après : `gamerule random_tick_speed 0` d'abord. Sur l'île givre, la neige posée à trois blocs ou moins de la lanterne fond toute seule.

## Chercher
15. Le défaut le plus fréquent ici est « noté fait avant d'être enregistré » : la base et les fichiers sont écrits tout de suite, le monde plus tard. Coupe le serveur (`tuer()`) juste après le message de réussite, puis regarde ce qui reste, des deux côtés.
16. Un essai qui cherche un défaut connu doit d'abord échouer sur l'ancienne version. Sinon il ne prouve rien.
17. Ajoute `maj-spawn` et `mise-a-jour` à chaque lot : ils jouent la vraie mise à jour depuis `distribution/`.
18. Le dépôt est public : une faille encore présente en ligne s'annonce par message, jamais dans un fichier ni dans un titre de commit.

## Numéros des scénarios
0 à 99 : Qualité (7), 100 : 7B, 150 : 7C, 200 : 7D, 250 : 7E, 300 : 7F. Le banc commun (`essais.js`, `banc/`) n'est modifié que sur la branche `qualite`.
