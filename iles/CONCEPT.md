# L'Arbre-cœur : le concept

**En une phrase :** chaque île a un petit cerisier magique ; tu lui offres ce que tu récoltes, il grandit pour de vrai jusqu'à 16 blocs de haut, et un petit esprit qui y vit te parle, te remercie et fait la fête.

Le plugin NuagineArbre existe (`plugin/`, version 0.3.2, testé en local, pas sur le serveur). Les quantités demandées sont calculées (`outils/offrandes.py`) : aucun vrai joueur ne les a encore essayées. **Choisi par la personne le 31 décembre 2026 : l'arbre, son esprit et la variante 2, les quatre branches.** L'esprit retenu par Coordination est Bouton. La variante 3 reste possible plus tard.

![Les sept âges](apercus/1-etapes.png)

## 1. Les trois variantes proposées
L'arbre, ses sept âges, ses envies et son esprit sont les mêmes dans les trois.

![Les trois variantes](apercus/4-variantes.png)

| | 1. L'arbre gourmand | 2. Les quatre branches | 3. Le jardin de l'arbre |
|---|---|---|---|
| **Ce qu'on voit** | un bel arbre, le même pour toutes les îles du même âge | un arbre qui raconte ton île : une branche par amélioration | la variante 2, avec des petits monuments autour |
| **Les améliorations** | dans leur menu à part, comme prévu | achetées sur l'arbre : la branche pousse aussitôt | pareil |
| **Premier jour** | tu plantes la graine, l'esprit se présente, deux âges | pareil, et ta première branche | pareil, et une petite mare à bâtir |
| **Première semaine** | âge 4, l'esprit change d'allure | pareil, deux ou trois branches | pareil, un portique et un chapitre |
| **Premier mois** | âge 6, trois ambiances | pareil, un arbre déjà différent des autres | pareil, un vrai jardin |
| **Pourquoi c'est amusant** | le voir grandir | le voir grandir **et lui donner sa forme** | bâtir un lieu à plusieurs |
| **Travail** | moyen | moyen, un peu plus de modèles | grand : 6 monuments, des textes, accord du pôle Aventure |
| **Risque principal** | deux systèmes côte à côte, moins lisible | bien doser les quatre branches en image | trop gros pour une première sortie ; lourd pour un joueur seul |

**La 2 est retenue.** On voit d'un coup d'œil jusqu'où l'île est allée et ce que l'équipe a choisi, sans ajouter de menu. Les monuments de la 3 pourront s'y greffer plus tard sans rien refaire.

## 2. Le chemin
### Ses envies
À chaque âge, l'arbre a **sept envies : une par métier, plus les pétales. Trois suffisent pour grandir**, au choix. Un joueur seul prend ce qu'il aime faire ; une équipe se partage le travail. On donne en plusieurs fois, sans date limite.

| Pour passer à l'âge | Mineur | Bûcheron | Fermier | Éleveur | Chasseur | Pêcheur | Pétales |
|---|---|---|---|---|---|---|---|
| 2 | 32 charbons | 32 bûches | 32 blés | 24 laines | 16 os, 8 ficelles | 12 morues | 100 |
| 3 | 64 fers, 64 charbons | 160 bûches | 96 blés, 64 betteraves | 64 laines, 24 cuirs | 32 os, 32 ficelles, 8 poudres | 32 morues, 16 saumons | 500 |
| 4 | 160 fers, 160 cuivres, 128 charbons | 448 bûches, 16 pommes | 96 pains, 128 betteraves, 128 verrues | 128 laines, 48 cuirs, 48 steaks | 64 os, 64 ficelles, 32 poudres, 2 perles | 80 morues, 24 saumons, 5 poissons-globes | 1 500 |
| 5 | 256 fers, 96 ors, 256 cuivres, 128 charbons | 896 bûches, 32 pommes | 192 pains, 256 betteraves, 256 verrues | 192 laines, 96 cuirs, 96 steaks | 128 os, 96 ficelles, 64 poudres, 4 perles | 160 morues, 48 saumons, 13 poissons-globes | 3 000 |
| 6 | 320 fers, 192 ors, 10 diamants, 320 charbons | 1 344 bûches, 48 pommes | 288 pains, 384 betteraves, 384 verrues | 288 laines, 144 cuirs, 144 steaks | 192 os, 160 ficelles, 96 poudres, 6 perles | 240 morues, 72 saumons, 21 poissons-globes | 4 500 |
| 7 | 512 fers, 256 ors, 16 diamants, 256 charbons | 1 792 bûches, 64 pommes | 384 pains, 512 betteraves, 512 verrues | 384 laines, 192 cuirs, 192 steaks | 256 os, 224 ficelles, 128 poudres, 8 perles | 320 morues, 96 saumons, 32 poissons-globes | 6 000 |

