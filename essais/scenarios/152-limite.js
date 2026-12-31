// Limite de vente : seuils exacts, menu honnête, équipe, triche, clics répétés, coupure brutale.
const { calme, creer, NEUFS, W, attendre, argent, donnees, vendre, vider, verse, inviter, infos, monter } = require('../aide-7c');
module.exports = {
  titre: 'Limite de vente : seuils, équipe, triche et coupure', besoin: NEUFS, minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), _ = await calme(s), [a, b, c, d] = [await e.robot(s, 'Alix'), await e.robot(s, 'Bo'), await e.robot(s, 'Cam'), await e.robot(s, 'Dom')]; await creer(s, a); await creer(s, c);
    const V = async (r, n, attendu, nom) => { const v = await vendre(r, n); t(`${nom} : ${attendu} annoncés et reçus`, v.recu === attendu && v.dit === attendu, v); };
    await V(a, 499, 19960, 'juste sous la limite'); await V(a, 2, 40 + 12, 'à cheval sur 20 000'); await V(a, 249, 2988, 'deuxième tranche'); await V(a, 1, 4, 'dernière tranche'); await V(a, 1, 4, 'dernière tranche');
    // vente trop petite : rien n'est pris
    await vider(a); await a.recevoir('cobblestone', 9); await a.ouvrir('/vendre'); let r = a.repere(); await a.appuyer('Tout vendre'); t('9 pierres à 10 % : refusé avec un message, rien n\'est pris', await a.lu('vends-en plus', 3000, r) && a.compte('cobblestone') === 9, a.dit.slice(r)); await a.fermer(); await a.recevoir('cobblestone', 1); await a.ouvrir('/vendre'); t('10 pierres : 1 pétale', await verse(a, () => a.appuyer('Tout vendre')) === 1); await a.fermer();
    // vendre pièce par pièce ne rapporte pas plus
    await vider(d); await d.recevoir('diamond', 64); await d.ouvrir('/boutique'); await d.cliquer('Minerais'); await d.cliquer('diamond'); const n0 = s.lignes.length; for (let k = 0; k < 10; k++) { await d.appuyer('Vendre 1'); } await d.appuyer('Vendre 16'); await d.appuyer('Tout vendre'); await d.fermer(); await W(500); const total = s.lignes.slice(n0).map(l => +(l.match(/Vente : Dom .*\} \+(\d+)/)?.[1] || 0)).reduce((x, y) => x + y, 0); t('par petits morceaux : même total', total === 2560 && d.compte('diamond') === 0, [total, d.compte('diamond')]);
    // l'équipe partage le compteur, et partir ne remet pas son propre compteur à zéro
    await inviter(c, d); await V(c, 500, 20000, 'île de deux, un coéquipier trop récent ne compte pas : seule la vente de l\'île compte'); await V(d, 10, 120, 'le coéquipier vend aux prix de l\'île');
    await vider(d); await d.ouvrir('/ile quitter'); await d.cliquer('Confirmer', { ms: 1500 }); await attendre(() => !Object.values(s.ile('Cam').membres).includes('Dom'), 4000); await vider(c); await c.ouvrir('/vendre'); t('l\'île garde son compteur après un départ', /30 %/.test(infos(c, 'Tout vendre')), infos(c, 'Tout vendre')); await c.fermer();
    // deux ventes au même moment, avec le même menu
    await inviter(a, b); await vider(b); await b.recevoir('diamond', 100); await vider(a); await a.recevoir('diamond', 100); await a.ouvrir('/vendre'); await b.ouvrir('/vendre'); const n1 = s.lignes.length, ka = a.case('Tout vendre'), kb = b.case('Tout vendre'); for (let k = 0; k < 6; k++) { a.clicBrut(ka); b.clicBrut(kb); } await W(1500); await a.fermer(); await b.fermer(); const ventes = s.lignes.slice(n1).filter(l => /Vente : /.test(l)); t('rafale à deux : une vente chacun, 400 + 400', ventes.length === 2 && ventes.every(l => /\} \+400 /.test(l)), ventes);
    // coupure juste après une vente
    for (let k = 0; k < 2; k++) { await vider(b); await b.recevoir('diamond', 50); await b.ouvrir('/vendre'); const x = s.soldeBase('Bo'), y = donnees(s, 'Nuagine:ventes'); await verse(b, () => b.clicBrut(b.case('Tout vendre'))); await s.tuer(); const x2 = s.soldeBase('Bo'), change = JSON.stringify(donnees(s, 'Nuagine:ventes')) !== JSON.stringify(y); await s.demarrer(); b.sorti = a.sorti = c.sorti = d.sorti = true; await b.entrer(); const reste = b.compte('diamond'); e.note(`coupure ${k + 1} : +${x2 - x} pétales, ${reste} diamants restants, compteur ${change ? 'avancé' : 'inchangé'}`); t(`coupure ${k + 1} juste après la vente : payé et compté ensemble, jamais payé en gardant les diamants`, (x2 !== x) === change && !(x2 !== x && reste), [x, x2, reste, change]); }
  }
};
