// De la version publiée vers la version testée. Avec les jars publiés, c'est un simple redémarrage ; avec --branche, une vraie mise à jour.
const { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins');
module.exports = {
  titre: 'Un joueur existant : île, solde et annonces de la version publiée conservés', besoin: ['Nuagine'],
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ plugins: publies() }), a = await e.robot(s, 'Ancien'), b = await e.robot(s, 'Copain'), i = await e.ile(s, a);
    s.dire('nuagine argent Ancien definir 12345'); await a.recevoir('diamond_sword[enchantments={sharpness:5},damage=10]'); await a.recevoir('diamond', 5); await a.tenir('diamond_sword');
    t('annonce posée', await a.demander('/marche vendre 777', 'En vente')); await a.demander('/ile inviter Copain', 'Invitation'); await b.demander('/ile accepter Ancien', 'rejoint'); t('elle est enregistrée', await attendre(() => s.offres().length === 1, 20000)); await W(800);   // en ligne depuis la 0.6.1 : écrite 8 à 10 s plus tard
    const avant = JSON.stringify(s.offres()), ile = JSON.stringify(s.ile('Ancien')); await a.sortir(); await b.sortir(); await s.arreter(); s.installer(e.plugins); await s.demarrer();
    const j = s.ile('Ancien'), v = JSON.parse(ile); t('l\'île garde tous ses réglages', Object.keys(v).every(k => JSON.stringify(j?.[k]) === JSON.stringify(v[k])), j); t('l\'annonce est intacte', JSON.stringify(s.offres()) === avant);
    s.dire('nuagine argent Copain definir 1000'); await b.entrer(); await W(300); await e.offre(b, 'diamond_sword'); await b.cliquer('diamond_sword'); await b.appuyer('Confirmer'); await W(600); await b.fermer();
    const ep = b.objets('diamond_sword')[0]; t('un acheteur reçoit l\'épée avec son enchantement et son usure', ep && JSON.stringify(ep.components).includes('enchantments') && JSON.stringify(ep.components).includes('damage'), ep?.components); t('il paie 777', await b.soldeNet() === 223, await b.soldeNet());
    await a.entrer(); t('le vendeur absent est payé, moins 5 %', await a.soldeNet() === 12345 + 739, await a.soldeNet()); t('et prévenu à son retour', await a.lu('Pendant ton absence', 5000)); t('inventaire conservé', a.compte('diamond') === 5);
    await a.dire('/ile'); t('/ile ramène sur la même île', await attendre(() => a.surIle(i), 8000));
  }
};
