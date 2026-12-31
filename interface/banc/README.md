# Banc d'images
Photographie les menus dans le vrai client Minecraft 1.21.11, sans écran. Quatre joueurs en 1920 × 1080 : échelles 2, 3, 4, et un sans le pack (échelle 3).

Une fois : `apt-get update && apt-get install -y xdotool imagemagick`.
```
D=/dossier/vide/hors/du/depot
interface/banc/preparer.sh $D        # compile les plugins de ta branche, télécharge Paper et le client (200 Mo)
$D/relance.sh                        # serveur + 4 clients, environ 1 minute 30
$D/photo.sh images "menu principal" quetes metiers        # -> $D/images/menu_principal-e2.png, -e3, -e4, -sans
$D/planche.sh images e3 planche.png menu_principal quetes # menus recadrés côte à côte
```
Après une modification : `$D/compiler.sh && $D/relance.sh`.

- `menu <nom>` ouvre un menu de Nuagine (principal, creation, gestion, equipe, visites, boutique, vente, marche). `barre <0 à 100>` remplit les barres du menu Quêtes. Tout le reste est lancé comme une commande du joueur : **ton plugin** marche donc en mettant son jar dans `$D/srv/plugins`.
- Pour une infobulle : `DISPLAY=:14 xdotool mousemove X Y` (écrans :12, :13, :14, :15), puis `DISPLAY=:14 import -window root image.png`.
- Titre jamais coupé : `$D/mc/joue.sh HD 0 1 16 1280 720 &`, puis `DISPLAY=:16 import -window root hd.png`.
- Ports 25599 et 8163. Quatre clients prennent environ 6 Go de mémoire.
- Les captures contiennent des images de Mojang : ne pas les mettre dans le dépôt.
