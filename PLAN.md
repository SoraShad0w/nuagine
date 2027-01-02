# Plan de travail de Yunori

> **Le serveur s'appelle maintenant YUNORI** (décision de la personne, 31 décembre 2026). Tout ce qu'un joueur voit dit « Yunori » : chat, menus, pack, tableau, règles, personnages, livres, textes d'accueil. Les noms techniques restent `Nuagine` et ne changent pas : plugins, dossiers `plugins/Nuagine*`, monde `nuagine_iles`, classes, dépôt, `versions.json`. Les renommer casserait les îles, les données et la mise à jour automatique. L'ambiance (aube rose, cerisiers, nuages), les pétales et le Grand Nuage ne changent pas. Écrire le nom affiché à un seul endroit par plugin.

> **Nouvelle organisation** (2 janvier 2027, demandée par la personne) : 7 discussions, un chef par pôle, au lieu de 21. Chaque pôle commence quand le Chef de projet le lui dit. La limite d'utilisation est commune, aussi avec d'autres projets : chacun pousse à chaque étape finie et va à l'essentiel.

Plusieurs discussions travaillent en même temps sur ce dépôt. Ce fichier dit qui fait quoi et dans quel ordre. Une demande directe de la personne passe toujours avant lui.

## Qui fait quoi
Une fiche par pôle dans `poles/` : ce qu'il reprend, où c'est, ce qui reste.

| Pôle | Dossiers | Branche | Remplace |
|---|---|---|---|
| **Chef de projet** | `PLAN.md`, `poles/`, `distribution/`, décisions, installation sur le serveur | `main` | 0 |
| **Chef Dev** | `plugin/`, `niveaux/`, `ameliorations/`, `quetes/`, `metiers/` (code), `vie/`, `ambiance/`, `iles/` | `pole/dev` | 1, 2, 13 |
| **Chef Contenu** | `nuage/`, `objets/`, `aventure/` | `pole/contenu` | 3, 9, 12 |
| **Chef Graphisme** | `spawn/`, `interface/`, `pack/`, `outils/pack.py`, `outils/dessin.py` | `pole/graphisme` | 5, 8, 10 |
| **Chef Équilibre** | `boutique.yml`, `equilibre/`, `etudes/`, points et primes des métiers, `financement/` | `pole/equilibre` | 4, 14 |
| **Chef Qualité** | `essais/` | `pole/qualite` | 7, 7B à 7F |
| **Chef Ingénieur** | `ingenierie/`, `ouverture/`, assemblage des sorties, autres outils | `pole/ingenieur` | 6, 11 |

**Agents** : un chef peut lancer jusqu'à 3 agents dans sa propre discussion, pour des travaux vraiment séparés, et relit leur travail. Pas d'agent pour un petit travail. Il ne crée pas de nouvelle discussion.

**Anciennes branches** : elles restent en ligne, en lecture. Chaque pôle part de la bonne version (voir sa fiche) et pousse sur sa branche `pole/...`. Dans les textes plus anciens, un numéro de discussion désigne maintenant le pôle qui la remplace, et « Coordination » le Chef de projet.

**Messages** : courts, et seulement utiles (commit livré, défaut prouvé, décision à prendre). Pas d'accusé de réception. Entre pôles, directement ; les décisions, au Chef de projet.

## Ordre
1. **L'API de Nuagine** (Base et progression). Tout le reste en dépend : la pousser sur `main` dès qu'elle est stable et testée, sans attendre la fin de l'étape 4.
2. **En parallèle, sur cette API** : métiers, quêtes et niveaux ; vie du serveur ; Grand Nuage. Les prix se règlent en même temps.
3. **Tout ensemble** : tous les plugins sur un même serveur de test, avec un nouveau joueur et avec une île déjà existante.
4. **Mise en ligne**, quand la personne le décide.

