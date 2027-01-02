const A = require('../banc/arbre'), { W, attendre, egal } = A;
const somme = o => Object.values(o).reduce((a, b) => a + b, 0), ITEM = { LOGS: 'oak_log' };
const relancer = async (s, ...r) => { await s.tuer(); for (const x of r) try { x.b.end(); } catch {} await s.demarrer(); for (const x of r) { await x.entrer(); await attendre(() => x.pos, 2000); } await W(600); };
/** Fer et pétales offerts, puis coupure après « delai » ms. Ce qui est offert et ce qui reste font toujours le même total. */
async function dons(e, delais, or) {
  const s = await A.serveur(e), c = await e.robot(s, 'Chef'), t = (n, ...x) => e.T(`[${or ? 'or, deux joueurs' : 'fer et pétales'}] ${n}`, ...x); await e.ile(s, c); t('planté', (await A.planter(s, c)).ok); const m = or ? await e.robot(s, 'Ami') : null; if (m) { await c.demander('/ile inviter Ami', 'Invitation envoyée'); await m.demander('/ile accepter Chef', 'rejoint'); await attendre(() => A.estLoin(m), 10000); }
  await A.argent(s, c, 500000); for (let k = 0; k < 8; k++) await A.acheter(s, c, k % 4); t('arbre à l\'âge 4', A.lire(s, 'Chef').age === 4, A.lire(s, 'Chef')); const objet = or ? 'gold_ingot' : 'iron_ingot', joueurs = m ? [c, m] : [c]; let offerts = 0, perdus = 0, gardes = 0;
  for (const d of delais) {
    await A.donner(s, c, { [objet]: or ? 10 : 30 }); if (m) await A.donner(s, m, { [objet]: 8 }); await A.argent(s, c, 200); await s.demander('save-all flush', /Saved the game/, 15000);
    const total = async () => { let x = A.lire(s, 'Chef').dons?.n?.[objet.toUpperCase()] || 0; for (const j of joueurs) x += await A.sac(s, j, objet); return x; }, pet = () => (A.lire(s, 'Chef').petales?.n?.PETALES || 0) + s.soldeBase('Chef'); await W(300); const avant = await total(), p = pet(), don = A.lire(s, 'Chef').dons?.n?.[objet.toUpperCase()] || 0;
    const n = c.repere(); if (!or) { await A.offrir(c, 'Des pétales'); await W(150); } await Promise.all(joueurs.map(j => A.offrir(j, 'Mineur'))); const pris = await c.lu(or ? "lingots d'or" : 'lingots de fer', 1500, n); await W(d); await relancer(s, ...joueurs);
    const apres = await total(), q = pet(), fait = (A.lire(s, 'Chef').dons?.n?.[objet.toUpperCase()] || 0) > don; fait ? gardes++ : perdus++; t(`coupure ${d} ms après l'offrande (${fait ? 'don gardé' : 'don annulé, objets rendus'}) : ni perdu ni doublé`, pris && apres === avant, { avant, apres, pris: !!pris }); if (!or) t(`coupure ${d} ms : pétales justes`, p === q, { p, q }); await A.chezSoi(c); if (m) await A.chezSoi(m);
    await c.ouvrir('/ile arbre'); await c.cliquer('Ses envies'); const vu = +(A.Robot.lignesDe(c.menu.cases[c.case('Mineur')]).join(' ').match(or ? /(\d+) sur 96 lingots d'or/ : /(\d+) sur 256 lingots de fer/) || [0, -1])[1]; t(`coupure ${d} ms : le menu dit comme la base`, vu === (A.lire(s, 'Chef').dons?.n?.[objet.toUpperCase()] || 0), vu); await c.fermer();
  }
  e.note(`${or ? 'or' : 'fer'} : ${gardes} dons gardés, ${perdus} annulés`);
}
/** Deux îles grandissent en même temps, l'une par un achat, l'autre par ses offrandes, puis coupure. */
async function croissance(e) {
  const s = await A.serveur(e), b = await e.robot(s, 'Branche'), o = await e.robot(s, 'Offre'), t = (n, ...x) => e.T(`[croissance] ${n}`, ...x); for (const r of [b, o]) { await e.ile(s, r); await A.argent(s, r, 900000); t(r.nom + ' planté', (await A.planter(s, r)).ok); }
  const PANIERS = { 1: { Mineur: { coal: 32 }, Bûcheron: { oak_log: 32 }, Fermier: { wheat: 32 } }, 2: { Bûcheron: { oak_log: 160 }, Éleveur: { white_wool: 64, leather: 24 }, Chasseur: { bone: 32, string: 32, gunpowder: 8 } }, 3: { Bûcheron: { oak_log: 448, apple: 16 }, Pêcheur: { cod: 80, salmon: 24, pufferfish: 5 }, Chasseur: { bone: 64, string: 64, gunpowder: 32, ender_pearl: 2 } } }; let n = 0;
  for (const [seuil, d] of [[1, 0], [4, 120], [8, 3000], [12, 25], [16, 6500]]) {
    while (n < seuil - 1) { await A.acheter(s, b, n % 4); n++; } const k = [0, 1, 2, 3].find(x => A.lire(s, 'Branche').niveaux[x] === Math.min(...A.lire(s, 'Branche').niveaux)), v = A.lire(s, 'Branche'), or = s.soldeBase('Branche'), ageO = A.lire(s, 'Offre').age, P = PANIERS[ageO];
    if (P) { for (const [x, l] of Object.entries(P)) { await A.donner(s, o, l); await A.offrir(o, x); await W(400); await o.fermer(); } const q = o.repere(); await attendre(async () => { await o.ouvrir('/ile arbre'); await o.cliquer('Ses envies'); return o.case("Faire grandir l'arbre") >= 0; }, 5000, 700); await attendre(() => A.lire(s, 'Offre').dons?.tour === A.lire(s, 'Offre').tour && Object.keys(A.lire(s, 'Offre').dons.n).length >= Object.values(P).reduce((x, y) => x + Object.keys(y).length, 0), 20000, 300); await W(700); }
    await A.choisir(b, k); A.valider(b); if (P) o.clicBrut(o.case("Faire grandir l'arbre")); await W(d); await relancer(s, b, o);
    const a = A.lire(s, 'Branche'), achete = somme(a.niveaux) - somme(v.niveaux), age = A.ageDes(somme(a.niveaux)); n = somme(a.niveaux); await W(500); const l = A.lire(s, 'Branche');
    t(`achat coupé à ${d} ms (${achete ? 'gardé' : 'annulé'}) : payé exactement ce qui est acheté`, or - s.soldeBase('Branche') === (achete ? A.PRIX[A.CLES[k]][v.niveaux[k]] : 0), or - s.soldeBase('Branche')); t(`achat coupé à ${d} ms : âge ${age} et ses ambiances`, l.age === age && egal([...l.acquis].sort(), A.dues(age).sort()), l);
    if (P) { const x = A.lire(s, 'Offre'); await A.chezSoi(o); await o.ouvrir('/ile arbre'); await o.cliquer('Ses envies'); const pret = o.case("Faire grandir l'arbre") >= 0, faites = o.boutons().find(y => /Envies comblées/.test(y)); await o.fermer(); t(`offrandes coupées à ${d} ms (${x.age > ageO ? 'a grandi' : 'pas encore'}) : âge et envies d'accord`, x.age === ageO + 1 ? !pret && /: 0 sur 3/.test(faites) : x.age === ageO && pret, { x, pret, faites }); t(`offrandes coupées à ${d} ms : cadeaux de l'âge ${x.age}`, egal([...x.acquis].sort(), A.dues(x.age).sort()), x.acquis); }
    await A.chezSoi(b); t(`coupure ${d} ms : un seul arbre`, b.voit('interaction').length === 1, b.voit('interaction').length); if (!achete) { await A.acheter(s, b, k); n++; } if (P && A.lire(s, 'Offre').age === ageO) { await A.grandir(o); await W(1000); }
  }
}
module.exports = {
  titre: 'Coupures brutales pendant une offrande et une croissance', besoin: ['NuagineArbre', 'NuagineAmbiance'], minutes: 12,
  // un serveur après l'autre pour démarrer, puis trois ensemble
  async jouer(e) { const l = [() => dons(e, [0, 300, 4000, 7600, 8400, 12000], false), () => dons(e, [0, 2500, 8000, 11000], true), () => croissance(e)]; const r = []; for (const f of l) { r.push(f().catch(x => e.T('va au bout', false, x.stack))); await W(2000); } await Promise.all(r); }
};
