// Objets liés : créatures, cadres et porte-armures ne les prennent pas.
const { calme, creer, inviter, NEUFS, W, attendre } = require('../aide-7c'), { METIERS, BLOCS, total, outils } = require('../lies-7c'), { Vec3 } = require('vec3');
module.exports = {
  titre: 'Objets liés : créatures, cadres et porte-armures ne les prennent pas', besoin: NEUFS, minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); s.tolere.push(/Block-attached entity/); await calme(s); const a = await e.robot(s, 'Titree'), b = await e.robot(s, 'Voleur'); await creer(s, a); await inviter(a, b);
    const { vrai, sac, un, vider, prendre, main, p, q, F } = await outils(e, s, a); for (const m of Object.keys(METIERS)) s.dire(`metiers xp Titree ${m} ${total(160)}`); await W(1500);
    t('les lots arrivent, une fois', a.compte('torch') === 32 && a.compte('arrow') === 16, a.objets().map(x => x.name + ' ' + x.count)); await a.sortir(); await a.entrer(); await W(4000); t('pas de second lot après une reconnexion', a.compte('torch') === 32, a.compte('torch'));
    // créatures, cadres et porte-armures
    for (const [nom, palier, bete] of [['Fermier', 75, 'cow'], ['Fermier', 75, 'sheep'], ['Fermier', 75, 'llama'], ['Fermier', 75, 'horse'], ['Fermier', 150, 'snow_golem'], ['Mineur', 75, 'item_frame'], ['Mineur', 75, 'armor_stand'], ['Mineur', 75, 'allay'], ['Pêcheur', 75, 'dolphin'], ['Pêcheur', 150, 'cat']]) {
      await vider(); if (nom === 'Fermier' && palier === 75) { s.dire(`metiers xp Titree fermier 1`); } await prendre(nom, palier); F(bete === 'item_frame' ? `summon item_frame ${q.x} ${q.y} ${q.z} {Facing:1b,block_pos:[I;${q.x},${q.y},${q.z}]}` : `summon ${bete} ${q.x + .5} ${q.y} ${q.z + .5} {NoAI:1b}`); const x = await attendre(() => a.voit(bete, [q.x + .5, q.y, q.z + .5], 1.5)[0], 3000); if (!t(`${bete} apparaît`, x)) continue; await main(); await a.toucher(x); await W(400); t(`${bete} ne prend pas l'objet`, await vrai() === 1); F(`kill @e[type=${bete}]`); await W(200); F('kill @e[type=item]'); }
  }
};