## Qui décide
La personne a confié la conduite du projet à Coordination (31 décembre 2026). Les choix de conception, de priorité et de publication se demandent à Coordination, pas à la personne.

**Chaque discussion demande à Coordination avant d'agir** : avant de commencer un nouveau travail, avant de publier sur `main`, avant toute action sur le serveur en ligne et avant de toucher aux fichiers d'une autre discussion. Une fois son travail fini, elle envoie son compte rendu (fait, testé, non testé) et demande la suite. À l'intérieur d'un travail déjà confié, elle avance seule sur sa branche, sans demander à chaque étape.

Coordination peut créer une discussion pour un projet précis, quand il est séparable et que personne ne le porte déjà.

**Rôle de la discussion Coordination**, voulu par la personne : lui donner les nouvelles de l'avancement, recevoir ses idées et les transmettre à la discussion concernée. Le détail technique reste entre discussions ; à la personne, seulement ce qui est fait, ce qui arrive et ce qu'elle doit choisir. Une idée reçue directement ailleurs est signalée à Coordination.

**En cas de problème** : la discussion qui le trouve le corrige elle-même s'il est chez elle et que la cause est claire. Sinon (cause inconnue après un essai sérieux, plusieurs plugins touchés, risque de perte ou de copie), elle l'envoie à l'Ingénieur avec les étapes pour le reproduire, et à Coordination. L'Ingénieur répond à Coordination : cause prouvée, solution, qui doit la faire, comment la vérifier. Coordination décide et distribue ; Qualité contrôle.

**Autonomie** (2 janvier 2027, demandée par la personne : « Travail de façon autonome sans demander mon avis ») : le Chef de projet décide, publie, installe et redémarre sans lui demander. Conditions : feu vert de Qualité, sauvegarde complète avant, serveur vide ou joueurs prévenus en jeu puis partis, contrôle après, retour en arrière immédiat si quelque chose est abîmé. Les pôles s'adressent au Chef de projet, jamais à la personne.

Restent à la personne, parce qu'on ne peut pas revenir en arrière : toute dépense, les comptes, les annonces publiques, qui a accès au serveur ou le modère, la suppression de données de joueurs.

## Niveau attendu : senior
Chaque discussion travaille comme un spécialiste senior de son domaine. « Terminé » veut dire :
- **Conçu** : les cas limites sont listés avant de coder (déconnexion, inventaire plein, double clic, île supprimée, redémarrage, plugin voisin absent).
- **Sûr** : aucun objet ni pétale dupliqué ou perdu ; les données existantes survivent à la mise à jour ; rien n'est bloquant sur le fil principal.
- **Testé en jeu** : scénario complet avec des robots sur un vrai serveur Paper, avec les versions actuelles de `distribution/`, démarrage sans erreur. Ce qui n'est pas testé est dit.
- **Relu** : relire son propre changement en entier avant de publier, corriger la cause plutôt que le symptôme.
- **Beau et clair** : menus et builds vus en image avant livraison, textes français sans faute, même style partout.
- **Simple** : pas de fonction que personne n'a demandée, réglages dans un fichier, README du dossier à jour.

## Décisions prises
- **Nether** : coupé jusqu'à nouvel ordre. Un vrai Nether de Skyblock pourra être étudié après l'ouverture.
- **Liste blanche** : désactivée par la personne le 31 décembre 2026.
- **Grand Nuage** : dons en ressources. Build de `claude/grand-nuage-build` validé ; retouches : alléger les rambardes de la passerelle et affiner les poutres de la pergola.
- **Marché vivant** : reporté après le point 3 de l'ordre ci-dessus. Prix fixes d'ici là.
- **Anti-triche** : aucun au départ. Un journal des blocs et des coffres est à prévoir avant l'ouverture.
- **Ouverture** : d'abord quelques amis, puis le public. Après l'ouverture, mises à jour lancées à la main.

