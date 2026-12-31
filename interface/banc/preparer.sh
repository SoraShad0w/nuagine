#!/bin/bash
# Prépare le banc d'images hors du dépôt : banc/preparer.sh <dossier vide>. Rien d'ici ne doit être publié ni installé.
# Lance un Paper local en acceptant l'EULA de Minecraft (option com.mojang.eula.agree), comme outils/tests/serveur.sh.
set -e
B=$(cd "$(dirname "$0")" && pwd); D=$(realpath "$1"); mkdir -p "$D/mc" "$D/srv/plugins"; cp "$B"/{photo,relance,planche,compiler}.sh "$D/"; cp "$B/joue.sh" "$D/mc/"; cd "$D"; echo "$B" > depot
./compiler.sh
U=$(curl -sf https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds/latest | python3 -c 'import json,sys;print(json.load(sys.stdin)["downloads"]["server:default"]["url"])'); curl -sf -o srv/paper.jar "$U"
printf '%s\n' online-mode=false server-port=25599 view-distance=4 simulation-distance=3 spawn-protection=0 'level-type=minecraft\:flat' generate-structures=false enforce-secure-profile=false max-players=10 > srv/server.properties
[ -p srv/in ] || mkfifo srv/in; printf '%s\n' '#!/bin/bash' 'cd "$(dirname "$0")"; exec 3<>in' 'exec java -Xmx3G -Dfile.encoding=UTF-8 -Dcom.mojang.eula.agree=true -jar paper.jar nogui <in >srv.log 2>&1' > srv/lance.sh; chmod +x srv/lance.sh
( cd mc && python3 "$B/client.py" )
