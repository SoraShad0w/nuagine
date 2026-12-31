// Paper de référence : version et somme de contrôle figées, pour que tout le monde teste la même chose.
const fs = require('fs'), path = require('path'), crypto = require('crypto'), { execFileSync } = require('child_process');
const VERSION = '1.21.11', BUILD = 133, SHA256 = '2b1e11c038d4ea44d7932c3bbd00c41b120f7e5b7824dd008fdc4dd18e5e8db1';
const URL_PAPER = `https://fill-data.papermc.io/v1/objects/${SHA256}/paper-${VERSION}-${BUILD}.jar`;
const TRAVAIL = path.join(__dirname, '..', '.travail'), CACHE = path.join(TRAVAIL, 'cache');
const somme = f => crypto.createHash('sha256').update(fs.readFileSync(f)).digest('hex');

/** Renvoie le chemin d'un jar Paper vérifié, téléchargé la première fois seulement. */
function paper() {
  fs.mkdirSync(CACHE, { recursive: true });
  const jar = path.join(CACHE, `paper-${VERSION}-${BUILD}.jar`);
  if (!fs.existsSync(jar) || somme(jar) !== SHA256) {
    console.log(`Téléchargement de Paper ${VERSION} build ${BUILD}...`);
    execFileSync('curl', ['-fsSL', '--retry', '3', '-o', jar + '.tmp', URL_PAPER], { stdio: 'inherit' });
    if (somme(jar + '.tmp') !== SHA256) { fs.rmSync(jar + '.tmp'); throw Error('Paper téléchargé mais somme de contrôle fausse : fichier supprimé.'); }
    fs.renameSync(jar + '.tmp', jar);
  }
  // Un seul déballage, avant tout serveur : trois serveurs qui déballent en même temps dans le même cache s'abîment.
  const fait = path.join(CACHE, `deballe-${BUILD}`);
  if (!fs.existsSync(fait)) { console.log('Déballage de Paper...'); execFileSync('java', ['-Dpaperclip.patchonly=true', '-jar', jar], { cwd: CACHE, stdio: 'ignore' }); fs.writeFileSync(fait, ''); }
  return jar;
}
module.exports = { paper, somme, TRAVAIL, CACHE, VERSION, BUILD };
