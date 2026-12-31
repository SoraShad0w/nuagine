# Où reprendre

**Fait :** concept, modèles et textures (violet, rose et or), calcul des gains, et le plugin de la première sortie dans `plugin/` : matières, `/objets`, Forge, fabrication, Pioche, réparation, effets.

**En attente :**
1. Deux nouveautés de Nuagine (écriture confirmée, écriture après la sauvegarde du monde). Elles sont isolées dans `Pont.java` avec des noms supposés. **Sans elles, le plugin se met en pause.** Une fois livrées : adapter `Pont.java`, relancer `essais/`.
2. Le signal `QUETE` de NuagineQuetes. Sans lui, les pétales cristallisés viennent seulement des niveaux de métier.
3. Règle des pétales à revoir quand la courbe des 200 niveaux de métier sera fixée (`sources: METIER` dans `config.yml`).

**Vérifié** avec un Nuagine d'essai qui contient ces deux nouveautés : parcours complet avec robots, redémarrage, coupures brutales, 20 Forges, menus et Forge dans le vrai jeu.

**Pas fait :** Canne, Hache, Houe ; vrais gains par heure mesurés en jeu.

**Ensuite :** contrôle de Qualité, relecture de l'Ingénieur (stockage), puis Coordination. Rien n'est publié sur `main`.
