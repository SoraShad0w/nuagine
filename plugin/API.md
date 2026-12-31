# Écrire un plugin Nuagine

Chaque fonctionnalité est un plugin à part, dans son dossier. Plusieurs IA peuvent donc travailler en même temps, chacune dans le sien.

## Règles
1. **Une IA = un dossier.** Ne modifie que le dossier de ton plugin.
2. **Une seule IA à la fois modifie Nuagine** (`plugin/`) et les outils partagés (`outils/`). S'il te manque quelque chose dans l'API, demande-le au lieu de contourner.
3. Dans l'API (`plugin/src/main/java/fr/nuagine/api/`), on peut **ajouter**, jamais retirer ni changer : les autres plugins s'en servent.
4. Avant de pousser : `git fetch` puis fusionner `origin/main`. Dans `distribution/versions.json`, garde toujours les lignes des autres (`publier.py` le fait).
5. Tout ce qui arrive sur `main` dans `distribution/` s'installe au redémarrage suivant du serveur : teste avant.

## Les plugins
| Dossier | Plugin | Contenu |
|---|---|---|
| `plugin/` | Nuagine | Îles, protection, pétales, boutique, marché, menus, pack, reconnaissance des actions, API |
| `niveaux/` | NuagineNiveaux | Niveau des îles, classement |
| `ameliorations/` | NuagineAmeliorations | Zone, équipe, générateur de minerais, cultures |
| `metiers/` | NuagineMetiers | Points de métier, primes, butin doublé |
| `quetes/` | NuagineQuetes | Quêtes du jour, aventure |
| `spawn/` | NuagineSpawn | Grand spawn |

Aucun de ces plugins n'a besoin des autres, seulement de Nuagine. Si l'un manque, son bouton affiche « Bientôt disponible ».

## Commencer un plugin
Copie `metiers/` (le plus petit), change le nom partout, vide la logique. À garder :
- `plugin.yml` : `depend: [Nuagine]`
- `settings.gradle.kts` : `includeBuild("../../plugin")`, qui compile Nuagine tout seul
- compiler : `cd mondossier/plugin && gradle build --offline -q` (sans `--offline` la première fois)

```java
public final class NuagineCadeaux extends JavaPlugin implements Listener {
    private static final Fond FOND = new Fond("nuagine_cadeaux:cadeaux", "Cadeaux", true);
    private Api api; private Donnees donnees;

    @Override public void onEnable() {
        api = Api.get(); donnees = api.donnees(this);
        getServer().getPluginManager().registerEvents(this, this);
        api.brancher(this, "cadeau", new Bouton("Récompense du jour", Material.CHEST, p -> List.of(Textes.CLIC + "ouvrir"), this::ouvrir));
    }
    private void ouvrir(Player p) {
        Page m = api.page(p, FOND);
        m.bouton(0, 0, 9, 4, Material.CHEST, c -> donner(p), "Prendre", "Une fois par jour.");
        m.bas(() -> api.menu(p, "principal")).ouvrir();
    }
    private void donner(Player p) {
        // les pétales et la date sont enregistrés ensemble : jamais l'un sans l'autre
        api.gagner(p.getUniqueId(), 100, donnees.ligne(p.getUniqueId().toString(), "\"2026-01-01\""));
        Textes.ok(p, "Tu reçois <#ffd9a8>%s</#ffd9a8>.", Textes.petales(100));
    }
}
```

