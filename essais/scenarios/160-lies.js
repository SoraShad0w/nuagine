// Objets liés : aucun bloc ne les consomme ni ne les transforme.
const { calme, creer, inviter, NEUFS, W, attendre } = require('../aide-7c'), { METIERS, BLOCS, total, outils } = require('../lies-7c'), { Vec3 } = require('vec3');
module.exports = {
  titre: 'Objets liés : aucun bloc ne les consomme ni ne les transforme', besoin: NEUFS, minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await calme(s); const noms = Object.keys(METIERS), as = []; for (const m of noms) { const a = await e.robot(s, 'L' + m); await creer(s, a); as.push(a); }
    const os = []; for (const a of as) os.push(await outils(e, s, a));
    const objet = async (a, o, metier, palier, niveau) => {
      const { vrai, sac, un, vider, prendre, main, q, F } = o, nom = METIERS[metier];
        await vider(); if (!t(`${nom} ${palier} (niveau ${niveau}) : reçu`, await prendre(nom, palier))) return; const objet = `${nom} ${palier} niveau ${niveau}`, pris = [];
        for (const bloc of BLOCS) for (const debout of [true, false]) {
          F(`setblock ${q.x} ${q.y} ${q.z} air`); F(`setblock ${q.x} ${q.y} ${q.z} ${bloc}`); if (!await main()) { await prendre(nom, palier); await main(); } await W(100); a.b.setControlState('sneak', !debout); await a.b.lookAt(q.offset(.5, .4, .5), true); const k = a.b.blockAt(q); await a.b.activateBlock(k, new Vec3(debout ? -1 : 0, debout ? 0 : 1, 0)).catch(() => {}); a.b.activateItem(); await W(300); a.b.deactivateItem(); await a.fermer(); a.b.setControlState('sneak', false);
          const pose = a.voit('item_display').length; const reste = await vrai(); if (!pose && !reste) pris.push(bloc.split('[')[0] + (debout ? '' : ' accroupi')); if (pose || !reste) { if (!reste && sac().length) await vider(); await prendre(nom, palier); } if (sac().length > 1) { pris.push('EN DOUBLE ' + bloc); await vider(); await prendre(nom, palier); }
        }
        for (const bloc of ['campfire', 'composter', 'flower_pot', 'decorated_pot', 'oak_shelf[facing=west]', 'respawn_anchor', 'chiseled_bookshelf[facing=west]', 'jukebox', 'lectern[facing=west]']) {
          F(`setblock ${q.x} ${q.y} ${q.z} air`); F(`setblock ${q.x} ${q.y} ${q.z} ${bloc}`); if (!un()) await prendre(nom, palier); if (!un()) break; await a.b.equip(un(), 'off-hand').catch(() => {}); await a.b.unequip('hand').catch(() => {}); await W(150); await a.b.lookAt(q.offset(.5, .4, .5), true);
          a.b._client.write('block_place', { hand: 1, location: q, direction: 4, cursorX: .1, cursorY: .5, cursorZ: .5, insideBlock: false, worldBorderHit: false, sequence: 0 }); await W(300); await a.fermer(); if (!await vrai()) { await vider(); pris.push(bloc.split('[')[0] + ' main gauche'); await prendre(nom, palier); } }
        t(`${objet} : aucun bloc ne le prend`, !pris.length, pris);
    };
    for (const [niveau, points, palier] of [[160, total(160), 75], [160, 0, 150], [200, total(200) - total(160), 75]]) { if (points) for (const m of noms) s.dire(`metiers xp L${m} ${m} ${points}`); await W(2000); await Promise.all(noms.map((m, k) => objet(as[k], os[k], m, palier, niveau))); }
  }
};