Toutes les essences de bois et toutes les couleurs de laine comptent. Pêche, chasse et élevage demandent moins de valeur, car ils prennent plus de temps.

**Rythme calculé** (jour où l'âge est atteint, avec les trois envies les plus chères) :

| Qui | Part de ses gains | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---|---|---|---|---|---|---|
| Débutant, 1 h par jour | 20 % | 1 | 6 | 22 | 52 | 97 | 157 |
| Régulier, 2 h par jour | 12,5 % | 1 | 2 | 7 | 16 | 29 | 47 |
| Deux réguliers | 12,5 % | 1 | 1 | 4 | 8 | 17 | 30 |
| Quatre réguliers | 12,5 % | 1 | 1 | 2 | 4 | 10 | 21 |

**Vérifié par l'Économie** dans sa simulation de 30 jours (`etudes/offrandes-30-jours.md`), avec des envies de valeur moyenne : un régulier seul arrive aux âges 2 à 7 aux jours 2, 4, 9, 16, 27 et 43 ; quatre réguliers aux jours 1, 2, 3, 6, 11 et 20. Ses changements sont repris ici : pas d'or avant le quatrième panier du Mineur ni de diamant avant le cinquième, moins de chasse, moins de pommes. À regarder avec les premiers joueurs : le jour des âges 4 et 5, et les envies jamais choisies.

**En équipe, les deux derniers âges demandent plus**, sans rien changer pour un joueur seul. Par coéquipier actif en plus (venu ces 7 derniers jours, trois comptés au maximum) : 25 % de plus pour l'âge 6, 50 % de plus pour l'âge 7. Le nombre est fixé quand l'âge commence : inviter ou retirer quelqu'un ensuite ne change rien.

### Ce que chaque âge donne
Rien que du beau, jamais plus de gains. Ces cadeaux ne sont pas des objets : rien à vendre, à perdre ou à copier.

| Âge | Hauteur | Cadeau |
|---|---|---|
| 1 | 1 bloc | la graine est offerte, l'esprit s'installe, on choisit son prénom |
| 2 | 2 blocs | ambiance **Pluie de cerisier** |
| 3 | 5 blocs | l'arbre porte ses quatre branches ; quelques pétales tombent autour |
| 4 | 7 blocs | ambiance **Nuit des lucioles** ; l'esprit change d'allure |
| 5 | 9 blocs | ambiance **Premiers flocons** |
| 6 | 12 blocs | ambiance **Aube éternelle**, la plus prestigieuse |
| 7 | 16 blocs | lueurs violettes et dorées, couleur des fleurs au choix, dernière allure de l'esprit, annonce à tout le serveur |

Les ambiances deviennent des cadeaux au lieu d'un achat (accepté par Coordination, qui prévient la discussion 2). Une île qui en aurait déjà acheté une la garde.

### Les quatre branches (variantes 2 et 3)
| Branche | Ce qu'elle porte | Quand elle pousse |
|---|---|---|
| Zone | des petits îlots suspendus | à chaque agrandissement (5 niveaux) |
| Minerais | des cristaux | à chaque niveau du générateur (5) |
| Cultures | des fruits dorés | à chaque niveau de cultures (4) |
| Équipe | des lanternes | à chaque place gagnée (4) |

**Prix en pétales, niveau d'île demandé et effets : inchangés.** L'âge de l'arbre n'est jamais exigé pour acheter : sinon les améliorations coûteraient plus cher en secret, ce que Coordination a refusé. C'est la seule différence avec l'idée de départ, où l'arbre « débloquait » les améliorations : ici, elles poussent dessus. Seule exception visuelle : avant l'âge 3, l'arbre est trop petit et ses branches achetées se voient seulement dans le menu.

Le niveau d'île par les blocs et son classement ne changent pas. L'arbre n'y compte pas.

## 3. Une île qui a déjà des améliorations
Une seule règle, valable pour toutes les îles et pour toujours : **l'arbre a au moins l'âge de ses branches.**

| Niveaux achetés, toutes branches réunies (18 au plus) | 1 | 4 | 8 | 12 | 16 |
|---|---|---|---|---|---|
| Âge de l'arbre, au moins | 2 | 3 | 4 | 5 | 6 |

Le chef plante sa graine et l'arbre pousse d'un coup jusqu'à son âge, avec tous les cadeaux. Rien n'est à racheter, aucun effet ne s'arrête, même si la graine n'est jamais plantée. Les envies des âges sautés sont considérées comme faites. L'âge 7 demande toujours les trois dernières envies.

## 4. L'arbre dans le monde
![Sur une île déjà construite](apercus/5-place.png)

| | Vrais blocs | Modèle 3D (item_display) |
|---|---|---|
| Écrase une construction | possible : il faut contrôler toute la place à chaque âge | **jamais** |
| Casse, pistons, feu, feuilles, copie | une dizaine de cas à bloquer | **rien à casser** |
| Déplacer | risqué | **simple : une position change** |
| Grandir en douceur | non, par à-coups | **oui, animation continue** |
| On peut grimper dedans | oui | non, on passe au travers |
| Pour le serveur | rien une fois posé | 6 à 10 pièces par arbre, affichées seulement si un joueur est près |

**Choix : le modèle 3D.** L'Ingénieur le confirme et le juge plus sûr que les vrais blocs. Le prix à payer est de passer au travers du tronc : un petit socle de terre et de fleurs, dessiné, l'évite à peu près.

- **Poser :** le chef choisit l'endroit avec la graine. L'arbre à sa taille du moment et un cercle de la largeur finale s'affichent, et tout l'arbre doit rester dans la zone de l'île. S'il y a un toit, ses fleurs passent au travers, sans rien casser.
- **Déplacer :** gratuit, avec quelques minutes d'attente entre deux fois.
- **Trop grand ?** Le chef peut afficher l'arbre à la taille d'un âge plus petit. Il garde son vrai âge et ses cadeaux.
- **Sans le pack :** chaque pièce est au départ une bûche ou des feuilles de cerisier. Sans le pack, on voit donc un petit cerisier en gros cubes, sans rien ajouter. Vu dans le vrai jeu (partie 11).

## 5. L'esprit de l'arbre
![Trois allures](apercus/2-esprit.png)

**Je recommande Bouton** : c'est un bourgeon, il s'ouvre en fleur en même temps que l'arbre. Son évolution se comprend sans explication, et sa forme ronde ne ressemble ni à Kitsu ni aux animaux du spawn.

- **Son rôle :** il flotte près du tronc. Un clic ouvre le menu de l'arbre. Il propose une envie, remercie, fête chaque âge et salue les visiteurs.
- **Son caractère :** curieux, gourmand, un peu dans la lune. Une bulle toutes les trois minutes au plus, seulement si quelqu'un est près. **Jamais de reproche ni de tristesse après une absence.** Les bulles se coupent dans les réglages, joueur par joueur.
- **Son prénom :** une vingtaine au choix dans une liste (Bouton, Pépin, Mochi, Noisette, Brindille, Praline...). Un prénom libre demanderait un filtre de mots interdits, toujours contournable et visible par les visiteurs : je le déconseille.

| Moment | Il dit |
|---|---|
| Première rencontre | « Bonjour ! Je vis dans l'arbre. Enfin... dans la pousse. » |
| Une envie | « J'ai rêvé d'une betterave. Tu en aurais une ? » |
| Un don | « Mmm... je goûte... Oui. C'est bien du bois. » |
| Retour après une absence | « Oh, te voilà ! Regarde, il a gardé ta place à l'ombre. » |
| Un visiteur | « Un invité ! Essuie tes pieds. Ah non, c'est de l'herbe. » |
| L'arbre grandit | « J'ai plus de chambres ! » |
| À propos de Kitsu | « Le renard ? On me doit une noisette. » |

**Lien avec l'histoire :** la graine vient du grand cerisier du chapitre 1. L'esprit connaît Kitsu, mais ne raconte rien de l'histoire. Validé par Aventure ; chaque île la reçoit directement dans `/ile arbre`, sans passer par le donjon.

## 6. Le moment magique
Quand trois envies sont comblées, un bouton « Faire grandir » attend l'équipe : on peut donc se réunir avant. Environ huit secondes :
1. L'esprit monte au-dessus de l'arbre, les pétales tournent autour du tronc.
2. Trois notes de cloche, une par envie comblée.
3. Un éclat de lumière rose et violet, et l'arbre s'étire jusqu'à sa nouvelle taille.
4. Une pluie de pétales, la phrase de l'esprit, le cadeau affiché à l'écran.

Message à toute l'équipe ; à tout le serveur seulement pour l'âge 7. Si le serveur s'arrête pendant l'animation, l'arbre a déjà son nouvel âge.

## 7. Le menu
![Le menu](apercus/3-menu.png)

- **Premier écran :** l'arbre tel qu'il est vraiment, ses quatre branches et son âge. Clic sur une branche : prix, effet, achat. « Ses envies » ouvre le second écran, l'engrenage les réglages (déplacer, taille, prénom, bulles).
- **Second écran :** les sept envies. Le détail exact se lit au survol. Un clic offre tout ce qu'on a dans l'inventaire pour cette envie, après confirmation si l'objet est précieux.
- Il remplace le bouton « Améliorer » du menu de l'île. Dans la variante 1, le menu actuel reste et l'arbre a le sien.

## 8. Économie
- **Un coût modéré :** 46 900 ✿ de valeur de vente au plus pour un joueur seul, 84 100 ✿ pour quatre, sous les 100 000 acceptés par l'Économie. Avec les envies les moins chères, seul : 21 000 ✿, mais plus d'heures.
- **La limite de vente n'est pas contournée :** ce qui est offert ne redevient jamais des pétales. Aucun remboursement, même si l'île est supprimée. Une nouvelle île repart de la graine.
- **Peu de fermes automatiques :** ni cactus, ni canne à sucre, ni melon, ni citrouille. Il faut toujours trois envies différentes : impossible de tout payer avec une seule matière.
- **Interdit à l'arbre et à l'esprit :** vendre, ramasser, récolter, replanter, accélérer une pousse, travailler en l'absence du joueur.
- **Aucun lien avec l'argent réel.**

## 9. Technique, revu par l'Ingénieur
| Règle | État |
|---|---|
| La base fait foi. Les pièces ne sont jamais enregistrées dans le monde : pas de double après une coupure | confirmé |
| Créées quand un joueur est près et que le morceau de monde est chargé, retirées sinon | confirmé |
| Une entité « interaction » pour le clic | confirmé |
| Un objet offert compte une fois la sauvegarde du monde faite, 10 secondes au plus tard, par la nouvelle fonction de l'API. L'esprit « goûte » pendant ce temps | fait et testé avec une coupure brutale |
| Le cadeau d'un âge arrive seulement quand le don est confirmé, dès que l'arbre grandit, sans attendre la fin de l'animation | testé |
| Dons et réglages de l'arbre dans deux lignes séparées | confirmé |
| 10 pièces d'arbre et l'esprit : 300 pièces environ pour 20 îles actives | mesuré : 220 pièces (partie 12) |
| Le même objet de base avec et sans le pack | vu dans le jeu |

**Cas limites :** double clic ou deux membres qui offrent ensemble (jamais plus que le besoin, le reste demeure dans l'inventaire) ; menu resté ouvert sur l'ancien âge (refusé, menu rafraîchi) ; objet renommé ou enchanté (refusé) ; membre qui quitte l'équipe (ses dons restent) ; changement de chef (l'arbre suit l'île) ; île supprimée (tout s'efface) ; graine pas encore plantée (les améliorations marchent quand même) ; plugin de l'arbre absent (l'ancien menu Améliorer revient).

