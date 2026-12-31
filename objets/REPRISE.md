# Où reprendre

**EN PAUSE** (31 décembre 2026) : ne rien commencer avant le message « Reprise » de Coordination.
- Fait : 1.1 (e5b7a07) et 1.2 avec la Houe (7f7c432), essais finis.
- En cours : contrôle de la 1.1 par la 7E.
- Reste : corriger ce que la 7E trouve ; refaire `soie.js` avec NuagineNuage 1.0.2 (dons sans fin) quand son commit arrive ; contrôle de la 1.2 ; suivre la sortie avec Métiers 2cb0471.

**Fait :** concept, modèles et textures (violet, rose et or), calcul des gains, et le plugin de la première sortie dans `plugin/` : matières, `/objets`, Forge, fabrication, Pioche, réparation, effets.

**Version 1.1** (commit e5b7a07) : Forge, Pioche, Hache et Canne, en contrôle chez Qualité 7E. **Version 1.2** (tête de branche) : la Houe en plus, à part.

**En attente :**
1. Nuagine 0.6.1 (branche `sauvegarde`). Avec une version plus ancienne, le plugin se met en pause.
2. Contrôle de Qualité 7E. L'essai à deux avec Aventure est fait.
3. Hache et Canne validées par Économie. Sortie prévue après Nuagine 0.6.1 (limite de vente), avec le Grand Nuage. `bientot: [nom]` dans `config.yml` ferme un objet. Soie : signal `DON` du Grand Nuage ; sans le plugin NuagineNuage, la pêche prend le relais toute seule.
4. Houe : validée par Économie, ouverte dans la 1.2, à contrôler par la 7E. Trois conditions : une sortie après la limite de vente par île ; aucun enchantement (essayé) ; jamais plus de 5 soies par jour sans prévenir Économie.
5. Soie après le dernier vœu : dons sans fin demandés au Grand Nuage, avec le même signal `DON`.

**Essais** : `forge.js`, `coupures.sh`, `signaux.sh`, `signaux.sh <dossier> outils.js`, `soie.js`, `pannes.js`, `houe.js`.
