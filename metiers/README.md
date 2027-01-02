# Métiers (NuagineMetiers)

Sept métiers, 200 niveaux, dix paliers de récompenses. Règles et chiffres : `etudes/metiers-200.md` et `etudes/pouvoirs-metiers.md`.

| Fichier | Rôle |
|---|---|
| `Metier`, `NuagineMetiers` | Courbe, points, primes, butin doublé, frein (`config.yml`) |
| `Palier` | Ce que chaque métier donne à chaque palier, et ses textes |
| `Recompenses` | Lots, titres, annonces, légendes |
| `Pouvoirs` | Pouvoirs des niveaux 25 et 100 |
| `Trophees` | Trophées et décors à poser |
| `Lies` | Garde des objets liés, de tous les plugins : ils restent à leur propriétaire |
| `Effets` | Effets visuels du niveau 125 |
| `MenuMetiers`, `MenuPaliers` | Les menus ; dessins dans `fonds.py` et `chemin.py` |
| `pack/`, `objets.py` | Modèles (faits par le pôle Pack) et objets montrés à qui n'a pas le pack |

- **Titres et pouvoirs se déduisent du niveau** : rien à enregistrer, donc rien à perdre. Les paliers déjà passés comptent.
- **Le lot du niveau 5** est noté dans le joueur, donc dans le même fichier que son inventaire.
- **Trophées et décors** : sans valeur, repris à volonté dans le menu. Chaque reprise, pose ou ramassage change un numéro, écrit tout de suite ; l’ancien exemplaire s’efface, même après une coupure (`ramasser.js`).
- **Le vrai objet est une boussole de récupération**, déguisée avec `item_model` : le jeu ne s'en sert nulle part. Garder ce choix pour tout nouvel objet lié.
- **Réglages d'un joueur** : clés avec « : » à côté de ses points (`MINEUR:coupe`...).

## Pour les autres plugins
- `api.valeur(joueur, "TITRES_METIERS")` : un bit par titre, 3 × rang du métier + 0 (Apprenti), 1 (Maître), 2 (Légende).
- `plugins/NuagineMetiers/legendes.yml` : joueur, uuid, métier, titre et date de chaque Légende, pour le mur du spawn. À lire seulement.
- `api.action(joueur, "AVENTURE", n)` : n points d'Aventurier, écrits tout de suite. Sa carte apparaît quand le plugin NuagineAventure est là.
- Objet lié : clé `nuagine:lie` (octet 1) sur l'objet, commune à tous les plugins. À refuser partout où un objet change de main.

## Essais
`outils/tests/installer.sh dossier`, puis `metiers/essais/essai.sh dossier paliers.js,hauts.js 1`. Après : `essai.sh dossier hauts.js 2 NOM` (redémarrage) `coupure.js` (coupure brutale), `lies.js blocs0` à `blocs3` puis `lies.js reste` (objets liés : tous les blocs, toutes les créatures, les menus).
