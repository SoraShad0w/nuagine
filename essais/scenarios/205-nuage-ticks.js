// Durée des ticks avec vingt joueurs au nuage : au repos, menus ouverts sans don, puis rafale de dons. À lancer seul sur la machine.
const { W, donneur, regler, pose, entrer, clic } = require('../aide-7d');
module.exports = {
  titre: 'Grand Nuage : durée des ticks pendant une rafale de dons', besoin: ['Nuagine', 'NuagineNuage'], minutes: 8, aPart: true,
  async jouer(e) {
    const s = await e.serveur({ demarrer: false, java: ['-XX:ActiveProcessorCount=2'] }); regler(s, e.plugins.NuagineNuage.jar, { 'dons-par-jour': 1000, 'points-par-joueur': 30000 }); await s.demarrer(); await pose(s);
    const l = await entrer(e, s, Array.from({ length: 20 }, (_, i) => 'Tick' + i)); for (const r of l) s.dire(`give ${r.nom} wheat 640`); await W(15000);
    const mesure = async nom => { const m = await s.demander('mspt', /\d\/[\d.]+\/[\d.]+/, 4000); e.note(`${nom} : moyenne/min/max sur 5 s, 10 s, 1 min : ${m?.match(/[\d.]+\/[\d.]+\/[\d.]+/g)?.join('  ')}`); };
    for (let k = 1; k <= 2; k++) {
      await W(11000); await mesure(`repos ${k}`);
      for (let i = 0; i < 5; i++) { await Promise.all(l.map(r => r.ouvrir('/nuage').catch(() => {}))); await W(900); await Promise.all(l.map(r => r.fermer())); } await mesure(`menus seuls ${k}`);
      await W(11000); const p = l.map(r => donneur(s, r.nom).points); for (let i = 0; i < 5; i++) { await Promise.all(l.map(async r => { await r.ouvrir('/nuage').catch(() => {}); await clic(r, 'Blé', 0); })); await W(900); await Promise.all(l.map(r => r.fermer())); } await mesure(`dons ${k}`);
      await W(11000); e.T(`rafale ${k} : les vingt ont donné`, l.every((r, i) => donneur(s, r.nom).points > p[i]), l.map((r, i) => donneur(s, r.nom).points - p[i])); await mesure(`point de sauvegarde après les dons ${k}`);
    }
  }
};
