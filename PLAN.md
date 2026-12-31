# Plan de travail

Plusieurs discussions travaillent en même temps sur ce dépôt. Ce fichier dit qui fait quoi et dans quel ordre. Une demande directe de la personne passe toujours avant lui.

## Qui fait quoi
| Discussion | Fichiers | Branche |
|---|---|---|
| **Coordination** | `PLAN.md`, installation sur le serveur | `main` |
| **Base et progression** (étape 4) | `plugin/`, `outils/`, puis niveaux, améliorations, métiers, quêtes | `etape-4` |
| **Vie du serveur** (étape 5) | récompense du jour, événements, grades, tableau de score, chat, réglages | `etape-5` |
| **Grand Nuage** | `nuage/` | `claude/confident-lovelace-wiwbn8` |
| **Économie et prix** | `plugin/src/main/resources/boutique.yml` | la sienne |
| **Spawn** | `spawn/` | la sienne |
| **Mise en ligne** (étape 6) | sécurité, sauvegardes, règles, ouverture | `etape-6` |

## Ordre
1. **L'API de Nuagine** (Base et progression). Tout le reste en dépend : la pousser sur `main` dès qu'elle est stable et testée, sans attendre la fin de l'étape 4.
2. **En parallèle, sur cette API** : métiers, quêtes et niveaux ; vie du serveur ; Grand Nuage. Les prix se règlent en même temps.
3. **Tout ensemble** : tous les plugins sur un même serveur de test, avec un nouveau joueur et avec une île déjà existante.
4. **Mise en ligne**, quand la personne le décide.

## Règles
- Un plugin = un dossier = une discussion. Besoin d'un changement ailleurs : le demander à la discussion concernée.
- Travailler sur sa branche. Sur `main` : seulement ce qui est compilé et testé.
- `distribution/versions.json` et `README.md` sont communs : récupérer `origin/main` juste avant de pousser, ne changer que ses propres lignes, ne jamais forcer un envoi sur `main`.
- Publier dans `distribution/` revient à installer au prochain redémarrage du serveur, quelle qu'en soit la raison.
- Installation : une fois publié, prévenir **Coordination** avec le nom, la version, ce qui a été testé et ce qui ne l'a pas été. Elle sauvegarde, installe et contrôle, pour éviter que deux discussions redémarrent le serveur en même temps. Personne ne redémarre sans l'accord de la personne quand un joueur est connecté.
- Dépôt public : aucune donnée personnelle, aucun secret.
