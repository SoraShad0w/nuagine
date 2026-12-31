#!/bin/sh
# Usage : outils/apercu.sh [vue,arrivee,place,...]   (sans argument : toutes les vues) -> outils/.cache/*.png
# Il faut python3, node, unzip, curl et Playwright avec Chromium. Les textures viennent du jeu et ne sont pas dans le depot.
set -e
cd "$(dirname "$0")"; mkdir -p .cache
[ -d node_modules ] || npm install --silent --no-package-lock
if [ ! -d .cache/assets ]; then
  U=$(curl -sf https://piston-meta.mojang.com/mc/game/version_manifest_v2.json | python3 -c 'import json,sys;print([v["url"] for v in json.load(sys.stdin)["versions"] if v["id"]=="1.21.11"][0])')
  C=$(curl -sf "$U" | python3 -c 'import json,sys;print(json.load(sys.stdin)["downloads"]["client"]["url"])')
  curl -sf "$C" -o .cache/client.jar
  unzip -qo .cache/client.jar 'assets/minecraft/blockstates/*' 'assets/minecraft/models/block/*' 'assets/minecraft/textures/block/*' -d .cache
  rm .cache/client.jar
fi
python3 ../spawn.py
npx esbuild rendu.js --bundle --outfile=.cache/b.js --log-level=error
node apercu.js "$@"
