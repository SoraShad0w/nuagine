#!/usr/bin/env bash
set -e; cd "$(dirname "$0")"
command -v java >/dev/null || { echo "Java 21 est introuvable."; exit 1; }
if [ ! -f paper.jar ]; then
  echo "Téléchargement de Paper..."
  info=$(curl -fsS https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds/latest)
  url=$(grep -o 'https://fill-data[^"]*paper-1.21.11-[0-9]*\.jar' <<<"$info" | head -1); sha=$(grep -o '"sha256":"[0-9a-f]*"' <<<"$info" | head -1 | cut -d'"' -f4)
  curl -fsS -o paper.tmp "$url"; echo "$sha  paper.tmp" | sha256sum -c - ; mv paper.tmp paper.jar
fi
exec java -Xms2G -Xmx4G -Dfile.encoding=UTF-8 -jar paper.jar nogui
