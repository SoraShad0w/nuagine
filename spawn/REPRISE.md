# Point de reprise

## Mission courte finie le 02/01/2027 (Chef Graphisme, branche `pole/graphisme`)
- **Fait et vu en vrai client** (`apercus/podium.jpg`), de face, du pont et de côté : podium, texte de la 1re place remonté de 106,05 à 107,2 (à 107,75 il flottait sur le toit) (`positions.yml`), pour ne plus couvrir le panneau du classement. Rien d'autre ne change, `BUILD` reste à 4. `verifier_positions.py` : 139 sur 139.
- **Essayé** : `kill -9` pendant la mise à jour 1.4.1 vers 1.5.0, avec le lot de l'Ingénieur (a6d8ef5) et le Grand Nuage 1.0.2 au moment 600. Coupé pendant la pose, dès `pose.txt` écrit, juste après, et deux fois de suite. Au redémarrage : spawn entier (seuls écarts : herbe, lianes et blocs de la passerelle, comme sans coupure), 30 étagères remplies, 3 armures, nuage 30 200 blocs justes sur 30 200 dans les essais comparés.
- **Limite** : jamais coupé avec la pose vraiment à moitié écrite sur le disque ; au plus près, il manquait 5 blocs, remis.
- **20 robots au spawn** (`charge.js` avec le pack, les 15 plugins en ligne, deux passages par version), temps moyen par tick sur 10 s : devant les personnages, 5,1 et 5,4 ms en 1.4.1, 5,9 et 6,1 ms en 1.5.0 ; au podium, 4,5 et 4,2 ms contre 5,1 et 4,6 ms. Limite : 50 ms. Envois aux joueurs inchangés.
- **Statues** : `podium.js` 1 réussi, trois statues dans l'ordre.
- **Reste** : contrôle de Qualité, puis publication par le Chef de projet. La 1.4.1 est en ligne.

