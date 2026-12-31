#!/bin/bash
# Photos dans le vrai client 1.21.11 : banc.sh <dossier préparé, hors du dépôt>. Un Paper sans plugin, notre pack et des commandes suffisent.
# Le dossier contient srv/paper.jar et mc/ (client.py et joue.sh de interface/banc, branche « interface »). Accepte l'EULA du serveur de test local.
# Les captures contiennent des images de Mojang : elles restent hors du dépôt.
O=$(cd "$(dirname "$0")" && pwd); D=$(realpath "$1"); cd "$D"; mkdir -p img web; rm -rf srv/world* img/*; [ -p srv/in ] || mkfifo srv/in
(cd web && rm -rf p p.zip && cp -r "$O/../pack" p && printf '{"pack":{"description":"essai","min_format":75,"max_format":75}}' > p/pack.mcmeta && cd p && zip -qr ../p.zip .)
printf '%s\n' online-mode=false server-port=25599 view-distance=5 simulation-distance=4 spawn-protection=0 'level-type=minecraft\:flat' 'generator-settings={"layers"\:[{"block"\:"minecraft\:air","height"\:1}],"biome"\:"minecraft\:cherry_grove"}' generate-structures=false enforce-secure-profile=false require-resource-pack=true resource-pack=http\\://127.0.0.1\\:8164/p.zip resource-pack-sha1=$(sha1sum web/p.zip | cut -c1-40) > srv/server.properties
python3 -m http.server 8164 --bind 127.0.0.1 -d web >/dev/null 2>&1 & H=$!
(cd srv && exec 3<>in && exec java -Xmx3G -Dcom.mojang.eula.agree=true -jar paper.jar nogui <in >srv.log 2>&1) & S=$!
s() { printf '%s\n' "$@" > srv/in; }
finir() { s stop; kill $C $H 2>/dev/null; wait $S 2>/dev/null; }; trap finir EXIT
for i in $(seq 60); do sleep 1; grep -q 'Done (' srv/srv.log && break; done
cmd=$("$O/scene.py"); while IFS= read -r l; do s "$l"; done <<< "$cmd"
mc/joue.sh Aube ${ECH:-3} 1 17 & C=$!
for i in $(seq 60); do sleep 1; grep -q 'Aube joined' srv/srv.log && break; done; sleep 5
grep -i "missing\|unable\|failed to load\|nuagine" mc/jeu/Aube/log.txt | head -20
p() { sleep ${2:-1}; DISPLAY=:17 import -window root img/$1.png; }
"$O/scene.py" vues | while IFS='|' read -r nom att c; do if [ "$nom" = attente ]; then sleep "$att"; elif [ "$nom" = touche ]; then sleep .3; DISPLAY=:17 xdotool key "$c"; elif [ -n "$c" ]; then s "$c"; [ "$nom" ] && p "$nom" "$att"; fi; done
grep -i "unknown\|incorrect\|error\|expected" srv/srv.log | head; ls img
