// Joue les scénarios l'un après l'autre, chacun sur un serveur neuf, puis rend un résumé réussi / raté.
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const { publies, compiler, ancien } = require('./banc/plugins'), { Serveur } = require('./banc/serveur'), { Robot } = require('./banc/robot'), { W, attendre } = require('./banc/outils'), { TRAVAIL } = require('./banc/paper');
const DOSSIER = path.join(__dirname, 'scenarios'), PORT = +(process.env.PORT || 25599);
const tous = fs.readdirSync(DOSSIER).filter(f => f.endsWith('.js')).sort().map(f => ({ cle: f.replace(/^\d+-|\.js$/g, ''), ...require(path.join(DOSSIER, f)) }));

const args = process.argv.slice(2), voulus = [], plugins = publies(); let ensemble = 3;
if (args.includes('--aide')) {
  console.log(`essais/lancer.sh [scénarios...] [--branche dossier=branche]... [--jar Nom=fichier.jar]... [--sans Nom]...

Sans rien : tous les scénarios (sauf la charge), avec les jars de distribution/versions.json.
  --branche plugin=etape-4   compile ce dossier depuis cette branche et l'ajoute ou le met à la place du jar publié
  --jar Nuagine=/chemin.jar  utilise ce jar
  --distribution /dossier    utilise tous les jars d'un autre dossier distribution/ (versions.json compris)
  --sans NuagineSpawn        retire ce plugin
  --ensemble 1               nombre de scénarios joués en même temps (3 par défaut)

Scénarios :`); for (const s of tous) console.log(`  ${s.cle.padEnd(14)} ${s.titre}`); process.exit(0);
}
const nomDuJar = jar => { for (const f of ['paper-plugin.yml', 'plugin.yml']) try { return execFileSync('unzip', ['-p', jar, f], { encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] }).match(/^name:\s*'?([\w-]+)/m)[1]; } catch {} throw Error(`${jar} : pas un plugin`); };
for (let i = 0; i < args.length; i++) {
  const [k, v] = (args[i + 1] || '').split('=');
  if (args[i] === '--branche') { const p = compiler(v, k); plugins[nomDuJar(p.jar)] = p; i++; }
  else if (args[i] === '--jar') { plugins[k] = { version: path.basename(v), jar: path.resolve(process.env.INIT_CWD || process.cwd(), v) }; i++; }
  else if (args[i] === '--distribution') { for (const n of Object.keys(plugins)) delete plugins[n]; Object.assign(plugins, publies(path.resolve(process.env.INIT_CWD || process.cwd(), args[i + 1]))); i++; }   // sha256 vérifiés
  else if (args[i] === '--sans') { delete plugins[k]; i++; }
  else if (args[i] === '--ensemble') { ensemble = Math.max(1, +k || 1); i++; }
  else if (args[i].startsWith('--') || !tous.some(s => s.cle === args[i])) { console.error(`Inconnu : ${args[i]} (essais/lancer.sh --aide)`); process.exit(2); }
  else voulus.push(args[i]);
}

class Essai {
  constructor(s) { this.scenario = s; this.port = PORT + tous.indexOf(s) * 10; this.sortie = [`\n== ${s.titre}`]; this.controles = []; this.notes = []; this.serveurs = []; this.robots = []; this.plugins = plugins; this.ancien = ancien; this.journal = path.join(TRAVAIL, `journal-${s.cle}.txt`); fs.writeFileSync(this.journal, ''); }
  /** Les scénarios se jouent en parallèle : chacun s'affiche d'un bloc à la fin, et se suit en direct dans .travail/journal-*.txt. */
  ecrire(t) { this.sortie.push(t); fs.appendFileSync(this.journal, t + '\n'); }
  /** Un contrôle : nom lisible, vrai ou faux, et ce qu'on a obtenu si c'est faux. */
  T(nom, ok, obtenu = '') { ok = !!ok; this.controles.push({ nom, ok, obtenu }); this.ecrire(`  ${ok ? 'ok   ' : 'RATÉ '} ${nom}${ok || obtenu === '' ? '' : `  (obtenu : ${typeof obtenu === 'string' ? obtenu : JSON.stringify(obtenu)})`}`); return ok; }
  note(t) { this.notes.push(t); this.ecrire(`  note  ${t}`); }
  async serveur(o = {}) { const { demarrer = true, ...r } = o, s = new Serveur({ nom: this.scenario.cle + (this.serveurs.length || ''), port: this.port + this.serveurs.length, plugins: this.plugins, ...r }); this.serveurs.push(s); if (demarrer) await s.demarrer(); return s; }
  async robot(srv, nom, o) { const r = new Robot(srv, nom, o); this.robots.push(r); await r.entrer(); return r; }
  /** Prix de vente à la boutique, lu dans le jar testé. */
  prix(objet) { this.boutique ??= execFileSync('unzip', ['-p', this.plugins.Nuagine.jar, 'boutique.yml'], { encoding: 'utf8' }); const m = this.boutique.match(new RegExp(`\\b${objet.toUpperCase()} (\\d+) (\\d+)`)); if (!m) throw Error(`${objet} n'est pas à la boutique`); return +m[2]; }
  /** Ouvre le marché et attend d'y voir cet objet : depuis Nuagine 0.6.1, une annonce n'est visible des autres qu'une fois enregistrée. */
  async offre(r, objet, ms = 20000) { return attendre(async () => { await r.ouvrir('/marche'); return r.case(objet) >= 0; }, ms, 700); }
  /** Crée une île par la commande et attend d'y être, blocs reçus. */
  async ile(srv, r, type = 'cerisier') { if (srv.depuis(/Construction du grand spawn/)) await attendre(() => srv.depuis(/Grand spawn posé/), 90000); await r.dire('/ile creer ' + type); if (!await attendre(() => { const i = srv.ile(r.nom); return i?.ay && r.surIle(i); }, 25000) || !await attendre(() => r.trouver('chest'), 30000)) throw Error(`l'île de ${r.nom} n'apparaît pas`); await W(300); return srv.ile(r.nom); }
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
  const jouer = async s => {
    const manque = (s.besoin || []).filter(n => !plugins[n]);
    if (manque.length) { console.log(`\n== ${s.titre}\n  sauté : il manque ${manque.join(', ')}`); bilans.push({ s, saute: true }); return; }
    const e = new Essai(s), debut = Date.now(); let t;
    try { await Promise.race([s.jouer(e), new Promise((_, non) => { t = setTimeout(() => non(Error('scénario trop long')), (s.minutes || 6) * 60000); })]); } catch (x) { e.T('le scénario va au bout', false, process.env.DEBUG ? x.stack : x.message); }
    clearTimeout(t); await e.finir(); bilans.push({ s, e, duree: Math.round((Date.now() - debut) / 1000) }); console.log(e.sortie.join('\n'));
  };
  require('./banc/paper').paper(); const file = [...liste];
  // une mesure de charge ne se partage pas la machine
  await Promise.all(Array.from({ length: liste.some(s => s.aPart) ? 1 : ensemble }, async () => { while (file.length) await jouer(file.shift()); }));
  bilans.sort((a, b) => tous.indexOf(a.s) - tous.indexOf(b.s));
  const joues = bilans.filter(b => !b.saute), rates = joues.flatMap(b => b.e.controles.filter(c => !c.ok).map(c => ({ s: b.s, ...c }))), n = joues.reduce((x, b) => x + b.e.controles.length, 0);
  console.log('\n===== Résumé =====');
  for (const b of bilans) console.log(b.saute ? `SAUTÉ   ${b.s.titre}` : `${b.e.controles.every(c => c.ok) ? 'RÉUSSI ' : 'RATÉ   '} ${b.s.titre} : ${b.e.controles.filter(c => c.ok).length}/${b.e.controles.length} en ${b.duree} s`);
  if (rates.length) { console.log('\nÀ regarder :'); for (const r of rates) console.log(` - [${r.s.cle}] ${r.nom}${r.obtenu === '' ? '' : ` : ${typeof r.obtenu === 'string' ? r.obtenu : JSON.stringify(r.obtenu)}`}`); console.log(`Consoles complètes : ${path.join(TRAVAIL, 'serveurs')}`); }
  console.log(`\n${rates.length ? `${rates.length} contrôle(s) raté(s) sur ${n}` : `TOUT RÉUSSI (${n} contrôles)`}`); process.exit(rates.length ? 1 : 0);
})();
process.on('unhandledRejection', x => console.error('  [banc] erreur interne :', x));
