# Où reprendre

**Fait :** concept, modèles et textures (violet, rose et or), calcul des gains, et le plugin de la première sortie dans `plugin/` : matières, `/objets`, Forge, fabrication, Pioche, réparation, effets.

**En attente :**
1. Une version de Nuagine avec la sauvegarde sûre des objets (branche `sauvegarde`). Avec une version plus ancienne, le plugin se met en pause.
2. Le signal `QUETE` de NuagineQuetes. Sans lui, les pétales cristallisés viennent seulement des niveaux de métier.
3. Règle des pétales à revoir quand la courbe des 200 niveaux de métier sera fixée (`sources: METIER` dans `config.yml`).

**Vérifié** avec le Nuagine de la branche `sauvegarde` : parcours complet avec robots, redémarrage, coupures brutales, 20 Forges, menus et Forge dans le vrai jeu.

**Pas fait :** Canne, Hache, Houe ; vrais gains par heure mesurés en jeu.

**Ensuite :** contrôle de Qualité, relecture de l'Ingénieur (stockage), puis Coordination. Rien n'est publié sur `main`.
