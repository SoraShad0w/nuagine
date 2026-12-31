// Le week-end : passage à minuit du vendredi au samedi puis du dimanche au lundi, menu ouvert, limite du jour, objectif divisé par deux.
const { demarrerA } = require('../aide-7c'), { fs, W, attendre, etat, donneur, pose, nuage, repos, clic } = require('../aide-7d'), { Robot } = require('../banc/robot');
/** Prochain minuit de Paris qui ouvre ce jour (0 = dimanche), en ms. */
const minuit = jour => { let d = Math.ceil(Date.now() / 3600000) * 3600000; for (;; d += 3600000) { const p = Object.fromEntries(new Intl.DateTimeFormat('en-US', { timeZone: 'Europe/Paris', weekday: 'short', hour: '2-digit', hourCycle: 'h23' }).formatToParts(new Date(d)).map(x => [x.type, x.value])); if (p.weekday === jour && p.hour === '00') return d; } };
module.exports = {
  titre: 'Grand Nuage : le week-end, à minuit pile', besoin: ['Nuagine', 'NuagineNuage'], minutes: 13,
  async jouer(e) {
    const t = e.T.bind(e);
    const passage = async (jour, avantDouble, vieux) => {
      const s = await e.serveur(); await pose(s); const nom = jour + (vieux ? 'Vieux' : 'Neuf'), r0 = await e.robot(s, nom); await repos(s); await r0.sortir(); await s.arreter();
      const m = minuit(jour), x = etat(s); x.debut = m - (vieux ? 8 : 6) * 86400000; for (const d of Object.values(x.donneurs)) d.vu = m; fs.writeFileSync(nuage(s), JSON.stringify(x));
      const dec = Math.round((m - Date.now()) / 1000) - 110, fin = () => m - (Date.now() + dec * 1000); await demarrerA(s, dec); const r = await e.robot(s, nom); await r.recevoir('wheat', 400); const uni = vieux ? [avantDouble ? 100 : 200, avantDouble ? 200 : 100] : [200, 200], libelle = vieux ? 'vœu de 8 jours' : 'vœu de 6 jours';
      const reste = () => +(Robot.lignesDe(r.menu.cases[r.case('Blé')]).join(' ').match(/environ (\d+)/)?.[1]), dit = () => r.menu.cases.some(i => i && Robot.lignesDe(i).join(' ').includes('comptent double'));
      if (fin() < 25000) throw Error('démarrage trop lent pour voir minuit : ' + fin());
      await r.ouvrir('/nuage'); t(`${jour}, ${libelle}, avant minuit : objectif de ${uni[0]} et bon texte`, reste() === uni[0] && dit() === (vieux && avantDouble), [reste(), dit()]);
      await clic(r, 'Blé'); await attendre(() => r.compte('wheat') === 300, 8000); const p1 = 400 - r.compte('wheat'); t('avant minuit : 100 points au plus', p1 === 100, p1); if (r.menu && r.case('Blé') >= 0) await clic(r, 'Blé'); await W(600); t('avant minuit : la suite est refusée', r.compte('wheat') === 300, r.compte('wheat'));
      if (!r.menu) await r.ouvrir('/nuage'); await W(Math.max(0, fin() + 1500));
      // menu resté ouvert pendant minuit ; si la demande est déjà complète, rien ne doit partir
      const plein = uni[0] === 100, du = plein ? 0 : Math.min(100, Math.ceil((1 - 100 / uni[0]) * uni[1])); await clic(r, 'Blé'); await attendre(() => du && r.compte('wheat') === 300 - du, 6000); await W(500); const p2 = 300 - r.compte('wheat'); t(`après minuit, menu resté ouvert : ${du} pris, ni plus ni moins`, p2 === du, p2); await r.fermer(); await repos(s);
      const d = donneur(s, nom); t('points = blé pris, avancée exacte', d.points === p1 + p2 && Math.abs(etat(s).avance[0] - 1) < 1e-9, [d.points, etat(s).avance]); await r.ouvrir('/nuage'); t('après minuit : bon texte', dit() === (vieux && !avantDouble), dit()); await r.fermer(); await s.arreter();
    };
    await Promise.all([passage('Sat', false, true), passage('Mon', true, true)]); await passage('Sat', false, false);
  }
};
