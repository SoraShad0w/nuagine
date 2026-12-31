#!/bin/bash
# [VUES="puits brumes"] banc.sh <dossier hors du dépôt> : construit la maquette sur un Paper local et la photographie dans le vrai client.
set -e
O=$(cd "$(dirname "$0")" && pwd); mkdir -p "$1"; D=$(realpath "$1"); cd "$D"; mkdir -p mc srv/world/datapacks img
if [ ! -f mc/cp.txt ]; then
  for f in client.py joue.sh; do git -C "$O" show origin/interface:interface/banc/$f > mc/$f; done
  sed -i 's/renderDistance:2/renderDistance:10/; s/graphicsMode:0/graphicsMode:1/; s/LP_NUM_THREADS=1/LP_NUM_THREADS=4/; s/particles:2/particles:0/; /^renderClouds/a fov:0.5\nfovEffectScale:0.0' mc/joue.sh; chmod +x mc/joue.sh
  U=$(curl -sf https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds/latest | python3 -c 'import json,sys;print(json.load(sys.stdin)["downloads"]["server:default"]["url"])'); curl -sf -o srv/paper.jar "$U"
  (cd mc && python3 client.py)
fi
printf '%s\n' online-mode=false server-ip=127.0.0.1 server-port=25599 view-distance=12 simulation-distance=4 spawn-protection=0 'level-type=minecraft\:flat' 'generator-settings={"layers":[],"biome":"maquette\:aube"}' generate-structures=false enforce-secure-profile=false max-players=4 gamemode=spectator > srv/server.properties
[ -p srv/in ] || mkfifo srv/in; exec 3<>srv/in; dit() { for c in "$@"; do echo "$c" >&3; done; }
rm -rf srv/world/region srv/world/entities srv/world/level.dat*; python3 -B "$O/kitsu.py"; mkdir -p mc/jeu/Photo/resourcepacks; rm -rf mc/jeu/Photo/resourcepacks/aventure; cp -r "$O/../pack" mc/jeu/Photo/resourcepacks/aventure
grep -q file/aventure mc/joue.sh || sed -i '/^renderClouds/a resourcePacks:["vanilla","file/aventure"]' mc/joue.sh
python3 -B "$O/donjon.py" srv/world/datapacks/maquette
(cd srv && exec java -Xmx3G -Dfile.encoding=UTF-8 -Dcom.mojang.eula.agree=true -jar paper.jar nogui <in >srv.log 2>&1) & S=$!
trap 'dit stop; pkill -f "username Photo" || true; wait $S || true' EXIT
for i in $(seq 90); do sleep 1; grep -q 'Done (' srv/srv.log 2>/dev/null && break; done
dit "forceload add -48 -48 48 48" "forceload add -48 -215 48 -49" "forceload add 185 -16 215 16" "gamerule minecraft:advance_time false" "gamerule minecraft:advance_weather false" "time set 5000"; sleep 3
(setsid mc/joue.sh Photo 2 0 12 >/dev/null 2>&1 &); dit "function maquette:b0" "function maquette:b1"; dit "function maquette:b2"; sleep 4; dit "function maquette:entites"
for i in $(seq 60); do sleep 1; grep -q 'logged in' srv/srv.log && break; done; dit "gamemode spectator Photo"; sleep 2; DISPLAY=:12 xdotool mousemove 960 540 key F1
vue() { [[ -z $VUES || " $VUES " == *" $1 "* ]] || return 0; dit "tp Photo $2 $3 $4 facing $5 $6 $7"; sleep 5; DISPLAY=:12 import -window root "img/$1.png"; }
vue entree 4.6 103.9 27 0 107.6 2
vue seuil .5 95.5 -7 .5 76 -32
vue carillons .5 76.5 -34.5 .5 75.5 -50
vue puits .5 76 -67 -2 88 -84
vue puits-haut .5 102.5 -84.6 1 78 -73
vue brumes 2 102 -97 -1 101.5 -114
vue souvenirs 5 101.5 -136.5 -4 101 -146
vue salle .5 102 -160.5 .5 106.3 -178
vue gardien 3.6 101.6 -163.5 .2 104.6 -178
vue kitsu 200.6 102.6 3.3 200.6 101.8 .5
ls img
