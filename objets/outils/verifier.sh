#!/bin/sh
# Le jeu 1.21.11 accepte-t-il nos modèles ? Télécharge le client officiel dans .cache (jamais dans le dépôt) et lui fait lire objets/pack.
set -e; cd "$(dirname "$0")"; J=.cache/jeu; mkdir -p $J/lib
if [ ! -f $J/c.jar ]; then
  U=$(curl -sf https://piston-meta.mojang.com/mc/game/version_manifest_v2.json | python3 -c 'import json,sys;print([v["url"] for v in json.load(sys.stdin)["versions"] if v["id"]=="1.21.11"][0])'); curl -sf "$U" -o $J/v.json
  python3 -c 'import json;print("\n".join(l["downloads"]["artifact"]["url"] for l in json.load(open(".cache/jeu/v.json"))["libraries"] if "artifact" in l.get("downloads",{}) and "natives" not in l["name"]))' > $J/libs
  (cd $J/lib && xargs -P8 -n1 curl -sfO < ../libs); curl -sf "$(python3 -c 'import json;print(json.load(open(".cache/jeu/v.json"))["downloads"]["client"]["url"])')" -o $J/c.jar
fi
zip -qd $J/c.jar "META-INF/*.RSA" "META-INF/*.SF" 2>/dev/null || true      # copie locale sans signature, pour y ajouter notre petite classe
[ -d .cache/assets ] || unzip -qo $J/c.jar 'assets/minecraft/models/*' 'assets/minecraft/textures/*' -d .cache
javac -cp "$J/c.jar:$J/lib/*" -d $J Verif.java && java -cp "$J:$J/c.jar:$J/lib/*" Verif "${1:-../pack}"
