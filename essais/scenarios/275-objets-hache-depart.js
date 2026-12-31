// Douze déconnexions pendant la chute d'un arbre, à des instants différents, butin doublé de Métiers éteint : bûches et usure exactes.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { chezSoi } = require('../aide/objets');
module.exports = {
  titre: 'Objets : douze déconnexions pendant la chute d\'un arbre', besoin: ['Nuagine', 'NuagineObjets'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), M = s.fichier('plugins', 'NuagineMetiers', 'config.yml'); if (fs.existsSync(M)) fs.writeFileSync(M, fs.readFileSync(M, 'utf8').replace(/butin-double: \d+/, 'butin-double: 0')); s.dire('nuagine recharger'); const [a, o] = await chezSoi(e, s, 'Partant'), vus = []; let faux = 0;
    for (let k = 0; k < 12; k++) { await o.vider(); await o.plat(); await o.ici(); await o.donner('hache'); await o.arbre(2, 0, 8); await a.tenir('diamond_axe'); await o.couper(o.P(2, 0, 0)); await W(700 + 110 * k); if (k % 2) a.couper(); else await a.sortir(); await W(1500); await a.entrer(); await a.dire('/ile'); await W(3500); await o.ici(); await attendre(() => a.bloc(o.P(2, 0, 0)), 6000); await W(800); const d = o.debout(), n = await o.vrai('oak_log'), u = o.use('hache') || 0; vus.push([d, n, u]); if (d + n !== 8 || u !== n || !d) faux++; }
    e.note(`debout, ramassées, usure : ${JSON.stringify(vus)}`); t('douze départs : 8 bûches en tout, usure juste', !faux, vus);
  }
};
