#!/bin/sh
# Empreinte du contenu de chaque jar d'un dossier : la même pour deux compilations du même code. essais/crc.sh <dossier>
for j in "$1"/*.jar; do echo "$(unzip -v "$j" | awk 'NF==8 && $8 !~ /\/$/ && $7 ~ /^[0-9a-f]+$/ && length($7)==8 {print $7, $8}' | sort | sha256sum | cut -c1-12)  $(basename "$j")"; done
