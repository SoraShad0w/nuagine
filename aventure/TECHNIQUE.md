# Le donjon : choix techniques

« Calculé » veut dire non mesuré. La partie « Ajouter un chapitre » est nouvelle : progression, monde et récompenses relus par l'Ingénieur, corrections intégrées ; puis `Salle` et `Partie`, corrections intégrées aussi. La dernière salle d'un chapitre doit donner des points : vérifié au chargement. Relu par l'Ingénieur le 31 décembre 2026, ses corrections sont intégrées.

## Ajouter un chapitre : des données, pas de code
Le moteur ne connaît aucun chapitre. Un chapitre est un dossier `plugin/src/main/resources/chapitres/<identifiant>/` :

| Fichier | Contenu | Écrit par |
|---|---|---|
| `chapitre.json` | nom, salles dans l'ordre, dialogues, vagues, points, difficulté, souvenirs, secret, chapitres à finir avant (`apres`), dernière scène | la main |
| `reperes.json` | positions : départ, lanternes, portes, cloches, marches... | `outils/exporter.py` |
| `blocs.txt.gz` | le décor | `outils/exporter.py` |

`chapitres/aventure.json` range les chapitres par saison ; `mystere` est le nombre de « ? » montrés dans le menu.

**Types de salles réutilisables :** `lanterne` (marcher et allumer), `ordre` (cloches à refaire), `montee` (sauts), `vagues` (brumes), `choix` (souvenirs), `gardien/veilleur`. Une salle nouvelle = une classe qui étend `Salle` et une ligne dans `Salle.TYPES`. Seul un gardien vraiment nouveau en a besoin.

**Règles à ne jamais casser**
- L'identifiant d'un chapitre, d'une salle ou d'un souvenir ne change plus une fois sorti : la progression est rangée dessous (`racines/grelot`). Un identifiant inconnu est gardé tel quel.
- Chaque chapitre a sa `zone` : son morceau du monde, tous les 1 024 blocs vers le sud. Ne jamais la réutiliser.
- Un chapitre ajouté est bâti à côté, au démarrage. Si le décor d'un chapitre déjà bâti change, tous les décors sont refaits (environ 10 s par copie, sans bloquer le jeu). La progression n'est pas touchée : elle est en base.
- Les gains du jour se comptent tous chapitres réunis (`Fiche.reussites`).

`outils/tests/chapitre2.py` fabrique un faux chapitre 2 de trois salles sans une ligne de code, et `chapitre2.js` le joue avec un joueur qui a déjà fini le premier. **Objets d'un chapitre :** `souvenirs` et `trophee` décrivent chacun une petite construction de blocs du jeu (`forme`). Elle sert sur les socles du donjon et sur l'île, pareille avec et sans le pack. `aube` donne la note de la cloche entendue au lever du soleil.

Aujourd'hui `exporter.py` ne connaît que le décor du chapitre 1 : il faudra lui donner un second fichier de décor le moment venu.

## Le donjon en marche
**Une copie par groupe.** Dans un donjon partagé, l'énigme serait déjà résolue, les monstres déjà battus et les portes déjà ouvertes par d'autres. La copie est construite une fois pour toutes dans un monde vide à part, `nuagine_aventure`, à 512 blocs des autres, sans sauvegarde automatique. On ne reconstruit jamais les murs : on remet en place une liste courte de portes, lanternes et mousses.

**Trois groupes au plus, 12 joueurs. On commence à deux copies** (`copies: 2`), trois après la mesure. Le serveur a 2 cœurs, 4 096 Mo et 20 places. Monde du donjon en vue 5 et simulation 3 : 121 morceaux de terrain autour d'un joueur, contre 289 sur une île en vue 8 (calculé). Un joueur au donjon devrait donc coûter moins qu'ailleurs. Au plus 14 monstres et une quarantaine de décors animés par groupe. Si tout est pris : une file d'attente, on continue à jouer et Kitsu prévient ; 60 secondes pour accepter.

**L'inventaire n'est jamais touché.** On entre avec ses affaires, rien n'est retiré ni rangé : il n'y a donc rien à perdre ni à rendre. L'équipement n'a simplement aucun effet sur la difficulté, et rien ne s'use : usure et faim annulées. Le mode de jeu ne change pas, et tout bonus du donjon est temporaire (`addTransientModifier`).

| Il arrive ceci | Ce qui se passe |
|---|---|
| Plus de vie, chute | Le coup mortel est annulé : pas de mort, retour à la dernière lanterne, vie pleine. Par sécurité, une vraie mort garde aussi l'inventaire |
| Déconnexion | Nuagine ramène déjà au spawn quiconque revient hors du monde des îles, mais n'essaie qu'une fois. En plus : **une ronde chaque seconde** renvoie au spawn tout joueur présent dans ce monde sans partie en cours (hors admin). La place est gardée 5 minutes ; un bouton « Reprendre » ramène au groupe |
| Sortie par `/ile`, `/spawn` ou un admin | Une seule fonction de sortie, appelée au changement de monde et au départ du serveur |
| Chute dans le vide | Annulée par nous : la protection de Nuagine ne joue que dans le monde des îles |
| Tout le groupe parti ou immobile 5 min | La copie est libérée |
| Redémarrage prévu | Plus d'entrée 20 minutes avant. Rien à faire à l'arrêt : l'arrivée suivante ramène au spawn |
| Plantage | Les joueurs reviennent au spawn. La dernière lanterne est enregistrée : on reprend là, le même jour. Au démarrage, chaque copie est remise à zéro |
| Coffre et plantage | Voir « Récompenses » |
| Inventaire plein | Rien à faire ici : les pétales sont un compte, les souvenirs une collection, les matières sont l'affaire du plugin Objets |
| Départ de l'île, joueur banni, plugin voisin absent | L'aventure ne dépend pas de l'île. Sans NuagineMetiers : pas de points. Sans Objets : pas de matières. Le reste marche |

