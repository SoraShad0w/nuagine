// Le donjon joué seul : déconnexion à chaque salle, mort, objets interdits, puis les gains de la journée et une coupure au coffre.
const { Donjon, W, attendre, M } = require('../aide-7d-donjon');
module.exports = {
  titre: 'Donjon seul : déconnexion à chaque salle, mort, gains du jour, coupure', besoin: ['Nuagine', 'NuagineAventure'], minutes: 18,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), D = new Donjon(e, s); t('les deux copies sont bâties', await D.pret(2));
    const inv = r => r.objets().map(i => i.name + i.count).sort().join();
    const revenirApres = async (r, salle) => { r.couper(); await W(1200); await D.revenir(r); await W(1500); const m = await D.monde(r); await r.dire('/aventure reprendre'); const la = await attendre(async () => await D.monde(r) === 'nuagine_aventure', 8000, 300); await W(2500); const o = await D.etat(r); t(`coupé dans « ${salle} » : au spawn, puis repris au même endroit`, m === 'nuagine_iles' && la && o?.salle === salle, [m, la, o?.salle]); };
    const complet = async () => {
      const a = await D.entrer('Seule'); for (const [o, n] of [['diamond', 3], ['ender_pearl', 4], ['wind_charge', 4], ['chorus_fruit', 4], ['cobblestone', 8]]) await a.recevoir(o, n); const i0 = inv(a);
      t('départ', (await D.partir(a))?.salle === 'seuil'); const p0 = a.pos.clone();
      for (const o of ['ender_pearl', 'wind_charge', 'chorus_fruit']) { await a.tenir(o); a.b.activateItem(); await W(1900); a.b.deactivateItem(); } await a.tenir('cobblestone'); await a.b.placeBlock(a.b.blockAt(a.pos.floored().offset(1, -1, 0)), { x: 0, y: 1, z: 0 }).catch(() => {}); await a.b.tossStack(a.objets('diamond')[0]).catch(() => {}); await W(900);
      t('perle, charge, chorus, bloc et objet jeté : tout est refusé et gardé', inv(a) === i0 && a.pos.distanceTo(p0) < 3, [inv(a), a.pos.distanceTo(p0)]);
      await revenirApres(a, 'seuil'); await D.lanterne(a, 0); t('première salle finie', (await D.etat(a))?.salle === 'carillons'); await revenirApres(a, 'carillons'); t('carillons finis', await D.carillons([a]) > 0); await revenirApres(a, 'puits');
      await D.aller(a, .5, 99, -86); await W(1200); t('monter sans grimper ne compte pas', (await D.etat(a))?.salle === 'puits'); t('puits fini', await D.puits(a)); await revenirApres(a, 'brumes');
      s.dire('kill Seule'); await W(3500); if (await D.monde(a) !== 'nuagine_aventure') { await a.dire('/aventure reprendre'); await W(3000); } t('tué au donjon : rien de perdu, la partie continue', inv(a) === i0 && (await D.etat(a))?.salle === 'brumes', [inv(a), (await D.etat(a))?.salle]);
      t('brumes finies', await D.brumes([a]) >= 0); await revenirApres(a, 'souvenirs'); await D.souvenir(a, 0); await W(700); await revenirApres(a, 'veilleur'); const avant = s.soldeBase('Seule') || 0; t('gardien fini', await D.veilleur([a]) >= 0);
      // déconnexion entre la dernière salle et le coffre : tout est fait, la récompense doit arriver
      a.couper(); await W(1200); await D.revenir(a); await W(1500); if (await D.monde(a) !== 'nuagine_aventure') await a.dire('/aventure reprendre'); await W(25000); const f = D.fiche(a); t('coupé entre la dernière salle et le coffre : 900 pétales quand même', (s.soldeBase('Seule') || 0) - avant === 900 && f.reussites === 1, [(s.soldeBase('Seule') || 0) - avant, f.reussites]); t('affaires intactes à la fin', inv(a) === i0, inv(a));
    };
    const gains = async () => {
      const b = await D.entrer('Riche'), but = async () => { const v = s.soldeBase('Riche') || 0; if (!await D.partir(b)) return 'pas parti'; await D.sauter(b, 5); const n = b.repere(); if (await D.veilleur([b]) < 0) return 'gardien pas fini'; await b.lu(/Le coffre/, 25000, n); await W(700); const g = (s.soldeBase('Riche') || 0) - v; await b.dire('/aventure quitter'); await W(3000); return g; };
      const g = []; for (let k = 0; k < 4; k++) g.push(await but()); t('quatre donjons le même jour : 400 + 500, puis 200, puis rien (600 par jour, prime de première fin à part)', g.join() === '900,200,0,0', g); return b;
    };
    if (!process.env.ABSENT) await Promise.all([complet(), gains()]);      // ABSENT=1 : seulement la fin du scénario
    // absent quand le coffre s'ouvre : de retour avant la fermeture, puis de retour après
    const ouvre = D.c.fin.coffre / 20, absent = async (nom, attente, apresFermeture) => {
      const r = await D.entrer(nom), v = s.soldeBase(nom) || 0; let parti = null; for (let k = 0; !parti && k < 6; k++) { parti = await D.partir(r); if (!parti) await W(5000); } if (!parti) return t(`${nom} : parti`, false, r.dit.slice(-3)); await D.sauter(r, 4);      // la copie précédente est peut-être encore en remise à neuf : file d'attente
      await D.souvenir(r, 0); await W(600);      // la salle d'avant est vraiment réussie : « sauter » n'enregistre pas de point de reprise
      if (await D.veilleur([r]) < 0) return t(`${nom} : gardien fini`, false); r.couper(); await W(attente * 1000); await D.revenir(r); await W(4500); const n = r.repere();
      if (!apresFermeture) { await r.dire('/aventure reprendre'); await W(6000); return t('de retour après l\'ouverture du coffre : 900 pétales', (s.soldeBase(nom) || 0) - v === 900, (s.soldeBase(nom) || 0) - v); }
      const p = (s.soldeBase(nom) || 0) - v, dit = r.dit.find(m => m.includes('Repartir') || m.includes('Reprendre')); if (p === 900) return t('de retour après la fermeture : payé', true); const o = await D.partir(r); e.note(`de retour après la fermeture : ${p} pétales, repart de « ${o?.salle} »`); if (o?.salle !== 'veilleur') return t('de retour après la fermeture : la dernière salle est gardée', false, [p, o?.salle, dit]); await D.veilleur([r]); await r.lu(/Le coffre/, 25000, n); await W(700); t('de retour après la fermeture : dernière salle à refaire, puis 900 pétales, une fois', (s.soldeBase(nom) || 0) - v === 900, (s.soldeBase(nom) || 0) - v);
    };
    await Promise.all([absent('Tard', ouvre + 8, false), absent('TresTard', ouvre + 100, true)]);
    // coupure brutale juste après l'ouverture du coffre
    const c = await D.entrer('Coupee'); const v = s.soldeBase('Coupee') || 0; await D.partir(c); await D.sauter(c, 5); const n = c.repere(); await D.veilleur([c]); const vu = await c.lu(/Le coffre/, 25000, n); await W(300); await s.tuer(); await W(500); await s.demarrer(); await W(5000); await D.revenir(c); await W(1500);
    t('coupure à l\'ouverture du coffre : payé une fois, et compté', vu && (s.soldeBase('Coupee') || 0) - v === 900 && D.fiche(c).reussites === 1, [(s.soldeBase('Coupee') || 0) - v, D.fiche(c).reussites]); t('revenu au spawn', await D.monde(c) === 'nuagine_iles');
    await D.partir(c); await D.sauter(c, 5); const n2 = c.repere(), v2 = s.soldeBase('Coupee'); await D.veilleur([c]); await c.lu(/Le coffre/, 25000, n2); await W(700); t('donjon suivant : 200, la première fin n\'est pas repayée', s.soldeBase('Coupee') - v2 === 200, s.soldeBase('Coupee') - v2);
  }
};
