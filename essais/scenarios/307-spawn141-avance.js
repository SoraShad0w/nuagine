// Repose du spawn alors que le Grand Nuage a déjà grandi. Témoin : la 1.4.0 y efface la passerelle.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { lireMonde, comparer } = require('../banc/monde');
const NATUREL = /^(grass_block|dirt|short_grass|vine|weeping_vines|twisting_vines|cave_vines|cherry_leaves|azalea_leaves|flowering_azalea_leaves|spruce_leaves|fire|sweet_berry_bush|bamboo|kelp|sugar_cane|water|farmland|wheat|copper)/;
module.exports = {
  titre: 'Spawn 1.4.1 : repose avec un nuage avancé', besoin: ['Nuagine', 'NuagineSpawn', 'NuagineNuage'], minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ xmx: '1500M' }), P = s.fichier('plugins', 'NuagineSpawn', 'pose.txt'); await attendre(() => s.depuis(/Climat du spawn réglé/), 90000); await W(6000); const v = await e.robot(s, 'Present');
    for (const [nom, pas] of [['à moitié du premier vœu', [50]], ['au deuxième vœu, 40 %', [100, 40]], ['tous les vœux exaucés', Array(8).fill(100)]]) {
      for (const p of pas) { s.dire('nuage admin avancer ' + p); await W(700); } await W(3000); await s.demander('nuage admin redessiner', /redessiné/, 30000); await v.sortir(); await W(500); await s.arreter(); const ref = lireMonde(s);
      const manque = () => comparer(ref, lireMonde(s)).blocs.filter(q => q[2] >= 40 && !NATUREL.test(q[3]) && !NATUREL.test(q[4]));
      const m = s.lignes.slice(s.debutLignes).filter(l => /Nuage au moment/.test(l)).pop()?.match(/moment (\d+)/)?.[1]; e.note(`${nom} : moment ${m}`);
      // comme une mise à jour : le spawn doit se reposer au démarrage
      fs.writeFileSync(P, '1'); await s.demarrer(); await attendre(() => s.depuis(/Grand spawn posé/), 60000); await W(5000); await s.arreter(); const x = manque(); t(`${nom}, repose au démarrage : nuage entier`, !x.length, [x.length, x.slice(0, 4)]);
      // à la main, joueur sur la passerelle
      await s.demarrer(); await W(7000); await v.entrer(); await v.placer(.5, 101, 50.5); await W(1000); const y0 = v.pos.y, n = s.lignes.length; s.dire('nuaginespawn poser'); await attendre(() => s.depuis(/Grand spawn posé/, n), 60000); await W(3500); t(`${nom}, repose à la main : le joueur sur la passerelle ne tombe pas`, v.pos.y > y0 - 2, [y0, v.pos]); await v.sortir(); await s.arreter(); const y = manque(); t(`${nom}, repose à la main : nuage entier`, !y.length, [y.length, y.slice(0, 4)]);
      await s.demarrer(); await W(7000); await v.entrer();
    }
  }
};
