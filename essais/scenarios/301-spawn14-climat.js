// NuagineSpawn 1.4.0 : un climat perdu est vu au démarrage et refait, sans toucher à un bloc.
const { W, attendre } = require('../banc/outils'), { lireMonde, comparer } = require('../banc/monde');
/** Vie normale du monde : l'herbe s'étend, les lianes et les feuilles changent. */
const NATUREL = /^(grass_block|dirt|short_grass|vine|weeping_vines|twisting_vines|cave_vines|cherry_leaves|azalea_leaves|flowering_azalea_leaves|spruce_leaves|fire|sweet_berry_bush|bamboo|kelp|sugar_cane|water|farmland|wheat|copper)/;
module.exports = {
  titre: 'Spawn 1.4 : climat du spawn perdu puis refait', besoin: ['Nuagine', 'NuagineSpawn'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), G = 'execute in minecraft:nuagine_iles run ', s = await e.serveur({ xmx: '1500M' }); await attendre(() => s.depuis(/Climat du spawn réglé/), 90000); await W(1500); await s.redemarrer(); await W(6000); t('climat noté : démarrage suivant muet', !s.depuis(/limat du spawn/), s.depuis(/limat du spawn/)); await s.arreter(); const M1 = lireMonde(s); await s.demarrer();
    // climat perdu exprès au milieu du spawn
    s.dire(`${G}forceload add -8 -8 8 8`); await W(500); await s.demander(`${G}fillbiome -8 60 -8 8 120 8 minecraft:snowy_plains`, /biome/i); s.dire(`${G}forceload remove all`); await s.redemarrer(); t('climat perdu : vu et refait', await attendre(() => s.depuis(/Climat du spawn réglé/), 60000) && s.depuis(/a été perdu/)); await s.arreter(); const c2 = comparer(M1, lireMonde(s)); t('climat identique à avant, aucun bloc changé', !c2.climats.length && !c2.blocs.filter(q => !NATUREL.test(q[3]) && !NATUREL.test(q[4])).length, [c2.climats.slice(0, 3), c2.blocs.slice(0, 5)]);
  }
};
