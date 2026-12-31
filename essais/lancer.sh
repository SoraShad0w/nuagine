#!/bin/sh
# Banc d'essai de Nuagine. Exemple : essais/lancer.sh, ou essais/lancer.sh nouveau pack. Aide : essais/lancer.sh --aide
set -e
cd "$(dirname "$0")"
command -v java >/dev/null || { echo "Java 21 est introuvable."; exit 2; }
command -v node >/dev/null || { echo "Node 22.5 ou plus est introuvable."; exit 2; }
[ -d node_modules/mineflayer ] || npm ci --no-audit --no-fund --loglevel=error
exec node --no-warnings=ExperimentalWarning essais.js "$@"
