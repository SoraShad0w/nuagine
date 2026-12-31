// NuagineSpawn 1.4.0 : coupure brutale pendant et juste après le réglage du climat, sur un monde neuf (défaut de la 1.3.0 : climat perdu pour toujours).
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { lireMonde, climat, build } = require('../banc/monde');
module.exports = {
  titre: 'Spawn 1.4 : coupures pendant le réglage du climat', besoin: ['Nuagine', 'NuagineSpawn'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), b = build(e.plugins.NuagineSpawn.jar), s = await e.serveur({ xmx: '1500M', demarrer: false }), F = n => s.fichier('plugins', 'NuagineSpawn', n), note = () => { try { return fs.readFileSync(F('climat.txt'), 'utf8').trim(); } catch { return null; } };
    const faux = () => { const M = lireMonde(s), r = []; for (let x = b.x0; x < b.x0 + b.W; x += 4) for (let z = b.z0; z < b.z0 + b.L; z += 4) for (const y of [60, 100, 140]) { const c = climat(M, x, y, z); if (c !== 'cherry_grove' && c !== 'minecraft:cherry_grove') r.push([x, y, z, c]); } return r; };
    for (const [quand, ms] of [['0,2 s après la pose', 200], ['1 s après la pose', 1000], ['dès que le climat est noté', -1]]) {
      fs.rmSync(s.fichier('nuagine_iles'), { recursive: true, force: true }); fs.rmSync(s.fichier('world'), { recursive: true, force: true }); for (const f of ['pose.txt', 'climat.txt']) fs.rmSync(F(f), { force: true }); fs.rmSync(s.fichier('plugins', 'Nuagine', 'donnees.db'), { force: true });
      await s.demarrer(); if (ms > 0) { await attendre(() => fs.existsSync(F('pose.txt')), 90000, 2); await W(ms); } else await attendre(() => note() === '1', 90000, 2); const n = note(); await s.tuer(); const x = faux(); t(`${quand} : climat jamais noté fait s'il est incomplet`, !n || !x.length, [n, x.length, x.slice(0, 3)]); e.note(`${quand} : noté ${n}, ${x.length} points encore à l'ancien climat`);
      await s.demarrer(); if (!n) t(`${quand} : repris au démarrage`, await attendre(() => s.depuis(/Climat du spawn réglé/), 90000)); await W(1500); await s.arreter(); const y = faux(); t(`${quand} : climat complet ensuite`, !y.length, [y.length, y.slice(0, 3)]);
    }
  }
};