## Où on en est (31/12/2026)
- **En ligne** : 1.4.0 (build 2). **Validée** : 1.4.1 (code 56b6c6e, `spawn-1.4.1`), à publier avec le Grand Nuage.
- **1.5.0 construite**, branche `spawn-1.5.0` (`BUILD` 4), à sortir après le Grand Nuage. Contient la 1.4.2 (mur dans l'ordre de `/classement`). Choix de la personne : « Construire les quatre » (idées dans `idees/`). Images avant / après : `apercus/spawn-interieurs.jpg`, `apercus/spawn-dehors.jpg`.
- **Reste** : avis de la personne sur les images, puis contrôle par 7F, puis publication par Coordination.

### Pause du 31/12/2026, demandée par la personne
Rien en cours, aucun essai en marche. À la reprise : lui demander son avis sur les images de la 1.5.0, puis l'envoyer à la 7F.

Choix de la personne : « Construire les quatre ». Exigences de Coordination, toutes traitées dans la 1.5.0 :
1. Quatre intérieurs vraiment différents, personnages et zones de clic libres.
2. Pavillon compatible avec la passerelle du Grand Nuage 1.0.2, nuage intact après une repose.
3. Sentier en boucle complète, marches praticables, garde-corps partout où l'on peut tomber, haltes, tour vérifié par robot.
4. Armures du podium qui laissent la place aux statues, sans double, impossibles à prendre.
5. Place de Kitsu, entrée du donjon et murs des légendes laissés libres (confirmation de l'Aventure demandée pour le donjon).
6. Une seule version, une seule repose, après la sortie Forge, Grand Nuage 1.0.2 et Spawn 1.4.1. Images montrées à la personne avant toute installation, puis contrôle par la 7F.

### Ce que contient la 1.5.0
- Quatre intérieurs différents ; 30 étagères remplies par le plugin (`Etageres.java`, liste `etageres.txt` écrite par `spawn.py`).
- Pavillon du belvédère, libre pour la passerelle (x -1 à 1, z 43).
- Sentier en boucle, pont sur l'étang, quatre haltes, garde-corps sur tout le tour des trois îles. Rambardes des deux grands ponts relevées : on pouvait sauter par-dessus depuis la 1.0.0.
- Podium : une armure par place libre (`Habitants.armure`), même clé que la statue, donc jamais les deux.
- Rien de changé sur la place, à la place de Kitsu ni aux murs des légendes (comparé bloc à bloc). Le donjon n'a pas de lieu au spawn : on y va par Kitsu.

### Essais, avec Nuagine 0.6.2 et NuagineNuage 1.0.2 (16e7544)
`marche.js`, `tour.js` dans les deux sens, `vol.js`, `habitants.js` 1, 2 et 3 après `kill -9`, `podium.js` 1 et 2, `verifier_positions.py` 139/139, traversée du pavillon jusqu'au nuage par un robot, nuage intact après une repose (8 blocs remis aussitôt). Mise à jour depuis la 1.4.0 faite une fois.
Pas essayé : coupure pendant cette mise à jour, nuage plus avancé que le premier moment, Bedrock, fluidité avec beaucoup de joueurs.

## Feu vert de Qualité (7F) : 1.4.1, branche `spawn-1.4.1` (`BUILD` 3), à sortir avec le Grand Nuage
- La pose ne met plus d'air là où passe la passerelle du Grand Nuage (|x| ≤ 45, z ≥ 43, si NuagineNuage est là), et le fait redessiner à la fin. Avant : 450 blocs du nuage manquaient après `nuaginespawn poser` ; maintenant 8, remis aussitôt.
- Mur des légendes : montre le pseudo d'aujourd'hui (`uuid` du fichier), connecté ou non ; à défaut, celui du fichier. Essayé avec de vieux noms écrits dans `legendes.yml`, pas avec un vrai changement de pseudo Mojang.
- Lanternes du mur des légendes au bout du toit : le titre reste entier vu de biais.
- Essayée avec Nuagine 0.6.1 et NuagineNuage 1.0.1 (mise à jour depuis la 1.4.0, puis repose), et `habitants.js` 1 et 2 avec Nuagine 0.5.0. Aussi : passage de la 1.4.0 à la 1.4.1 le jour où NuagineNuage arrive, 27 305 blocs du nuage posés, rien à réparer ensuite. Nuage essayé à son premier moment seulement. Sur un monde neuf, le climat finit environ 30 s après la pose ; coupé avant, il est refait au démarrage suivant.

## Feu vert de Qualité (7F) : 1.4.0, branche `spawn-legendes` (`BUILD` 2 : le spawn est reposé une fois)
- **La 1.3.0 est en ligne** depuis le 31/12, sans le correctif de coupure ci-dessous, qui est dans la 1.4.0.
- **Mur des légendes** : deux stèles dans l'allée sud (`stele` dans `spawn.py`), rien d'autre ne change dans le build (comparé bloc à bloc). `Legendes.java` lit `plugins/NuagineMetiers/legendes.yml` (Métiers 1.1, pas encore publié) : six noms par stèle, puis des pages de dix secondes. Sans Métiers : « Bientôt disponible ». Fichier abîmé : les noms déjà affichés restent.
- **Climat** : à chaque démarrage, cinq endroits sont vérifiés ; s'il est perdu, il est refait.
- Testé avec Nuagine 0.5.0 : clics, réparation, repose, `kill -9`, climat perdu exprès, 0, 8 et 14 légendes inventées vues en vrai client.
- **Essayé avec Métiers 1.1 (19b4156) réuni à `etape-4` (Nuagine 0.6.0)** : le vrai `legendes.yml` avec 0, 7, 21 et 28 légendes, affichées en direct, pages, redémarrage, `kill -9` juste après une légende.
- **Reste** : publication par Coordination. Sortie prévue avec Métiers 1.1 ; Coordination demande avant à la personne si elle a construit à la main au spawn.

## Fait : personnages en modèles 3D (1.3.0, branche `spawn-modeles`)
- Demande de la personne : les personnages actuels ne lui plaisent pas, elle veut de vrais modèles selon la fonction.
- Choix de la personne : **style A, animaux**. Tanuki de c0c6d88 = référence.
- **Les cinq validés par la personne** (« Valider les cinq », 31/12) : apparence figée (7185342).
- **Fait : animés dans le plugin.** `modeles/animations.py` écrit `pack.zip` et `personnages/*.json` (repos, salut, clin d'œil) ; `Modele.java` les lit. `Modele.java` est **commun** : Aventure (Kitsu) et discussion 13 (Bouton) le copient. Tout changement s'annonce à eux.
- Joueur avec le pack (API de Nuagine, 0.5.0) : modèles, sans mannequin. Sans le pack ou avec 0.4.0 : mannequins comme avant. Zones de clic communes.
- Animé seulement si un joueur avec le pack est à moins de 32 blocs ; salut à moins de 7 blocs, une fois par 30 s et par joueur.
- Grue : nouvelle, à la porte des îles, le clic lance `/ile` (confirmé par Coordination).
- Testé (31/12) avec la 0.5.0 publiée : clics avec et sans le pack, pièces tuées ou déplacées reposées, retrait et repose, `kill -9` sans double, salut et clin d'œil filmés en vrai client avec le pack envoyé par le serveur. Avec 0.4.0 : mannequins, clics inchangés.
- Charge (`outils/tests/charge.js`), 20 robots devant les personnages : 153 envois et 6,3 Ko par seconde et par joueur, tick de 4 ms avec ou sans animation. Loin d'eux : aucun envoi.
- Trouvé par Qualité, corrigé : `climat.txt` et `pose.txt` étaient écrits avant l'enregistrement du monde ; une coupure à cet instant laissait la neige ou un spawn incomplet, noté fait. Le monde est maintenant enregistré avant (`World.save(true)`). Les deux coupures reproduites avec l'ancien jar, plus avec le nouveau.
- Appris : lumière forcée (`brightness` 12) car le bâtiment est sombre ; le sac doit dépasser la tête pour se voir de face ; tailles et hauteur du nom flottant : tanuki 1,15 et 2,8 ; chat 1,15 et 2,55 ; chouette 1,1 et 2,65 ; ours 1,1 et 2,55 ; grue 1,25 et 3,35.
- Neige du spawn corrigée (`Climat.java`) : `World.setBiome` ne fait rien sur un morceau de monde non chargé, donc le spawn gardait le climat du terrain vide (selon la graine). Fait une fois, noté dans `climat.txt` ; pour le refaire, changer `VERSION`. Testé : neige reproduite sur un climat enneigé, 6 925 blocs enlevés, plus rien ne tombe, deuxième démarrage muet. Le climat couvre aussi le Grand Nuage (il touche le spawn au sud), mais **aucun bloc n'y est enlevé : sa neige en couche est un décor**. Testé : neige et glace enlevées dans le spawn seulement.
- Aperçus : `python3 spawn/modeles/personnages.py <dossier du pack> planche.png` ; `python3 spawn/modeles/animations.py apercu.gif`.

## Fait
- Build 1 en ligne (`NuagineSpawn` 1.0.0).
- `NuagineSpawn` 1.1.0 sur la branche `spawn` : quatre personnages cliquables, enseignes, podium et mur du classement. Pas publié.
- `NuagineSpawn` 1.2.0 sur la branche `spawn-statues` (part de `spawn`) : statues des trois premiers sur le podium.

- 1.2.1, même branche : un clic gauche sur un personnage n'affiche plus « Tu ne peux pas faire ça ici » (défaut trouvé par Qualité). Les robots jouent maintenant sans être opérateurs et lisent aussi la barre d'action.

## Testé pour la 1.2.0
- Avec `etape-4` (ab4d4fb) : trois statues dans l'ordre, nouvel ordre après un changement de niveau, place vide après une île supprimée, clic sans effet ni message.
- Avec Nuagine 0.4.0 : aucune statue, clics et solidité inchangés.
- Skin d'un vrai compte chargé en vrai client à partir de l'identifiant seul.
- Pas de double après `kill -9` avec les statues.

## Testé pour la 1.1.0 (Paper 1.21.11 local, robots et vrai client)
- Avec Nuagine 0.4.0 et NuagineEquilibre 1.0.0 : boutique et marché s'ouvrent, quêtes et métiers répondent « Bientôt disponible », podium et mur vides.
- Avec `etape-4` (6136c9d) : les quatre menus s'ouvrent, podium et mur suivent de vraies îles.
- Un clic = un menu, sans message de refus. Invulnérables, remis en place si tués, déplacés ou mis dans une barque, sans objet par terre.
- Pas de double après déchargement du spawn, redémarrage, plantage (`kill -9` après une sauvegarde), retrait puis nouvelle pose.
- Texte le plus long possible (dix pseudos de 16 lettres larges) : tient dans le panneau.

## Pas testé
- Serveur en ligne, vrais joueurs nombreux (robots seulement), tablette et téléphone (Bedrock).

## Ensuite
1. La 1.2.1 est en ligne avec Nuagine 0.5.0 depuis le 31/12. `BUILD` reste à 1 : rien n'est reposé.
2. API de Nuagine prise sur `main` par `includeBuild` (fait en 1.3.0). Le tri des dix premiers reste dans `Classement.java` ; `RANG` ne donne qu'une place par joueur.
3. Kitsu : place gardée dans `positions.yml` (`kitsu`), posé par le pôle Aventure.
4. Idées, à décider par Coordination : traverser la porte des îles.
