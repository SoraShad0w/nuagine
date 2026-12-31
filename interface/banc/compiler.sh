#!/bin/bash
# compiler.sh : compile les plugins du dépôt tels qu'ils sont et les met dans srv/plugins
set -e
cd "$(dirname "$0")"; D=$PWD; B=$(cat depot); R=$(cd "$B/../.." && pwd)
for p in "$R/plugin" "$R"/{metiers,quetes,niveaux,ameliorations}/plugin "$B/plugin"; do (cd "$p" && gradle build -q); cp "$p"/build/libs/*.jar "$D/srv/plugins/"; done
