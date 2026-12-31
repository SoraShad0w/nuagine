#!/bin/bash
# Coupures brutales : coupures.sh <dossier du serveur de test>. Après chaque coupure, compte matières + fabrication + outils + Forges : jamais plus qu'au départ.
E=$(cd "$(dirname "$0")" && pwd); D=$(realpath "$1"); cp "$E/coupures.js" "$D/bot/"; cd "$D/srv"
pid() { for d in /proc/[0-9]*; do [ "$(readlink $d/cwd)" = "$D/srv" ] && grep -qa paper.jar $d/cmdline && basename $d; done; }
allumer() { cp srv.log srv-avant.log; (bash serveur.sh > srv.log 2>&1 &); for i in $(seq 60); do sleep 1; grep -q 'Done (' srv.log && return; done; }
for cas in ${CAS:-lancer:0 lancer:5 lancer:15 retirer:0 retirer:12 poser:0 poser:12 ranger:0 acheter:0}; do
  N=C$(date +%s | tail -c 7); (cd ../bot && exec node coupures.js avant $N ${cas%:*}) & R=$!; while [ ! -e ../$N.json.fait ] && kill -0 $R 2>/dev/null; do sleep .05; done; [ -e ../$N.json.fait ] || echo "KO  préparation $cas"
  sleep ${cas#*:}; kill -9 $(pid); kill $R 2>/dev/null; rm -f ../$N.json.fait; sleep 1; allumer; (cd ../bot && node coupures.js apres $N $cas)
done
