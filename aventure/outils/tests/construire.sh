#!/bin/bash
# construire.sh <copie d'etape-4> : compile NuagineAventure avec l'API d'etape-4. Le .jar est dans <copie>/aventure/plugin/build/libs
set -e
A=$(cd "$(dirname "$0")/../.." && pwd); E=$(realpath "$1"); mkdir -p "$E/aventure"; rm -rf "$E/aventure/plugin/src"; mkdir -p "$E/aventure/plugin"; cp -r "$A"/plugin/{src,*.kts} "$E/aventure/plugin/"
cd "$E/aventure/plugin" && { gradle build -q --offline > /tmp/construire.log 2>&1 || { grep -v "Picked up" /tmp/construire.log | head -40; exit 1; }; }; ls -l build/libs/*.jar