## 10. Une première sortie simple
1. L'arbre, ses sept âges, ses quatre branches, l'animation, le menu, Bouton et ses phrases.
2. Plus tard : couleur des fleurs, monuments de la variante 3, nouvelles envies de saison.

Ordre conseillé : le modèle dans le vrai jeu d'abord, avec et sans le pack, car c'est la seule vraie inconnue. Puis les dons, puis le reste.

## 11. Essai dans le vrai jeu (31 décembre 2026)
Serveur local et deux vrais clients, avec et sans le pack, âges 1, 4 et 7 (`essai/`). Modèles d'essai, posés par des commandes.

| Question | Résultat |
|---|---|
| Avec et sans le pack | les deux marchent avec les mêmes pièces. Sans le pack : un cerisier en gros cubes, et Bouton est un petit cube de feuilles |
| Distance | l'arbre de 16 blocs se voit à 110 blocs. À 135, il a disparu alors que le terrain se voit encore : la limite est entre les deux |
| Lumière | elle est fixée par le plugin : soleil 15, lampe 7. L'arbre suit le jour et la nuit et reste rose dans le noir. À 2 il est presque noir, à 15 il brille trop |
| Dans le tronc | on voit tout autour, comme s'il n'était pas là : rien ne bouche la vue. Regardé avec une caméra libre, pas en marchant |
| Au-dessus d'un toit | les fleurs passent, aucun bloc ne change |
| Croissance | de 40 à 100 % de la taille en 3 secondes, sans à-coup sur les photos |

