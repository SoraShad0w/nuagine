// Les personnages du spawn, cliqués par des joueurs ordinaires.
const { W, attendre } = require('../banc/outils');
const PNJ = { Boutique: ['boutique', [-22.5, 102, -14.5], [-19.5, 102, -14.5]], Marché: ['marche', [23.5, 102, -14.5], [20.5, 102, -14.5]], Quêtes: ['quetes', [-22.5, 102, 15.5], [-19.5, 102, 15.5]], Métiers: ['metiers', [23.5, 102, 15.5], [20.5, 102, 15.5]], 'Porte des îles': ['ile', [-55.5, 101, 4.5], [-53.5, 101, 2.5]] };
module.exports = {
  titre: 'Personnages du spawn : clics de joueurs ordinaires, objets en main, foule', besoin: ['Nuagine', 'NuagineSpawn'], minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await attendre(() => s.depuis(/Grand spawn posé/), 90000); const a = await e.robot(s, 'Curieux'), o = await e.robot(s, 'Illustre', { pack: 'accepte' }); await W(2500);
    const N = await s.compter('type=mannequin'); if (N === 4) delete PNJ['Porte des îles'];   // arrivé avec la 1.3.0
    if (!N) { e.note('cette version de NuagineSpawn n\'a pas de personnages : rien à contrôler'); return; }
    const voisin = async (r, k) => { const [, p, c] = PNJ[k]; await r.fermer(); await r.placer(...c); return attendre(() => r.voit('interaction', p)[0] && (r.voit('mannequin', p)[0] || r.voit('item_display', p)[0]) && [r.voit('interaction', p)[0], r.voit('mannequin', p)[0] || r.voit('item_display', p)[0]], 6000); };
    const clic = async (r, x, gauche) => { await r.fermer(); await W(600); const n = r.repere(), b = r.barre.length; let ouverts = 0; const f = () => ouverts++; r.b.on('windowOpen', f); await r.toucher(x, gauche); await W(1000); r.b.off('windowOpen', f); return { ouverts, dit: r.dit.slice(n).filter(m => !/^[+-] |Prends une minute pour lire les règles/.test(m)), barre: r.barre.slice(b), titre: r.menu?.titre }; };
    for (const [k, [cmd, p]] of Object.entries(PNJ)) {
      const q = await voisin(a, k); if (!t(`${k} : visible depuis le comptoir`, q)) continue; const existe = !!await s.demander('help ' + cmd, /Usage|Alias/i, 1500);
      for (const [geste, g] of [['droit', false], ['gauche', true]]) { const r = await clic(a, q[0], g); t(`${k}, clic ${geste} : ${existe ? 'un menu' : '« Bientôt disponible »'}, une fois, sans refus`, !r.barre.length && (existe ? r.ouverts === 1 && !r.dit.length : !r.ouverts && r.dit.length === 1 && r.dit[0].includes('Bientôt disponible')), r); }
    }
    let q = await voisin(o, 'Boutique'); const r = await clic(o, q[0]); t('avec le pack : menu illustré', r.ouverts === 1 && /[\uE000-\uF8FF]/.test(r.titre), r);
    if (await s.compter('type=item_display')) {   // modèles animés : chacun ne voit qu'une version de chaque personnage
      const vu = []; for (const k of Object.keys(PNJ)) for (const x of [a, o]) { await voisin(x, k); await W(500); const p = PNJ[k][1]; const vus = [x.voit('mannequin', p).length, x.voit('item_display', p).length > 0, x.voit('text_display', [p[0], p[1] + 2.8, p[2]], 1.2).length]; if (vus.join() !== (x === a ? '1,false,1' : '0,true,1')) vu.push([x.nom, k, ...vus]); }
      t('modèle animé avec le pack, personnage du jeu sans, un seul nom chacun', !vu.length, vu);
    }
    // objets qui agissent d'habitude sur une entité : rien ne doit être consommé ni changer le personnage
    q = await voisin(a, 'Boutique'); const pb = [];
    for (const x of ['name_tag[custom_name=\'"Pirate"\']', 'lead', 'villager_spawn_egg', 'shears', 'bucket', 'saddle', 'golden_apple', 'fishing_rod', 'snowball', 'armor_stand']) { const n = x.replace(/\[.*/, ''); await a.fermer(); await a.recevoir(x); await a.tenir(n); for (const c of q) { const r = await clic(a, c); if (r.ouverts !== 1 || r.dit.length) pb.push([n, r.ouverts, r.dit]); } await a.fermer(); if (a.compte(n) !== 1) pb.push([n, 'consommé']); if (n === 'fishing_rod' || n === 'snowball') { await a.b.lookAt(q[1].position.offset(0, 1, 0), true); a.b.activateItem(); await W(700); } s.dire('clear Curieux'); await W(150); }
    t('objets en main : menu ouvert, rien de consommé', !pb.length, pb); await W(1200); const e1 = a.voit('mannequin', PNJ.Boutique[1]); t('le personnage n\'a pas bougé ni changé de nom', e1.length === 1 && !JSON.stringify(e1[0].metadata).includes('Pirate') && await s.compter('type=mannequin') === N);
    // clics frénétiques : ni expulsion, ni erreur, menu utilisable ensuite
    q = await voisin(a, 'Marché'); for (let i = 0; i < 60; i++) { a.toucher(q[i % 2], i % 3 === 0).catch(() => {}); await W(25); } await W(1500); t('60 clics en 1,5 s : pas expulsé, le menu marche', !a.sorti && a.case('Vendre') >= 0, a.motif || a.boutons()); await a.fermer();
    // la foule, au même personnage
    const foule = []; for (let i = 0; i < 8; i++) foule.push(await e.robot(s, 'Foule' + i)); const cibles = await Promise.all(foule.map(r => voisin(r, 'Boutique'))); await W(600); const m = await Promise.all(foule.map((r, i) => cibles[i] ? clic(r, cibles[i][0]) : null)); t('8 joueurs cliquent ensemble : chacun son menu', m.every(x => x?.ouverts === 1), m.map(x => x?.ouverts)); await Promise.all(foule.map(r => r.cliquer('Blocs'))); t('et chacun peut s\'en servir', foule.every(r => r.case('cobblestone') >= 0));
    // coupé pendant le clic, puis spawn vidé et rechargé
    a.toucher(cibles[0]?.[0] || q[0]).catch(() => {}); a.couper(); for (const r of foule) await r.sortir(); await o.sortir(); await W(500); await s.demander('execute in minecraft:nuagine_iles if loaded -22 102 -14', /Test/, 3000); const vide = await attendre(async () => (await s.demander('execute in minecraft:nuagine_iles if loaded -22 102 -14', /Test (passed|failed)/, 1000))?.includes('failed'), 45000, 1000); await a.entrer(); q = await voisin(a, 'Boutique'); const bon = async () => await s.compter('type=mannequin') === N && await s.compter('type=interaction') === N, la = await attendre(bon, 8000, 500); await W(4000); t(`spawn ${vide ? 'déchargé' : 'vidé'} puis rechargé : personnages revenus, sans double`, q && la && await bon(), [q ? 'Boutique vue' : 'Boutique PAS VUE par le joueur', a.pos, await s.compter('type=mannequin'), await s.compter('type=interaction'), 'attendu ' + N]);
    t('le menu marche encore', q && (await clic(a, q[0])).ouverts === 1);
  }
};
