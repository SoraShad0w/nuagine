const { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Déconnexion et redémarrage au mauvais moment', besoin: ['Nuagine'],
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ demarrer: false }); await s.demarrer();
    if (e.plugins.NuagineSpawn) { await attendre(() => s.depuis(/Construction du grand spawn/), 15000, 10); await s.redemarrer(); t('spawn interrompu pendant sa pose : terminé au démarrage suivant', await attendre(() => s.depuis(/Grand spawn posé/), 90000)); }
    const a = await e.robot(s, 'Presse'), b = await e.robot(s, 'Temoin');
    a.dire('/ile creer dune'); await attendre(() => s.depuis(/Presse issued server command: \/ile creer/), 5000, 5); a.couper(); t('coupé pendant la création : l\'île pousse quand même', await attendre(() => s.ile('Presse')?.ay, 25000)); await a.entrer(); await a.dire('/ile'); t('et il la rejoint à son retour', await attendre(() => a.surIle(s.ile('Presse')), 9000) && await attendre(() => a.trouver('chest'), 30000), a.pos);
    await a.dire('/spawn'); await W(1500); a.couper(); await W(500); await a.entrer(); await W(4000); t('coupé pendant une téléportation : elle est oubliée', a.surIle(s.ile('Presse')), a.pos);
    await a.recevoir('diamond', 9); const prix = async () => { await a.ouvrir('/marche'); await a.cliquer('Vendre'); const w = a.menu.w; await a.cliquer(w.slots.findIndex((i, k) => k >= w.inventoryStart && i?.name === 'diamond')); const n = a.repere(); await a.appuyer('Écrire le prix'); return a.lu('Écris le prix', 3000, n); };
    t('demande de prix', await prix()); a.couper(); await W(500); await a.entrer(); const nb = b.repere(); await a.dire('4321'); t('coupé pendant la saisie du prix : la vente est oubliée, le chat remarche', await b.lu('4321', 3000, nb)); t('l\'objet est toujours là, rien en vente', a.compte('diamond') === 9 && !s.offres().length);
    await prix(); const n = a.repere(); await a.dire('non'); t('écrire non annule', await a.lu('annulée', 3000, n)); await a.fermer();
    // arrêt normal, menus ouverts et échanges tout juste faits
    s.dire('nuagine argent Temoin definir 1000'); await a.tenir('diamond'); await a.demander('/marche vendre 200', 'En vente'); await e.offre(b, 'diamond'); await b.cliquer('diamond'); await b.appuyer('Confirmer'); await b.recevoir('wheat', 10); await b.ouvrir('/vendre'); await b.appuyer('Tout vendre'); await a.ouvrir('/boutique');
    await s.redemarrer(); await a.entrer(); await b.entrer(); await W(500); t('arrêt juste après des échanges : pétales justes', await a.soldeNet() === 290 && await b.soldeNet() === 1000 - 200 + 10 * e.prix('wheat') + (b.compte('diamond') ? 0 : 9 * e.prix('diamond')), [await a.soldeNet(), await b.soldeNet()]); t('objets justes', a.compte('diamond') === 0 && s.offres().length === 0 && b.compte('wheat') === 0, [a.compte('diamond'), b.compte('diamond'), b.compte('wheat')]);
    t('aucun faux bouton dans les poches', !a.objets().concat(b.objets()).some(i => ['paper', 'arrow', 'barrier', 'hopper', 'lime_dye'].includes(i.name)));
  }
};
