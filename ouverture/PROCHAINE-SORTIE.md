# Installer la prochaine sortie (Forge, Grand Nuage)

Lot : branche `ingenierie`, commit a6d8ef5, à partir de `main` 9ea7f08 (13 plugins) et CoreProtect 24.1. Répété en local le 2 janvier 2027, dans cet ordre. Rien n'a été fait sur le serveur en ligne.

**L'ordre compte : arrêt, sauvegarde, publication, puis deux démarrages.**

## Versions

| Plugin | En ligne | Après |
|---|---|---|
| Nuagine | 0.6.1 | **0.6.2** |
| NuagineAmeliorations | 1.0.0 | **1.1.0** |
| NuagineMetiers | 1.1.0 | **1.1.1** |
| NuagineNiveaux, NuagineQuetes, NuagineCadeau, NuagineReglages | 1.0.0 | **1.0.1** |
| NuagineSpawn | 1.4.0 | **1.4.1** |
| NuagineDecor | 1.2.0 | **1.2.1** |
| NuagineObjets (Forge, Pioche, Hache, Canne) | absent | **1.1.0** |
| NuagineNuage (Grand Nuage) | absent | **1.0.2** |
| NuagineChat, NuagineEvenements | 1.0.1 | inchangés |
| NuagineEquilibre, NuagineTableau | 1.0.0 | inchangés |
| CoreProtect | 24.1 | inchangé |

Soit 11 mises à jour, dont 2 nouveaux plugins. Nuagine et NuagineAmeliorations sortent ensemble. Aucun fichier de réglages à changer à la main : ceux des plugins déjà installés sont identiques dans les deux versions.

## Avant
1. Feu vert de Qualité sur les fichiers exacts à publier.
2. Serveur vide, ou joueurs prévenus puis partis. La liste blanche est désactivée : quelqu'un peut entrer entre les deux démarrages.
3. Noter le nombre d'îles (ligne « N île(s) chargée(s) » du journal), un solde connu et le contenu d'un coffre connu.
4. **Arrêter** le serveur, attendre l'arrêt complet.
5. Contrôler que `plugins/update/` est vide.
6. Sauvegarde complète « avant-forge-nuage », serveur arrêté. Attendre qu'elle soit terminée. Rien n'est encore publié.

## Publier
7. Compiler les 11 plugins (`gradle build` dans chaque dossier), puis, depuis `main` à jour :

   ```
   python3 outils/publier.py plugin/build/libs/Nuagine.jar ameliorations/plugin/build/libs/NuagineAmeliorations.jar metiers/plugin/build/libs/NuagineMetiers.jar niveaux/plugin/build/libs/NuagineNiveaux.jar quetes/plugin/build/libs/NuagineQuetes.jar vie/cadeau/build/libs/NuagineCadeau.jar vie/reglages/build/libs/NuagineReglages.jar spawn/plugin/build/libs/NuagineSpawn.jar pack/plugin/build/libs/NuagineDecor.jar objets/plugin/build/libs/NuagineObjets.jar nuage/plugin/build/libs/NuagineNuage.jar
   ```

   Prendre l'`outils/publier.py` de `pole/ingenieur` : celui de `main` refuse NuagineDecor. Contrôler que `versions.json` liste 15 plugins, avec les versions du tableau. Publier les fichiers mêmes que Qualité a contrôlés, sans les recompiler après son feu vert.
8. Envoyer sur `main` en une seule fois. Attendre au moins 5 minutes (cache de GitHub).

## Premier démarrage
9. Les anciennes versions tournent encore : c'est normal. Attendu au journal : « … est prêt. » pour chacun des 11 plugins, puis « Redémarre le serveur pour appliquer 11 mises à jour. » Si le nombre est différent, ne pas redémarrer : attendre, puis `/nuagine maj`.
   Dans `plugins/update/` : 9 fichiers. `NuagineObjets.jar` et `NuagineNuage.jar` sont déjà dans `plugins/` ; ils se chargent au démarrage suivant.

## Second démarrage
10. Attendu au journal, dans cet ordre :

| Ligne | Remarque |
|---|---|
| « Initialized 16 plugins » | 15 à nous et CoreProtect ; NuagineDecor est listé à part, sous « Paper plugins (1) » |
| « N île(s) chargée(s). » | Même nombre qu'avant |
| « Aube rose active dans nuagine_iles » | NuagineDecor |
| « CoreProtect Community Edition est maintenant activé ! » et « Utilisant SQLite » | En français avec nos réglages |
| « Pack de ressources servi sur le port 8163 (4058 Ko) » | Plus lourd qu'avant : Forge et Nuage dedans |
| « Tout est à jour. » | |
| « Construction du grand spawn... » puis « Grand spawn posé : 235 blocs » | Une seule fois. Le nombre peut changer un peu |
| « Nuage au moment 0 : 27305 blocs changés. » | Environ 5 secondes après le démarrage, une seule fois. Attendre cette ligne avant de laisser entrer quelqu'un |

