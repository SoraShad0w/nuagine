#!/bin/bash
# Quêtes, métiers, donjon, maximums et inventaire plein : signaux.sh <dossier du serveur de test, éteint> [outils.js : Hache et Canne]. Compile d'abord les plugins.
E=$(cd "$(dirname "$0")" && pwd); D=$(realpath "$1"); T=$(mktemp -d); P=$(find ~/.gradle -name 'paper-api-1.21.11*.jar' | grep -v sources | head -1)
C=$(find ~/.gradle -name '*.jar' | grep -E 'adventure|bungeecord|annotations|guava|jspecify' | tr '\n' ':'); javac -nowarn -proc:none -d $T -cp "$P:$C:$E/../../plugin/build/libs/Nuagine.jar" $E/Signal.java || exit 1
printf 'name: Signal\nversion: "1"\nmain: Signal\napi-version: "1.21"\ndepend: [Nuagine]\ncommands: {signal: {permission: signal.op}}\n' > $T/plugin.yml; (cd $T && jar cf $D/srv/plugins/Signal.jar .); S=${2:-signaux.js}; cp $E/$S $E/pannes.py $D/bot/
cd $D/srv; (bash serveur.sh > srv.log 2>&1 &); for i in $(seq 60); do sleep 1; grep -q 'Done (' srv.log && break; done; cd ../bot; node $S; echo stop > ../srv/in; sleep 12; rm -f $D/srv/plugins/Signal.jar; rm -rf $T; grep -aE 'Exception|SEVERE' ../srv/srv.log | head
