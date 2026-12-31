#!/bin/bash
# Prépare le banc d'images hors du dépôt : banc/preparer.sh <dossier vide>. Rien d'ici ne doit être publié ni installé.
# Lance un Paper local en acceptant l'EULA de Minecraft (option com.mojang.eula.agree), comme outils/tests/serveur.sh.
set -e
B=$(cd "$(dirname "$0")" && pwd); D=$(realpath "$1"); cd "$D"; mkdir -p e4 gn mc srv/plugins
git -C "$B" archive --remote="$(git -C "$B" rev-parse --show-toplevel)" origin/etape-4 | tar x -C e4
git -C "$B" archive --remote="$(git -C "$B" rev-parse --show-toplevel)" origin/claude/grand-nuage-build | tar x -C gn
cp "$B/Essai.java" e4/plugin/src/main/java/fr/nuagine/
( cd e4/plugin && python3 - <<'P'
p='src/main/java/fr/nuagine/Nuagine.java'; s=open(p).read()
s=s.replace('var c = new Commandes(this);','var c = new Commandes(this); getCommand("essai").setExecutor(new Essai(this));'); open(p,'w').write(s)
p='src/main/java/fr/nuagine/Menu.java'; s=open(p).read()
s=s.replace('this.p = p; pack = pl.pack.a(p); Component t;','this.p = p; pack = !fond.startsWith("?") && pl.pack.a(p); Component t;').replace('Component.text(TITRES.get(fond),','Component.text(TITRES.getOrDefault(fond, fond.replace("?", "")),'); open(p,'w').write(s)
p='src/main/resources/plugin.yml'; s=open(p).read().replace('permissions:','  essai: {}\npermissions:'); open(p,'w').write(s)
P
./gradlew -q build )
( cd gn/nuage/plugin && ./gradlew -q build )
cp e4/plugin/build/libs/Nuagine.jar gn/nuage/plugin/build/libs/NuagineNuage.jar srv/plugins/
U=$(curl -sf https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds/latest | python3 -c 'import json,sys;print(json.load(sys.stdin)["downloads"]["server:default"]["url"])'); curl -sf -o srv/paper.jar "$U"
printf '%s\n' online-mode=false server-port=25599 view-distance=4 simulation-distance=3 spawn-protection=0 'level-type=minecraft\:flat' generate-structures=false enforce-secure-profile=false max-players=10 > srv/server.properties
[ -p srv/in ] || mkfifo srv/in; printf '%s\n' '#!/bin/bash' 'cd "$(dirname "$0")"; exec 3<>in' 'exec java -Xmx3G -Dfile.encoding=UTF-8 -Dcom.mojang.eula.agree=true -jar paper.jar nogui <in >srv.log 2>&1' > srv/lance.sh; chmod +x srv/lance.sh
( cd mc && python3 "$B/client.py" ); cp "$B/joue.sh" mc/; cp "$B"/{photo,relance,planche}.sh .; cp e4/plugin/src/main/resources/pack.zip avant.zip
