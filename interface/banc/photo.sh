#!/bin/bash
# photo.sh <dossier> <menu>... : une image par joueur connecté
cd "$(dirname "$0")"; mkdir -p $1; O=$1; shift
for m in "$@"; do echo "essai $m" > srv/in; sleep 1.3
 for q in "12 e2" "13 e3" "14 e4" "15 sans"; do set -- $q; DISPLAY=:$1 xdotool mousemove 1800 1000 2>/dev/null; done; sleep .2
 for q in "12 e2" "13 e3" "14 e4" "15 sans"; do set -- $q; DISPLAY=:$1 xdotool mousemove 1915 1075 2>/dev/null; done; sleep .5
 for q in "12 e2" "13 e3" "14 e4" "15 sans"; do set -- $q; DISPLAY=:$1 import -window root $O/${m// /_}-$2.png 2>/dev/null & done; wait; done
