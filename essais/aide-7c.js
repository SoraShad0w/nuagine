// Gestes communs aux scénarios 150 à 199 (deuxième sortie). Le banc lui-même n'est pas modifié.
const fs = require('fs'), { execFileSync } = require('child_process'), { W, attendre } = require('./banc/outils'), { Robot } = require('./banc/robot');
const NEUFS = ['Nuagine', 'NuagineNiveaux', 'NuagineAmeliorations', 'NuagineMetiers', 'NuagineQuetes'], ILES = 'execute in minecraft:nuagine_iles run ';
const lisse = t => String(t).replace(/[\s\u00a0\u202f]/g, ' ');
/** Fixe un solde et attend qu'il soit écrit dans la base. */
const argent = async (s, r, n) => { s.dire(`nuagine argent ${r.nom} definir ${n}`); if (!await attendre(() => s.soldeBase(r.nom) === n, 4000)) throw Error('solde non fixé : ' + r.nom); };
/** Données d'un plugin dans la base : { clé: valeur }. */
const donnees = (s, espace) => Object.fromEntries(s.sql('SELECT cle,json FROM donnees WHERE espace=?', espace).map(x => [x.cle, JSON.parse(x.json)]));
const jarre = (jar, f) => execFileSync('unzip', ['-p', jar, f], { encoding: 'utf8', maxBuffer: 1 << 26 });
const version = jar => (() => { try { return jarre(jar, 'paper-plugin.yml'); } catch { return jarre(jar, 'plugin.yml'); } })().match(/^version:\s*'?([\w.-]+)/m)[1];
/** Texte de l'infobulle d'un bouton du menu ouvert. */
const infos = (r, quoi) => { const k = r.case(quoi); return k < 0 ? '' : lisse(Robot.lignesDe(r.menu.cases[k]).join(' | ')); };
const vider = async r => { await r.fermer(); r.srv.dire(`clear ${r.nom}`); await attendre(() => !r.objets().length, 4000); };
/** Montant versé par la prochaine vente de ce joueur, lu au journal (le solde bouge aussi avec les quêtes). */
const verse = async (r, f, ms = 4000) => { const n = r.srv.lignes.length; await f(); const l = await attendre(() => r.srv.depuis(new RegExp(`Vente : ${r.nom} `), n), ms); return l ? +l.match(/\} \+(\d+)/)[1] : null; };
/** Donne n diamants (40 pétales pièce), lit le menu, vend tout : { annonce, recu }. */
const vendre = async (r, n, objet = 'diamond') => {
  await vider(r); for (let q = n; q > 0; q -= 2304) await r.recevoir(objet, Math.min(q, 2304)); await r.ouvrir('/vendre'); const annonce = infos(r, 'Tout vendre'), recu = await verse(r, () => r.appuyer('Tout vendre')); await r.fermer();
  return { annonce, dit: +(annonce.match(/Tu gagnes : ([\d ]+)/)?.[1].replace(/ /g, '') ?? NaN), recu };
};
const inviter = async (chef, b) => { await chef.demander('/ile inviter ' + b.nom, 'Invitation envoyée'); await b.demander('/ile accepter ' + chef.nom, 'rejoint'); await attendre(() => b.surIle(b.srv.ile(chef.nom)), 8000); await W(300); };
/** Pose des blocs de valeur près de l'arrivée, recompte par le menu et attend le résultat en base. */
const recompter = async (s, r) => { const i = s.ile(r.nom), avant = JSON.stringify(donnees(s, 'NuagineNiveaux')[i.id]), n = r.repere(); await r.ouvrir('/ile niveau'); await r.appuyer('Calculer le niveau'); const m = await r.lu(/Ton île (est au|passe au)|Attends encore/, 20000, n); await W(300); await r.fermer(); return { message: m, avant, ...donnees(s, 'NuagineNiveaux')[i.id] }; };
const monter = async (s, r, blocs = 20) => { const i = s.ile(r.nom); s.dire(`${ILES}fill ${i.x + 10} 90 ${i.z + 10} ${i.x + 9 + blocs} 90 ${i.z + 10} netherite_block`); await W(300); return recompter(s, r); };
/** Vrai si toutes les nouvelles versions sont en service depuis le dernier démarrage. */
const actives = (s, plugins) => Object.entries(plugins).filter(([n, p]) => !s.depuis(new RegExp(`Enabling ${n} v${version(p.jar).replace(/\./g, '\\.')}\\s*$`))).map(([n]) => n);
/** Démarre avec une horloge décalée de tant de secondes (demande gcc). */
const demarrerA = (s, decalage) => { const lib = s.fichier('horloge.so'); if (!fs.existsSync(lib)) execFileSync('gcc', ['-shared', '-fPIC', '-O2', '-o', lib, require('path').join(__dirname, 'horloge-7c.c'), '-ldl']); Object.assign(process.env, { LD_PRELOAD: lib, DECALAGE: String(decalage) }); try { return s.demarrer(); } finally { delete process.env.LD_PRELOAD; delete process.env.DECALAGE; } };
/** Premier démarrage : attend que le grand spawn soit posé, le serveur est lent pendant ce temps. */
const calme = async s => { if (!await attendre(() => s.depuis(/Grand spawn posé/), 120000, 200)) throw Error('le spawn ne se pose pas'); await W(1500); };
/** Comme e.ile, mais patient : sur une machine chargée une île peut mettre plus de 25 s. */
const creer = async (s, r) => { await r.dire('/ile creer cerisier'); if (!await attendre(() => { const i = s.ile(r.nom); return i?.ay && r.surIle(i); }, 90000, 200) || !await attendre(() => r.trouver('chest'), 30000)) throw Error(`l'île de ${r.nom} n'apparaît pas`); await W(500); return s.ile(r.nom); };
module.exports = { calme, creer, NEUFS, ILES, W, attendre, lisse, argent, donnees, jarre, version, infos, vider, verse, vendre, inviter, recompter, monter, actives, demarrerA, Robot };
