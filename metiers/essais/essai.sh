#!/bin/bash
# Compile NuagineMetiers, relance le serveur d'essai et joue un scénario. Usage : essai.sh dossier scénario.js[,autre.js] [arguments]
R=$(cd "$(dirname "$0")/../.." && pwd); D=$1; shift; (cd "$R/plugin" && ./gradlew -q build && ./gradlew -q -p ../metiers/plugin build 2>&1 | grep -v Picked)
cd "$D/srv"; [ -f essai.pid ] && kill -0 $(cat essai.pid) 2>/dev/null && { echo stop > in; while kill -0 $(cat essai.pid) 2>/dev/null; do sleep .3; done; }
cp "$R/plugin/build/libs/Nuagine.jar" "$R/metiers/plugin/build/libs/NuagineMetiers.jar" plugins/; cp "$R"/metiers/essais/*.js ../bot/; bash serveur.sh > srv.log 2>&1 & echo $! > "$D/srv/essai.pid"
cd "$D/bot"; for i in $(seq 60); do grep -q 'Done (' ../srv/srv.log && break; sleep 1; done; for t in ${1//,/ }; do timeout 115 node $t "${@:2}" > ../${t%.js}.txt 2>&1 & done; wait $(jobs -p | tail -n +2); for t in ${1//,/ }; do echo "== $t : $(grep -c ^OK ../${t%.js}.txt) OK"; grep -v ^OK ../${t%.js}.txt; done; grep -E "xception|ERROR" ../srv/srv.log | grep -vi eula | head
