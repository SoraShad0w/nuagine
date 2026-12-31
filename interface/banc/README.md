# Banc d'images
Photographie les menus dans le vrai client Minecraft 1.21.11, sans écran. Quatre joueurs en 1920 × 1080 : échelles 2, 3, 4, et un sans le pack (échelle 3).

Une fois : `apt-get update && apt-get install -y xdotool imagemagick`, puis `git fetch origin etape-4 claude/grand-nuage-build`.
```
D=/dossier/vide/hors/du/depot
interface/banc/preparer.sh $D        # compile, télécharge Paper et le client (200 Mo)
$D/relance.sh $D/avant.zip           # serveur + 4 clients, environ 1 minute ; relancer avec un autre pack.zip pour comparer
echo "essai ile" > $D/srv/in         # la première fois seulement, puis attendre 5 s et : echo "essai preparer" > $D/srv/in
$D/photo.sh images principal quetes "nuage boutique"      # -> $D/images/principal-e2.png, -e3, -e4, -sans
$D/planche.sh images e3 planche.png principal quetes      # menus recadrés côte à côte
```
- `Essai.java` donne les noms de menus. Un nom inconnu est lancé comme une commande du joueur : **ton plugin** marche donc en mettant son jar dans `$D/srv/plugins`.
- Pour une infobulle : `DISPLAY=:14 xdotool mousemove X Y` (écrans :12, :13, :14, :15), puis `DISPLAY=:14 import -window root image.png`.
- Ports 25599 et 8163. Quatre clients prennent environ 6 Go de mémoire.
- Les captures contiennent des images de Mojang : ne pas les mettre dans le dépôt.
