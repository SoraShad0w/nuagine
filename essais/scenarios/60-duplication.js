const { W, attendre } = require('../banc/outils');
module.exports = {
  titre: 'Tentatives de duplication d\'objets et de pétales', besoin: ['Nuagine'], minutes: 5,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), [a, b, c] = [await e.robot(s, 'Tricheur'), await e.robot(s, 'Complice'), await e.robot(s, 'Tiers')], tous = [a, b, c];
    const fixer = async (r, n) => { s.dire(`nuagine argent ${r.nom} definir ${n}`); await attendre(() => s.soldeBase(r.nom) === n, 3000); }, vider = async r => { await r.fermer(); s.dire(`clear ${r.nom}`); await attendre(() => !r.objets().length, 3000); }, base = async r => { await W(400); return s.soldeBase(r.nom); };
    const tout = r => r.b.inventory.slots.slice(9, 46).filter(Boolean).reduce((x, i) => x + i.count, 0);
    // voler dans les menus : tous les types de clic du jeu
    await fixer(a, 5000); await a.recevoir('stone', 5); await a.ouvrir('/boutique'); await a.cliquer('Minerais'); const k = a.case('diamond');
    for (const [bouton, mode] of [[0, 1], [1, 1], [0, 2], [8, 2], [40, 2], [0, 4], [1, 4], [0, 6], [2, 3]]) { await a.ouvrir('/boutique'); await a.cliquer('Minerais'); await a.clicBrut(k, bouton, mode); await W(120); }
    await a.fermer(); await W(400); t('rien ne sort d\'un menu, quel que soit le clic', tout(a) === 5 && a.compte('stone') === 5 && await base(a) === 5000, [a.objets().map(i => i.name), await base(a)]); await vider(a);
    // rafales
    await fixer(a, 5000); await a.ouvrir('/boutique'); await a.cliquer('Blocs'); await a.cliquer('cobblestone'); let k2 = a.case('Acheter 16'); for (let i = 0; i < 12; i++) a.clicBrut(k2); await W(1500); await a.fermer(); let n = a.compte('cobblestone'); t('rafale d\'achats : chaque bloc est payé', n >= 16 && 5000 - await base(a) === n * 4, [n, await base(a)]);
    let avant = await base(a); await a.ouvrir('/vendre'); k2 = a.case('Tout vendre'); for (let i = 0; i < 12; i++) a.clicBrut(k2); await W(1200); await a.fermer(); t('rafale de ventes : payé une seule fois', a.compte('cobblestone') === 0 && await base(a) === avant + n, [avant, n, await base(a)]);
    // inventaire plein
    await vider(a); s.dire('give Tricheur dirt 2304'); await attendre(() => a.compte('dirt') >= 2304, 4000); avant = await base(a); await a.ouvrir('/boutique'); await a.cliquer('Blocs'); await a.cliquer('cobblestone'); await a.cliquer('Acheter 16', { ms: 800 }); await a.fermer(); t('inventaire plein : achat refusé, rien n\'est pris', await base(a) === avant && a.dit.some(x => x.includes('trop plein'))); await vider(a);
    // deux acheteurs pour le même objet
    const vendre = async (r, o, prix) => { await r.recevoir(o); await r.tenir(o); return r.demander('/marche vendre ' + prix, 'En vente'); }, viser = async (r, o) => { await r.ouvrir('/marche'); await r.cliquer(o); return r.case('Confirmer'); };
    await fixer(a, 0); await fixer(b, 1000); await fixer(c, 1000); await vendre(a, 'cake', 100); let [x, y] = [await viser(b, 'cake'), await viser(c, 'cake')]; b.clicBrut(x); b.clicBrut(x); c.clicBrut(y); c.clicBrut(y); await W(1000); t('deux acheteurs en même temps : un seul gâteau, une seule vente', b.compte('cake') + c.compte('cake') === 1 && await base(b) + await base(c) === 1900 && await base(a) === 95, [b.compte('cake'), c.compte('cake'), await base(a)]); await vider(b); await vider(c);
    // le vendeur reprend pendant que l'acheteur paie
    await fixer(b, 1000); await vendre(a, 'cake', 100); avant = await base(a); x = await viser(b, 'cake'); await a.ouvrir('/marche'); await a.cliquer('Mes ventes'); y = a.case('cake'); a.clicBrut(y); a.clicBrut(y); b.clicBrut(x); await W(1000); const vendu = b.compte('cake') === 1; t('reprendre pendant un achat : un seul gâteau', a.compte('cake') + b.compte('cake') === 1 && await base(b) === (vendu ? 900 : 1000) && await base(a) === avant + (vendu ? 95 : 0) && !s.offres().length, [a.compte('cake'), b.compte('cake')]); await vider(a); await vider(b);
    // payer deux fois avec les mêmes pétales
    await fixer(a, 0); await fixer(b, 100); await fixer(c, 0); await vendre(a, 'cake', 100); x = await viser(b, 'cake'); b.dire('/payer Tiers 100'); b.clicBrut(x); await W(1000); t('payer et acheter avec les mêmes pétales : un seul passe', await base(b) === 0 && (b.compte('cake') === 1 ? await base(c) === 0 && await base(a) === 95 : await base(c) === 100 && await base(a) === 0), [await base(a), await base(b), await base(c)]);
    for (const r of tous) await vider(r); await a.ouvrir('/marche'); await a.cliquer('Mes ventes'); if (a.case('cake') >= 0) await a.cliquer('cake'); await vider(a);
    // vendre deux fois le même objet, ou un objet déjà jeté
    await a.recevoir('cake'); await a.tenir('cake'); a.dire('/marche vendre 10'); a.dire('/marche vendre 10'); await W(900); t('mettre en vente deux fois : une seule annonce', s.offres().length === 1 && a.compte('cake') === 0, s.offres().length);
    await a.recevoir('diamond', 3); await a.ouvrir('/marche'); await a.cliquer('Vendre'); const w = a.menu.w; await a.cliquer(w.slots.findIndex((i, q) => q >= w.inventoryStart && i?.name === 'diamond')); await a.appuyer('Écrire le prix'); await a.lu('Écris le prix'); await a.b.tossStack(a.objets('diamond')[0]); await a.dire('60'); await attendre(() => a.menu && a.case('Mettre en vente') >= 0, 3000); await a.cliquer('Mettre en vente'); await W(300); t('un objet jeté pendant la saisie du prix n\'est pas vendu', s.offres().length === 1, s.offres().length); await a.fermer(); await vider(a);
    // montants impossibles
    await fixer(a, 500); await fixer(b, 0); for (const m of ['-5', '0', '1.5', '1e9', 'NaN', '999999999999', '99999999999999999999', '501']) await a.dire('/payer Complice ' + m); await a.dire('/payer Tricheur 100'); await a.dire('/nuagine argent Tricheur donner 1000000'); await W(500); t('montants impossibles, se payer soi-même, commande d\'administration : sans effet', await base(a) === 500 && await base(b) === 0, [await base(a), await base(b)]);
    // déconnexions au moment du clic
    await vider(b); await fixer(b, 1000); avant = await base(a); x = await viser(b, 'cake'); b.clicBrut(x); b.couper(); await W(800); await b.entrer(); await W(400); const eu = b.compte('cake') === 1; t('coupé en plein achat : payé et reçu, ou ni l\'un ni l\'autre', await base(b) === (eu ? 990 : 1000) && s.offres().length === (eu ? 0 : 1), [b.compte('cake'), await base(b), s.offres().length]);
    // le même compte connecté deux fois
    await vider(a); await fixer(a, 0); await a.recevoir('wheat', 64); await a.ouvrir('/vendre'); const { Robot } = require('../banc/robot'), a2 = new Robot(s, 'Tricheur'); e.robots.push(a2); const v = a.case('Tout vendre'), entre = a2.entrer(); for (let i = 0; i < 10; i++) { if (!a.sorti) a.clicBrut(v); await W(60); } await entre; await W(700); t('même compte deux fois : le blé est vendu ou gardé, pas les deux', a2.compte('wheat') * 4 + await base(a2) === 256, [a2.compte('wheat'), await base(a2)]);
  }
};
