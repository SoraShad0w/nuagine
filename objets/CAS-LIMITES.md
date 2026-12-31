# Cas limites

Principe : au pire, un objet manque et le journal permet de le rendre. **Jamais un objet en double.**

## Pouvoirs
| Situation | Ce qui se passe |
|---|---|
| Île d'un autre, spawn, Grand Nuage | Chaque bloc en plus passe par la vraie casse du jeu, donc par la protection de Nuagine. Refusé pour le joueur = refusé pour le pouvoir |
| Bord de l'île | Les blocs de l'autre côté sont refusés un par un |
| Bloc posé à la main | Le pouvoir l'ignore. On peut le casser normalement, un par un |
| Blocs posés avant l'étape 4 | Nuagine ne les a pas notés. Hache : il faut aussi 4 feuilles naturelles touchant l'arbre, donc une maison en bûches est épargnée. Pioche : un vieux mur de pierre peut perdre 3 blocs d'un coup ; les blocs tombent, rien n'est perdu |
| Deux arbres collés | 64 bûches au plus ; les bûches posées arrêtent la recherche |
| Joueur parti, mort ou à plus de 12 blocs pendant la chute de l'arbre | La chute s'arrête. L'usure n'est comptée que pour les bûches tombées |
| Pendant la chute, le joueur prend autre chose en main (une pousse à replanter) | La chute continue tant que la hache reste dans son inventaire ; jetée ou rangée dans un coffre, elle s'arrête |
| Usure presque finie | Le pouvoir ne prend que le nombre de blocs restants, puis l'outil s'éteint |
| Houe : aucune graine dans la récolte ni l'inventaire | Récolte normale, rien n'est replanté |
| Houe : inventaire plein | La récolte tombe au sol, comme dans le jeu |
| Canne : objets d'autrui | Ignorés s'ils ont un propriétaire ou ont été jetés par un autre il y a moins de 10 s |
| Créatif ou spectateur | Aucun pouvoir, aucune matière |

## Métiers et quêtes
**Oui, un bloc cassé par le pouvoir compte**, comme s'il avait été cassé à la main : c'est un vrai bloc naturel, et la vitesse est déjà réglée pour compenser. Il compte aussi pour la jauge d'éclats et le butin doublé.
Les blocs en plus sont cassés au battement suivant, pas pendant la première casse : NuagineMetiers ne retient qu'un bloc à la fois, et le butin doublé du premier serait perdu.
Une récolte à la houe compte une fois. Replanter ne compte pas.

## Forge et duplication
La Forge appartient à l'île. **La fabrication appartient au joueur**, pas à la Forge : la plupart des cas difficiles disparaissent.

| Situation | Ce qui se passe |
|---|---|
| Déconnexion | La fabrication continue. Elle garde son heure de fin, pas un compte à rebours |
| Redémarrage | Même chose : l'heure de fin est enregistrée |
| Arrêt brutal au lancement | Ordre : retirer les matières, enregistrer l'inventaire, puis enregistrer la fabrication. Au pire, les matières sont perdues et notées au journal |
| Arrêt brutal au retrait | Ordre : effacer la fabrication, attendre la confirmation du disque, puis donner l'outil. Au pire, l'outil manque et il est noté au journal |
| Déconnexion entre l'effacement et le don | La fabrication est remise à « prête » |
| Double clic, triche au clavier | La fabrication passe à « en cours de retrait » dès le premier clic ; le menu ne contient que des images, jamais les vrais objets |
| Deux joueurs dans le menu | Chacun voit la sienne |
| Inventaire plein au retrait | Refusé avec un message ; l'outil attend sans limite de temps |
| Membre exclu ou parti | Il retrouve sa fabrication dans `/objets` ou dans la Forge de sa nouvelle île |
| Île supprimée | Les blocs et la Forge disparaissent avec elle ; les fabrications en cours restent aux joueurs |
| Forge rangée pendant une fabrication | Aucun effet : elle continue |
| Deuxième Forge sur l'île | Refusée à la pose, l'objet reste en main |
| Explosion, piston, entonnoir | Le bloc réel est une barrière : rien ne la casse, ne la pousse ni ne la vide |
| Un bloc au-dessus de la Forge | Le cœur flotte dans cette case : elle doit être vide à la pose, puis y poser un bloc est refusé avec un message |
| Image de la Forge disparue | Toutes ses parties sont recréées ensemble au chargement de la zone. Elles ne sont jamais enregistrées dans le monde, donc jamais en double |
| Plugin retiré | Il reste une barrière invisible. `/objets admin nettoyer` les retire avant |

## Établi, enclume, meule
Chaque objet est reconnu par une marque cachée, jamais par son nom : un outil renommé garde son pouvoir, un faux nom n'en donne aucun.

| Endroit | Règle |
|---|---|
| Établi, fabricateur automatique, four, alambic | Refusés avec un de nos objets. Sinon la canne deviendrait une « carotte sur un bâton » et deux pioches se fondraient en une |
| Enclume | Renommer un outil : oui. Réparer, enchanter ou renommer une matière : non |
| Table d'enchantement, meule | Refusées |
| **Table de forgeron** | Refusée : elle ferait de la pioche un outil en netherite qui garderait son pouvoir |
| Boutique, dons au Grand Nuage | Déjà bon : les deux n'acceptent que les objets sans marque |
| Marché entre joueurs | Accepté : il enregistre l'objet entier |
| Éclat donné à un allay, coquillage dans un autre usage | Clic sur une créature refusé avec nos matières |

## Joueur sans le pack
L'objet du jeu garde son image et la nôtre n'apparaît que si le pack est là. Sans pack, on voit donc une pioche en diamant, une plume ou un haut fourneau, avec le bon nom et la bonne description. Aucun carré rose et noir. Pouvoirs et menu marchent pareil.
