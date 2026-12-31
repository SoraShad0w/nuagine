// Raccourcis communs aux achats depuis l'Arbre-cœur.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { Robot } = require('../banc/robot');
const PRIX = { zone: [2500, 7500, 20000], equipe: [3000, 8000, 25000], generateur: [1500, 6000, 20000] };
module.exports = {
  PRIX,
  /** Zone, équipe et minerais sans niveau d'île demandé ; cultures garde le sien, pour jouer un refus. */
  regler(s) { const f = s.fichier('plugins', 'NuagineAmeliorations', 'config.yml'), y = fs.readFileSync(f, 'utf8'); fs.writeFileSync(f, y.replace(/^  (zone|equipe|generateur): \[.*\]/gm, l => l.replace(/(\d+) (\d+) \d+/g, '$1 $2 0'))); s.dire('nuagine recharger'); },
  lire(s, r) { const l = (espace, id) => JSON.parse(s.sql('SELECT json FROM donnees WHERE espace=? AND cle=?', espace, id)[0]?.json || 'null'), id = '' + s.ile(r.nom).id; return { am: l('NuagineAmeliorations', id) || {}, arbre: l('NuagineArbre', id), solde: s.soldeBase(r.nom), taille: s.ile(r.nom).taille }; },
  async planter(s, r) { await r.ouvrir('/ile arbre'); await r.appuyer('Planter la graine'); await r.b.look(-Math.PI / 2, -.35, true); await W(900); r.b.swingArm('right'); return r.lu('est planté', 6000); },
  async argent(s, r, n) { s.dire(`nuagine argent ${r.nom} definir ${n}`); return attendre(() => s.soldeBase(r.nom) === n, 8000); },
  /** Ouvre la confirmation d'une branche ; rend la case de « Confirmer », ou -1 si l'achat est refusé. */
  async proposer(r, branche, cmd = '/ile arbre') { await r.fermer(); await r.ouvrir(cmd); const k = (r.menu?.cases || []).findIndex(i => i && Robot.nomDe(i).startsWith(branche)); if (k < 0) throw Error('pas de ' + branche + ' : ' + r.boutons()); r.clicBrut(k); await attendre(() => r.case('Confirmer') >= 0, 2500); return r.case('Confirmer'); }
};
