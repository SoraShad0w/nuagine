# Mise en ligne de Yunori (étape 6)

Le serveur s'appelle **Yunori** pour les joueurs. `Nuagine` reste le nom technique des plugins, dossiers et commandes.

Rien de ce dossier n'est installé tout seul : ce sont les textes, réglages et essais à appliquer avant l'ouverture.

Feuille d'ouverture, étape par étape : `OUVERTURE.md`. État du travail et liste à appliquer au prochain redémarrage : `REPRISE.md`.

## Règles (brouillon à valider)
1. **Sois sympa.** Pas d'insultes, de harcèlement, de propos haineux ou sexuels.
2. **Joue sans triche.** Pas de mod ou de programme qui joue à ta place, qui fait voler ou qui montre ce qui est caché.
3. **Respecte les îles des autres.** Pas de vol ni de destruction, même quand on t'a invité dans l'équipe.
4. **Signale les bugs.** Si tu trouves un moyen de dupliquer des objets ou des pétales, préviens-nous sans l'utiliser.
5. **Pas de publicité ni de spam.** Ne partage jamais d'informations personnelles, les tiennes ou celles des autres.

Pour la modération, le chat, les connexions et ce qui est posé, cassé ou pris dans les coffres sont enregistrés pendant 30 jours, puis effacés.

Invite seulement des gens de confiance : un membre de ton équipe peut tout ouvrir et tout casser chez toi.

Sanctions : un avertissement, puis muet, puis exclusion. Exclusion directe pour la triche ou le harcèlement.

## Textes
Liste des serveurs, dans `server.properties` :
```
motd=\u00a7dYunori \u00a7f- Skyblock d\u00e9tente\n\u00a7eCr\u00e9e ton \u00eele dans les nuages
```
Joueur absent de la liste blanche, dans `spigot.yml` (`messages.whitelist`) :
```
Yunori prépare son ouverture. Reviens bientôt !
```
`server-icon.png` (64 × 64) va à la racine du serveur. Pour la redessiner : `python3 ouverture/icone.py`.

## Journal des blocs et des coffres
**CoreProtect CE 24.1** (Modrinth, version `3sehX6Sg`), testé sur Paper 1.21.11 build 133 avec Nuagine 0.4.0, NuagineSpawn 1.0.0 et NuagineEquilibre 1.0.0. La 25.0 change de base de données et est toute récente : à revoir plus tard.

Réglages : copier `coreprotect-config.yml` vers `plugins/CoreProtect/config.yml` avant le premier démarrage. Il est en français, coupe ce qui est trop bavard sur un Skyblock (eau, lave, pousses, feuilles, objets jetés, entonnoirs) et n'enregistre pas les commandes. Il garde le chat et les connexions, pour la modération.

Limite : un vol fait avec un entonnoir n'est pas enregistré.

| Besoin | Commande (opérateur) |
|---|---|
| Voir qui a touché un bloc ou un coffre | `/co inspect`, puis cliquer dessus |
| Ce qu'un joueur a pris dans les coffres | `/co lookup u:Pseudo a:container t:1d` |
| Remettre ce qu'il a pris | `/co rollback u:Pseudo a:container t:1d r:#nuagine_iles` |
| Effacer le journal de plus de 30 jours | `/co purge t:30d` |

La version gratuite n'efface rien toute seule : planifier `co purge t:30d` chaque jour chez l'hébergeur, sinon la promesse des 30 jours n'est pas tenue.

« Base de données occupée » : attendre quelques secondes et recommencer. Une réparation remet les objets dans le coffre sans les reprendre au voleur : les lui retirer d'abord.

## Droits du grade Modérateur
Dans `plugins/NuagineChat/config.yml`, ligne `moderateur` :
```
permissions: [nuagine.chat.moderer, minecraft.command.kick, minecraft.command.ban, minecraft.command.pardon, coreprotect.inspect, coreprotect.lookup]
```
Essayé en local avec un joueur simulé non opérateur :
- **Peut** : `/muet`, `/parole`, `/kick`, `/ban`, `/pardon`, `/co lookup`, `/co inspect` (même sur un coffre d'une île qu'il visite). Droits gardés après une reconnexion, perdus dès que le grade est retiré.
- **Ne peut pas** : réparer, restaurer ou purger avec CoreProtect, se rendre opérateur, changer de mode de jeu, se donner des objets ou des pétales, donner un grade, toucher à la liste blanche, bannir une adresse IP, arrêter le serveur.

Limite : `/ban` marche aussi contre un opérateur, donc contre la personne. Pour la débannir : `pardon <pseudo>` dans la console de l'hébergeur. Ne donner ce grade qu'à des gens de confiance.

## Restaurer une sauvegarde
Toujours restaurer **tout le serveur**, jamais seulement le monde ou seulement `plugins/Nuagine` : les îles et leurs données vont ensemble.

Une sauvegarde prise serveur allumé peut avoir jusqu'à 5 minutes de retard sur les blocs, alors que les pétales sont à jour. Avant une mise à jour : arrêter le serveur, puis sauvegarder.

Au démarrage suivant, un serveur restauré prépare aussi les mises à jour publiées dans `distribution/`. Pour revenir à une ancienne version de Nuagine, suivre `RETOUR.md`.

## Parcours d'un nouveau joueur
Sur un Paper **local** en `online-mode=false`, console reliée à un tube `in` et journal dans `srv.log` :
```
npm i mineflayer
node ouverture/tests/parcours.js <dossier du serveur> <port>
```
28 contrôles : arrivée, pack accepté et refusé, commandes interdites, création de l'île par les menus, protection contre un visiteur, portail du Nether, vol dans un coffre et réparation, reconnexion, liste blanche.
