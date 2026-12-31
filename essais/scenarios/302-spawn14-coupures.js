// NuagineSpawn 1.4.0 : retour à la version publiée, puis coupures brutales pendant la nouvelle pose.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), { lireMonde, comparer, build } = require('../banc/monde');
/** Vie normale du monde : l'herbe s'étend, les lianes et les feuilles changent. */
const NATUREL = /^(grass_block|dirt|short_grass|vine|weeping_vines|twisting_vines|cave_vines|cherry_leaves|azalea_leaves|flowering_azalea_leaves|spruce_leaves|fire|sweet_berry_bush|bamboo|kelp|sugar_cane|water|farmland|wheat|copper)/;
module.exports = {
  titre: 'Spawn 1.4 : retour arrière et coupures pendant la pose', besoin: ['Nuagine', 'NuagineSpawn'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), NEUF = e.plugins.NuagineSpawn, VIEUX = P.NuagineSpawn, b2 = build(NEUF.jar), b1 = build(VIEUX.jar), pose = s => { try { return fs.readFileSync(s.fichier('plugins', 'NuagineSpawn', 'pose.txt'), 'utf8').trim(); } catch { return null; } };
    const s = await e.serveur({ plugins: P, xmx: '1500M' }); await attendre(() => s.depuis(/Climat du spawn réglé/), 90000); const a = await e.robot(s, 'Insulaire'); await e.ile(s, a); await a.sortir(); await s.arreter(); const M0 = lireMonde(s);
    // on part de la nouvelle version, comme après la mise à jour
    s.installer({ NuagineSpawn: NEUF }); await s.demarrer(); await attendre(() => pose(s) === '2', 60000); await W(1500); await s.arreter();

    // retour arrière, puis coupures brutales pendant la nouvelle pose
    for (const [quand, moment] of [['0,1 s après le début', 100], ['1 s après le début', 1000], ['dès que « posé » est noté', 0]]) {
      s.installer({ NuagineSpawn: VIEUX }); await s.demarrer(); const r = await attendre(() => s.depuis(/Grand spawn posé/), 90000); await W(1500); await s.arreter(); const q = b1.ecarts(lireMonde(s)).filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4])); t('retour à la version publiée : ancien décor remis en entier, sans stèle', r && !q.length, q.slice(0, 6));
      s.installer({ NuagineSpawn: NEUF }); await s.demarrer(); if (moment) { await attendre(() => s.depuis(/Construction du grand spawn/), 20000, 5); await W(moment); } else await attendre(() => pose(s) === '2', 60000, 2); const note = pose(s); await s.tuer(); const M = lireMonde(s), k = b2.ecarts(M).filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4])).length;
      t(`coupure ${quand} : jamais noté fait avec un décor incomplet`, note !== '2' || !k, [note, k]); await s.demarrer(); if (note !== '2') t(`coupure ${quand} : reprise au démarrage`, await attendre(() => s.depuis(/Grand spawn posé/), 90000)); await W(1500); await s.arreter(); const m = lireMonde(s), x = b2.ecarts(m).filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4])), h = comparer(M0, m); t(`coupure ${quand} : décor complet, îles intactes`, !x.length && !h.perdus.length && !h.boites.length && !h.blocs.filter(q => !b2.dedans(...q) && !NATUREL.test(q[3]) && !NATUREL.test(q[4])).length, [x.slice(0, 4), h.perdus, h.boites.slice(0, 2)]);
    }
  }
};
