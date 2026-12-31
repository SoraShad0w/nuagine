// Le serveur en ligne a gardé le config.yml de sa première installation (0.3.0) : les réglages arrivés depuis doivent s'appliquer quand même.
const fs = require('fs'), { execFileSync } = require('child_process'), { W, attendre } = require('../banc/outils'), { publies, ancien } = require('../banc/plugins'), { depot } = require('../banc/depot');
module.exports = {
  titre: 'Mise à jour avec le config.yml de la toute première version', besoin: ['Nuagine'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), d = await depot(P), s = await e.serveur({ plugins: P, demarrer: false, java: ['-Dnuagine.maj.test=' + d.adresse] }), f = s.fichier('plugins', 'Nuagine', 'config.yml');
    const port = fs.readFileSync(f, 'utf8').match(/port: (\d+)/)[1], vieux = execFileSync('unzip', ['-p', ancien('Nuagine', '0.3.0').jar, 'config.yml'], { encoding: 'utf8' }).replace(/port: \d+/, 'port: ' + port).replace('depot: ""', 'depot: "SoraShad0w/nuagine"'); fs.writeFileSync(f, vieux);
    fs.renameSync(s.fichier('plugins', 'Nuagine.jar'), s.fichier('plugins', 'Nuagine-0.3.0.jar')); t('le vieux fichier n\'a ni « economie » ni « marche »', !/^(economie|marche):/m.test(vieux));
    await s.demarrer(); const a = await e.robot(s, 'Ancien'); await e.ile(s, a); await a.sortir();
    d.publier(e.plugins); await s.redemarrer(); const neuf = Object.keys(e.plugins).some(n => e.plugins[n].jar !== P[n]?.jar); if (neuf) t('la nouvelle version est préparée', await attendre(() => s.depuis(/Redémarre le serveur pour appliquer/), 20000)); await s.redemarrer(); await attendre(() => s.depuis(/Tout est à jour/), 15000); d.h.close();
    t('le fichier de la personne n\'est pas modifié', fs.readFileSync(f, 'utf8') === vieux);
    const b = await e.robot(s, 'Nouveau'); await a.entrer(); await W(1000); t('pétales de départ : 100', await b.soldeNet() === 100, await b.soldeNet());
    // marché : durée et taxe
    await a.recevoir('diamond'); await a.tenir('diamond'); await a.demander('/marche vendre 100', 'En vente'); const o = await attendre(() => s.offres()[0], 15000); t('marché : 72 heures', o && Math.abs(o.fin - Date.now() - 72 * 3600e3) < 120000, o?.fin);
    const av = await a.soldeNet(); await e.offre(b, 'diamond'); await b.cliquer('diamond'); await b.appuyer('Confirmer'); await W(1000); t('marché : 5 % de taxe', await a.soldeNet() - av === 95 && await b.soldeNet() === 0, [av, await a.soldeNet(), await b.soldeNet()]); await b.fermer(); s.dire('clear Nouveau');
    // boutique : prix de la version testée, et limite par jour quand elle existe (réglages lus dans le jar testé, absents du vieux fichier)
    const c = await e.robot(s, 'Vendeur'), p = e.prix('diamond'), jar = execFileSync('unzip', ['-p', e.plugins.Nuagine.jar, 'config.yml'], { encoding: 'utf8' }), cfg = k => +jar.match(new RegExp(`^ +${k}: *(\\d+)`, 'm'))?.[1], limite = /limite:/.test(jar);
    const q = !limite ? Infinity : e.plugins.NuagineMetiers && cfg('sans-jouer') ? cfg('sans-jouer') : cfg('base'), n = limite ? Math.floor(q * 1.7 / p) : 20, brut = n * p, x = Math.min(brut, q), y = limite ? Math.min(brut - x, q / 2) : 0, attendu = limite ? Math.floor((100 * x + cfg('suite') * y + cfg('fin') * (brut - x - y)) / 100) : brut;
    await e.ile(s, c); await c.recevoir('diamond', n); const avant = await c.soldeNet(); await c.ouvrir('/vendre'); await c.appuyer('Tout vendre'); await W(1500); await c.fermer(); const gagne = await c.soldeNet() - avant;
    t(limite ? `vente : prix normal jusqu'à ${q}, puis ${cfg('suite')} % et ${cfg('fin')} %` : 'vente : prix de la boutique', gagne === attendu, [n, p, gagne, attendu]);
  }
};
