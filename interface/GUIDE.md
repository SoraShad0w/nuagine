# Guide de style de Yunori
Aube rose, cerisiers, nuages. Dans le doute : moins de choses, plus grandes.

## Couleurs
| Rôle | Couleur |
|---|---|
| Fond du menu, cartes | crème `#fff8ee` vers pêche `#ffdfd4` |
| Case d'objet | `#fff8ee`, bord `#d9a49e` |
| Texte, bandeaux d'information | prune `#7a3246` |
| Bords | rose `#e98a86`, bord foncé `#b4565e` |
| Bouton neutre (ouvrir, trier, aide) | corail `#d9604a` vers `#b0403f` |
| Bouton qui valide (acheter, mettre en vente) | vert `#4f9950` vers `#2f7a3a`, un seul grand par menu |
| Danger, fermer | rouge `#e2505a` |
| Cerisier, pétales | rose `#ff9fc0`, clair `#ffc6da`, or `#ffd45e` |
| Ciel, nuages | `#7fb4ee`, `#ffc3cf`, `#ffe6bf`, blanc |

Infobulles, sur fond `#2c1020` : nom `#ffb4cf`, texte blanc, nombre ou action `#ffd9a8`, réussi `#8fdc7a`, refusé `#ff8a80`, détail `#e8cdd6`.

Contraste d'un texte avec son fond : 4,5 au moins, 3 en haut d'un bouton dégradé.

## Textes
- Dans les fonds : Fredoka, graisse 600, par `outils/textes.py`. Jamais sous la taille 14 (7 pixels d'interface), la même pour toutes les cartes d'un menu. Un mot trop long se raccourcit, il ne se rétrécit pas.
- Tutoiement, phrases courtes, verbe d'abord : « Rejoindre mon île ».
- Le titre dit où l'on est, avec les mêmes mots avec et sans le pack. Deux menus différents n'ont pas le même titre.
- `É`, `Ê`, `Î` gardent leur accent. « 62 % », « 5 000 ✿ » : espace avant le signe et entre les milliers. Accorder plutôt que « membre(s) ».
- La dernière ligne d'une infobulle dit ce que fait le clic : « Clic : ouvrir ».
- Ce qui aide à choisir (prix, niveau, avancée) se lit sans survol.

## Espacements, en pixels d'interface
- Une case = 18. Un bouton remplit ses cases moins 1 pixel de chaque côté, coins coupés de 2.
- Texte à 7 du bord gauche d'une ligne, centré dans un bouton.
- Rien au-dessus de −9 par rapport au coffre : sinon l'écran le coupe en 1280 × 720 et en 2560 × 1440.
- Retour toujours en bas à gauche, fermer toujours en bas à droite.

## Icônes
- **Objets et lieux** (boutique, maison, minerai) : petits volumes vus de trois quarts, lumière en haut, face gauche moyenne, face droite foncée.
- **Actions** (retour, page, fermer, plus, valider) : à plat, de face, contour foncé de 1 pixel, reflet clair en haut.
- **Objets tenus en main ou en case** : image de 16 × 16 (32 × 32 au maximum), dessinée à cette taille, jamais réduite. Contour foncé teinté, pas noir. Trois tons par matière. Une forme reconnaissable à 32 pixels d'écran.
- Le jeu coupe tout ce qui dépasse 16 × 16 pixels d'interface dans une case : ne pas agrandir par le modèle.
- **Magie** (outils, matières, Forge) : violet, rose et or, choix de la personne (branche `objets`, 0155ed3). Le violet leur est réservé : jamais dans un menu ordinaire. Un seul accent or. Un objet rare se voit par sa forme, pas par plus d'étincelles.

## États
| État | Apparence |
|---|---|
| Disponible | couleurs pleines |
| Verrouillé | carte grisée `#e6d8d4`, texte `#6a5460`, cadenas ; l'infobulle dit comment débloquer |
| Bientôt | même gris, sans cadenas, étiquette « Bientôt » visible sans survol |
| Impossible maintenant (rien choisi, pas assez de pétales) | bouton grisé ; l'infobulle dit ce qui manque |
| Actif / coupé | interrupteur vert à droite / rouge à gauche |
| Terminé | coche verte |
| Liste vide | un petit nuage, jamais la croix : elle veut dire « fermer » |

## Sans le pack
- Un objet par bouton, jamais deux fois le même côte à côte.
- Vert et gris pour oui et non, toujours redit dans l'infobulle.

## Contrôle avant de livrer
Voir le menu avec `banc/` aux échelles 2, 3 et 4, sans le pack, et en 1280 × 720.

## États (deuxième lot)
- **Éteint** : le bouton est pâli (`Dessin.eteint`), jamais caché, et son infobulle dit pourquoi.
- **Verrouillé** : icône `cadenas`. **Liste vide** : icône `nuage` et une phrase qui dit quoi faire.
- **Case d'objet** : plus foncée en bas (`case` dans `outils/dessin.py`), pour lire la quantité que le jeu écrit en blanc.
- **Titre** : celui de la page où l'on est (« Blocs », « Inviter »), pas celui du menu parent.
- **Pluriel** : jamais « objet(s) », on écrit « 1 objet » ou « 3 objets » (`Textes.compte`).
