// Combien de temps le terrain d'avance met-il à naître au tout premier démarrage ? On compte les morceaux de monde enregistrés, lus dans les fichiers de région.
const fs = require('fs'), path = require('path'), { W, attendre } = require('../banc/outils');
const chercher = d => fs.readdirSync(d, { withFileTypes: true }).flatMap(f => f.isDirectory() ? chercher(path.join(d, f.name)) : /[\\/]nuagine_iles[\\/].*region[\\/]r\..*\.mca$/.test(path.join(d, f.name)) && !/entities|poi/.test(d) ? [path.join(d, f.name)] : []);
const compter = d => chercher(d).reduce((n, f) => { const t = Buffer.alloc(4096), h = fs.openSync(f, 'r'), l = fs.readSync(h, t, 0, 4096, 0); fs.closeSync(h); for (let k = 0; k + 4 <= l; k += 4) if (t.readUInt32BE(k)) n++; return n; }, 0);
module.exports = {
  titre: 'Réserve : temps de préparation du terrain des prochaines îles', minutes: 6, aPart: true,
  async jouer(e) {
    const s = await e.serveur({ xmx: '4G' }), d = Date.now(), suite = []; let avant = -1, fixe = 0, plein = null;
    for (; Date.now() - d < 240000 && fixe < 4;) { await s.demander('save-all flush', /Saved the game/, 30000); await W(300); const n = compter(s.fichier('.')), t = Math.round((Date.now() - d) / 1000); suite.push(`${t} s : ${n}`); if (n === avant) fixe++; else { fixe = 0; plein = t; } avant = n; await W(4000); }
    e.note(`morceaux de monde des îles : ${suite.join(', ')}`); e.T('la réserve finit de se remplir', fixe >= 4, suite); e.note(`dernière hausse vers ${plein} s après le démarrage, ${avant} morceaux (64 par île)`);
  }
};
