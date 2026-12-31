# État de l'étape 5

Les cinq plugins sont finis et testés avec l'API publiée (Nuagine 0.5.0) et tous les plugins de `distribution/`. **Rien n'est publié ni installé** : la publication se décide avec Coordination.

## Testé (31 décembre 2026, Paper 1.21.11)
- Robots : tableau 10, chat 42, réglages 10, cadeau 17, sons 10 avec NuagineDecor et 9 sans, événements 9, concours de bûcherons, mine, récolte et pêche joués en entier par deux joueurs (7 chacun), départ prévu et arrêt du serveur en plein événement 3.
- Dans le vrai jeu, en image : cadeau, réglages et tableau avec le pack, cadeau et réglages sans le pack, liste des joueurs, chat, livre des règles (les 7 pages tiennent).

## Non testé
- Avec de vrais joueurs, ou beaucoup de joueurs à la fois.
- La place de l'île (`RANG`) : aucun plugin ne la fournit encore, le tableau ne l'affiche donc pas.
- Les menus aux échelles 2 et 4, et en 1280 × 720 : vus seulement à l'échelle 3, en 1920 × 1080.

## Reste à faire ailleurs
- `Textes.PREFIXE`, dans l'API, écrit encore « Nuagine » devant les messages ; le nom montré aux joueurs est « Yunori ».

## Relancer les robots
`BANC=<dossier contenant bot/ et srv/> node tests/chat.js`, puis les autres. Le serveur lit ses commandes dans le tube `srv/in` et écrit dans `srv/log.txt` ; port 25570, `online-mode=false`.

## Redessiner les menus
`INTERFACE=<dossier interface/ de la branche interface> python3 cadeau/fonds.py` (pareil pour `reglages`) : les textes passent par `interface/textes.py`. Inutile pour compiler, le `pack.zip` est déjà dans le dépôt.

## Prévu
- Titres : `/titre` et l'affichage devant le nom sont prêts, essayés avec de faux gagnants et les vrais noms (« Légende des troupeaux », le plus long, tient bien). `Titres.gagnes()` est le seul endroit à changer quand l'API les fournira ; d'ici là rien ne s'affiche.
- Cadeau : `NuagineCadeau.remettre()` est le seul endroit à changer quand l'API fournira un point de sauvegarde commun. D'ici là, un arrêt brutal juste après l'ouverture peut faire perdre les objets, jamais les doubler.
