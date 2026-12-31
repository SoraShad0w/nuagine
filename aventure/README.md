# Aventure
Histoire, donjons et métier Aventurier. À lire : `CONCEPT.md`, puis `TECHNIQUE.md`. Où en est le travail : `REPRISE.md`.

| Fichier | |
|---|---|
| `outils/kitsu.py` | Kitsu : modèle, texture, animations. Écrit `pack/` et `kitsu.json` ; `kitsu.py planche` refait les images de `apercus/` |
| `outils/donjon.py` | les décors |
| `outils/exporter.py` | du décor au plugin : blocs, repères, modèles, ciel et `pack.zip`. `NUAGINE_OUTILS=<outils d'etape-4>` pour le fond du menu |
| `outils/verifier.py` | contrôle hors jeu : tout s'atteint à pied, aucune sortie |
| `plugin/` | NuagineAventure (API d'`etape-4`) : `Partie` est le moteur commun, `Salle*` et `Gardien*` les types de salles, `Monde` bâtit les copies, `Regles` interdit le reste. `Modele` vient du pôle Spawn : ne pas la modifier ici |
| `plugin/src/main/resources/chapitres/` | **les chapitres : textes, réglages, difficulté.** Mode d'emploi dans `TECHNIQUE.md` |
| `outils/tests/` | robots, voir plus bas ; `96-donjon.js` est la mesure de charge, à copier dans `essais/scenarios/` (branche `qualite`) |
| `FEUILLE-ESSAI.md` | pour la première vraie personne qui joue : rien n'y est dévoilé |
| `FIN.md` | la fin de l'histoire : ne pas la dévoiler |

## Refaire les images
Les captures contiennent des textures de Mojang : elles ne vont **pas** dans le dépôt (`.cache/` est ignoré).
```
apt-get install -y xdotool imagemagick
aventure/outils/banc.sh /dossier/vide/hors/du/depot        # vrai client et Paper en local, puis images dans <dossier>/img
```
Relancer la même commande après une modification de `donjon.py`. Accepte l'EULA de Minecraft pour ce serveur local, comme les autres bancs du projet. Un fond transparent (rai de lumière) cache les cubes animés placés derrière lui : le garder derrière le gardien.

## Compiler et essayer
```
git archive origin/etape-4 | tar x -C <E>                       # une copie d'etape-4, hors du dépôt ; (cd <E>/plugin && gradle build -q)
NUAGINE_OUTILS=<E>/outils python3 -B aventure/outils/exporter.py # seulement si le décor, Kitsu ou le menu ont changé
aventure/outils/tests/construire.sh <E>                          # compile le plugin
<E>/outils/tests/installer.sh <T>                                # serveur local et robots ; démarrer comme indiqué, attendre « Donjon prêt »
cd <T>/bot && node .../aventure/outils/tests/seul.js             # le chapitre seul, avec triches (2 min 30)
node .../groupe.js 1                                             # quatre joueurs, file d'attente, déconnexion
node .../groupe.js 1 plantage ; kill -9 du serveur ; redémarrer ; node .../groupe.js 2 NOM
python3 .../chapitre2.py <jar> <jar d'essai> ; démarrer avec ; node .../chapitre2.js NOM   # ajouter un chapitre ne casse rien (NOM : affiché par seul.js)
node .../retour.js 1 ; kill -9 du serveur, relance ; node .../retour.js 2 <nom>   # absences et coupures pendant la dernière scène, départs annulés
python3 .../panne.py NuagineAventure.jar essai.jar ; node .../panne.js   # une erreur de code en pleine partie
node .../ramasser.js 1 ; kill -9 du serveur, relance ; node .../ramasser.js 2 <ce qu'affiche PRET> ; idem avec 3   # souvenir retiré, puis posé, juste avant une coupure
node .../choix.js 1 ; kill -9 du serveur, relance ; node .../choix.js 2 <nom>   # le souvenir choisi survit à un départ et à une coupure
node .../duo.js                                                  # la dalle à deux du puits
node .../objets.js                                               # souvenirs à poser, cloche à l'aube
node .../ensemble.js                                             # avec NuagineMetiers 1.1 et NuagineObjets installés
node .../sauts.js                                                # les 26 sauts du puits, un par un
```
Admin, pour un essai : `/aventure essai salle <joueur> <1 à 5>` saute à une salle, `/aventure essai etat <joueur>` décrit la partie.
