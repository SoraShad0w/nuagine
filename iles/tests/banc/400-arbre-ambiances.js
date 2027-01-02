const A = require('../banc/arbre'), { W, attendre, egal } = A;
module.exports = {
  titre: "L'arbre débloque les ambiances aux âges 2, 4, 5 et 6 ; le choix reste", besoin: ['NuagineArbre', 'NuagineAmbiance'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await A.serveur(e), c = await e.robot(s, 'Chef'), m = await e.robot(s, 'Ami'); await e.ile(s, c); A.espion(c); A.espion(m); await A.argent(s, c, 2000000); t('planté', (await A.planter(s, c)).ok);   // avant l'arrivée de l'ami : un joueur dans la ligne de mire arrête le clic
    await c.demander('/ile inviter Ami', 'Invitation envoyée'); await m.demander('/ile accepter Chef', 'rejoint'); await attendre(() => A.estLoin(m), 10000); t('âge 1 : tout est fermé', Object.values(await A.ambiances(c)).every(x => x === 'fermée'));
    let n = 0, choix = null;
    for (const [age, total] of [[2, 1], [3, 4], [4, 8], [5, 12], [6, 16]]) {
      const r = c.repere(); while (n < total) { let k = n % 4; while (A.lire(s, 'Chef').niveaux[k] >= [5, 4, 5, 4][k]) k = (k + 1) % 4; if (!await A.acheter(s, c, k)) { t(`achat ${n + 1}`, false, c.dit.slice(-3)); return; } n++; }
      const l = A.lire(s, 'Chef'); t(`âge ${age} : ambiances attendues dans la base dès l'achat`, l.age === age && egal([...l.acquis].sort(), A.dues(age).sort()), l); const v = await A.ambiances(c);
      t(`âge ${age} : le menu dit pareil, le choix n'a pas changé`, Object.entries(v).every(([k, x]) => x === (k === choix ? 'active' : A.dues(age).includes(k) ? 'ouverte' : 'fermée')), v); t(`âge ${age} annoncé une fois`, await c.lu(`âge ${age} !`, 12000, r) && c.dit.slice(r).filter(x => x.includes(`âge ${age} !`)).length === 1);
      if (A.AMB[age]) { const [cle, nom, h] = A.AMB[age]; await A.allumer(c, cle); choix = cle; t(`${nom} : le ciel change pour le chef et son ami`, await A.ciel(c, h) && await A.ciel(m, h), [c.h, m.h]); }
    }
    await m.ouvrir('/ile ambiance'); await m.appuyer('Nuit des lucioles'); await m.fermer(); t("un membre ne change pas l'ambiance", A.lire(s, 'Chef').choix === 'aube');
    await s.redemarrer(); const a = A.lire(s, 'Chef'); await c.entrer(); await m.entrer(); A.espion(c); A.espion(m); await A.chezSoi(c); await A.chezSoi(m); t('redémarrage : choix, âge et ambiances gardés', a.choix === 'aube' && a.age === 6 && a.acquis.length === 4, a); t('redémarrage : même ciel pour les deux', await A.ciel(c, 23600) && await A.ciel(m, 23600), [c.h, m.h]);
    t("l'arbre est là une seule fois", c.voit('interaction').length === 1 && c.voit('item_display').length === 11, [c.voit('interaction').length, c.voit('item_display').length]);
    await A.allumer(c, 'flocons'); await W(300); await s.tuer(); await s.demarrer(); await c.entrer(); A.espion(c); await A.chezSoi(c); t('coupure juste après un choix : choix gardé', A.lire(s, 'Chef').choix === 'flocons' && await A.ciel(c, 2000), A.lire(s, 'Chef'));
    await c.dire('/spawn'); t('au spawn : heure rendue', await attendre(() => c.h?.court !== false, 9000)); const id = A.ids(s, 'Chef'); await s.demander('nuagine supprimer Chef confirmer', /upprim/); await W(1500); t("île effacée : plus rien dans la base", !s.sql("SELECT cle FROM donnees WHERE espace IN ('NuagineArbre','NuagineAmbiance','NuagineAmeliorations')").length, id);
  }
};
