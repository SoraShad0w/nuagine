# Aventure : où reprendre

## Pause du 31 décembre 2026, demandée par la personne
Ne rien reprendre avant le message « Reprise » de Coordination.
- **Fait :** chapitre 1 complet, code du plugin au commit af5bdb1. Dernière correction : un souvenir posé ou retiré juste avant une coupure n'existe plus en double (`ramasser.js`).
- **En cours, chez Qualité (7D) :** contrôle de af5bdb1. Déjà bons sur fac515d, la version d'avant : groupe, file, erreurs provoquées, souvenirs. Restaient un contrôle en solo à rejouer et la charge à 20.
- **Reste chez nous :** corriger ce que 7D trouverait ; rejouer toute la série des robots, chapitre 2 d'essai compris, avec le commit final de Nuagine (discussion 1, branche `sauvegarde`, dernier essayé : df84741). Depuis la dernière série complète (dde5e4d), seul `Souvenirs.java` a changé ; `objets.js` et `ramasser.js` ont été rejoués.

## État détaillé
**Feu vert pour le chapitre 1 seulement.** Histoire A choisie par la personne ; Kitsu à nous et dix paliers retenus par Coordination, encore modifiables.

1. **Kitsu : fait.** 9 pièces, 4 animations, vu en vrai client en poses fixes. Le mouvement n'est pas encore vu en jeu (il faut le plugin). Montré à Coordination.
2. **Salles : faites.** Chapitre entier vu en vrai client (`outils/banc.sh`, 10 vues) et contrôlé à pied (`outils/verifier.py`). Repères pour le plugin : `plugin/src/main/resources/chapitres/racines/reperes.json`.
3. **Plugin : première version jouable, 0.1.0.** Seul, à quatre, file d'attente, déconnexion, plantage : essayés par des robots sur un serveur local. Vu en vrai client : Kitsu au spawn, menu, entrée, brumes, Veilleur.
4. **Histoire évolutive : faite.** Le moteur est séparé des chapitres ; un faux chapitre 2, sans code, sert d'essai. Animations de Kitsu jouées par le lecteur commun du pôle Spawn.
5. **Charge : mesurée** (20 robots, 2 cœurs, tas de 3 Go, 100 s par mesure) : 95 % des ticks sous 22 ms dans la pire tranche avec 0, 2 ou 3 groupes. L'Ingénieur est d'accord : 2 copies à la sortie, 3 après une semaine réelle sans souci. Un gel de 11 s vu pendant la création de 20 îles à la fois vient de Nuagine, pas du donjon ; signalé.
6. **Souvenirs et clochette à poser, cloche à l'aube, dalle à deux : faits.** Titre du passage secret : `TITRES_AVENTURE`, essayé avec `/titre` de NuagineChat 1.0.1 (`etape-5`, d1b6b5c).
7. **Avec Métiers 1.1 et Objets : essayé ensemble** (`outils/tests/ensemble.js`), sur Nuagine de la branche `sauvegarde`. Points d'Aventurier et matières arrivent, les éclats une seule fois par jour.
8. **Relecture complète de l'Ingénieur : corrections faites et essayées** (`retour.js`, `duo.js`, avec `allow-flight=false`). Laissé tel quel, avec son accord : un seul groupe de la file est appelé à la fois.
9. **Ensuite :** Qualité, puis Coordination, puis une vraie personne avec `FEUILLE-ESSAI.md`. Rien sur main, aucun .jar dans `distribution/`. `FIN.md` reste sur cette branche, jamais sur main.

En attente des autres : refuser les objets liés à la boutique et au marché (discussion 1).

Une erreur de code en pleine partie a été provoquée (`panne.js`) : la partie se ferme, la vie d'avant est rendue, l'autre groupe continue.

Pas vérifié : durée et difficulté avec de vrais joueurs, sons, animation de Kitsu en marche à l'œil.

Pour les robots : un seul essai par copie. Un robot coupé brutalement garde sa place 5 minutes : redémarrer le serveur local avant de relancer.