## Ce que l'API offre
Le détail est dans les commentaires de `Api.java`.
- **Boutons** : `brancher(plugin, clé, bouton)`. Places déjà dessinées : `quetes`, `metiers`, `classement`, `cadeau`, `reglages`, `nuage` (menu principal), `niveau`, `ameliorer`, `ambiance` (menu de l'île). Une place sans plugin est pâlie ; `ambiance` n'apparaît que si elle est branchée. Toute autre clé va dans le menu « Activités », dont l'entrée apparaît alors dans le menu principal. **Pas besoin de modifier Nuagine.**
- **Menus** : `page(joueur, fond)`, puis `bouton`, `icone`, `image`, `barre`... Ils marchent aussi sans le pack.
- **Actions** : écoute `ActionEvent` (miner, récolter, vendre...). La triche « poser puis casser » est déjà écartée. Pour signaler les tiennes : `api.action(joueur, "MONTYPE", 1)` ; une quête peut alors s'en servir, juste en l'écrivant dans `quetes/plugin/src/main/resources/config.yml`.
- **Niveaux à lire** : `fournir(plugin, "MONTYPE", joueur -> valeur)` pour une valeur qui monte (niveau de métier...).
- **Déjà fournis** : `NIVEAU` (niveau d'île, Nuagine), `RANG` (place au classement, 0 si non classée, NuagineNiveaux), `METIER` et `AMELIORATION`, `METIER_JOUR` (points de métier gagnés aujourd'hui, heure de Paris, NuagineMetiers). Lis-les avec `api.valeur(joueur, "RANG")` : c'est instantané, et vide si le plugin manque.
- **Améliorations d'île** : `api.ameliorations()` (vide si NuagineAmeliorations manque ; à relire à chaque usage) donne `niveau(ile, clé)`, `maximum(clé)`, `details(joueur, clé)` et `proposer(joueur, clé, retour)`, qui confirme et achète. Clés : `zone`, `equipe`, `generateur`, `cultures`. `AmeliorationEvent` arrive une fois l'achat écrit. `confirmer(..., oui, non)` : « non » suit le bouton « Annuler », pas la touche Échap.
- **Bloc posé à la main ?** `api.pose(bloc)`.
- **Nom du serveur** : `Textes.NOM`. Ne l'écris jamais toi-même. Les noms techniques restent « Nuagine ».
- **Pétales** : `solde`, `depenser`, `gagner`, `gagnerContreObjets`. Passe tes `Ecriture` dans le même appel.
- **Objets échangés** : voir « Objets et base de données » juste en dessous.
- **Données** : `donnees(plugin)`, rangées dans la base de Nuagine. Une seule sauvegarde contient tout.
- **Objet lié au joueur** : mets la clé `nuagine:lie` (BYTE 1) dans le PersistentDataContainer de l'objet. Le marché le refuse, même rangé dans une boîte ou un sac ; la boutique ne reprend aucun objet portant des données. Refuse-le aussi chez toi si tu échanges des objets contre des pétales.
- **Îles** : `ile(joueur)`, `ileEn(lieu)`, `IleSupprimeeEvent` pour nettoyer.
- **`/ile xxx`** : `commandeIle(plugin, "xxx", ...)`. **`/nuagine recharger`** : `RechargerEvent`.

## Objets et base de données
Le monde et la base ne s'enregistrent pas au même moment. Une règle suffit pour qu'une coupure ne fausse rien :

> Ce qui **entre** dans la base en échange d'un objet attend la sauvegarde du monde. Ce qui **sort** de la base est effacé et confirmé avant de donner l'objet.

| Situation | Appel |
|---|---|
| Le joueur donne des objets (dépôt, offrande, vente, pose d'une machine) | `api.gagnerContreObjets(joueur, pétales ou 0, ligne)`, dans le même tick que le retrait |
| Un objet sort de la base (reprise, résultat à récupérer) | `donnees.ecrire(ok -> { if (ok) donner(); else remettre(); }, ligne effacée)` |
| Le joueur achète un objet | `api.depenser(joueur, prix, ok -> { if (ok) donner(); }, ligne)` |
| Le joueur achète un pouvoir, un niveau | `api.depenser(joueur, prix, ligne)` |
| Récompense sans objet en échange | `api.gagner(joueur, pétales, ligne)` |
| Le plugin a son propre fichier | `api.auPoint(plugin, () -> { var copie = copier(); return () -> ecrireFichier(copie); })` |

- Un point de sauvegarde a lieu une dizaine de secondes après la première demande. Il ne bloque pas le jeu.
- **Une clé en attente ne s'écrit pas autrement.** Tant qu'une ligne passée à `gagnerContreObjets` n'est pas confirmée, n'écris pas la même clé avec `ecrire`, `gagner` ou `depenser` : range ce qui change souvent sous une autre clé.
- Un objet déposé ne peut ressortir qu'une fois son dépôt confirmé (`gagnerContreObjets(joueur, 0, () -> confirme, ligne)`).
- Dans la suite d'un `ecrire` ou d'un `depenser`, le joueur a pu partir : reprends-le avec `Bukkit.getPlayer(id)`, et s'il est absent, remets la ligne dans la base.
- **Pas de `saveData()`** : un joueur enregistré seul ne correspond plus à ses coffres. Après avoir donné un objet : `api.demanderPoint()`. Seule exception : l'arrêt, ci-dessous.
- `depenser` peut refuser alors que `solde` suffit : les pétales d'une vente toute fraîche s'enregistrent encore. Dis de réessayer dans quelques secondes.
- À l'arrêt, Nuagine s'éteint après les autres plugins et enregistre tout ce qui attend. `auPoint` n'est plus appelé à ce moment-là. Si tu gardes ton propre fichier, respecte cet ordre dans ton `onDisable` : `saveData()` de chaque joueur en ligne, `World.save(true)` de chaque monde où `isAutoSave()` est vrai, puis ton fichier. Avec la base (`api.donnees`), rien à faire.

## Fonds de menus
Le joueur reçoit un seul pack. Au démarrage, Nuagine y réunit le `pack.zip` de chaque plugin.

`mondossier/fonds.py` (voir `metiers/fonds.py`) décrit les menus avec les morceaux de `outils/fonds.py` : `carte`, `zone`, `bandeau`, `bt`, `BAS`, `solde`...
```
APERCU=apercu.png python3 mondossier/fonds.py     # écrit pack.zip et une image à regarder
```
- L'espace de noms doit être propre au plugin (`nuagine_cadeaux`), et le même que dans `new Fond("nuagine_cadeaux:...")`.
- `Dessin.eteint(c, l, w, h)` pâlit un bouton qui ne sert pas pour l'instant (rangées 0 à 5) ; l'infobulle dit pourquoi. `Textes.compte(3, "objet")` écrit « 3 objets ». Liste vide : icône `nuage`. Verrouillé : icône `cadenas`.
- `carte` : nom, « Niv. » et barre vide ; ton plugin écrit le nombre et remplit la barre avec `Dessin`, passé à `page(joueur, fond, dessin)`. Exemples : `metiers/`, `quetes/`.
- Une image de caractère fait 256 points au plus : au-delà, le jeu ne l'affiche pas.
- Textes : police Fredoka, foncés sur clair ou blancs sur foncé, jamais sous la taille 14. La lisibilité passe avant tout.

## Tester
`outils/tests/installer.sh dossier` prépare un serveur local et des robots, puis indique les commandes. À lancer avant de publier :
- `menus.js` : chaque bouton des menus, avec et sans le pack
- `iles.js` : îles, protection, équipe
- `economie.js 1`, redémarrer, puis `economie.js 2 ...` : boutique et marché
- `progression.js 1`, redémarrer, puis `progression.js 2 ...` : niveaux, améliorations, métiers, quêtes

## Publier
1. Augmente `version` dans `build.gradle.kts` (une version publiée ne change plus jamais), compile, teste.
2. `python3 outils/publier.py mondossier/plugin/build/libs/MonPlugin.jar`
3. Pousse sur `main`. Sur le serveur : `/nuagine maj`, puis un redémarrage.

Si ton plugin a besoin d'une nouveauté de l'API, publie Nuagine en même temps.
