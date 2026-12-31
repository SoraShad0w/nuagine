# Reprise de l'étape 6

En pause depuis le 31 décembre 2026, à la demande de la personne. Ne rien reprendre avant son accord ou celui de Coordination.

## Fait
- État des lieux du serveur. Liste blanche active et Nether coupé (appliqués par Coordination, redémarrage de 08:46).
- Règles, texte de la liste des serveurs, message de liste blanche, icône : validés par Coordination comme versions de travail.
- CoreProtect CE 24.1 choisi et testé en local : vol dans un coffre retrouvé et réparé.
- Accès à l'End testé en local : un bloc de portail y mène, mais il est introuvable en jeu normal. `allow-end: false` le ferme.
- Restauration en local : la sauvegarde automatique du 31/12 à 08:10 démarre sans erreur, mais date d'avant la première île. Une copie prise serveur allumé redonne bien l'île, le coffre et le joueur.
- Parcours d'un nouveau joueur (`tests/parcours.js`, 28 contrôles sur 28), transmis à la discussion « Qualité ».

## À appliquer au prochain redémarrage
Par Coordination. Tous les fichiers sont dans ce dossier. Faire les points 2 à 6 serveur **arrêté** : `whitelist on` et d'autres commandes réécrivent `server.properties` avec les valeurs en mémoire.

| | Action | Contrôle |
|---|---|---|
| 1 | Si un joueur est connecté, demander l'accord de la personne. `save-all flush`, sauvegarde « avant-coreprotect », puis arrêt | La sauvegarde est terminée |
| 2 | `bukkit.yml` : `settings.allow-end: false` | Au démarrage, `the_end` n'apparaît plus dans le journal |
| 3 | `coreprotect-config.yml` → `plugins/CoreProtect/config.yml` | Le fichier est en place avant le plugin |
| 4 | `CoreProtect-CE-24.1.jar` → `plugins/` (source et sommes ci-dessous) | La somme est identique. Au démarrage : « CoreProtect Community Edition has been successfully enabled » |
| 5 | `server.properties` (`motd`) et `spigot.yml` (`messages.whitelist`) : lignes dans `README.md` | Liste des serveurs : deux lignes de texte. Un compte absent de la liste blanche voit le message en français |
| 6 | `server-icon.png` → racine du serveur | L'icône s'affiche dans la liste des serveurs |
| 7 | Démarrer | Aucune erreur, même nombre d'îles qu'avant, liste blanche toujours active, soldes conservés |
| 8 | Planifier chaque jour à 05:10 la commande console `co purge t:30d` | Après le premier passage : « Purge des données réussie » |

Les points 2 à 6 ont démarré ensemble sans erreur en local.

CoreProtect : https://cdn.modrinth.com/data/Lu3KuzdV/versions/3sehX6Sg/CoreProtect-CE-24.1.jar (1 113 283 octets)
- sha256 : `a2acef7c06ef201355cef07d591a6055dfed358ad768faaaaaf4e276865ecc97`
- sha512 : `76aad727528ddb990bbee5069f8ef3fcd018ae0bcdea89b965be2485e828633eb068672e841be64e550c8474f901a24d8c15c7bd44c2bd6c96244e1e58de0c95`

## En cours
**Contrôle des sauvegardes automatiques, annulé par la pause.** Minestrator en annonce une par heure, mais une seule avait été vue, celle de 08:10. D'ici là, faire des sauvegardes à la main.

## Prochaine étape
1. Lister les sauvegardes automatiques. S'il y en a une plus récente que 08:10 : la télécharger, la démarrer en local et vérifier que l'île et son coffre reviennent. Sinon : prévenir Coordination et poser la question au support de Minestrator.
2. Quand les étapes 4 et 5 sont publiées : vérification finale avec tous les plugins, puis essai avec quelques amis.

## Pas testé
- Le bouton de restauration de Minestrator (ne pas l'essayer sur le serveur en ligne).
- L'effacement de vraies données de plus de 30 jours par CoreProtect.
- Combien de joueurs le serveur supporte.

## Décisions de la personne
Adresse (`nuagine.mine.fun` conseillée, ou `nuagine.minesr.com` ; disponibilité non vérifiée), modérateurs, date d'ouverture et annonces, double authentification GitHub.
