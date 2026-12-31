#!/bin/bash
# relance.sh <pack.zip> : change le pack, redémarre serveur et clients
cd "$(dirname "$0")"; pkill -f net.minecraft.client.main.Main; pgrep -f 'paper.jar nogui' >/dev/null && echo stop > srv/in; for i in $(seq 25); do pgrep -f 'paper.jar nogui' >/dev/null || break; sleep 1; done
mkdir -p t && cp $1 t/pack.zip && (cd t && zip -q ../srv/plugins/Nuagine.jar pack.zip)
(setsid srv/lance.sh >/dev/null 2>&1 &); for i in $(seq 40); do sleep 1; grep -q 'Done (' srv/srv.log && break; done
n=12; for q in "Deux 2 1 12" "Trois 3 1 13" "Quatre 4 1 14" "Sans 3 0 15"; do (setsid mc/joue.sh $q >/dev/null 2>&1 &); done
for i in $(seq 45); do sleep 1; [ $(grep -c 'logged in' srv/srv.log) -ge 4 ] && break; done; sleep 10; for c in nuit graines preparer; do echo "essai $c" > srv/in; sleep .5; done; grep -c 'logged in' srv/srv.log
