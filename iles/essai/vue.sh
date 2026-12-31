#!/bin/bash
# vue.sh <dossier> <image> <position> <regard> [attente] : une photo de chaque client
cd "$1"; pgrep -f paper.jar >/dev/null || { echo "serveur local arrêté"; exit 1; }; echo "tp @a $3 facing $4" > srv/in; sleep ${5:-2}; for q in "12 pack" "15 sans"; do set -- $1 $2 $q; DISPLAY=:$3 import -window root img/$2-$4.png & done; wait
