// La vraie mise à jour : l'ancienne version télécharge la nouvelle, vérifie l'empreinte, et l'applique au redémarrage.
const http = require('http'), fs = require('fs'), path = require('path'), { W, attendre } = require('../banc/outils'), { somme } = require('../banc/paper'), { ancien } = require('../banc/plugins');
const depot = (plugins, faux) => new Promise(r => {
  const liste = { plugins: Object.entries(plugins).map(([nom, p]) => ({ nom, version: 'essai', fichier: nom + '.jar', sha256: faux ? '0'.repeat(64) : somme(p.jar) })) };
  const h = http.createServer((q, x) => { const n = path.basename(q.url, '.jar'); if (q.url.endsWith('versions.json')) x.end(JSON.stringify(liste)); else if (plugins[n]) x.end(fs.readFileSync(plugins[n].jar)); else { x.statusCode = 404; x.end(); } }).listen(0, '127.0.0.1', () => r({ h, adresse: `http://127.0.0.1:${h.address().port}/`, liste }));
});
module.exports = {
  titre: 'Un joueur existant après une mise à jour depuis 0.3.1', besoin: ['Nuagine'],
  async jouer(e) {
    const t = e.T.bind(e), d = await depot(e.plugins, true), s = await e.serveur({ plugins: { Nuagine: ancien('Nuagine', '0.3.1') }, java: ['-Dnuagine.maj.test=' + d.adresse] }); s.tolere.push(/est abîmé ou incomplet|Mise à jour impossible : java.net.ConnectException/); // faux dépôt, fermé avant la fin
    t('un fichier abîmé est refusé', await attendre(() => s.depuis(/abîmé ou incomplet, rien n'a été installé/), 10000) && !fs.existsSync(s.fichier('plugins', 'update', 'Nuagine.jar')));
    const a = await e.robot(s, 'Ancien'), b = await e.robot(s, 'Copain'), i = await e.ile(s, a);
    await a.recevoir('diamond', 5); await a.recevoir('gold_ingot', 7); const c = await a.coffre(a.trouver('chest').position); await c.deposit(a.b.registry.itemsByName.gold_ingot.id, null, 7); await c.close();
    await a.demander('/ile inviter Copain', 'Invitation envoyée'); await b.demander('/ile accepter Ancien', 'rejoint'); await a.demander('/ile ouvrir', 'ouverte'); await W(500);
    for (const [n, p] of Object.entries(e.plugins)) d.liste.plugins.find(x => x.nom === n).sha256 = somme(p.jar);
    t('la nouvelle version se télécharge', await s.demander('nuagine maj', /Redémarre le serveur pour appliquer/, 15000)); await a.sortir(); await b.sortir(); await s.redemarrer(); d.h.close();
    for (const [n, p] of Object.entries(e.plugins)) { const f = s.fichier('plugins', n + '.jar'); t(`${n} est installé`, fs.existsSync(f) && somme(f) === somme(p.jar)); }
    const j = s.ile('Ancien'); t('île, membre et visites conservés', j && j.x === i.x && j.z === i.z && j.ax === i.ax && j.ouverte && Object.values(j.membres).includes('Copain'), j);
    await a.entrer(); await b.entrer(); t('inventaire conservé', a.compte('diamond') === 5); t('les anciens joueurs reçoivent leurs 100 pétales', await a.solde() === 100 && await b.solde() === 100);
    if (e.plugins.NuagineSpawn) t('le grand spawn arrive avec la mise à jour', await attendre(() => s.depuis(/Grand spawn posé/), 90000));
    await a.dire('/ile'); t('/ile ramène sur la même île', await attendre(() => a.surIle(i), 8000), a.pos); await attendre(() => a.trouver('chest'), 8000);
    const k = await a.coffre(a.trouver('chest').position); t('le coffre a gardé son contenu', k?.containerItems().some(x => x.name === 'gold_ingot' && x.count === 7)); await k?.close(); await a.ouvrir('/menu'); t('les menus marchent', a.case('Marché') >= 0, a.boutons());
  }
};
