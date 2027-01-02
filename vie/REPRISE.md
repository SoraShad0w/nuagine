# État de l'étape 5

Les cinq plugins sont finis et testés avec l'API publiée (Nuagine 0.5.0) et tous les plugins de `distribution/`. **Rien n'est publié ni installé** : la publication se décide avec Coordination.

## Testé (31 décembre 2026, Paper 1.21.11)
- Robots : tableau 10, chat 42, réglages 10, cadeau 17, sons 10 avec NuagineDecor et 9 sans, événements 9, concours de bûcherons, mine, récolte et pêche joués en entier par deux joueurs (7 chacun), départ prévu et arrêt du serveur en plein événement 3.
- Dans le vrai jeu, en image : cadeau, réglages et tableau avec le pack, cadeau et réglages sans le pack, liste des joueurs, chat, livre des règles (les 7 pages tiennent).

## Non testé
- Avec de vrais joueurs, ou beaucoup de joueurs à la fois.
- La flèche du jour (cadeau) et la ligne « Ambiances des îles » (réglages) aux échelles 2 et 4 : le reste y a été vu par Interface.

## Relancer les robots
`BANC=<dossier contenant bot/ et srv/> node tests/chat.js`, puis les autres. Le serveur lit ses commandes dans le tube `srv/in` et écrit dans `srv/log.txt` ; port 25570, `online-mode=false`.

## Redessiner les menus
`python3 cadeau/fonds.py` (pareil pour `reglages`). Inutile pour compiler, le `pack.zip` est déjà dans le dépôt.

## Pause du 31 décembre 2026
- Fait : les cinq plugins 1.0.0 sont en ligne. Chat et événements 1.0.1 (2fa8479) ont le feu vert de Qualité 7B. NuagineAmbiance est prêt dans `ambiance/`.
- En cours : rien.
- Reste : publier la 1.0.1 (Coordination, avec Nuagine 0.6, CoreProtect et sa purge quotidienne) ; essayer NuagineAmbiance avec le vrai Arbre-cœur ; fusionner Nuagine 0.6 puis relancer les `fonds.py`.

## Version 1.0.1 (chat et événements)
- Chat : page « Ce qui est enregistré » dans `/regles` ; elle n'est vraie que si `co purge t:30d` tourne chaque jour. Titre « Oreille fine » (`TITRES_AVENTURE`, bit 0). Sourdine étendue aux panneaux et aux livres.
- Modération : `/exclure`, `/bannir`, `/debannir`, refusés contre l'équipe et les opérateurs, même hors ligne. Les commandes du jeu (`/ban`, `/kick`) restent fermées aux modérateurs : elles marcheraient aussi contre un opérateur. Un modérateur ne peut ni lever ni remplacer un bannissement ou une sourdine posés par l'équipe, un opérateur ou la console (les sourdines d'avant la 1.0.1 comptent comme telles).
- `config.yml` et `regles.yml` jamais modifiés sont remplacés, avec une copie `-ancien.yml`. À chaque changement d'un de ces fichiers, mettre à jour son empreinte dans l'appel à `installer`.
- Concours : une seule place par connexion, l'autre compte reçoit la participation. L'adresse reste en mémoire pendant le concours. Deux voisins qui partagent la même adresse Internet comptent comme une maison ; un VPN passe à travers.
- Essais : `tests/moderation.js`, `tests/concours.js bois famille`.

## Prévu
- Titres : `/titre` lit `TITRES_METIERS` (NuagineMetiers 1.1, un bit par titre, noms dans `Titres.java`) et `TITRES_AVENTURE`. Sans ces plugins, personne n'a de titre.
- Cadeau : `NuagineCadeau.remettre()` est le seul endroit à changer quand l'API fournira un point de sauvegarde commun. D'ici là, un arrêt brutal juste après l'ouverture peut faire perdre les objets, jamais les doubler.
