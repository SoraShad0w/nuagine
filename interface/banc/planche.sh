#!/bin/bash
# planche.sh <dossier> <e2|e3|e4|sans> <sortie> <menu>... : menus recadrés côte à côte
cd "$(dirname "$0")"; D=$1; E=$2; O=$3; shift 3; case $E in e2) G=420x490+750+276;; e4) G=836x972+542+20;; *) G=628x730+646+150;; esac
L=(); for m in "$@"; do L+=("$D/$m-$E.png"); done; montage "${L[@]}" -crop $G +repage -tile 4x -geometry +4+4 -background '#333' $O
