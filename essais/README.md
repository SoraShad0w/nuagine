# Banc d'essai

Vérifie que tous les plugins de Nuagine marchent **ensemble**, du point de vue d'un joueur : un vrai serveur Paper local, de vrais échanges réseau, des robots sans droits d'administrateur.

```
essais/lancer.sh                                   # tous les scénarios, avec les jars de distribution/versions.json
essais/lancer.sh nouveau pack                      # seulement ceux-là
essais/lancer.sh --branche plugin=etape-4          # compile le dossier plugin/ de cette branche et le teste à la place du jar publié
essais/lancer.sh --jar Nuagine=chemin/Nuagine.jar  # un jar précis
node essais/assembler.js ingenierie --sans ambiance   # compile tous les plugins d'une branche dans essais/.travail/lots/<commit>
essais/lancer.sh --distribution essais/.travail/lots/<commit>   # et teste ce dossier
essais/lancer.sh --aide                            # la liste des scénarios
```
Il faut Java 21, Node 22.5 ou plus, curl, unzip et environ 6 Go de mémoire libre (`--ensemble 1` : 2 Go). Le premier lancement télécharge Paper 1.21.11 build 133 et vérifie sa somme de contrôle. Lancer ces essais suppose d'accepter https://aka.ms/MinecraftEULA.

Sortie : une ligne par contrôle, un résumé, code 1 au moindre raté. Une erreur dans la console du serveur est un raté. Tout reste dans `essais/.travail/` (hors git) : `journal-*.txt` pour suivre en direct, `serveurs/*/console.txt` pour les consoles. Un seul lancement à la fois, sauf avec un autre `PORT` et d'autres scénarios.

## Ajouter un scénario
Un fichier dans `scenarios/`, qui exporte `titre`, `besoin` (plugins indispensables, sinon il est sauté) et `jouer(e)` :
- `e.serveur()` : un serveur neuf ; `redemarrer()`, `tuer()` (coupure brutale), `soldeBase(nom)`, `ile(chef)`, `offres()` lisent la base.
- `e.robot(serveur, nom, { pack })` : un joueur ; `ouvrir('/menu')`, `cliquer('Boutique')` par le **nom** du bouton, `compte('diamond')`, `couper()`.
- `e.T('ce qui doit être vrai', condition, obtenu)`.

## Ce que le banc ne voit pas
- L'aspect des menus et du pack dans un vrai client.
- L'authentification Mojang : les serveurs de test sont en `online-mode=false`, sans liste blanche.
- Les réglages propres au serveur en ligne : seul `serveur/server.properties` est repris.

Une faille exploitable non corrigée ne s'écrit pas dans ce dépôt public : elle s'annonce par message.
