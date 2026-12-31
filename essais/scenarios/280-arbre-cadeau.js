// Le cadeau d'un âge doit arriver même si le chef quitte l'île ou le serveur pendant les 6 secondes d'animation. Témoin : il reste.
const { W, attendre } = require('../banc/outils'), { chezSoi } = require('../aide/objets'), { Robot } = require('../banc/robot'), { lire, planter } = require('../aide/arbre');
module.exports = {
  titre: 'Arbre-cœur : cadeau reçu même si on part pendant l\'animation', besoin: ['Nuagine', 'NuagineArbre', 'NuagineAmbiance'], minutes: 4,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), R = []; for (const nom of ['Reste', 'AuSpawn', 'Deconnecte']) { const [r] = await chezSoi(e, s, nom); await planter(s, r); R.push(r); }
    const viser = (r, re) => (r.menu?.cases || []).findIndex(i => i && re.test(Robot.lignesDe(i).join(' '))), envies = async r => { await r.fermer(); await r.ouvrir('/ile arbre'); await r.cliquer('Ses envies'); };
    const cadeau = async r => { await r.fermer(); await r.ouvrir('/ile ambiance'); const v = (r.menu?.cases || []).some(i => i && /Pluie de cerisier/.test(Robot.nomDe(i)) && /Débloquée|Active/.test(Robot.lignesDe(i).join(' '))); await r.fermer(); return v; };
    await Promise.all(R.map(async r => { for (const q of ['coal', 'oak_log', 'wheat']) s.dire(`give ${r.nom} ${q} 32`); await W(600); for (const re of [/charbons/, /bûches/, /blés/]) { await envies(r); r.clicBrut(viser(r, re)); await W(900); } await r.fermer(); })); await W(13000);
    await Promise.all(R.map(async r => { await envies(r); r.clicBrut(r.case('Faire grandir')); await W(1500); if (r.nom === 'AuSpawn') await r.dire('/spawn'); if (r.nom === 'Deconnecte') await r.sortir(); })); await W(11000); await R[2].entrer(); await W(1500);
    const ages = R.map(r => lire(s, r).arbre.age), dit = R.map(r => r.dit.some(m => /Ton arbre a grandi/.test(m))), c = []; for (const r of R) c.push(await cadeau(r)); e.note(`âges ${ages} ; annonce reçue ${dit} ; cadeau ${c}`);
    t('les trois arbres ont l\'âge 2', ages.join() === '2,2,2', ages); t('témoin resté : cadeau reçu', c[0], c); t('parti au spawn : cadeau reçu', c[1], c); t('déconnecté : cadeau reçu', c[2], c);
    for (const r of R) await r.dire('/ile'); await W(12000); const d = []; for (const r of R) d.push(await cadeau(r)); for (const r of R) await r.sortir(); await s.redemarrer(); const f = []; for (const r of R) { await r.entrer(); await W(1500); f.push(await cadeau(r)); } e.note(`revenus sur l'île depuis 12 s : ${d} ; après un redémarrage : ${f}`); t('après un redémarrage : tous l\'ont', f.every(Boolean), f);
  }
};
