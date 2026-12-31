# Reprise : Ingénieur

**Nuagine 0.6.2 et NuagineAmeliorations 1.1.0 sont assemblées sur cette branche**, à partir de main 9ea7f08. Les deux doivent sortir ensemble (la nouvelle NuagineAmeliorations appelle des méthodes que Nuagine 0.6.1 n'a pas).

**Contenu**
- `api.ameliorations()`, `AmeliorationEvent`, `confirmer(..., oui, non)` : lien avec l'Arbre-cœur (NuagineArbre 0.3.0, branche `iles`).
- Un achat d'amélioration est confirmé une fois écrit ; un seul achat à la fois par île.
- Message à la connexion quand un objet attend dans Mes ventes.
- Création et suppression d'île enregistrées en une seule écriture (discussion 1).
- Un petit complément, gardé hors du dépôt, s'ajoute au moment de la sortie : Coordination l'a.

**Essais** : progression 1 et 2, economie, iles, lies, menus, limite 1 et 2, coupsup, coupure, faux arbre (`correctifs/essai-ameliorations.js`).

**Reste** : contrôle de Qualité, puis sortie par Coordination (`distribution/` pas encore touché). Prévenir la discussion 13 à la sortie.

**Repoussé** : climat des îles (`correctifs/climat-iles.md`), à revoir avec les Ambiances.
