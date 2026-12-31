// D'où viennent les plugins testés : distribution/ (par défaut), un ancien jar, ou une branche compilée.
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const { somme, TRAVAIL } = require('./paper');
const DEPOT = path.join(__dirname, '..', '..'), DIST = path.join(DEPOT, 'distribution');
const git = (...a) => execFileSync('git', ['-C', DEPOT, ...a], { encoding: 'utf8' }).trim();

/** Jars annoncés par versions.json, empreintes vérifiées : { Nuagine: {version, jar}, ... } */
function publies(dossier = DIST) {
  const m = {};
  for (const p of JSON.parse(fs.readFileSync(path.join(dossier, 'versions.json'), 'utf8')).plugins) {
    const jar = path.join(dossier, p.fichier);
    if (somme(jar) !== p.sha256) throw Error(`${p.fichier} ne correspond pas à versions.json : le serveur refuserait de l'installer.`);
    m[p.nom] = { version: p.version, jar };
  }
  return m;
}
/** Un jar précis de distribution/, par exemple ancien('Nuagine', '0.3.1'). */
function ancien(nom, version) {
  const jar = path.join(DIST, `${nom}-${version}.jar`);
  if (!fs.existsSync(jar)) throw Error(`${path.basename(jar)} n'est pas dans distribution/`);
  return { version, jar };
}
/** Compile branche:dossier dans un arbre de travail séparé, sans toucher au dépôt. Renvoie { version, jar }. */
function compiler(branche, dossier) {
  const ref = [`origin/${branche}`, branche].find(r => { try { git('rev-parse', '--verify', '-q', r + '^{commit}'); return true; } catch { return false; } });
  if (!ref) throw Error(`Branche inconnue : ${branche} (git fetch ?)`);
  const sha = git('rev-parse', '--short', ref), arbre = path.join(TRAVAIL, 'sources', sha);
  if (!fs.existsSync(arbre)) { fs.mkdirSync(path.dirname(arbre), { recursive: true }); git('worktree', 'prune'); git('worktree', 'add', '--detach', '-f', arbre, sha); }
  const gradlew = path.join(arbre, 'plugin', 'gradlew');
  console.log(`Compilation de ${dossier} (${ref}, ${sha})...`);
  execFileSync('sh', [gradlew, '-q', '-p', path.join(arbre, dossier), 'jar'], { stdio: 'inherit' });
  const libs = path.join(arbre, dossier, 'build', 'libs'), jars = fs.readdirSync(libs).filter(f => f.endsWith('.jar'));
  if (jars.length !== 1) throw Error(`${dossier} : un seul jar attendu, trouvé ${jars.join(', ') || 'aucun'}`);
  return { version: `${ref}@${sha}`, jar: path.join(libs, jars[0]) };
}
module.exports = { publies, ancien, compiler, DEPOT, DIST };
