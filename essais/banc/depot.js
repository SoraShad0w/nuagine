// Faux dépôt GitHub local : sert versions.json et les jars au système de mise à jour de Nuagine (-Dnuagine.maj.test=adresse).
const http = require('http'), fs = require('fs'), path = require('path'), { somme } = require('./paper');
/** faux : annonce de mauvaises empreintes, pour vérifier que le serveur refuse. */
const depot = (plugins, faux) => new Promise(r => {
  const decrire = q => Object.entries(q).map(([nom, p]) => ({ nom, version: 'essai', fichier: nom + '.jar', sha256: faux ? '0'.repeat(64) : somme(p.jar) })), liste = { plugins: decrire(plugins) };
  const h = http.createServer((q, x) => { const n = path.basename(q.url, '.jar'); if (q.url.endsWith('versions.json')) x.end(JSON.stringify(liste)); else if (plugins[n]) x.end(fs.readFileSync(plugins[n].jar)); else { x.statusCode = 404; x.end(); } }).listen(0, '127.0.0.1', () => r({ h, publier: p => { plugins = p; liste.plugins = decrire(p); }, adresse: `http://127.0.0.1:${h.address().port}/`, liste }));
});
module.exports = { depot };
