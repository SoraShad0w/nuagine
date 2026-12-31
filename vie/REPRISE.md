# Reprise de l'étape 5

En pause depuis le 31 décembre 2026, à la demande de la personne. Ne reprendre qu'à sa demande ou à celle de Coordination. Rien n'est publié ni installé.

## Fait
- Les cinq plugins sont écrits, `/regles` compris (texte dans `chat/src/main/resources/regles.yml`).
- Montants du cadeau ajustés aux limites de l'économie : 50 à 100 pétales par jour, 250 le septième.
- Robots de test écrits dans `tests/`.

## Testé et non testé
- **Avant le passage à l'API** (Paper 1.21.11, Nuagine 0.4.0) : chat et grades 38 contrôles, tableau 10. **À refaire** : le code a changé depuis.
- Calendrier des événements : vérifié seul, sans serveur.
- **Jamais testés en jeu** : cadeau, événements, réglages, `/regles`. Leurs robots n'ont jamais tourné non plus.
- Le code compile avec `javac` contre une copie de travail de l'API relevée dans la discussion de l'étape 4, pas contre une version poussée. Avec Gradle, il ne compile pas encore : la dépendance vers Nuagine manque dans les cinq `build.gradle.kts`.

## Prochaines étapes
1. Attendre `fr.nuagine.api` sur `etape-4` ou `main`, puis comparer avec ce qu'on utilise : `Api`, `Donnees`, `Page`, `Fond`, `Bouton`, `ActionEvent`, `RechargerEvent`, `Textes`, `IleInfo`.
2. Ajouter Nuagine en `compileOnly` dans les cinq `build.gradle.kts`, compiler.
3. Dessiner les fonds de menu avec l'outil de l'étape 4 (`fonds.py`), un `pack.zip` par plugin :
   - `cadeau:cadeau` : zone de 7 cases en (1,1), bouton vert « Ouvrir le cadeau » en (2,3) sur 5 cases, retour, fermer, solde.
   - `reglages:reglages` : 5 lignes comme le menu « Droits », dans l'ordre de `NuagineReglages.LIGNES`, retour, fermer.
4. Vérifier que l'étape 4 fournit la valeur `RANG` (demandée). Sinon le tableau n'affiche pas la place.
5. Lancer les robots avec tous les plugins de `distribution/` : `BANC=<dossier contenant bot/ et srv/> node tests/chat.js`, puis `tableau`, `cadeau`, `reglages`, `evenements`. Le serveur lit ses commandes dans le tube `srv/in` et écrit dans `srv/log.txt` ; port 25570, `online-mode=false`.
6. Regarder les menus, le tableau et le livre des règles en image (chaque page doit tenir).
7. Tout relire, puis envoyer testé / non testé à Coordination, qui autorise la publication.
