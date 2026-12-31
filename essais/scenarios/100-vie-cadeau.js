// Cadeau du jour : un seul par jour, quoi qu'on tente. Le jour change en déplaçant le fuseau de la configuration (25 h d'écart). Ne pas lancer vers 10 h ou 11 h UTC : minuit y passe vraiment dans ces fuseaux.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { Robot } = require('../banc/robot');
module.exports = {
  titre: 'Vie, cadeau du jour : rafales, changement de jour, coupures, plusieurs joueurs', besoin: ['Nuagine', 'NuagineCadeau'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); if (e.plugins.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000); const C = s.fichier('plugins', 'NuagineCadeau', 'config.yml'), HIER = 'Pacific/Midway', DEMAIN = 'Pacific/Kiritimati';
    const regle = async (z, m) => { fs.writeFileSync(C, fs.readFileSync(C, 'utf8').replace(/fuseau: \S+/, 'fuseau: ' + z).replace(/minutes-de-jeu: \d+/, 'minutes-de-jeu: ' + m)); s.dire('nuagine recharger'); await W(700); };
    const base = async r => { await W(500); return s.soldeBase(r.nom); }, JOUR = c => 9 + c, BAS = 27 + 4;   // case du jour c (1 à 7), gros bouton du bas
    const prendre = async r => { await r.clicBrut(BAS); await W(400); await r.fermer(); };   // le menu agit un instant après le clic
    const fiche = r => JSON.parse(s.sql("SELECT json FROM donnees WHERE espace='NuagineCadeau' AND cle=(SELECT uuid FROM comptes WHERE nom=?)", r.nom)[0]?.json || '{}');
    const a = await e.robot(s, 'Gourmand'), b = await e.robot(s, 'Pressee'), c = await e.robot(s, 'Coupe');
    await regle(HIER, 10); await a.ouvrir('/cadeau'); t('le menu montre sept jours', a.menu && a.menu.cases.slice(10, 17).every(Boolean), a.boutons());
    await a.clicBrut(BAS); await a.clicBrut(JOUR(1)); await a.fermer(); t('compte neuf : refusé avant 10 minutes de jeu', await base(a) === 100 && a.compte('bread') === 0, await base(a));
    await regle(HIER, 0); t('prévenu quand il est prêt', await a.lu("t'attend", 5000));
    // rafale sur les deux boutons du même menu, tous les types de clic
    await a.ouvrir('/cadeau'); for (let k = 0; k < 15; k++) { a.clicBrut(BAS); a.clicBrut(JOUR(1), 0, k % 2); } await W(1800); await a.fermer(); t('rafale de 30 clics : 50 pétales et 4 pains, une fois', await base(a) === 150 && a.compte('bread') === 4, [await base(a), a.compte('bread')]);
    // rien ne sort du menu
    for (const [q, m] of [[0, 1], [1, 1], [0, 2], [40, 2], [0, 4], [1, 4], [0, 6], [2, 3]]) { await a.ouvrir('/cadeau'); await a.clicBrut(JOUR(3), q, m); await a.clicBrut(JOUR(1), q, m); await W(80); } await a.fermer(); await W(400); t('aucun objet ne sort du menu', a.b.inventory.items().every(i => i.name === 'bread') && a.compte('bread') === 4, a.objets().map(i => i.name));
    // même compte connecté deux fois
    await b.ouvrir('/cadeau'); const b2 = new Robot(s, 'Pressee'); e.robots.push(b2); const entre = b2.entrer(); for (let k = 0; k < 8; k++) { if (!b.sorti) b.clicBrut(BAS); await W(50); } await entre; await W(500); await b2.ouvrir('/cadeau'); await b2.clicBrut(BAS); await W(500); await b2.fermer(); t('même compte deux fois : un seul cadeau', await base(b2) === 150 && b2.compte('bread') === 4, [await base(b2), b2.compte('bread')]);
    // coupé au moment du clic
    await c.ouvrir('/cadeau'); c.clicBrut(BAS); c.couper(); await W(900); await c.entrer(); await W(400); await c.ouvrir('/cadeau'); await c.clicBrut(BAS); await W(500); await c.fermer(); t('coupé pendant le clic : le cadeau est là, une fois', await base(c) === 150 && c.compte('bread') === 4, [await base(c), c.compte('bread')]);
    // menu resté ouvert pendant que minuit passe
    await a.ouvrir('/cadeau'); await regle(DEMAIN, 0); t('minuit passé avec le menu ouvert', a.menu); for (let k = 0; k < 6; k++) a.clicBrut(BAS); await W(1200); await a.fermer(); t('le lendemain : le deuxième cadeau, une fois', await base(a) === 210 && a.compte('bone_meal') === 16 && a.compte('bread') === 4, [await base(a), a.compte('bone_meal')]);
    await regle(HIER, 0); await a.ouvrir('/cadeau'); await a.clicBrut(BAS); await a.clicBrut(JOUR(3)); await a.fermer(); t('horloge qui recule : rien de plus', await base(a) === 210); await regle(DEMAIN, 0); await a.ouvrir('/cadeau'); await prendre(a); t('horloge qui revient : rien de plus', await base(a) === 210, await base(a));
    // inventaire plein : l'objet tombe pour son propriétaire seulement
    s.dire(`give ${b2.nom} stone 2304`); await W(800); await c.placer(b2.pos.x, b2.pos.y, b2.pos.z); await b2.ouvrir('/cadeau'); await prendre(b2); await W(3000); t('inventaire plein : le cadeau est donné et personne d\'autre ne ramasse', await base(b2) === 210 && c.compte('bone_meal') === 0, c.compte('bone_meal')); s.dire(`clear ${b2.nom} stone`); t('il récupère son lot ensuite', await attendre(() => b2.compte('bone_meal') === 16, 6000), b2.compte('bone_meal'));
    // arrêt normal, puis kill -9 juste après l'ouverture
    await c.ouvrir('/cadeau'); await prendre(c); await s.redemarrer(); for (const r of [a, b2, c]) await r.entrer(); await W(500); t('arrêt normal : pétales et objets gardés', await base(c) === 210 && c.compte('bone_meal') === 16, [await base(c), c.compte('bone_meal')]);
    for (const r of [a, c]) { await r.ouvrir('/cadeau'); await prendre(r); } t('après redémarrage : toujours déjà pris', await base(a) === 210 && await base(c) === 210);
    const d = await e.robot(s, 'Malchance'); await d.ouvrir('/cadeau'); await d.clicBrut(BAS); await W(400); await s.tuer(); const n = s.soldeBase('Malchance'), f = fiche(d); await s.demarrer(); await d.entrer(); await W(500); await d.ouvrir('/cadeau'); await prendre(d);
    t('kill -9 après le cadeau : pétales et date vont ensemble, jamais deux fois', (n === 150) === (f.total === 1) && await base(d) === 150 && d.compte('bread') <= 4, [n, f, await base(d), d.compte('bread')]); e.note(`kill -9 juste après l'ouverture : ${d.compte('bread')} pain(s) sur 4 conservés, pétales ${n === 150 ? 'conservés' : 'perdus'}`);
    // la configuration livrée
    t('les sept jours de la configuration sont lus sans alerte', !s.lignes.some(l => /objet ignoré|aucun jour/.test(l)));
  }
};
