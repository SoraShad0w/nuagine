// Vingt joueurs donnent en même temps : chaque objet pris est compté, chaque demande s'arrête pile, chaque cadeau arrive une fois.
const { W, attendre, etat, donneur, regler, pose, repos, entrer, clic } = require('../aide-7d');
const N = 20, noms = Array.from({ length: N }, (_, i) => 'Foule' + (i + 1));
module.exports = {
  titre: 'Grand Nuage : vingt joueurs donnent et achètent en même temps', besoin: ['Nuagine', 'NuagineNuage'], minutes: 9,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ demarrer: false }); regler(s, e.plugins.NuagineNuage.jar, { 'dons-par-jour': 1000 }); await s.demarrer(); t('le nuage se pose', await pose(s));
    const tous = await entrer(e, s, noms), petit = await e.robot(s, 'Petit'), points = r => donneur(s, r.nom).points, somme = f => tous.reduce((x, r) => x + f(r), 0), chat = m => tous.map(r => r.dit.filter(x => x.includes(m)).length), actifs = N + 1, but = 300 * actifs / 3;
    const ouvrir = () => Promise.all(tous.map(r => r.ouvrir('/nuage')));
    // 1. rafales mélangées de clics gauches et droits
    await Promise.all(tous.map(async r => { await r.recevoir('wheat', 128); await r.recevoir('cobblestone', 32); })); await petit.recevoir('wheat', 10); await petit.ouvrir('/nuage'); await clic(petit, 'Blé'); await W(500);
    await ouvrir(); const retards = s.retards; await Promise.all(tous.map(async (r, i) => { for (let k = 0; k < 8; k++) { if (r.menu) clic(r, 'Blé', (k + i) % 4 ? 0 : 1); await W(15 * (i % 5) + 20); } })); await W(1500); await Promise.all(tous.map(r => r.fermer())); await repos(s);
    const pris = tous.map(r => 128 - r.compte('wheat')), pts = tous.map(points), total = somme(r => 128 - r.compte('wheat')) + 10 - petit.compte('wheat');
    t('rafales de vingt joueurs : blé pris = points, pour chacun', pris.every((p, i) => p === pts[i]), pris.map((p, i) => [p, pts[i]]).filter(([a, b]) => a !== b)); t(`la demande s'arrête pile à ${but}`, total === but && etat(s).avance[0] === 1, [total, etat(s).avance]);
    t('palier de 25 % annoncé une seule fois à chacun', chat('réveillé à 25 %').every(n => n === 1), chat('réveillé à 25 %'));
    const attendues = r => { const d = donneur(s, r.nom); return Math.floor(d.points / 5) + (d.points >= 20 ? 5 : 0); }; t('gouttes : une par 5 points, plus un seul cadeau', tous.every(r => donneur(s, r.nom).gagnees === attendues(r)), tous.map(r => [donneur(s, r.nom).gagnees, attendues(r)])); t('moins de 20 points : pas de cadeau', donneur(s, 'Petit').gagnees === 2, donneur(s, 'Petit'));
    // 2. deux demandes finies par tous au même instant ; cinq menus restent ouverts sur l'ancien vœu ; deux joueurs coupés en plein clic
    await Promise.all(tous.map(async r => { await r.recevoir('cherry_sapling', 64); await r.recevoir('bone_meal', 64); })); await ouvrir(); const avant = tous.map(points), coupes = tous.slice(0, 2);
    await Promise.all(tous.map(async (r, i) => { clic(r, i % 2 ? 'Jeunes pousses' : 'Poudre d\'os'); if (coupes.includes(r)) { await W(5); return r.couper(); } await W(40); if (r.menu) clic(r, i % 2 ? 'Poudre d\'os' : 'Jeunes pousses'); })); await W(1500);
    for (const r of coupes) await r.entrer(); await repos(s);
    if (etat(s).etape === 0) { await Promise.all(tous.map(r => r.ouvrir('/nuage'))); await Promise.all(tous.map(async r => { for (const q of ['Jeunes pousses', 'Poudre d\'os']) { if (r.menu) await clic(r, q); await W(30); } })); await repos(s); }
    const g = tous.map(r => 128 - r.compte('cherry_sapling') - r.compte('bone_meal')), p2 = tous.map((r, i) => points(r) - avant[i]);
    t('deux demandes finies à vingt : objets pris = points, pour chacun, coupés compris', g.every((q, i) => q * 2 === p2[i]), g.map((q, i) => [q * 2, p2[i]]).filter(([a, b]) => a !== b)); t('pas un objet de trop', g.reduce((a, b) => a + b, 0) === but, [g.reduce((a, b) => a + b, 0), but]);
    t('un seul vœu exaucé, le suivant part de zéro', etat(s).etape === 1 && etat(s).avance.every(x => x === 0), [etat(s).etape, etat(s).avance]); const an = tous.slice(2).map(r => r.dit.filter(x => x.includes('Vœu exaucé')).length); t('annoncé une seule fois', an.every(n => n === 1), an); t('la pierre du vœu suivant n\'est pas prise', tous.every(r => r.compte('cobblestone') === 32), tous.map(r => r.compte('cobblestone')));
    const du = r => Math.floor(points(r) / 5) + 35; t('cadeaux des quatre paliers : 35 gouttes chacun, une seule fois', tous.every(r => donneur(s, r.nom).gagnees === du(r)), tous.map(r => [donneur(s, r.nom).gagnees, du(r)]));
    // 3. vingt acheteurs en rafale
    await Promise.all(tous.map(async r => { await r.fermer(); await r.ouvrir('/nuage boutique'); for (let k = 0; k < 14; k++) { if (r.menu) clic(r, 'Pétales roses', 0); await W(60); } })); await W(2500); await Promise.all(tous.map(r => r.fermer()));
    const ach = tous.map(r => [r.compte('pink_petals') / 8 * 6, donneur(s, r.nom).depensees, donneur(s, r.nom).gagnees]); t('vingt acheteurs en rafale : chaque lot est payé, personne ne dépasse', ach.every(([a, d, q]) => a === d && d <= q && a > 0), ach); e.note(`le serveur a pris du retard ${s.retards - retards} fois ; ${ach.reduce((x, a) => x + a[0] / 6, 0)} achats`);
    // 4. redémarrage normal juste après un don, puis tout est pareil
    await ouvrir(); await Promise.all(tous.map(r => clic(r, 'Pierre'))); await W(400); const av = tous.map(r => [r.compte('cobblestone'), r.compte('pink_petals')].join()); await Promise.all(tous.map(r => r.fermer())); const p3 = tous.map(points); await s.redemarrer(); await W(4000); for (let i = 0; i < N; i += 4) await Promise.all(tous.slice(i, i + 4).map(r => r.entrer())); await W(1500);
    t('arrêt normal une demi-seconde après vingt dons : rien de perdu ni copié', tous.every((r, i) => [r.compte('cobblestone'), r.compte('pink_petals')].join() === av[i] && r.compte('cobblestone') === 0 && points(r) === p3[i] + 32), tous.map((r, i) => [r.compte('cobblestone'), points(r) - p3[i]])); t('les cadeaux ne sont pas redonnés au redémarrage', tous.every(r => donneur(s, r.nom).gagnees === du(r)), tous.map(r => [donneur(s, r.nom).gagnees, du(r)]));
  }
};
