#!/bin/bash
# lancer.sh <nom de phase> : démarre le serveur local, journal dans journaux/<phase>.log
D=$(cd "$(dirname "$0")" && pwd); cd $D/srv; mkdir -p ../journaux; [ -p in ] || mkfifo in; : > srv.log
(exec 3<>in; exec java -Xmx3G -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dcom.mojang.eula.agree=true -Dnuagine.maj.test=http://127.0.0.1:8170/ -jar paper.jar nogui <in >srv.log 2>&1) & echo $! > pid
for i in $(seq 90); do sleep 1; grep -q 'Done (' srv.log && break; done; for i in $(seq 20); do grep -qE "Tout est à jour|Redémarre le serveur|Mise à jour impossible" srv.log && break; sleep 1; done; sleep ${2:-3}; grep -nE "Done \(|à jour|Redémarre|est prêt|impossible" srv.log
