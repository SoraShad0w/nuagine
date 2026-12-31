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

## En ligne (31 décembre, 11:00)
Nuagine 0.5.0, NuagineEquilibre 1.0.0, NuagineSpawn 1.3.0, NuagineDecor 1.1.0. Liste blanche active, Nether et End coupés, texte d'accueil sur deux lignes et message de liste blanche en place.

## À appliquer avec la deuxième sortie
Par Coordination. Fichiers dans ce dossier. Points 3 à 5 serveur **arrêté**.

| | Action | Contrôle |
|---|---|---|
| 1 | Si un joueur est connecté, demander l'accord de la personne. **Arrêter** le serveur | Arrêt complet |
| 2 | Sauvegarde « avant-deuxieme-sortie » | Terminée, et rien n'est encore publié |
| 3 | `coreprotect-config.yml` → `plugins/CoreProtect/config.yml` | Le fichier est en place avant le plugin |
| 4 | `CoreProtect-CE-24.1.jar` → `plugins/` (source et sommes ci-dessous) | La somme est identique |
| 5 | `server-icon.png` → racine du serveur | Présent |
| 6 | Publier la deuxième sortie sur `main`, attendre 5 minutes | |
| 7 | Premier démarrage | « CoreProtect Community Edition has been successfully enabled », puis « Redémarre le serveur pour appliquer 5 mise(s) à jour » |
| 8 | Second démarrage | Nuagine 0.6.0 et 4 nouveaux plugins, « Tout est à jour », aucune erreur, mêmes îles et soldes, icône visible, liste blanche active |
| 9 | Planifier chaque jour à 05:10 la commande console `co purge t:30d` | Le lendemain : « Purge des données réussie » |

Répété en local dans cet ordre avec les versions en ligne et `c038d6d` (`etape-4`), sur une île existante : aucune erreur ; île, coffre, pétales et marché intacts ; menus ouverts ; prix version 2 installés. Parcours d'un nouveau joueur avec CoreProtect : 28 contrôles bons avec les versions en ligne. Avec la deuxième sortie, 27 bons ; le 28e (portail du Nether) a échoué à cause du test lui-même (voir ci-dessous) et n'a pas été rejoué corrigé sur cette version.

`tests/parcours.js` attend la dimension `overworld`, alors que NuagineDecor nomme la sienne `nuagine_decor:aube`, et un refus de liste blanche en anglais. Ces deux contrôles échouent donc à tort. À corriger par Qualité, qui a repris ce test.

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
- CoreProtect avec les plugins de l'étape 5.
- Combien de joueurs le serveur supporte.

## Décisions de la personne
Expliquées dans `OUVERTURE.md`. Adresse (avec le nouveau nom : `yunori.mine.fun` conseillée, ou `yunori.minesr.com` ; disponibilité non vérifiée), modérateurs, date d'ouverture et annonces, double authentification GitHub.
