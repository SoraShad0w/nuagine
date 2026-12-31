# Nuagine, serveur Skyblock (étape 3 : l'économie)

## Lancer le serveur sur ton PC (Windows)
1. Installe **Java 21** : https://adoptium.net
2. Copie le `.jar` de `distribution` dans `serveur/plugins` (à créer), puis ouvre le dossier `serveur` et double-clique sur `demarrer.bat`. Paper se télécharge tout seul la première fois.
3. Le serveur s'arrête en te demandant d'accepter le contrat de Minecraft : lis https://aka.ms/MinecraftEULA, puis écris `eula=true` dans `eula.txt`.
4. Relance `demarrer.bat`. Dans Minecraft **1.21.11** : Multijoueur, Connexion rapide, `localhost`.
5. Clique **Oui** quand le jeu propose le pack de ressources.
6. Dans la fenêtre noire du serveur, tape `op TonPseudo` pour devenir administrateur.

Pour arrêter proprement : tape `stop` dans la fenêtre du serveur.

## Commandes
| Joueurs | |
|---|---|
| `/menu` ou accroupi + F | Menu principal |
| `/ile` | Rejoindre ou créer son île |
| `/ile aide` | Toutes les commandes d'île |
| `/spawn` | Retour au spawn |
| `/boutique`, `/vendre` | Acheter et vendre à la boutique |
| `/marche`, `/marche vendre [prix]` | Marché entre joueurs (objet en main) |
| `/solde [joueur]`, `/payer [joueur] [montant]` | Pétales |

| Administration | |
|---|---|
| `/nuagine bypass` | Construire partout (spawn compris) |
| `/nuagine tp [chef]` | Aller sur une île |
| `/nuagine supprimer [chef]` | Supprimer une île |
| `/nuagine recharger` | Relire la configuration |
| `/nuagine argent [joueur] donner\|retirer\|definir [montant]` | Changer un solde |
| `/nuagine maj` | Chercher une mise à jour |

## Réglages
`serveur/plugins/Nuagine/config.yml` (créé au premier lancement) : taille des îles, nombre de membres, délais, pack.

`serveur/plugins/Nuagine/boutique.yml` : objets et prix de la boutique, puis `/nuagine recharger`. Un objet qu'on pourrait fabriquer moins cher que son prix de vente est retiré de la vente automatiquement.

## En ligne
Le pack est servi par le plugin sur le port **8163** : ouvre-le en plus de 25565. Si ton hébergeur ne donne qu'un port, dépose `plugins/Nuagine/pack.zip` en ligne et mets son lien dans `pack.lien`.

## Mises à jour automatiques
Dans la configuration de Nuagine, `maj.depot: "compte/depot"` désigne ce dépôt, qui doit être **public**. À chaque démarrage (ou avec `/nuagine maj`), le serveur compare ses plugins à `distribution/versions.json`, télécharge les nouveautés et vérifie leur empreinte SHA-256. Elles s'appliquent au redémarrage suivant.
Le serveur installe ce qui est publié ici : protège l'accès au dépôt.

## Grand spawn
`spawn/spawn.py` génère le build, et le plugin `NuagineSpawn` (`spawn/plugin`) le pose une seule fois au démarrage, à la place du spawn simple.
- `/nuaginespawn poser` : le reposer (efface les changements faits dans la zone). `/nuaginespawn retirer` puis un redémarrage : retrouver le spawn simple.
- Pour modifier le build : voir `spawn/README.md`.

## Équilibre
Le plugin `NuagineEquilibre` (`equilibre/`) bloque les échanges avec les villageois et ralentit le cactus. Réglages : `plugins/NuagineEquilibre/config.yml`.
Compiler : `cd plugin`, puis `./gradlew -p ../equilibre build`. Il ne dépend d'aucun autre plugin.

## Sauvegarde
Serveur arrêté, copie `plugins/Nuagine/donnees.db` **et** le dossier du monde des îles (cherche `nuagine_iles`). Les deux vont ensemble.

## Modifier le projet
- `plugin/` : code Java. Compiler avec `gradlew build`, puis `python3 outils/publier.py plugin/build/libs/Nuagine.jar` pour le publier.
- `outils/pack.py` : dessine tous les menus et recrée le pack (Python 3 + Pillow).
- `maquettes/` : les trois maquettes de départ.
- Police Fredoka sous licence libre OFL (`outils/fonts`).