**Pas testé :** plusieurs arbres et 20 joueurs, l'animation de Bouton, le clic, tablette et téléphone (Bedrock).

## 12. Le plugin, testé (31 décembre 2026)
Serveur local, robots et un vrai client avec le pack.

| Test | Résultat |
|---|---|
| `tests/arbre.js` : planter, déplacer, branches, esprit, menus, redémarrage | 41 sur 41, puis 6 sur 6 après une coupure brutale |
| `tests/depart.js` : le chef achète une branche et quitte aussitôt | 3 sur 3, la branche est là à son retour |
| `tests/depart.js` : le serveur s'arrête pendant un achat | 2 sur 2, la branche est là au redémarrage |
| Sans NuagineAmeliorations ni NuagineAmbiance | l'arbre et son menu marchent, les branches disent « Bientôt disponible » |
| `tests/offrandes.js` : clics en rafale, deux membres ensemble, objet renommé, confirmation de l'or, pétales, âges 2 et 3 ; dons gardés quand les branches le font passer à l'âge 4 | 25 sur 25 |
| `tests/cadeau.js` : partir au spawn ou se déconnecter pendant l'animation de croissance (défaut trouvé par Qualité 7E, corrigé en 0.3.2) | 15 sur 15, le cadeau arrive toujours |
| `tests/duo.js` : quatre équipes de deux, les deux membres offrent au même instant | 128 dons, aucun perdu |
| Coupure brutale juste après un don de 96 lingots d'or | ni perdu, ni doublé (3 sur 3) |
| De l'âge 6 à l'âge 7 dans le vrai jeu, avec de petits paniers d'essai | titre, animation et cadeau affichés |
| `tests/foule.js` : 20 robots, 20 îles, 20 arbres | 220 pièces ; 60 offrandes pendant la mesure, aucune erreur. 5,3 ms par tick sur 50 (moyenne de 5 s) et 6,0 (10 s) ; sans le plugin : 5,4 et 4,9. Écart trop petit pour cette méthode : voir le coût réel plus bas. 2 Ko/s par joueur contre 0,1 |
| Ambiances de la branche `etape-5` | âge 2 : pluie de cerisier ; 4 : lucioles ; 5 : flocons ; 6 : aube. Chacune débloquée au bon âge et regardée avec l'arbre |
| Marcher à travers le tronc, âge 7 | on passe sans être arrêté ni ralenti. L'écran est brun un court instant en touchant l'écorce, puis on voit au travers |