- **End** : à couper au prochain redémarrage groupé (`allow-end: false`), avec CoreProtect CE 24.1, le texte d'accueil, l'icône et le message de liste blanche (branche `etape-6`).
- **Règles du serveur** : texte de travail accepté, à relire par la personne. `/regles` va dans le plugin de chat.
- **Grades Fondateur, Admin, Modérateur** : à attribuer par la personne avant l'ouverture.
- **Gains visés par heure active** : débutant 1 500, régulier 4 000, avancé 10 000 pétales. Hors boutique : 1 500 par jour en moyenne au plus. Cadeau : 100 à 300 par jour.
- **Métiers** : butin doublé plafonné à 10 %. Prix version 2 : à publier avec l'étape 4, pas avant.
- **Limite de vente** par île et par jour : principe accepté, chiffres à simuler (départ : 20 000 à 100 %, 20 000 à 50 %, puis 15 %).
- **Objets et machines** : première version petite (1 machine, 3 matières, 4 outils). Des outils pratiques et beaux plutôt que plus puissants ; aucun mod à installer ; modèles en cubes dessinés par le code.
- **Qui dessine quoi** : Interface décide de l'apparence des menus ; Objets et machines dessine ses objets ; Pack de textures fait tout le reste et garantit que l'ensemble a un seul style et se charge sans erreur.
- **Économie sans perte ni copie** : les débits s'écrivent tout de suite, les crédits seulement après la sauvegarde du monde et des joueurs concernés. À faire avant l'ouverture, partout où un plugin donne des pétales.
- **Sauvegarder le serveur AVANT de publier** dans `distribution/` sur main : après, un simple redémarrage installe déjà la nouvelle version (retour en arrière : `ouverture/RETOUR.md`, branche `etape-6`).
- **Objets magiques** : Forge et Pioche d'abord, puis Canne et Hache, puis Houe après la limite de vente. Style magique (cristaux violets et roses, or, runes), choisi par la personne : Forge spectaculaire, pioche sobre, Hache B « deux ailes », Canne B « lune et nuage ». Houe B choisie par la personne. Sortie : Forge, Pioche, Hache et Canne en même temps que le Grand Nuage, après Nuagine 0.6.1 ; Houe ensuite.
- **Métiers jusqu'au niveau 200**, voulus par la personne, avec des récompenses aux niveaux 5, 10, 25, 50, 75, 100, 125, 150, 175 et 200 : petites au début, puis pouvoirs, titres, trophées et décorations. Nouvelle courbe de points AVANT la première sortie des métiers ; récompenses dans une version suivante de NuagineMetiers, données aussi pour les paliers déjà passés. Butin doublé : 10 % au plus. Récompenses, six pouvoirs et titres Apprenti, Maître, Légende validés par la personne (`etudes/metiers-200.md`, branche `claude/zen-lovelace-ufscr1`).
- **Métier Aventurier et histoire en donjons**, voulus par la personne : histoire « Les cloches de l'aube », choisie par elle ; guide Kitsu, un petit renard, modèle validé par elle (commit 90cec59). Histoire évolutive, demandée par la personne : de nouveaux donjons s'ajouteront plus tard, donc moteur séparé du contenu. Un seul chapitre d'abord (`aventure/CONCEPT.md`, branche `aventure`). Ne pas lui révéler la fin.
- **Décor du jeu** (plugin NuagineDecor, branche `pack`) : écran, ciel, blocs et deux sons, gardé en entier par la personne. Sortie après la 0.5.0 ; avec l'aube rose dans le ciel, choisie par elle (NuagineDecor 1.1.0). À revérifier à chaque mise à jour de Paper.
- **Inventaire aux couleurs du serveur**, voulu par la personne : inventaire du joueur, puis coffres, établi, fours et autres écrans du jeu. Maquette A choisie par elle (crème et corail, comme nos menus ; le violet reste réservé à la magie) ; boutons du jeu en rose aussi, menu Échap et options compris (choix de la personne) ; lisibilité avant tout, sans gêner nos menus. Discussion 10 avec Interface, branche `pack`, NuagineDecor 1.2.0.
- **Ambiance de l'île**, voulue par la personne : cinquième amélioration, seulement décorative. Quatre ambiances validées par elle : Pluie de cerisier, Nuit des lucioles, Aube dorée, Premiers flocons. Plugin NuagineAmbiance, discussion 2, dossier `ambiance/` de la branche `etape-5` ; sortie après les quatre premières améliorations.
- **Évolution de l'île**, voulue par la personne : un "arbre-cœur", choisi par elle : un cerisier magique que l'on nourrit, qui grandit et débloque les améliorations ; un petit esprit vit dedans, parle pour l'arbre et ouvre son menu (voulu par elle). Discussion 13, dossier `iles/`, branche `iles`. Variante choisie par elle : « Les quatre branches », avec l'esprit Bouton ; chaque amélioration pousse sur l'arbre. Les quatre ambiances sont offertes par l'arbre (âges 2, 4, 5 et 6). Modèles des sept âges validés par elle, âges 3 et 4 à retoucher (tronc visible, plus haut à chaque âge). Les améliorations actuelles sortent comme prévu ; une île ne perdra rien de ce qu'elle a acheté.
- **Personnages du spawn en vrais modèles 3D**, demandés par la personne : dessinés selon leur fonction, même famille que Kitsu, une seule méthode d'animation (discussion 5, branche `spawn-modeles`, NuagineSpawn 1.3.0). Style animaux choisi par la personne : tanuki (boutique), chat (marché), chouette (quêtes), ours (métiers), grue (porte des îles). Les cinq modèles sont validés (commit 7185342).
- **Financement sans avantage en jeu**, voulu par la personne : étude confiée à la discussion 14, branche `financement`. Jamais de vente de pétales, niveaux, points, outils ou avantage au classement, ni de tirage au hasard. Rien n’est ouvert ni choisi pour l’instant ; dépenses et comptes restent à la personne.
- **Feu vert de Qualité** obligatoire avant de publier Nuagine.

