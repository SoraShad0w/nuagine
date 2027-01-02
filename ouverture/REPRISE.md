# Reprise de l'étape 6

**Prochaine sortie (Forge, Grand Nuage) : suivre `PROCHAINE-SORTIE.md`.** La liste ci-dessous est celle de la grande mise à jour, déjà installée ; elle reste comme trace.

Pause levée le 31 décembre 2026. Aucun travail en cours ; la suite est la vérification après l'installation de la grande mise à jour. Toute action sur `main` ou sur le serveur en ligne passe par Coordination.

## Fait
- État des lieux du serveur. Liste blanche active et Nether coupé (appliqués par Coordination, redémarrage de 08:46).
- Règles, texte de la liste des serveurs, message de liste blanche, icône : validés par Coordination comme versions de travail.
- CoreProtect CE 24.1 choisi et testé en local : vol dans un coffre retrouvé et réparé.
- Accès à l'End testé en local : un bloc de portail y mène, mais il est introuvable en jeu normal. `allow-end: false` le ferme.
- Restauration en local : la sauvegarde automatique du 31/12 à 08:10 démarre sans erreur, mais date d'avant la première île. Une copie prise serveur allumé redonne bien l'île, le coffre et le joueur.
- Parcours d'un nouveau joueur (`tests/parcours.js`, 28 contrôles sur 28), transmis à la discussion « Qualité ».
- Répétition générale en local : toute la liste ci-dessous avec Nuagine 0.5.0, ses 4 plugins et CoreProtect. 8 plugins chargés, aucune erreur, île conservée, tous les menus ouverts.
- Mise à jour 0.4.0 → 0.5.0 puis retour à la 0.4.0 répétés en local : marche à suivre dans `RETOUR.md`.

## En ligne (31 décembre, 11:30)
Nuagine 0.5.0, NuagineEquilibre 1.0.0, NuagineSpawn 1.3.0, NuagineDecor 1.1.0 et la Vie du serveur 1.0.0 (Cadeau, Chat, Evenements, Reglages, Tableau). Liste blanche active, Nether et End coupés, texte d'accueil sur deux lignes et message de liste blanche en place.

## À appliquer avec la grande mise à jour
Liste de Coordination, à suivre dans l'ordre. Fichiers dans ce dossier.

**Versions du lot**

| Plugin | En ligne le 31/12 | Après | Source |
|---|---|---|---|
| Nuagine | 0.5.0 | **0.6.1** | `etape-4`, 7be615c |
| NuagineNiveaux, NuagineAmeliorations, NuagineQuetes | absents | **1.0.0** | 7be615c |
| NuagineMetiers | absent | **1.1.0** | 7be615c |
| NuagineSpawn | 1.3.0 | **1.4.0** | `spawn-legendes`, 8ea8888 |
| NuagineDecor | 1.1.0 | **1.2.0** | `pack`, 9c7b92a |
| NuagineChat, NuagineEvenements | 1.0.0 | **1.0.1** | `etape-5`, 2fa8479 |
| CoreProtect | absent | **24.1** | Modrinth |
| Equilibre, Cadeau, Reglages, Tableau | 1.0.0 | inchangés | |

**Avant**
1. Feu vert de Qualité sur les versions exactes à publier. Accord de la personne si un joueur est connecté.
2. **Arrêter** le serveur, attendre l'arrêt complet.
3. Sauvegarde manuelle « avant-grande-maj », serveur arrêté. Attendre qu'elle soit terminée. Rien n'est encore publié à ce moment.
4. Contrôler que `plugins/update/` est vide.

**Serveur arrêté**

5. Écrire `plugins/CoreProtect/config.yml` avec le contenu de `coreprotect-config.yml`. **Avant le plugin** : sinon CoreProtect crée ses propres réglages.
6. Installer CoreProtect 24.1 (Modrinth, `coreprotect`, version `3sehX6Sg`). Contrôler : un seul fichier CoreProtect dans `plugins/`, 1 113 283 octets.
7. Déposer `server-icon.png` à la racine du serveur (64 × 64, 4 444 octets). C'est une image : l'outil d'écriture de Minestrator n'accepte que du texte. À déposer depuis le gestionnaire de fichiers du site, par la personne. Pas bloquant : peut se faire plus tard, visible au redémarrage suivant.

**Publier et démarrer**

