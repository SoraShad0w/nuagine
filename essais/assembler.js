// Compile tous les plugins d'une branche dans un seul dossier, prêt pour « lancer.sh --distribution ».
// node essais/assembler.js <commit ou branche> [--remplace chemin/dans/le/depot=/fichier]... [--sans dossier]...
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process'), { DEPOT, DIST } = require('./banc/plugins'), { somme, TRAVAIL } = require('./banc/paper');
const [ref, ...reste] = process.argv.slice(2); if (!ref) { console.log(fs.readFileSync(__filename, 'utf8').split('\n').slice(0, 2).join('\n')); process.exit(1); }
const git = (...a) => execFileSync('git', ['-C', DEPOT, ...a], { encoding: 'utf8' }).trim(), sha = git('rev-parse', '--short', ref + '^{commit}'), remplace = [], sans = [];
for (let i = 0; i < reste.length; i += 2) reste[i] === '--remplace' ? remplace.push(reste[i + 1].split('=')) : reste[i] === '--sans' ? sans.push(reste[i + 1]) : (() => { throw Error('option inconnue : ' + reste[i]); })();
const arbre = path.join(TRAVAIL, 'sources', 'lot-' + sha), lot = path.join(TRAVAIL, 'lots', sha + (remplace.length ? '-modifie' : ''));
if (!fs.existsSync(arbre)) { git('worktree', 'prune'); git('worktree', 'add', '--detach', '-f', arbre, sha); } git('-C', arbre, 'checkout', '-q', '--', '.');
for (const [ou, f] of remplace) { if (!fs.existsSync(path.join(arbre, ou))) throw Error(ou + ' n\'existe pas dans ' + sha); fs.copyFileSync(f, path.join(arbre, ou)); }
fs.rmSync(lot, { recursive: true, force: true }); fs.mkdirSync(lot, { recursive: true });
const lus = Object.fromEntries(JSON.parse(fs.readFileSync(path.join(DIST, 'versions.json'), 'utf8')).plugins.map(p => [p.nom, p])), plugins = [];
const dossiers = git('ls-tree', '-r', '--name-only', sha).split('\n').filter(f => f.endsWith('build.gradle.kts') && !f.startsWith('interface/')).map(path.dirname).filter(d => !sans.some(s => d === s || d.startsWith(s + '/')));
for (const d of dossiers.sort((a, b) => (b === 'plugin') - (a === 'plugin'))) {
  execFileSync('sh', [path.join(arbre, 'plugin', 'gradlew'), '-q', '-p', path.join(arbre, d), 'jar'], { stdio: ['ignore', 'ignore', 'pipe'] });
  const libs = path.join(arbre, d, 'build', 'libs'), jar = path.join(libs, fs.readdirSync(libs).filter(f => f.endsWith('.jar'))[0]), nom = path.basename(jar, '.jar'), version = fs.readFileSync(path.join(arbre, d, 'build.gradle.kts'), 'utf8').match(/version *= *"([^"]+)"/)[1], fichier = `${nom}-${version}.jar`;
  // même version que le jar publié : on garde le jar publié, c'est lui que les joueurs ont déjà
  const garde = lus[nom]?.version === version; fs.copyFileSync(garde ? path.join(DIST, lus[nom].fichier) : jar, path.join(lot, fichier)); plugins.push({ nom, version, fichier, sha256: somme(path.join(lot, fichier)) });
  if (garde) { const c = f => execFileSync('unzip', ['-v', f], { encoding: 'utf8' }).split('\n').map(l => l.trim().split(/\s+/)).filter(x => x.length === 8 && !x[7].endsWith('/')).map(x => x[6] + x[7]).sort().join(); if (c(jar) !== c(path.join(lot, fichier))) console.log(`ATTENTION ${nom} ${version} : le code a changé, mais pas la version`); }
  console.log(`${garde ? 'publié ' : 'nouveau'} ${fichier}`);
}
fs.writeFileSync(path.join(lot, 'versions.json'), JSON.stringify({ plugins }, null, 2)); console.log(`${plugins.length} plugins de ${sha} dans ${lot}`);