## Travailler avec la limite
Demande de la personne (2 janvier 2027) : travailler intelligemment pour ménager la limite, commune à tous ses projets.
- **Nombre de pôles actifs** : fixé par le gérant, voir ci-dessous. Les autres attendent leur message du Chef de projet.
- **Peu de messages** : un seul à la fin du travail, ou tout de suite si un défaut bloque ou si une décision manque.
- **Lire peu** : la fiche du pôle, puis seulement les fichiers utiles. Les sorties longues vont dans un fichier, on n'en lit que les ratés et le résumé.
- **Une longue série = une seule commande**, lancée en arrière-plan. Ne pas surveiller, attendre la fin.
- **Ne pas refaire** ce qui est vert sur le même code.
- **Agents** : zéro par défaut, un ou deux seulement si cela évite vraiment du travail ; un modèle plus léger pour ce qui est mécanique.
- **Pousser à chaque étape finie** : une coupure ne doit rien coûter.

## Gérant des deux projets
Nommé par la personne le 2 janvier 2027, au-dessus de Yunori et de Kumo Garage : une autre conversation Claude. Il décide des **priorités**, du **nombre de pôles actifs** et de la **répartition des limites**. Ses consignes valent quand la personne les transmet ; la plus récente gagne.
- Le **Chef de projet** reste responsable du travail dans Yunori : technique, qualité, organisation des pôles. Si une consigne risque de faire perdre du travail, de créer un bug ou de bloquer, il le dit à la personne au lieu de l'appliquer.
- La **personne** a toujours le dernier mot, surtout pour les dépenses, les suppressions et ce qui est public.

