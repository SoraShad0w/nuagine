# Aventure : où reprendre

**Feu vert pour le chapitre 1 seulement.** Histoire A choisie par la personne ; Kitsu à nous et dix paliers retenus par Coordination, encore modifiables.

1. **Kitsu : fait.** 9 pièces, 4 animations, vu en vrai client en poses fixes. Le mouvement n'est pas encore vu en jeu (il faut le plugin). Montré à Coordination.
2. **Salles : faites.** Chapitre entier vu en vrai client (`outils/banc.sh`, 10 vues) et contrôlé à pied (`outils/verifier.py`). Repères pour le plugin : `plugin/src/main/resources/chapitres/racines/reperes.json`.
3. **Plugin : première version jouable, 0.1.0.** Seul, à quatre, file d'attente, déconnexion, plantage : essayés par des robots sur un serveur local. Vu en vrai client : Kitsu au spawn, menu, entrée, brumes, Veilleur.
4. **Histoire évolutive : faite.** Le moteur est séparé des chapitres ; un faux chapitre 2, sans code, sert d'essai. Animations de Kitsu jouées par le lecteur commun du pôle Spawn.
5. **Ensuite :** Qualité, puis Coordination. Rien sur main, aucun .jar dans `distribution/`. `FIN.md` reste sur cette branche, jamais sur main.

Pas encore fait :
- 7e métier : l'action `AVENTURE` est signalée, mais NuagineMetiers ne la connaît pas encore (demandes dans `TECHNIQUE.md`). Les paliers du métier ne sont donc pas faits.
- Matières : l'action `DONJON` est signalée ; le plugin Objets doit l'écouter.
- Souvenirs et clochette : une collection dans le menu, pas encore posables sur l'île. La cloche n'est pas encore entendue à l'aube, la dalle à deux du puits n'existe pas.
- « Oreille fine » est retenu, mais aucun titre ne s'affiche encore.

Pas vérifié : durée et difficulté avec de vrais joueurs, charge avec 20 joueurs, sons, animation de Kitsu en marche.