8. Publier sur `main`, en une seule fois, le dossier `distribution/` préparé dans la branche `publication-060` (9ea7f08) : 13 plugins, dont 9 nouveaux ou mis à jour. Attendre au moins 5 minutes. (`outils/publier.py` de `main` refuse NuagineDecor, qui a un `paper-plugin.yml` ; ce lot est déjà complet, l'outil reste à corriger pour la suite.)
9. **Premier démarrage.** Attendu dans le journal : « CoreProtect Community Edition has been successfully enabled », « Using SQLite », puis « Redémarre le serveur pour appliquer N mise(s) à jour », avec N = 9. Les anciennes versions tournent encore : c'est normal, ne laisser entrer personne.
10. **Second démarrage.** Attendu : les versions du tableau, 14 plugins en comptant CoreProtect, « Tout est à jour », et pour les fichiers jamais modifiés à la main : `boutique.yml` « nouveaux prix installés », `config.yml` et `regles.yml` du chat « nouvelle version installée ».

**Contrôles après**

| Contrôle | Attendu |
|---|---|
| Journal | Aucun `ERROR` ni `Exception` |
| Liste des plugins | Chaque plugin une seule fois, avec la version publiée |
| Données | Même nombre d'îles qu'avant, un solde connu inchangé, le coffre d'une île connue intact |
| `plugins/CoreProtect/config.yml` | Commence toujours par nos réglages : `language: fr` |
| CoreProtect, en jeu (opérateur) | Poser puis casser un bloc, attendre 5 secondes, `/co inspect`, clic à cet endroit : le pseudo apparaît |
| Menus | `/menu`, `/ile ameliorer`, `/metiers`, `/quetes`, `/classement`, `/regles` (page des 30 jours) s'ouvrent |
| Modérateur | `/grade donner` à un joueur de test, puis : `/co lookup` accepté, `/co rollback` refusé |
| Liste des serveurs | « Yunori », deux lignes, icône si elle est déposée |
| `server.properties` | `white-list=true` et `online-mode=true` |

**Purge quotidienne**

11. Taper une fois `co purge t:30d` dans la console. Attendu : « Purge des données réussie ».
12. Créer la tâche planifiée « Purge du journal (30 jours) » : chaque jour à 05:10, commande `co purge t:30d` sans `/`, seulement si le serveur est en ligne. Le fuseau horaire de Minestrator n'est pas vérifié ; quelques heures d'écart ne changent rien.
13. Le lendemain : chercher « Purge des données réussie » dans le journal. Sans cette tâche, la promesse des 30 jours faite dans `/regles` n'est pas tenue.

**En cas de problème** : `RETOUR.md`, avec la sauvegarde « avant-grande-maj ». Annuler d'abord la publication sur `main`. CoreProtect et l'icône ne sont pas dans cette sauvegarde : les remettre ensuite (points 5 à 7).

Répété en local dans cet ordre le 31/12, avec les fichiers exacts de `publication-060` (9ea7f08, 13 sommes sha256 justes) et à partir des plugins en ligne : 9 mises à jour annoncées au premier démarrage, actives au second ; 14 plugins, aucune erreur ; île, coffre, pétales et marché intacts ; menus ouverts ; prix et réglages du chat remplacés ; icône servie ; parcours d'un nouveau joueur 28 sur 28 ; purge à la main réussie. Retour en arrière essayé aussi : anciennes versions, île, coffre et pétales de la sauvegarde retrouvés.

Le journal peut montrer une fois « A manual (plugin-induced) save has been detected » : c'est un simple avertissement, vu dans l'essai.

Non essayés : l'installation par les outils de Minestrator et la tâche planifiée. Si une version du tableau change, refaire cette répétition.

`tests/parcours.js` est à jour : position du joueur demandée au serveur (la dimension s'appelle `nuagine_decor:aube` avec NuagineDecor), refus de liste blanche accepté en français ou en anglais.

CoreProtect : https://cdn.modrinth.com/data/Lu3KuzdV/versions/3sehX6Sg/CoreProtect-CE-24.1.jar (1 113 283 octets)
- sha256 : `a2acef7c06ef201355cef07d591a6055dfed358ad768faaaaaf4e276865ecc97`
- sha512 : `76aad727528ddb990bbee5069f8ef3fcd018ae0bcdea89b965be2485e828633eb068672e841be64e550c8474f901a24d8c15c7bd44c2bd6c96244e1e58de0c95`

## Sauvegardes automatiques
Elles fonctionnent : 08:10, 09:11 et 10:10 le 31/12. L'alerte de 09:12 était une erreur : une nouvelle sauvegarde n'apparaît pas tout de suite dans la liste.

## Prochaine étape
Suivre `OUVERTURE.md`. Pour cette discussion : vérification finale quand la deuxième sortie et l'étape 5 sont publiées, puis démarrer en local une sauvegarde automatique récente.

## Pas testé
- Le bouton de restauration de Minestrator et sa durée (ne pas l'essayer sur le serveur en ligne).
- La purge en tâche planifiée chez Minestrator. À la main, en local, elle efface bien les lignes de plus de 30 jours (dates vieillies exprès) et garde les récentes.
- Combien de joueurs le serveur supporte.

## Décisions de la personne
Expliquées dans `OUVERTURE.md`. Adresse (avec le nouveau nom : `yunori.mine.fun` conseillée, ou `yunori.minesr.com` ; disponibilité non vérifiée), modérateurs, date d'ouverture et annonces, double authentification GitHub.
