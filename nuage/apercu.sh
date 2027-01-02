#!/bin/sh
# Usage : ./apercu.sh [-v vue,vue] 0 600 1000 2000   -> .cache/<vue>-<moment>.png   (se sert des outils de spawn/, sans les modifier)
set -e; cd "$(dirname "$0")"; O=../spawn/outils; V=nuage,nuagebelv,nuagecoeur; mkdir -p .cache
[ "$1" = -v ] && { V=$2; shift 2; }
[ -d $O/.cache/assets ] && [ -f ../spawn/spawn.json ] || $O/apercu.sh vue
X='snow$|trapdoor|ladder|wheat|button|plate|dandelion|'
sed "s#const tr=/#&$X#" $O/rendu.js > $O/.cache/rn.js
(cd $O; npx esbuild .cache/rn.js --bundle --outfile=.cache/bn.js --log-level=error)
sed 's/const V={/&nuage:[[-34,128,50],[1,102,90],58],nuagebelv:[[.5,103.6,40],[0,105,84],60],nuagecoeur:[[0.5,102.6,72],[0,105,90],78],jardin:[[-2,112,78],[-17,102,92],62],moulin:[[-3,108,74],[15,109,92],72],sud:[[40,116,122],[0,103,88],58],coteest:[[44,112,78],[0,102,90],60],passerelle:[[14,108,48],[-1,101,60],66],kiosque:[[-8,102.6,86.5],[-20,104,87],78],dessousn:[[-34,82,56],[0,99,88],58],gradins:[[0,109,76],[0,101,97],75],arriveen:[[.5,102.62,74.5],[.5,104.5,90],80],pergola:[[-2,105,93.5],[-10,103,86],68],pont:[[.5,103.6,45.5],[.5,102.5,70],78],porte:[[2,103,96],[11,105,91],78],jardinsol:[[-6,102.7,92],[-19,103.5,94],80],hautn:[[0,175,89],[0,100,88],42]/;s/42\],vue/42],vue/;s/42\]vue/42],vue/' $O/apercu.js > $O/.cache/n.js
sed -i "s#const tr=/#&$X#;s#D.blocks.filter(b=>!/#&snow\\\\[|ladder|wheat|button|plate|dandelion|#;s#/.cache/b.js#/bn.js#;s#__dirname+'/.cache/#__dirname+'/#g;s#__dirname+'/../spawn.json#__dirname+'/../../spawn.json#" $O/.cache/n.js
for t in "$@"; do python3 nuage.py $t; node $O/.cache/n.js $V | grep -E 'INCONNU|ERR|sommets' || true; for v in $(echo $V | tr , ' '); do mv $O/.cache/$v.png .cache/$v-$t.png; done; done