**Pas testé :** tablette et téléphone (Bedrock), les vraies quantités des derniers âges avec des joueurs, l'augmentation pour une équipe.

**Coût réel, mesuré avec Nuagine 0.6.2 :** 20 joueurs calmes, 20 arbres, 44 secondes. Le code de l'arbre, chronométré : **0,06 ms par tick**. L'envoi de ses pièces par le jeu, vu au profileur : de l'ordre de 0,05 ms, à la limite de ce qui se mesure. Offrandes et menus non compris. Les écarts d'environ 1 ms notés plus haut venaient du banc, pas de l'arbre : dans cet essai, le tick entier était de 14,7 ms avec l'arbre et de 16,5 sans. Ce banc est devenu plus lent que lors de la première charge, même avec l'ancienne version de Nuagine ; cause non trouvée.

**Petit défaut vu :** sous certains angles, quelques lettres d'une bulle disparaissent. Mesuré : tout texte qui a un fond fait pareil, quelle que soit la couleur ; sans fond, jamais. Les noms des personnages du spawn n'ont pas de fond, donc rien ; la bulle de Kitsu en a un. Vu sur un banc sans carte graphique : à revoir sur un vrai ordinateur.

![Les modèles du plugin](apercus/6-modeles.png)

Animation : `apercus/7-croissance.gif`. Les captures du vrai jeu restent hors du dépôt public.

## Reste à confirmer
- **Interface :** le menu.
- **Nuagine 0.6.2 :** l'interface commune des améliorations, version assemblée essayée ici en local, à publier.
