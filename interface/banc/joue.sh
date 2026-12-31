#!/bin/bash
# joue.sh <pseudo> <échelle> <pack 1|0> <écran> [largeur hauteur]
cd "$(dirname "$0")"; P=$1; W=${5:-1920}; H=${6:-1080}; G=jeu/$P; mkdir -p $G
cat > $G/options.txt <<O
version:4671
guiScale:$2
lang:fr_fr
pauseOnLostFocus:false
renderDistance:2
simulationDistance:5
maxFps:20
graphicsMode:0
renderClouds:"false"
particles:2
onboardAccessibility:false
skipMultiplayerWarning:true
joinedFirstServer:true
tutorialStep:none
narrator:0
soundCategory_master:0.0
O
python3 - $G/servers.dat $3 <<'O'
import sys,struct
s=lambda x:struct.pack('>H',len(x))+x.encode()
d=b'\x0a\0\0'+b'\x09'+s('servers')+b'\x0a'+struct.pack('>i',1)+b'\x08'+s('ip')+s('127.0.0.1:25599')+b'\x08'+s('name')+s('essai')+b'\x01'+s('acceptTextures')+bytes([int(sys.argv[2])])+b'\0\0'
open(sys.argv[1],'wb').write(d)
O
pgrep -f "Xvfb :$4 " >/dev/null || { Xvfb :$4 -screen 0 ${W}x${H}x24 >/dev/null 2>&1 & sleep 1; }
unset _JAVA_OPTIONS
DISPLAY=:$4 LIBGL_ALWAYS_SOFTWARE=1 LP_NUM_THREADS=1 exec java -Xmx1500M -cp "$(cat cp.txt)" net.minecraft.client.main.Main --username $P --version 1.21.11 --accessToken 0 --uuid $(python3 -c "import uuid,hashlib,sys;h=bytearray(hashlib.md5(b'OfflinePlayer:'+sys.argv[1].encode()).digest());h[6]=h[6]&15|48;h[8]=h[8]&63|128;print(uuid.UUID(bytes=bytes(h)).hex)" $P) --gameDir $G --assetsDir assets --assetIndex 29 --width $W --height $H --quickPlayMultiplayer 127.0.0.1:25599 >$G/log.txt 2>&1
