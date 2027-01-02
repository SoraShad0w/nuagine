# Répéter une installation en local

Dans un dossier hors du dépôt : `lancer.sh` et `arreter.sh` à la racine, les `.js` dans `bot/` (avec `npm i mineflayer mineflayer-pathfinder`), `srv/` avec `paper.jar`, les plugins en ligne et `server.properties` (port 25570, `online-mode=false`, `server-ip=127.0.0.1`), et `web/` avec une copie de `distribution/`, servie par `python3 -m http.server 8170 --bind 127.0.0.1`.

1. `./lancer.sh 1`, puis dans `bot/` : `node avant.js`, `node avant2.js`. `./arreter.sh 1`, copier `srv` dans `sauvegarde`.
2. Mettre la nouvelle `distribution/` dans `web/`. `./lancer.sh 2`, `./arreter.sh 2`.
3. `./lancer.sh 3 12`, puis ensemble `node donnees.js 2` et `node nuage.js 2`. `./arreter.sh 3`.
4. `./lancer.sh 4`, puis `node donnees.js 3`, et seulement après `node nuage.js 3` (il achète l'annonce que le premier contrôle). `./arreter.sh 4`.
5. Retour : remettre `sauvegarde` dans `srv` et l'ancienne `distribution/` dans `web/`. `./lancer.sh 5`, `node retour.js`.

Le lancement accepte l'EULA de Minecraft pour ce serveur local.
