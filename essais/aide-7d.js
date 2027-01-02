// Gestes communs aux scénarios 200 à 249 (Grand Nuage). Le banc lui-même n'est pas modifié.
const fs = require('fs'), { execFileSync } = require('child_process'), { W, attendre } = require('./banc/outils');
const lire = f => { try { return JSON.parse(fs.readFileSync(f, 'utf8')); } catch { return null; } };
const nuage = s => s.fichier('plugins', 'NuagineNuage', 'nuage.json'), depenses = s => s.fichier('plugins', 'NuagineNuage', 'depenses.json');
const etat = s => lire(nuage(s)) || { donneurs: {}, avance: [0, 0, 0], etape: 0 };
/** Un donneur : gagnees, depensees et gouttes (solde), d'après les fichiers. */
const donneur = (s, nom) => { const x = etat(s), y = lire(depenses(s)) || {}, k = Object.entries(x.donneurs).find(([, d]) => d.nom === nom); if (!k) return { points: 0, gagnees: 0, depensees: 0, gouttes: 0, cadeaux: {}, parEtape: {} }; const dep = y.partie === x.partie && y.par?.[k[0]] || 0; return { ...k[1], gagnees: k[1].gouttes, depensees: dep, gouttes: k[1].gouttes - dep }; };
/** Pose config.yml du nuage avant le premier démarrage, avec quelques valeurs changées. */
const regler = (s, jar, o) => { let c = execFileSync('unzip', ['-p', jar, 'config.yml'], { encoding: 'utf8' }); for (const [k, v] of Object.entries(o)) { const n = c.replace(new RegExp(`^${k}:.*$`, 'm'), `${k}: ${v}`); if (n === c) throw Error('réglage inconnu : ' + k); c = n; } fs.mkdirSync(s.fichier('plugins', 'NuagineNuage'), { recursive: true }); fs.writeFileSync(s.fichier('plugins', 'NuagineNuage', 'config.yml'), c); };
const pose = s => attendre(() => s.depuis(/Nuage au moment \d+ : \d+ blocs/), 90000, 200);
/** Attend que nuage.json soit réécrit après cet instant, puis que le point soit fini. */
const enregistre = async (s, depuis = Date.now(), ms = 30000) => { const ok = await attendre(() => fs.statSync(nuage(s)).mtimeMs > depuis, ms, 100); await W(400); return ok; };
/** Attend qu'aucune écriture n'ait eu lieu depuis onze secondes : plus rien n'est en attente. */
const repos = s => { const t = Date.now(); return attendre(() => { let m = 0; try { m = fs.statSync(nuage(s)).mtimeMs; } catch {} return Date.now() - Math.max(t, m) > 11000; }, 60000, 200); };
/** Tous les robots entrent, par petits groupes. */
const entrer = async (e, s, noms, o) => { const r = []; for (let i = 0; i < noms.length; i += 4) r.push(...await Promise.all(noms.slice(i, i + 4).map(n => e.robot(s, n, o)))); return r; };
const clic = (r, quoi, bouton = 1) => { const k = r.case(quoi); return k < 0 ? null : r.clicBrut(k, bouton); };
module.exports = { fs, W, attendre, etat, donneur, regler, pose, enregistre, repos, entrer, clic, nuage, depenses };
