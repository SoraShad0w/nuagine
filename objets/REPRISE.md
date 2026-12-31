# Où reprendre

**État** (31 décembre 2026, après la pause) :
- Fait : 1.1 (e5b7a07) et 1.2 avec la Houe (7f7c432), essais finis.
- 1.1 : feu vert de la 7E (détail : `essais/REPRISE-7E.md`, branche `qualite-5`). En cours : son contrôle de la 1.2 (7f7c432).
- Reste : corriger ce que la 7E trouve sur la 1.2 ; suivre la sortie avec Métiers 2cb0471.

**Fait :** concept, modèles et textures (violet, rose et or), calcul des gains, et le plugin de la première sortie dans `plugin/` : matières, `/objets`, Forge, fabrication, Pioche, réparation, effets.

**Version 1.1** (commit e5b7a07) : Forge, Pioche, Hache et Canne, feu vert de Qualité 7E. **Version 1.2** (tête de branche) : la Houe en plus, à part.

**En attente :**
1. Nuagine 0.6.1 (branche `sauvegarde`). Avec une version plus ancienne, le plugin se met en pause.
2. Feu vert de Qualité 7E sur la 1.1. L'essai à deux avec Aventure est fait.
3. Hache et Canne validées par Économie. Sortie prévue après Nuagine 0.6.1 (limite de vente), avec le Grand Nuage. `bientot: [nom]` dans `config.yml` ferme un objet. Soie : signal `DON` du Grand Nuage ; sans le plugin NuagineNuage, la pêche prend le relais toute seule.
4. Houe : validée par Économie, ouverte dans la 1.2, à contrôler par la 7E. Trois conditions : une sortie après la limite de vente par île ; aucun enchantement (essayé) ; jamais plus de 5 soies par jour sans prévenir Économie.
5. Soie après le dernier vœu : réglé par NuagineNuage 1.0.2 (f5def44, dons sans fin). Essai à deux fait avec la 1.1 et Métiers 2cb0471 : 5 soies par jour, comme avant.

**Essais** : `forge.js`, `coupures.sh`, `signaux.sh`, `signaux.sh <dossier> outils.js`, `soie.js`, `pannes.js`, `houe.js`.
