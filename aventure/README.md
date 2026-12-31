# Aventure
Histoire, donjons et métier Aventurier. À lire : `CONCEPT.md`, puis `TECHNIQUE.md`. Où en est le travail : `REPRISE.md`.

| Fichier | |
|---|---|
| `outils/kitsu.py` | Kitsu : modèle, texture, animations. Écrit `pack/` et `kitsu.json` ; `kitsu.py planche` refait les images de `apercus/` |
| `outils/donjon.py` | les décors |
| `FIN.md` | la fin de l'histoire : ne pas la dévoiler |

## Refaire les images
Les captures contiennent des textures de Mojang : elles ne vont **pas** dans le dépôt (`.cache/` est ignoré).
```
apt-get install -y xdotool imagemagick
aventure/outils/banc.sh /dossier/vide/hors/du/depot        # vrai client et Paper en local, puis images dans <dossier>/img
```
Relancer la même commande après une modification de `donjon.py`. Accepte l'EULA de Minecraft pour ce serveur local, comme les autres bancs du projet. Un fond transparent (rai de lumière) cache les cubes animés placés derrière lui : le garder derrière le gardien.
