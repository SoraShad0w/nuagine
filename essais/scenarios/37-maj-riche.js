// La version en ligne avec des joueurs bien avancés (trophées, améliorations, ventes en attente, réglages), arrêtée avec eux connectés, puis mise à jour : rien ne manque, rien ne double, tout s'ouvre.
const fs = require('fs'), { DatabaseSync } = require('node:sqlite'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), { depot } = require('../banc/depot'), { somme } = require('../banc/paper'), { terrain } = require('../aide/objets'), { Vec3 } = require('../banc/robot');
module.exports = {
  titre: 'Joueurs avancés de la version en ligne, connectés pendant la mise à jour', besoin: ['Nuagine', 'NuagineMetiers', 'NuagineSpawn'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), d = await depot(P), s = await e.serveur({ plugins: P, demarrer: false, xmx: '3G', java: ['-Dnuagine.maj.test=' + d.adresse] });
    await s.demarrer(); await attendre(() => s.depuis(/Grand spawn posé/), 90000);
    const [a, b, c, v] = [await e.robot(s, 'Avance'), await e.robot(s, 'Vendeur'), await e.robot(s, 'Sansile'), await e.robot(s, 'Givree')], tous = [a, b, c, v], iles = {}; for (const [r, q] of [[a, 'cerisier'], [b, 'dune'], [v, 'givre']]) iles[r.nom] = await e.ile(s, r, q);
    for (const [r, n] of [[a, 60000], [b, 2000], [c, 3000], [v, 4444]]) s.dire(`nuagine argent ${r.nom} definir ${n}`);
    // trophées : un posé sur l'île, un dans le sac
    const lies = () => a.b.inventory.slots.filter(i => i && JSON.stringify(i.components || '').includes('nuagine:lie')), o = await terrain(e, s, a), poses = () => Object.values(a.b.entities).filter(x => x.name === 'interaction' && x.position.distanceTo(o.P(2, 0, 0)) < 2);
    await o.plat(); await o.ici(); s.dire('metiers xp Avance mineur 1240000'); s.dire('metiers xp Givree pecheur 5000'); await W(3500); await o.vider(); await W(3500); await o.vider();
    const prendre = async k => { const n = lies().length; await a.ouvrir('/metiers'); await a.cliquer(k); await a.appuyer(3 * 9 + 8); await attendre(() => lies().length > n, 4000); await W(300); await a.fermer(); };
    const poser = async () => { await a.b.equip(lies()[0], 'hand'); await W(300); await a.b.lookAt(o.P(2, 0, 0).offset(.5, 0, .5), true); await a.b.activateBlock(a.bloc(o.P(2, -1, 0)), new Vec3(0, 1, 0)).catch(() => {}); return attendre(() => poses().length === 1, 3000); };
    await prendre(0); t('préparation : trophée posé sur l\'île', await poser(), [lies().length, poses().length]); s.dire('metiers xp Avance bucheron 1240000'); await W(3500); const k0 = lies().length; for (const k of [1, 2, 3, 4]) { if (lies().length > k0) break; await a.ouvrir('/metiers'); await a.cliquer(k).catch(() => {}); if (a.menu) await a.appuyer(3 * 9 + 8).catch(() => {}); await W(1200); await a.fermer(); }
    const lieAvant = lies().length; e.note(`${lieAvant} objet(s) lié(s) dans le sac`);
    // coffre de l'Ender, réglages, niveau, annonces : une en vente, une vendue pendant l'absence, une expirée
    s.dire('item replace entity Avance enderchest.3 with diamond 3'); await a.ouvrir('/ile niveau'); await a.fermer(); await a.ouvrir('/cadeau'); await a.fermer();
    for (const [x, prix] of [['emerald', 500], ['gold_ingot', 60], ['cake', 70]]) { await b.recevoir(x, 1); await b.tenir(x); await b.demander('/marche vendre ' + prix, 'En vente'); await W(400); }
    await b.demander('/ile ouvrir', 'ouverte'); t('préparation : trois annonces enregistrées', await attendre(() => s.offres().length === 3, 20000), s.offres().length);
    await b.sortir(); await e.offre(c, 'emerald'); await c.cliquer('emerald'); await c.appuyer('Confirmer'); await W(600); await c.fermer(); t('préparation : vente conclue, vendeur absent', c.compte('emerald') === 1, c.compte('emerald')); await W(12000);
    // dernière vente à peine faite, joueurs connectés : l'arrêt normal doit tout garder
    await v.recevoir('wheat', 64); await v.ouvrir('/vendre'); await v.appuyer('wheat'); await W(400); const soldes = {}; for (const r of [a, c, v]) soldes[r.nom] = await r.solde(); soldes.Vendeur = s.soldeBase('Vendeur');
    d.publier(e.plugins); await s.arreter(); for (const r of tous) r.sorti = true;
    const ender = async () => (await s.demander('data get entity Avance EnderItems', /entity data|No entity/))?.replace(/.*entity data: /, ''), donnees = () => Object.fromEntries(s.sql('SELECT espace,cle,json FROM donnees').map(x => [x.espace + '|' + x.cle, x.json]));
    t('arrêt avec des joueurs : soldes à jour', tous.every(r => s.soldeBase(r.nom) === soldes[r.nom]), [soldes, tous.map(r => s.soldeBase(r.nom))]);
    { const q = new DatabaseSync(s.fichier('plugins', 'Nuagine', 'donnees.db')); for (const x of q.prepare('SELECT rowid r,json FROM marche').all()) { const j = JSON.parse(x.json); if (/cake/.test(x.json) || j.prix === 70) { j.fin = Date.now() - 60000; q.prepare('UPDATE marche SET json=? WHERE rowid=?').run(JSON.stringify(j), x.r); } } q.close(); }   // gâteau : 72 h écoulées
    const av = { iles: JSON.stringify(s.iles()), offres: JSON.stringify(s.offres()), donnees: donnees() };
    await s.demarrer(); t('les nouvelles versions sont préparées', await attendre(() => s.depuis(/Redémarre le serveur pour appliquer/), 30000)); await W(1500); await s.redemarrer(); await attendre(() => s.depuis(/Tout est à jour/), 15000); d.h.close();
    t('nouvelles versions en service', Object.keys(e.plugins).every(n => somme(s.fichier('plugins', n + '.jar')) === somme(e.plugins[n].jar))); if (e.plugins.NuagineNuage) t('le Grand Nuage se pose', await attendre(() => s.depuis(/Nuage au moment 0 : \d+ blocs/), 60000));
    const voir = async quand => {
      t(`${quand} : îles identiques`, JSON.stringify(s.iles()) === av.iles, [av.iles.slice(0, 600), JSON.stringify(s.iles()).slice(0, 600)]); t(`${quand} : annonces identiques`, JSON.stringify(s.offres()) === av.offres, s.offres().length);
      const dn = donnees(), m = Object.keys(av.donnees).filter(k => dn[k] === undefined), ch = Object.keys(av.donnees).filter(k => dn[k] !== undefined && dn[k] !== av.donnees[k]); t(`${quand} : aucune donnée de plugin perdue (${Object.keys(av.donnees).length})`, !m.length, m); if (ch.length) e.note(`${quand} : données changées : ${ch.map(k => `${k.slice(0, 40)} ${av.donnees[k].slice(0, 120)} → ${dn[k].slice(0, 120)}`).join(' ; ').slice(0, 1200)}`);
      for (const r of tous) { r.sorti = true; r.jetons = 8; r.dit = []; await r.entrer(); } await W(3500);
      for (const r of tous) t(`${quand} : solde de ${r.nom}`, await r.soldeNet() === soldes[r.nom], [soldes[r.nom], await r.soldeNet()]);
      await a.dire('/ile'); t(`${quand} : l'île se rejoint`, await attendre(() => a.surIle(iles.Avance), 9000)); await W(2500); await o.ici(); await W(1500); t(`${quand} : le trophée posé est là, une fois ; le sac garde ses objets liés`, poses().length === 1 && lies().length === lieAvant, [poses().length, lies().length, lieAvant]); t(`${quand} : coffre de l'Ender intact`, /diamond/.test(await ender()) && /count: 3/.test(await ender()), await ender());
    };
    await voir('après la mise à jour'); t('le vendeur absent est prévenu de sa vente', await b.lu('Pendant ton absence', 5000)); t('et de l\'objet non vendu qui l\'attend', await b.lu(/objets? t'attend/, 5000), b.dit.slice(-6));
    for (const q of ['/menu', '/marche', '/boutique', '/metiers', '/quetes', '/ile niveau', '/classement', '/cadeau', '/reglages', '/ile', '/ile ameliorer', '/objets', '/nuage']) { const n = a.repere(); await a.ouvrir(q); if (q === '/ile') continue; t(`${q} s'ouvre`, a.menu && a.menu.cases.some(Boolean), a.dit.slice(n)); await a.fermer(); }
    await W(11000); for (const r of tous) soldes[r.nom] = await r.soldeNet(); av.offres = JSON.stringify(s.offres()); av.iles = JSON.stringify(s.iles()); await s.demander('save-all flush', /Saved the game/, 30000); await W(500); await s.tuer(); await s.demarrer(); await W(3000); await voir('après une coupure brutale');
    // trophée repris : toujours un seul
    a.b.setControlState('sneak', true); await W(300); const x = poses()[0]; if (x) a.b._client.write('use_entity', { target: x.id, mouse: 0, hand: 0, sneaking: true }); await W(800); a.b.setControlState('sneak', false); t('le trophée posé avant la mise à jour se reprend', !poses().length && lies().length === lieAvant + 1, [poses().length, lies().length]);
    // l'objet expiré se reprend une fois
    await b.ouvrir('/marche'); await b.cliquer('Mes ventes'); if (b.case('cake') >= 0) await b.appuyer('cake'); await W(800); await b.fermer(); t('l\'objet expiré revient, une seule fois', b.compte('cake') === 1 && await attendre(() => s.offres().length === 1, 20000), [b.compte('cake'), s.offres().length]);
  }
};
