#!/bin/bash
# essai.sh <dossier hors du dépôt, préparé comme aventure/outils/banc.sh> : démarre un Paper local (127.0.0.1) et deux clients, avec et sans le pack.
# Ensuite : vue <image> x y z  x y z(regard)   photographie les deux écrans. Les captures montrent des images du jeu : jamais dans le dépôt.
O=$(cd "$(dirname "$0")" && pwd); D=$(realpath "$1"); cd "$D"
python3 "$O/../modeles/arbre.py" mc/jeu/Photo/resourcepacks/arbre arbre.json srv/world/datapacks/essai || exit 1
grep -q file/arbre mc/joue.sh || sed -i 's/^renderClouds.*/&\nfovEffectScale:0.0\nresourcePacks:$RP/; s/^cat > \$G/[ $P = Photo ] \&\& RP='"'"'["vanilla","file\/arbre"]'"'"' || RP='"'"'["vanilla"]'"'"'\n&/' mc/joue.sh
printf '%s\n' online-mode=false server-ip=127.0.0.1 server-port=25599 view-distance=12 simulation-distance=4 spawn-protection=0 'level-type=minecraft\:flat' 'generator-settings={"layers":[],"biome":"minecraft\:cherry_grove"}' generate-structures=false enforce-secure-profile=false max-players=4 gamemode=spectator > srv/server.properties
[ -p srv/in ] || mkfifo srv/in
cat > srv/lance.sh <<'X'
#!/bin/bash
cd "$(dirname "$0")"; exec 3<>in; exec java -Xmx2G -Dfile.encoding=UTF-8 -Dcom.mojang.eula.agree=true -jar paper.jar nogui <in >srv.log 2>&1
X
rm -f srv/srv.log; (setsid bash srv/lance.sh >/dev/null 2>&1 &); for i in $(seq 90); do sleep 1; grep -q 'Done (' srv/srv.log 2>/dev/null && break; done
for c in "forceload add -32 -32 111 32" "gamerule minecraft:advance_time false" "gamerule minecraft:advance_weather false" "time set 5000"; do echo "$c" > srv/in; done; sleep 3
echo "function essai:decor" > srv/in; echo "function essai:arbres" > srv/in
(setsid mc/joue.sh Photo 2 0 12 1280 720 >/dev/null 2>&1 &); (setsid mc/joue.sh Sans 2 0 15 1280 720 >/dev/null 2>&1 &)
for i in $(seq 60); do sleep 1; [ "$(grep -c 'logged in' srv/srv.log)" -ge 2 ] && break; done
echo "gamemode spectator @a" > srv/in; sleep 1; for e in 12 15; do DISPLAY=:$e xdotool mousemove 640 360 key F1; done; grep -c 'logged in' srv/srv.log
