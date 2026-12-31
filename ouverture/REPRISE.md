# Reprise de l'étape 6

Travail repris le 31 décembre 2026. Toute action sur `main` ou sur le serveur en ligne passe par Coordination.

## Fait
- État des lieux du serveur. Liste blanche active et Nether coupé (appliqués par Coordination, redémarrage de 08:46).
- Règles, texte de la liste des serveurs, message de liste blanche, icône : validés par Coordination comme versions de travail.
- CoreProtect CE 24.1 choisi et testé en local : vol dans un coffre retrouvé et réparé.
- Accès à l'End testé en local : un bloc de portail y mène, mais il est introuvable en jeu normal. `allow-end: false` le ferme.
- Restauration en local : la sauvegarde automatique du 31/12 à 08:10 démarre sans erreur, mais date d'avant la première île. Une copie prise serveur allumé redonne bien l'île, le coffre et le joueur.
- Parcours d'un nouveau joueur (`tests/parcours.js`, 28 contrôles sur 28), transmis à la discussion « Qualité ».
- Répétition générale en local : toute la liste ci-dessous avec Nuagine 0.5.0, ses 4 plugins et CoreProtect. 8 plugins chargés, aucune erreur, île conservée, tous les menus ouverts.
- Mise à jour 0.4.0 → 0.5.0 puis retour à la 0.4.0 répétés en local : marche à suivre dans `RETOUR.md`.

## À appliquer au prochain redémarrage
Par Coordination. Tous les fichiers sont dans ce dossier. Faire les points 2 à 6 serveur **arrêté** : `whitelist on` et d'autres commandes réécrivent `server.properties` avec les valeurs en mémoire.

| | Action | Contrôle |
|---|---|---|
| 1 | Si un joueur est connecté, demander l'accord de la personne. **Arrêter** le serveur, puis sauvegarde « avant-coreprotect » serveur arrêté | Le serveur est bien arrêté, la sauvegarde est terminée |
| 2 | `bukkit.yml` : `settings.allow-end: false` | Au démarrage, `the_end` n'apparaît plus dans le journal |
| 3 | `coreprotect-config.yml` → `plugins/CoreProtect/config.yml` | Le fichier est en place avant le plugin |
| 4 | `CoreProtect-CE-24.1.jar` → `plugins/` (source et sommes ci-dessous) | La somme est identique. Au démarrage : « CoreProtect Community Edition has been successfully enabled » |
| 5 | Serveur arrêté, juste avant de démarrer : relire la ligne `motd`. Elle a déjà été passée à « Yunori » sur une seule ligne, mais une commande `whitelist` a pu remettre l'ancienne. Dans tous les cas, mettre la version finale : `server.properties` (`motd`) et `spigot.yml` (`messages.whitelist`) : lignes dans `README.md` | Liste des serveurs : « Yunori » et deux lignes de texte. Un compte absent de la liste blanche voit le message en français |
| 6 | `server-icon.png` → racine du serveur | L'icône s'affiche dans la liste des serveurs |
| 7 | Démarrer | Aucune erreur, même nombre d'îles qu'avant, liste blanche toujours active, soldes conservés |
| 8 | Planifier chaque jour à 05:10 la commande console `co purge t:30d` | Après le premier passage : « Purge des données réussie » |

Les points 2 à 7 ont été répétés ensemble en local, avec la 0.5.0. Le point 8 n'a été essayé qu'à la main, pas en tâche planifiée.

Si la 0.5.0 est publiée au même moment : arrêt, sauvegarde, publication, démarrage, dans cet ordre. La 0.5.0 n'arrive qu'au **second** démarrage (voir `RETOUR.md`).

CoreProtect : https://cdn.modrinth.com/data/Lu3KuzdV/versions/3sehX6Sg/CoreProtect-CE-24.1.jar (1 113 283 octets)
- sha256 : `a2acef7c06ef201355cef07d591a6055dfed358ad768faaaaaf4e276865ecc97`
- sha512 : `76aad727528ddb990bbee5069f8ef3fcd018ae0bcdea89b965be2485e828633eb068672e841be64e550c8474f901a24d8c15c7bd44c2bd6c96244e1e58de0c95`

## Sauvegardes automatiques : problème ouvert
Minestrator en annonce une par heure. Le 31/12 à 09:12, soit 62 minutes après celle de 08:10, aucune nouvelle n'était apparue. Aucun réglage trouvé de notre côté. Tant que ce n'est pas réglé, faire des sauvegardes à la main.

## Prochaine étape
1. Question au support de Minestrator (par Coordination). Dès qu'une sauvegarde plus récente existe : la démarrer en local et vérifier que l'île et son coffre reviennent.
2. Quand les étapes 4 et 5 sont publiées : vérification finale avec tous les plugins, puis essai avec quelques amis.

## Pas testé
- Le bouton de restauration de Minestrator et sa durée (ne pas l'essayer sur le serveur en ligne).
- L'effacement de vraies données de plus de 30 jours par CoreProtect.
- Combien de joueurs le serveur supporte.

## Décisions de la personne
Adresse (avec le nouveau nom : `yunori.mine.fun` conseillée, ou `yunori.minesr.com` ; disponibilité non vérifiée), modérateurs, date d'ouverture et annonces, double authentification GitHub.
