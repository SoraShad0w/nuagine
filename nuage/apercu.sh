#!/bin/sh
# Usage : ./apercu.sh 0 600 1000 2000   -> .cache/<vue>-<moment>.png   (se sert des outils de spawn/, sans les modifier)
set -e; cd "$(dirname "$0")"; O=../spawn/outils
[ -f $O/.cache/b.js ] || $O/apercu.sh vue
sed 's/const V={/&nuage:[[-24,122,52],[2,103,90],62],nuagebelv:[[.5,102.6,46],[0,105,84],60],nuagecoeur:[[0,103,72],[0,104.5,90],78],/' $O/apercu.js > $O/.cache/n.js
sed -i "s#__dirname+'/.cache/#__dirname+'/#g; s#__dirname+'/../spawn.json#__dirname+'/../../spawn.json#" $O/.cache/n.js
for t in "$@"; do python3 nuage.py $t; node $O/.cache/n.js nuage,nuagebelv,nuagecoeur | grep -E 'INCONNU|ERR' || true; for v in nuage nuagebelv nuagecoeur; do mv $O/.cache/$v.png .cache/$v-$t.png; done; done
