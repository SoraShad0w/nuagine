#!/bin/bash
# Photos de la Forge et de ses menus dans le vrai client : photos.sh <dossier du serveur de test> <dossier du banc> (voir outils/banc.sh). Les captures restent hors du dépôt.
S=$(realpath "$1")/srv; B=$(realpath "$2"); I=$B/forge; mkdir -p $I; rm -f $I/*.png; cd $S; P=Aube$(date +%s | tail -c 5); export DISPLAY=:17
sed -i 's/^server-port=.*/server-port=25599/' server.properties; (bash serveur.sh > srv.log 2>&1 &); fin() { echo stop > in; kill $C 2>/dev/null; sleep 6; sed -i 's/^server-port=.*/server-port=25570/' server.properties; }; trap fin EXIT
for i in $(seq 60); do sleep 1; grep -q 'Done (' srv.log && break; done
$B/mc/joue.sh $P ${ECH:-3} ${PACK:-1} 17 & C=$!
for i in $(seq 70); do sleep 1; grep -q "$P joined\|$P.*logged in" srv.log && break; done; sleep 6
c() { printf '%s\n' "$@" > in; }; dit() { xdotool key t; sleep .5; xdotool type --delay 25 "$1"; xdotool key Return; }; vue() { sleep ${2:-1.5}; import -window root $I/$1.png; }; m() { xdotool mousemove $1 $2; sleep .2; xdotool click ${3:-1}; }
E='execute in minecraft:nuagine_iles run '
c "op $P" "gamerule send_command_feedback false" "execute in minecraft:nuagine_iles run time set 5000" "execute in minecraft:nuagine_iles run weather clear"; dit "/ile creer cerisier"; sleep 9; c "nuagine argent $P definir 1500" "clear $P" "execute as $P at @s run tp @s ~ ~ ~ 180 35" "execute at $P run fill ~-3 ~-1 ~-5 ~3 ~-1 ~1 grass_block" "execute at $P run fill ~-3 ~ ~-5 ~3 ~2 ~-1 air" "objets donner $P eclat 5"; sleep 2
dit "/objets"; vue menu_achat 2; xdotool key Escape; sleep .5; c "objets donner $P forge"; sleep 1.5; xdotool key 1; sleep .3; xdotool key 2; sleep 1; vue main_forge 1; m 960 540 3; vue posee 2.5; vue posee2 1
c "objets donner $P eclat 24" "objets donner $P petale 4" "give $P iron_ingot 3" "give $P stick 2"; sleep 2; dit "/objets"; vue menu_pret 2; K=$(( ${ECH:-3} )); m $((960+34*K)) $((540-34*K)); sleep 1; vue travail 2; dit "/objets"; vue menu_cours 2; xdotool key Escape
for i in $(seq 75); do sleep 1; grep -aqE "c'est pr" $B/mc/jeu/$P/log.txt && break; done; vue pret_0 .3; vue pret 1; vue pret_2 2; dit "/objets"; vue menu_recup 2; m $((960+34*K)) $((540-34*K)); sleep 2; xdotool key 2; vue main 1
xdotool key e; vue inventaire 1.5; xdotool key Escape; c "execute as $P at @s run tp @s ~ ~ ~ 180 0" "execute at $P run fill ~ ~ ~-2 ~ ~2 ~-2 stone"; sleep 1; for k in 1 3 2; do xdotool key $k; sleep .6; done; c "objets mesure"; vue mur 1; ls $I; grep -a "Forges :" srv.log; grep -iE "missing|unable|failed" $B/mc/jeu/$P/log.txt | grep -i nuagine | head