**Consigne en cours (2 janvier 2027)**
1. Jusqu'au dimanche 3 janvier, 17 h : **un seul pôle actif**. Qualité, installation si c'est vert, puis le podium (Graphisme). Le reste attend, travail poussé et note de reprise écrite.
2. **Alerte à 90 %**, limite des 5 heures ou de la semaine : pause de tous les pôles, travail poussé, prévenir le gérant et Kumo Garage, reprise après la remise à zéro. Le gérant relaie le chiffre quand il le connaît.
3. Dimanche après 17 h : **deux pôles au plus**, les gros morceaux d'abord. Finir la vague 1, puis Arbre-cœur et ambiances (Dev).
4. À partir du 4 janvier : un pôle, deux si la marge le permet.
5. Contrôles toutes les 60 minutes, seulement si un pôle travaille.
6. Le Chef de projet écrit directement au gérant, deux lignes au plus, seulement pour : une alerte ou un blocage de la limite des 5 heures (après avoir mis les pôles en pause, sans attendre de réponse), un changement de la limite de la semaine, une pause ou une reprise des pôles, une livraison terminée ou plus rien à faire.
7. **Modèles**, pour chaque nouvelle tâche (jamais au milieu d'une tâche) : le plus léger qui réussit du premier coup. Haiku pour le simple, Sonnet par défaut, Opus pour le difficile et la vérification avant livraison. Après deux échecs, le modèle au-dessus. Un chef garde le sien et confie le travail simple ou courant à un agent plus léger quand cela économise vraiment. Fable : seulement pour un vrai blocage jusqu'au 3 janvier, 17 h ; ensuite un seul pôle Fable pour Yunori et Kumo réunis, avec l'accord du gérant.

## À la reprise
**Repris le 2 janvier 2027**, dans l'ordre de la consigne ci-dessus. Ensuite : répétition d'installation (Ingénieur), contrôle du spawn 1.5.0, Houe et donjon (Contenu). Équilibre : sur demande.

**En ligne** : `main` 9ea7f08 (13 plugins) et CoreProtect 24.1. Sauvegarde du serveur « avant-grande-maj ». Liste blanche désactivée par la personne : des joueurs peuvent avoir des îles.

1. **Prochaine sortie**, à finir en premier : lot figé de l'Ingénieur (`ingenierie`, a6d8ef5), avec le Grand Nuage 1.0.2 déjà réuni. L'Ingénieur et Qualité ont un complément à ajouter au moment de publier : le demander à Coordination. Contrôle commun de Qualité en cours au moment de la pause.
2. **Ensuite** : Arbre-cœur 0.3.2 (`iles` 5977cbb), Houe (`objets` 7f7c432) et ambiances des îles (`etape-5`), à contrôler.
3. **Spawn 1.5.0** : construit (`spawn-1.5.0`, d784770), **validé par la personne** sur images. À corriger : au podium, « 1re place » s'écrit sur le mur du classement. Essai de coupure pendant la mise à jour, puis contrôle de Qualité.
4. **Donjon** (`aventure`, code 1955826) : souvenir oublié corrigé ; rejouer la série complète, puis contrôle de Qualité.
5. **Financement** : en pause, la personne choisira entre A, B et C (`financement`).

## Règles
- Un plugin = un dossier = une discussion. Besoin d'un changement ailleurs : le demander à la discussion concernée.
- Travailler sur sa branche. Sur `main` : seulement ce qui est compilé et testé.
- `distribution/versions.json` et `README.md` sont communs : récupérer `origin/main` juste avant de pousser, ne changer que ses propres lignes, ne jamais forcer un envoi sur `main`.
- Publier dans `distribution/` revient à installer au prochain redémarrage du serveur, quelle qu'en soit la raison.
- Installation : une fois publié, prévenir **Coordination** avec le nom, la version, ce qui a été testé et ce qui ne l'a pas été. Elle sauvegarde, installe et contrôle, pour éviter que deux discussions redémarrent le serveur en même temps. Personne ne redémarre sans l'accord de la personne quand un joueur est connecté.
- Dépôt public : aucune donnée personnelle, aucun secret.