**Récompenses sans perte ni copie.** Une seule ligne en base par joueur : date, salles payées, dernière salle atteinte par chapitre, souvenirs. Elle s'écrit en entier ou pas du tout.
- *Pétales* : `api.gagner(joueur, n, ligne)`. Le joueur ne donne aucun objet en échange, donc pas de point de sauvegarde à attendre.
- *Matières* : à la première réussite du jour, `api.action(joueur, "DONJON", 1)`. Le plugin Objets les donne, dans ses maximums. L'aventure ne tient donc plus de sac.
- *Points du métier* : NuagineMetiers ne les écrit que toutes les 30 secondes. Il devra écrire tout de suite pour l'action `AVENTURE`, signalée juste **après** notre écriture. Dans cet ordre, une coupure peut faire perdre des points, jamais les donner deux fois.

**Rien à voler.** Tout est interdit dans ce monde, sauf une liste courte : marcher, frapper une brume, toucher une cloche, une lanterne ou Kitsu. Pas de coffre réel (c'est un menu), pas de butin, pas d'objet jeté au sol (refus selon le monde, pas selon la partie : au départ d'un joueur, le jeu jette l'objet tenu par la souris). Lits et ancres interdits. Explosions, feu, pousse et apparitions naturelles coupés. Les actions du donjon ne comptent pas pour les autres métiers ni les quêtes : Nuagine ne compte que dans le monde des îles.

**Triche.**
- Perles, fruits de chorus, élytres, tridents, charges de vent, lits, seaux, bateaux, blocs, arcs et potions : refusés avec un message court. Le blocage des téléportations filtre par cause et laisse passer celles des plugins.
- Effets de potion déjà actifs : on n'y touche pas, ils s'éteignent seuls. Au pire, le puits est plus facile ce jour-là.
- Vol avec un client modifié : chaque salle est fermée et le serveur vérifie des étapes dans l'ordre. Arriver en haut du puits sans être passé par les racines ramène à la lanterne. Il n'y a donc rien à gagner à voler.
- Plusieurs comptes, joueurs inactifs : une salle ne paie que ceux qui y ont fait un geste utile et qui étaient là dès le départ.

## Souvenirs à poser
Méthode des trophées de NuagineMetiers (`Trophees.java`) : objet lié au joueur, sans valeur, repris dans le menu autant qu'on veut. Chaque reprise, au menu ou sur l'île, et chaque pose augmente un numéro gardé dans la fiche ; un exemplaire plus ancien s'efface dès qu'on le revoit. Il ne se jette pas, ne va dans aucun coffre partagé, ne se pose que sur une île dont on est membre.
- L'objet est toujours une boussole de récupération (`RECOVERY_COMPASS`), qui ne sert dans aucune recette ; `icone` ne donne que l'apparence.
- Marques sur l'objet : `nuagineaventure:objet`, et `nuagine:lie` (un octet), marque commune que NuagineMetiers garde aussi (`Lies.java`). **La boutique et le marché doivent les refuser** (discussion 1).
- Titre du passage secret : `api.valeur(joueur, "TITRES_AVENTURE")`, un bit par chapitre dans l'ordre d'`aventure.json`. Bit 0 : « Oreille fine ». L'affichage revient à `/titre` (NuagineChat 1.0.1).

## Demandes à la discussion 1
Coordination les transmet en une fois, après la sortie de l'étape 4.
1. **7e métier `AVENTURIER`** dans NuagineMetiers : une 7e carte dans le menu, les 200 niveaux et les dix paliers de `CONCEPT.md`, partie 4.
2. **Action `AVENTURE`** : `api.action(joueur, "AVENTURE", n)` donne n points d'Aventurier.
3. **Écriture immédiate** des points pour cette action, sans attendre les 30 secondes.
4. Confirmation d'écriture : reçue (branche `sauvegarde`). Pas utile pour l'instant, aucun objet ne sort de notre base ; elle servira pour les souvenirs à poser.

## Demandes aux autres
| À qui | Quoi |
|---|---|
| Objets | écouter l'action `DONJON` et donner 5 éclats et 1 pétale cristallisé, 5 pétales par semaine au plus (accord reçu, pas encore codé de leur côté à ma connaissance) |
| Vie du serveur | afficher les titres du métier et « Oreille fine » |
| Spawn | rien : la place de Kitsu est prête (`pnj.kitsu` dans `spawn/positions.yml`) |

## Points à vérifier en premier
1. Mesure par Qualité : 2 cœurs, mémoire réelle, 20 robots dont 12 au donjon, îles actives, 10 minutes, avec 0, 2 puis 3 copies. Accepté si 95 % des tours durent moins de 40 ms et si la mémoire ne grimpe pas. 2. Le Veilleur en modèle du pack : 6 à 8 pièces animées, à la place des 700 cubes de la maquette. 3. Le ciel rose vient d'un réglage de biome : à poser sur le monde du donjon seulement. 4. La bordure d'île de Nuagine se réaffiche-t-elle après un aller-retour ?
