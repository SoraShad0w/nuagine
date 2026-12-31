const { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Un nouveau joueur, du début à la fin', besoin: ['Nuagine'],
  async jouer(e) {
    const s = await e.serveur(), { T } = e, t = T.bind(e);
    const a = await e.robot(s, 'Nouvelle'), b = await e.robot(s, 'Acheteur');
    t('accueilli au spawn', a.auSpawn() && await a.lu('Bienvenue ! Tape /menu'), a.dit.slice(-3));
    t('reçoit 100 pétales', await a.soldeNet() === 100);
    await a.ouvrir('/menu'); t('le menu principal s\'ouvre', a.menu && a.case('Boutique') >= 0, a.boutons());
    await a.cliquer('Mon île'); t('sans île, on lui propose les trois départs', ['Cerisier', 'Dune', 'Givre'].every(x => a.case(x) >= 0), a.boutons());
    await a.appuyer('Cerisier'); const ok = await attendre(() => { const i = s.ile('Nouvelle'); return i?.ay && a.surIle(i); }, 25000); t('son île pousse et il y arrive', ok, a.pos); if (!ok) return;
    const coffre = await attendre(() => a.trouver('chest'), 10000); t('il y a un coffre de départ', coffre);
    const c = await a.coffre(coffre.position), dedans = c.containerItems(); t('le coffre contient de quoi démarrer', ['lava_bucket', 'ice', 'bread', 'bone_meal', 'wheat_seeds'].every(n => dedans.some(i => i.name === n)), dedans.map(i => i.name));
    for (const n of ['bread', 'wheat_seeds']) { const i = dedans.find(x => x.name === n); await c.withdraw(i.type, null, i.count); } await c.close(); await W(300); t('il prend du pain et des graines', a.compte('bread') === 12 && a.compte('wheat_seeds') === 4);
    // premiers gains : le bas du cerisier
    // les deux bûches du bas : il peut ensuite entrer sous l'arbre pour les ramasser
    const bois = await attendre(() => a.b.findBlocks({ matching: x => x.name === 'cherry_log', maxDistance: 14, count: 20 }).sort((p, q) => p.y - q.y)[0], 8000); if (!t('un arbre pousse sur l\'île', bois)) return; await a.approcher(bois);
    t('il coupe deux bûches à la main', await a.casser(bois.offset(0, 1, 0)) && await a.casser(bois));
    for (const f = Date.now(); a.compte('cherry_log') < 2 && Date.now() - f < 9000;) { const o = Object.values(a.b.entities).find(x => x.name === 'item'); if (o) await a.approcher({ x: o.position.x - .5, z: o.position.z - .5 }, .4, 1500); await W(200); } const q = a.compte('cherry_log'); if (!t('il ramasse les bûches', q === 2, { bois, joueur: a.pos, objets: Object.values(a.b.entities).filter(x => x.name === 'item').map(x => x.position) })) return;
    await a.ouvrir('/vendre'); t('la vente liste ce qu\'il porte', a.case('cherry_log') >= 0 && a.case('bread') >= 0, a.boutons()); await a.cliquer('cherry_log'); await a.fermer(); t('deux bûches vendues rapportent 6', await a.soldeNet() === 106 && a.compte('cherry_log') === 0, await a.soldeNet());
    await a.ouvrir('/boutique'); await a.cliquer('Cultures'); await a.cliquer('wheat_seeds'); await a.cliquer('Acheter 1'); await a.fermer(); t('acheter une graine coûte 10', a.compte('wheat_seeds') === 5 && await a.soldeNet() === 96, [a.compte('wheat_seeds'), await a.soldeNet()]);
    await a.ouvrir('/boutique'); await a.cliquer('Minerais'); await a.cliquer('diamond'); await a.cliquer('Acheter 1', { ms: 800 }); await a.fermer(); t('trop cher : refusé et expliqué', await a.lu('Il te manque', 500) && a.compte('diamond') === 0 && await a.soldeNet() === 96);
    // marché, tout au clic
    await a.ouvrir('/menu'); await a.cliquer('Marché'); await a.cliquer('Vendre'); const w = a.menu.w, pain = w.slots.findIndex((i, k) => k >= w.inventoryStart && i?.name === 'bread'); await a.cliquer(pain);
    const n = a.repere(); await a.appuyer('Écrire le prix'); t('on lui demande un prix dans le chat', await a.lu('Écris le prix', 3000, n)); const nb = b.repere(); const m = new Promise(r => a.b.once('windowOpen', () => r(true))); await a.dire('50'); t('le menu revient après le prix', await Promise.race([m, W(3000)])); await W(200);
    t('le prix tapé reste privé', !b.dit.slice(nb).some(x => x.includes('50'))); await a.cliquer('Mettre en vente'); await a.fermer(); await attendre(() => s.offres().length, 15000); t('le pain est au marché', s.offres().length === 1 && a.compte('bread') === 0);
    await e.offre(b, 'bread'); await b.cliquer('bread'); await b.appuyer('Confirmer'); await W(600); await b.fermer(); t('un autre joueur l\'achète', b.compte('bread') === 12 && await b.soldeNet() === 50 && await a.soldeNet() === 144, [b.compte('bread'), await b.soldeNet(), await a.soldeNet()]); t('la vendeuse est prévenue', a.dit.some(x => x.includes('Acheteur a acheté')));
    // tous les boutons du menu principal répondent
    for (const x of ['Boutique', 'Marché', 'Visites', 'Équipe', 'Mon île']) { await a.ouvrir('/menu'); const r = await a.cliquer(x); t(`le bouton ${x} ouvre un menu`, r); await a.fermer(); }
    // téléportations
    await a.dire('/spawn'); await W(1000); const ici = s.ile('Nouvelle'); await a.approcher({ x: Math.floor(ici.ax), z: Math.floor(ici.az) }, .8, 1500); t('bouger annule la téléportation', await attendre(() => a.barre.some(x => x.includes('annulée')), 2500) && !a.auSpawn());
    await a.dire('/spawn'); t('/spawn après 3 secondes', await attendre(() => a.auSpawn(), 7000)); await W(300); await a.dire('/ile'); t('/ile ramène chez lui', await attendre(() => a.surIle(s.ile('Nouvelle')), 8000), a.pos);
    s.dire(`execute as Nouvelle at @s run tp @s ~20 60 ~`); t('une chute dans le vide ramène sur l\'île', await attendre(() => a.pos.y < 55, 4000) && await attendre(() => a.surIle(s.ile('Nouvelle')) && a.pos.y > 98, 20000), a.pos); t('sans perdre ses affaires', a.compte('wheat_seeds') === 5);
  }
};
