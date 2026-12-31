# Reprise : économie et prix (31 décembre 2026)

## Fait
- NuagineEquilibre 1.0.0 publié et chargé en ligne sans erreur. Testé sur un serveur local ; blocage pas encore essayé en jeu sur le serveur en ligne.
- `etudes/boutique-proposee.yml` : prix version 2 (48 prix de vente baissés, fleur-torche retirée de l'achat). Aucune boucle rentable par les recettes, vérifié par script. Chargé sur un serveur local par Nuagine 0.4.0 puis par etape-4 (6136c9d, Nuagine 0.5.0 et ses 4 plugins), avec NuagineEquilibre : aucune ligne ignorée, aucune vente retirée. Vente par le menu essayée avec un joueur robot sur les deux versions : 413 ✿ attendus et payés ; graines de blé (prix 0) et objet renommé non vendus.
- `etudes/budget-petales.md` : cibles, plafonds et simulation de la limite de vente (`python3 etudes/limite.py`).

- NuagineEquilibre et NuagineAmeliorations ensemble (c'est ce plugin, pas NuagineMetiers, qui accélère les cultures), cultures au niveau 4, trois manches de 8 s à 300 de vitesse : cactus poussés 7 avec NuagineEquilibre contre 34 sans, blé presque identique (1 829 contre 1 928 âges gagnés). L'amélioration n'accélère pas le cactus.

## Décisions de Coordination
- Limite de vente acceptée (`etudes/budget-petales.md`), à coder par la discussion 1.
- Hausse des améliorations refusée : elles restent à 713 500 ✿, donc environ 15 jours pour quatre avancés.

## Reste
- Installer les prix version 2 avec l'étape 4.
- Essayer sur le serveur en ligne : un clic sur un villageois, et une vente.

## Installer les prix version 2 (avec l'étape 4, pas avant)
1. Mettre le contenu de `etudes/boutique-proposee.yml` dans `plugin/src/main/resources/boutique.yml` (nouvelles installations).
2. En ligne, comparer `/plugins/Nuagine/boutique.yml` avec la version du dépôt : s'il a été modifié à la main, reporter ces changements d'abord.
3. Le copier en sauvegarde hors de `/plugins/Nuagine/`, puis le remplacer par la nouvelle version.
4. Lancer `/nuagine recharger`, puis lire les journaux : aucune « ligne ignorée » ni « Vente retirée ».
5. Vérifier en jeu : blé vendu 3, diamant vendu 40, fleur-torche non achetable. En cas de souci, remettre la sauvegarde et recharger.
