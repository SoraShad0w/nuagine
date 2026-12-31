// Joue les scénarios l'un après l'autre, chacun sur un serveur neuf, puis rend un résumé réussi / raté.
const fs = require('fs'), path = require('path');
const { publies, compiler, ancien } = require('./banc/plugins'), { Serveur } = require('./banc/serveur'), { Robot } = require('./banc/robot'), { W } = require('./banc/outils'), { TRAVAIL } = require('./banc/paper');
const DOSSIER = path.join(__dirname, 'scenarios'), PORT = +(process.env.PORT || 25599);
const tous = fs.readdirSync(DOSSIER).filter(f => f.endsWith('.js')).sort().map(f => ({ cle: f.replace(/^\d+-|\.js$/g, ''), ...require(path.join(DOSSIER, f)) }));

const args = process.argv.slice(2), voulus = [], plugins = publies();
if (args.includes('--aide')) {
  console.log(`essais/lancer.sh [scénarios...] [--branche dossier=branche]... [--jar Nom=fichier.jar]... [--sans Nom]...

Sans rien : tous les scénarios (sauf la charge), avec les jars de distribution/versions.json.
  --branche plugin=etape-4   compile ce dossier depuis cette branche et l'ajoute ou le met à la place du jar publié
  --jar Nuagine=/chemin.jar  utilise ce jar
  --sans NuagineSpawn        retire ce plugin

Scénarios :`); for (const s of tous) console.log(`  ${s.cle.padEnd(14)} ${s.titre}`); process.exit(0);
}
const nomDuJar = jar => require('child_process').execFileSync('unzip', ['-p', jar, 'plugin.yml'], { encoding: 'utf8' }).match(/^name:\s*'?([\w-]+)/m)[1];
for (let i = 0; i < args.length; i++) {
  const [k, v] = (args[i + 1] || '').split('=');
  if (args[i] === '--branche') { const p = compiler(v, k); plugins[nomDuJar(p.jar)] = p; i++; }
  else if (args[i] === '--jar') { plugins[k] = { version: path.basename(v), jar: path.resolve(process.env.INIT_CWD || process.cwd(), v) }; i++; }
  else if (args[i] === '--sans') { delete plugins[k]; i++; }
  else if (args[i].startsWith('--') || !tous.some(s => s.cle === args[i])) { console.error(`Inconnu : ${args[i]} (essais/lancer.sh --aide)`); process.exit(2); }
  else voulus.push(args[i]);
}

class Essai {
  constructor(s) { this.scenario = s; this.controles = []; this.notes = []; this.serveurs = []; this.robots = []; this.plugins = plugins; this.ancien = ancien; }
  /** Un contrôle : nom lisible, vrai ou faux, et ce qu'on a obtenu si c'est faux. */
  T(nom, ok, obtenu = '') { ok = !!ok; this.controles.push({ nom, ok, obtenu }); console.log(`  ${ok ? 'ok   ' : 'RATÉ '} ${nom}${ok || obtenu === '' ? '' : `  (obtenu : ${typeof obtenu === 'string' ? obtenu : JSON.stringify(obtenu)})`}`); return ok; }
  note(t) { this.notes.push(t); console.log(`  note  ${t}`); }
  async serveur(o = {}) { const { demarrer = true, ...r } = o, s = new Serveur({ nom: this.scenario.cle + (this.serveurs.length || ''), port: PORT + this.serveurs.length, plugins: this.plugins, ...r }); this.serveurs.push(s); if (demarrer) await s.demarrer(); return s; }
  async robot(srv, nom, o) { const r = new Robot(srv, nom, o); this.robots.push(r); await r.entrer(); return r; }
  async finir() {
    for (const r of this.robots) try { r.b?.end(); } catch {}
    for (const s of this.serveurs) {
      await s.arreter(); const u = [...new Set(s.erreurs.map(l => l.replace(/^\[[\d:]+ /, '[')))], a = [...new Set(s.alertes.map(l => l.replace(/^\[[\d:]+ /, '[')))];
      this.T(`aucune erreur dans la console (${s.nom})`, !u.length, u.slice(0, 5).join(' | ')); if (a.length) this.note(`${a.length} alerte(s) dans la console : ${a.slice(0, 4).join(' | ')}`);
    }
  }
}

(async () => {
  console.log('Plugins testés : ' + Object.entries(plugins).map(([n, p]) => `${n} ${p.version}`).join(', '));
  const liste = voulus.length ? tous.filter(s => voulus.includes(s.cle)) : tous.filter(s => !s.aPart), bilans = [];
  for (const s of liste) {
    const manque = (s.besoin || []).filter(n => !plugins[n]); console.log(`\n== ${s.titre}`);
    if (manque.length) { console.log(`  sauté : il manque ${manque.join(', ')}`); bilans.push({ s, saute: true }); continue; }
    const e = new Essai(s), debut = Date.now(); let t;
    try { await Promise.race([s.jouer(e), new Promise((_, non) => { t = setTimeout(() => non(Error('scénario trop long')), (s.minutes || 6) * 60000); })]); } catch (x) { e.T('le scénario va au bout', false, x.message); if (process.env.DEBUG) console.log(x.stack); }
    clearTimeout(t); await e.finir(); bilans.push({ s, e, duree: Math.round((Date.now() - debut) / 1000) });
  }
  const joues = bilans.filter(b => !b.saute), rates = joues.flatMap(b => b.e.controles.filter(c => !c.ok).map(c => ({ s: b.s, ...c }))), n = joues.reduce((x, b) => x + b.e.controles.length, 0);
  console.log('\n===== Résumé =====');
  for (const b of bilans) console.log(b.saute ? `SAUTÉ   ${b.s.titre}` : `${b.e.controles.every(c => c.ok) ? 'RÉUSSI ' : 'RATÉ   '} ${b.s.titre} : ${b.e.controles.filter(c => c.ok).length}/${b.e.controles.length} en ${b.duree} s`);
  if (rates.length) { console.log('\nÀ regarder :'); for (const r of rates) console.log(` - [${r.s.cle}] ${r.nom}${r.obtenu === '' ? '' : ` : ${typeof r.obtenu === 'string' ? r.obtenu : JSON.stringify(r.obtenu)}`}`); console.log(`Consoles complètes : ${path.join(TRAVAIL, 'serveurs')}`); }
  console.log(`\n${rates.length ? `${rates.length} contrôle(s) raté(s) sur ${n}` : `TOUT RÉUSSI (${n} contrôles)`}`); process.exit(rates.length ? 1 : 0);
})();
process.on('unhandledRejection', x => console.error('  [banc] erreur interne :', x));
