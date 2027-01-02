// Outils des essais de l'Arbre-cœur sur le banc de Qualité : planter, acheter, offrir, lire la base. À copier dans essais/banc/ (voir iles/README.md).
const fs = require('fs'), { execFileSync } = require('child_process'), { W, attendre } = require('./outils'), { Robot } = require('./robot');
const CLES = ['zone', 'equipe', 'generateur', 'cultures'], NOMS = ['Zone', 'Équipe', 'Minerais', 'Cultures'], AMB = { 2: ['cerisier', 'Pluie de cerisier', 6000], 4: ['lucioles', 'Nuit des lucioles', 17500], 5: ['flocons', 'Premiers flocons', 2000], 6: ['aube', 'Aube éternelle', 23600] };
const PRIX = { zone: [2500, 7500, 20000, 60000, 150000], equipe: [3000, 8000, 25000, 75000], generateur: [1500, 6000, 20000, 60000, 160000], cultures: [2000, 8000, 25000, 80000] };
/** Ambiances méritées à cet âge. */
const dues = age => Object.entries(AMB).filter(([a]) => +a <= age).map(([, v]) => v[0]), ageDes = n => 1 + [1, 4, 8, 12, 16].filter(x => n >= x).length;
/** Serveur dont les améliorations ne demandent pas de niveau d'île : seul réglage changé. */
async function serveur(e, o = {}) {
  const s = await e.serveur({ ...o, demarrer: false }), jar = (o.plugins || e.plugins).NuagineAmeliorations.jar, c = execFileSync('unzip', ['-p', jar, 'config.yml'], { encoding: 'utf8' }); fs.mkdirSync(s.fichier('plugins', 'NuagineAmeliorations'));
  fs.writeFileSync(s.fichier('plugins', 'NuagineAmeliorations', 'config.yml'), c.replace(/^(  (?:zone|equipe|generateur|cultures): )\[(.*)\]/gm, (_, a, l) => a + '[' + l.split(', ').map(x => x.replace(/ \d+$/, ' 0')).join(', ') + ']')); await s.demarrer(); return s;
}
const base = (s, espace, cle) => { const l = s.sql('SELECT json FROM donnees WHERE espace=? AND cle=?', espace, '' + cle)[0]; return l && JSON.parse(l.json); };
const ids = (s, nom) => s.sql('SELECT id,json FROM iles').find(x => JSON.parse(x.json).nomChef === nom)?.id;
const lire = (s, nom) => { const id = ids(s, nom), a = base(s, 'NuagineArbre', id), m = base(s, 'NuagineAmbiance', id) || {}, n = base(s, 'NuagineAmeliorations', id) || {}; return { id, age: a?.age, tour: a?.tour, arbre: a, niveaux: CLES.map(c => n[c] || 0), acquis: m.acquis || [], choix: m.choix, dons: base(s, 'NuagineArbre', 'don/' + id), petales: base(s, 'NuagineArbre', 'petales/' + id) }; };
/** Heure du ciel montrée à ce joueur. */
const espion = r => { r.h = null; r.b._client.on('update_time', d => r.h = { jour: ((Number(d.time) % 24000) + 24000) % 24000, court: d.tickDayTime }); };
const ciel = (r, t, ms = 4000) => attendre(() => r.h && !r.h.court && Math.abs(r.h.jour - t) < 3, ms);
/** Compté par le serveur : le robot voit mal son sac quand un menu est ouvert. */
const sac = async (s, r, o) => { const n = s.lignes.length, x = new RegExp(`Found (\\d+) matching item\\(s\\) on player ${r.nom}\\b|No items were found on player ${r.nom}\\b`); s.dire(`clear ${r.nom} ${o} 0`); const l = await attendre(() => s.depuis(x, n), 4000); return l ? +(l.match(x)[1] || 0) : NaN; };
const estLoin = r => Math.abs(r.pos.x) + Math.abs(r.pos.z) > 200, chezSoi = async r => { await r.dire('/ile'); await attendre(() => estLoin(r), 12000); await W(1200); };
const donner = async (s, r, o) => { for (const [k, n] of Object.entries(o)) s.dire(`give ${r.nom} ${k} ${n}`); await W(500); };
const argent = async (s, r, n) => { s.dire(`nuagine argent ${r.nom} definir ${n}`); await W(300); };
/** Aplanit le coin, ouvre la graine, vise cinq blocs plus loin et plante. */
async function planter(s, r) {
  const E = 'execute in minecraft:nuagine_iles run ', p = r.pos.floored(), y = p.y; s.dire(E + `fill ${p.x - 2} ${y - 1} ${p.z - 3} ${p.x + 8} ${y - 1} ${p.z + 3} grass_block`); s.dire(E + `fill ${p.x - 2} ${y} ${p.z - 3} ${p.x + 8} ${y + 5} ${p.z + 3} air`); s.dire(E + `tp ${r.nom} ${p.x + .5} ${y} ${p.z + .5}`); await W(700);
  await r.ouvrir('/ile arbre'); const lignes = r.menu.cases.map(i => Robot.lignesDe(i).join(' ')).join(' '); await r.appuyer('Planter la graine'); const n = r.repere(); await r.lu("Regarde l'endroit", 4000);
  for (let k = 0; k < 14; k++) { r.b._client.write('look', { yaw: -90, pitch: Math.atan2(1.62, 5) * 57.2958, flags: { onGround: true, hasHorizontalCollision: false } }); await W(50); }
  r.b.swingArm('right'); return { ok: await r.lu('est planté', 5000), graine: lignes };
}
/** Ouvre la confirmation d'achat ; « valider » clique oui. */
async function choisir(r, k) { await r.ouvrir('/ile arbre'); await r.cliquer('Branche ' + NOMS[k]); }
const valider = r => r.clicBrut(r.menu.cases.findIndex(i => /Oui|Confirmer/i.test(Robot.nomDe(i))));
async function acheter(s, r, k) { const v = lire(s, r.nom).niveaux[k]; await choisir(r, k); await valider(r); const ok = await attendre(() => lire(s, r.nom).niveaux[k] === v + 1, 5000); await W(350); await r.fermer(); return ok; }
/** Ouvre les envies ; offre celle-ci. Renvoie vrai si la confirmation (or, diamant, pétales) a été donnée. */
async function offrir(r, envie) { await r.ouvrir('/ile arbre'); await r.cliquer('Ses envies'); await r.clicBrut(r.case(envie)); await attendre(() => r.menu?.cases.some(i => /Oui|Confirmer/i.test(Robot.nomDe(i))), 400); if (r.menu?.cases.some(i => /Oui|Confirmer/i.test(Robot.nomDe(i)))) { await valider(r); return true; } return false; }
const grandir = async r => { await r.ouvrir('/ile arbre'); await r.cliquer('Ses envies'); await r.clicBrut(r.case("Faire grandir l'arbre")); };
/** État de chaque ambiance dans le menu : nom -> « Active », « Débloquée » ou « fermée ». */
async function ambiances(r) { await r.ouvrir('/ile ambiance'); const o = {}; for (const [c, n] of Object.values(AMB)) { const i = r.menu.cases.find(x => x && Robot.nomDe(x) === n), t = Robot.lignesDe(i).join(' '); o[c] = /Active en ce moment/.test(t) ? 'active' : /Pas encore/.test(t) ? 'fermée' : /Débloquée/.test(t) ? 'ouverte' : t; } await r.fermer(); return o; }
async function allumer(r, cle) { await r.ouvrir('/ile ambiance'); await r.cliquer(Object.values(AMB).find(v => v[0] === cle)[1]); await r.fermer(); }
const egal = (a, b) => JSON.stringify(a) === JSON.stringify(b);
module.exports = { W, attendre, Robot, CLES, NOMS, AMB, PRIX, dues, ageDes, serveur, base, ids, lire, espion, ciel, sac, estLoin, chezSoi, donner, argent, planter, choisir, valider, acheter, offrir, grandir, ambiances, allumer, egal };
