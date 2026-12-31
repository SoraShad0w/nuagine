// Départ du chef, coupure brutale et arrêt normal pendant un achat depuis l'arbre : payé et reçu, ou ni l'un ni l'autre.
const { W } = require('../banc/outils'), { chezSoi } = require('../aide/objets'), { PRIX, regler, lire, planter, argent, proposer } = require('../aide/arbre');
module.exports = {
  titre: 'Arbre-cœur : départ, coupure et arrêt pendant un achat', besoin: ['Nuagine', 'NuagineArbre', 'NuagineAmeliorations'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); regler(s); const [a] = await chezSoi(e, s, 'Pressee'); await planter(s, a); const CAS = [['equipe', 'Branche Équipe'], ['zone', 'Branche Zone'], ['generateur', 'Branche Minerais']]; let n = 0;
    for (const [quoi, ms, faire] of [['départ aussitôt', 0, 'part'], ['départ', 60, 'part'], ['kill -9 aussitôt', 0, 'tue'], ['kill -9', 40, 'tue'], ['kill -9', 150, 'tue'], ['arrêt normal aussitôt', 0, 'stop'], ['arrêt normal', 60, 'stop']]) {
      const [cle, nom] = CAS[n++ % 3]; await argent(s, a, 500000); await W(700); const avant = lire(s, a), v = avant.am[cle] || 0, k = await proposer(a, nom); if (k < 0) { t(`${quoi} ${ms} ms : la confirmation s'ouvre`, false, a.boutons()); continue; } a.clicBrut(k); if (ms) await W(ms);
      if (faire === 'part') { await a.sortir(); await W(2500); } else { if (faire === 'tue') await s.tuer(); else { s.dire('stop'); await s.fin; } a.sorti = true; await s.demarrer(); await W(1500); }
      const l = lire(s, a), recu = (l.am[cle] || 0) - v, paye = 500000 - l.solde, somme = Object.values(l.am).reduce((x, y) => x + y, 0), vu = l.arbre.niveaux.reduce((x, y) => x + y, 0);
      e.note(`${quoi} ${ms} ms, ${cle} ${v} : ${recu ? 'acheté' : 'pas acheté'}, payé ${paye}`); t(`${quoi} ${ms} ms : payé et reçu, ou ni l'un ni l'autre ; l'arbre est d'accord`, (recu === 1 && paye === PRIX[cle][v] || recu === 0 && paye === 0) && vu === somme && l.arbre.age >= avant.arbre.age, [recu, paye, l.am, l.arbre]); await a.entrer(); await a.dire('/ile'); await W(3500);
    }
  }
};
