#!/bin/bash
# Prépare un serveur de test et les robots. Usage : installer.sh dossier   (relancer = remettre les plugins compilés à jour)
set -e
R=$(cd "$(dirname "$0")/../.." && pwd); D=${1:?dossier manquant}; mkdir -p "$D/srv/plugins" "$D/bot"; D=$(cd "$D" && pwd)
cd "$D/srv"
[ -f paper.jar ] || { U=$(curl -sf https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds/latest | python3 -c 'import json,sys;print(json.load(sys.stdin)["downloads"]["server:default"]["url"])'); curl -sSfo paper.jar "$U"; }
[ -p in ] || mkfifo in
[ -f server.properties ] || { sed 's/online-mode=true/online-mode=false/;s/=25565/=25570/' "$R/serveur/server.properties" > server.properties; printf '\nserver-ip=127.0.0.1\nallow-flight=true\n' >> server.properties; }
cp "$R"/outils/tests/serveur.sh .; cp "$R"/outils/tests/*.js "$D/bot/"
rm -f plugins/Nuagine*.jar; cp "$R"/plugin/build/libs/*.jar "$R"/*/plugin/build/libs/*.jar plugins/
[ -f plugins/NuagineSpawn.jar ] || cp "$(ls "$R"/distribution/NuagineSpawn-*.jar | sort -V | tail -1)" plugins/
cd "$D/bot"; [ -d node_modules/mineflayer ] || { npm init -y >/dev/null; npm i --silent mineflayer@^4.39.1; }
cat <<X
Prêt. Démarrer :  cd $D/srv && bash serveur.sh > srv.log 2>&1 &      (attendre « Done » dans srv.log)
Commande console : echo "list" > $D/srv/in        Arrêter : echo stop > $D/srv/in
Robots :          cd $D/bot && node progression.js 1
X
