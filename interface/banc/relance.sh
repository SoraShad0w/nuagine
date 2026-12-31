#!/bin/bash
# relance.sh : redémarre le serveur et les quatre clients avec les jars de srv/plugins
cd "$(dirname "$0")"; pkill -f net.minecraft.client.main.Main; pgrep -f 'paper.jar nogui' >/dev/null && echo stop > srv/in; for i in $(seq 25); do pgrep -f 'paper.jar nogui' >/dev/null || break; sleep 1; done
(setsid srv/lance.sh >/dev/null 2>&1 &); for i in $(seq 90); do sleep 1; grep -q 'Done (' srv/srv.log && break; done
for q in "Deux 2 1 12" "Trois 3 1 13" "Quatre 4 1 14" "Sans 3 0 15"; do (setsid mc/joue.sh $q >/dev/null 2>&1 &); done
for i in $(seq 90); do sleep 1; [ $(grep -c 'logged in' srv/srv.log) -ge 4 ] && break; done; sleep 10; echo "essai preparer" > srv/in; sleep 4; grep -c 'logged in' srv/srv.log