`plugins/update/` est vide. Une seule alerte possible, sans gravité : « A manual (plugin-induced) save has been detected ». Aucun `ERROR`, aucun `Exception`.

## Contrôles en jeu

| Sujet | Attendu |
|---|---|
| Données | Solde, coffre, blocs, améliorations, métiers, quêtes et annonces du marché comme avant |
| Menus | `/menu`, `/ile niveau`, `/ile ameliorer`, `/metiers`, `/quetes`, `/classement`, `/boutique`, `/marche`, `/cadeau`, `/reglages`, `/regles`, `/objets`, `/nuage` s'ouvrent |
| **Forge** | `/objets donner <joueur> eclat 5` et 1 500 pétales : achat dans `/objets`, 1 500 pétales retirés, Forge posée sur une île, son modèle visible, clic dessus : le menu s'ouvre |
| **Passerelle** | Depuis le spawn, aller à pied au belvédère (0, 101, 41) : la barrière est ouverte. Traverser jusqu'au nuage (0, 101, 74), puis au cœur, sans trou ni blocage |
| **Nuage** | Le texte au-dessus du cœur se lit à l'arrivée ; clic sur le cœur : menu « Vœu 1 : Le jardin » ; `/nuage aller` y emmène ; bouton « Grand Nuage » dans `/menu` |
| **Don** | Donner quelques blés : ligne « Don de … » au journal, puis, 12 secondes plus tard, les points dans `plugins/NuagineNuage/nuage.json` |
| Pack | Dans le vrai jeu : Forge, outils et fonds des menus visibles, aucun carré violet et noir |
| CoreProtect | `/co inspect` sur un bloc posé puis cassé : le pseudo apparaît |

Un don de contrôle compte pour de bon : garder le menu sans donner, ou accepter ces quelques points. Ne pas lancer `/nuage admin zero` une fois que des joueurs ont donné.

## Retour en arrière
Pour une erreur, une perte ou un plugin absent. Ce qui a été fait depuis la sauvegarde est perdu.

1. Annuler la publication sur `main` : `versions.json` redonne les 13 plugins de 9ea7f08. Attendre au moins 5 minutes. Sans cela, le serveur retélécharge la nouvelle sortie.
2. Arrêter le serveur, puis faire une sauvegarde « avant-retour ».
3. Restaurer **tout le serveur** depuis « avant-forge-nuage ». Jamais seulement le monde ou les plugins : la passerelle et le nuage sont des blocs du monde, et les anciens plugins ne les enlèvent pas.
4. Contrôler avant de démarrer : `plugins/update/` vide ou absent, et ni `NuagineObjets.jar` ni `NuagineNuage.jar` dans `plugins/`. Sinon, les supprimer : essayé, ils marchent aussi avec Nuagine 0.6.1, reconstruisent le nuage sans aucune erreur, et le journal dit quand même « Tout est à jour. ».
5. Démarrer. Attendu : 14 plugins, Nuagine 0.6.1, « Tout est à jour. », îles et soldes de la sauvegarde, barrière du belvédère refermée, pas de nuage.

CoreProtect et l'icône sont en ligne depuis la sortie d'avant : cette sauvegarde doit les contenir. Minestrator prévient que l'historique de CoreProtect peut manquer.

## Répétition du 2 janvier 2027
Paper 1.21.11 build 133, plugins exacts de `distribution/` de `main`, puis les 11 fichiers compilés depuis a6d8ef5 et publiés avec l'outil corrigé dans une copie locale.

| Étape | Résultat |
|---|---|
| Départ | Île avec coffre, 18 000 pétales, zone améliorée au niveau 1, métier commencé, annonce au marché |
| Premier démarrage | 11 mises à jour annoncées, 0.6.1 encore active, pétales et coffre intacts |
| Second démarrage | 16 plugins, aucune erreur, tout intact ; Forge achetée et posée sur l'ancienne île ; passerelle traversée à pied ; don enregistré |
| Troisième démarrage | Forge, don et soldes gardés ; rien n'est reconstruit ; l'annonce d'avant la mise à jour est achetée par un autre joueur |
| Monde | 30 200 blocs du nuage et de la passerelle justes sur 30 200 |
| Retour arrière | Anciennes versions, île, coffre, pétales et annonce de la sauvegarde ; ni Forge, ni nuage |

Non essayé ici : les outils et la restauration de Minestrator, le cache de GitHub, le vrai jeu avec le pack (contrôle de Qualité), le complément ajouté au moment de publier, et un grand nombre de joueurs.
