const A = require('../banc/arbre'), { W, attendre } = A;
module.exports = {
  titre: "Tout le monde part pendant la croissance : le cadeau n'est pas perdu", besoin: ['NuagineArbre', 'NuagineAmbiance'],
  async jouer(e) {
    const t = e.T.bind(e), s = await A.serveur(e), N = ['Achat', 'Offre', 'Eclair', 'Arret'], [a, o, c, z] = []; const r = {};
    for (const n of N) { r[n] = await e.robot(s, n); await e.ile(s, r[n]); await A.argent(s, r[n], 10000); t(n + ' : planté', (await A.planter(s, r[n])).ok); }
    await A.donner(s, r.Offre, { coal: 32, oak_log: 32, wheat: 32 }); for (const x of ['Mineur', 'Bûcheron', 'Fermier']) { await A.offrir(r.Offre, x); await W(250); await r.Offre.fermer(); } t('trois envies, prêt à grandir', await r.Offre.lu('est prêt à grandir', 20000));
    await r.Offre.ouvrir('/ile arbre'); await r.Offre.cliquer('Ses envies'); await A.choisir(r.Achat, 0); await A.choisir(r.Eclair, 0);
    // un achat et une offrande font grandir, l'animation dure huit secondes ; le troisième part au clic même
    await Promise.all([A.valider(r.Achat), r.Offre.clicBrut(r.Offre.case("Faire grandir l'arbre"))]); await W(1500); const annonce = [r.Achat, r.Offre].some(x => x.dit.some(m => m.includes('a grandi'))); A.valider(r.Eclair); await W(40); for (const x of Object.values(r)) x.b.end();
    t("départ avant l'annonce", !annonce); await W(12000); t('serveur vide', s.depuis(/Eclair (left the game|lost connection)/));
    for (const n of N.slice(0, 3)) { const l = A.lire(s, n); t(`${n} : âge 2 et cadeau dans la base, personne en ligne`, l.age === 2 && l.acquis.includes('cerisier'), l); }
    for (const n of N.slice(0, 3)) { await r[n].entrer(); A.espion(r[n]); await A.chezSoi(r[n]); t(`${n} : cadeau au retour`, (await A.ambiances(r[n])).cerisier === 'ouverte'); await A.allumer(r[n], 'cerisier'); t(`${n} : l'ambiance s'allume`, await A.ciel(r[n], 6000), r[n].h); t(`${n} : arbre entier, à l'âge 2`, r[n].voit('item_display').length === 7 && r[n].voit('interaction').length === 1, r[n].voit('item_display').length); await r[n].sortir(); }
    // arrêt propre du serveur pendant l'animation
    await r.Arret.entrer(); await A.chezSoi(r.Arret); await A.choisir(r.Arret, 0); await A.valider(r.Arret); await W(1500); await s.redemarrer(); await r.Arret.entrer(); await A.chezSoi(r.Arret); const l = A.lire(s, 'Arret'); t("arrêt pendant l'animation : âge 2 et cadeau", l.age === 2 && (await A.ambiances(r.Arret)).cerisier === 'ouverte', l);
  }
};
