# Étude des menus
Faite dans le vrai client 1.21.11 (voir `banc/`) : 22 écrans aux échelles 2, 3, 4 et sans le pack, plus le menu principal en 1280 × 720 et 2560 × 1440. Base : `etape-4`, `etape-5`, Grand Nuage.

## Améliorations, par effet pour le joueur
| | Problème vu en jeu | Correction | État |
|---|---|---|---|
| 1 | **Lettres abîmées.** Le jeu réduit les fonds en sautant des points, et la police très grasse bouche les lettres. « île » se lit mal | Graisse 600, bords adoucis d'avance, lettres espacées | Prouvé : `textes.py` |
| 2 | **Quêtes et Métiers illisibles sans survol.** Trois cartes « Du jour » identiques, niveau blanc sur blanc, barres coupées en morceaux | Nom de la quête, pourcentage, « Niv. 9 », barre d'un seul tenant | Prouvé : `essai.py` + `java.patch` |
| 3 | **Titre coupé** en 1280 × 720 et 2560 × 1440, avec la taille d'interface automatique | Titre plus bas et un peu plus petit | Prouvé : `essai.py` |
| 4 | **Cadeau, Réglages et Grand Nuage en coffre gris**, même avec le pack | Fonds illustrés | À dessiner |
| 5 | **Même mot, deux choses.** « Vendre » désigne la boutique et le marché ; trois écrans « Boutique » de suite | « Vendre à la boutique », « Mettre en vente », nom du rayon en titre | Textes à changer |
| 6 | **Rien ne distingue « bientôt », « impossible » et « disponible »** : Cadeau, Réglages, « Mettre en vente » sans objet, places d'équipe pas encore débloquées | États du guide | À dessiner |
| 7 | **Blanc sur vert clair** : contraste de 2,1 | Vert et corail plus foncés : 3,5 en haut, plus de 5 en bas | Prouvé : `essai.py` |
| 8 | **Retour et fermer** en volume : formes difficiles à reconnaître | Icônes à plat | Prouvé : `essai.py` |
| 9 | **Croix rouge dans une liste vide** : se lit comme « fermer » | Petit nuage | À dessiner |
| 10 | **Sans le pack**, objets en double dans Métiers et Quêtes | Un seul | Prouvé : `java.patch` |
| 11 | « 3 membre(s) sur 5 », « goutte(s) », « joueur(s) » | Accorder | Textes à changer |
| 12 | Interrupteurs coupés à droite, nombre du bandeau « Niveau » 1 pixel trop haut | Réduire, aligner | À faire |

Orthographe : pas de faute trouvée dans les textes des menus lus. « Cerisier » est correct.

## Limites
- Vérifié en image seulement : les clics n'ont pas été rejoués avec `java.patch`. L'échelle 4 tombe moins juste que les autres (rapport de 1,5) ; le texte y reste net.
- Cadeau et Réglages ont été recopiés de `vie/` dans le banc : les vrais plugins attendent l'API.
- Le mot « Inventaire » est écrit par le jeu : lisible, laissé tel quel.
- Le pack passe de 1,46 à 1,88 Mo.

## Essayer
```
python3 interface/essai.py <dossier outils de etape-4> pack.zip     # Pillow et numpy
git apply interface/java.patch                                      # sur etape-4, pour Métiers et Quêtes
```
`java.patch` et le nouveau pack vont ensemble. Les corrections 1, 3, 7 et 8 marchent sans changement Java, sauf Métiers et Quêtes, dont les cartes seraient incomplètes sans lui.
