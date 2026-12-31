const { W, attendre } = require('../banc/outils'), { chezSoi, terrain, NOMS, I } = require('../aide/objets');
module.exports = {
  titre: 'Objets : la Canne, et ce que le jeu pourrait faire de nos objets', besoin: ['Nuagine', 'NuagineObjets'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), [a, o] = await chezSoi(e, s, 'Pecheur'), b = await e.robot(s, 'Visiteur');
    const bassin = async () => { await o.plat(); o.ordre(`fill ${o.at(3, -2, -2)} ${o.at(6, -2, 2)} dirt`); o.ordre(`fill ${o.at(3, -1, -2)} ${o.at(6, -1, 2)} water`); o.ordre(`fill ${o.at(7, -1, -3)} ${o.at(7, 6, 3)} glass`); await W(500); };
    const lancer = async (r = a, attente = 1500) => { await r.b.look(-Math.PI / 2, -.15, true); await W(200); r.b.activateItem(); await W(attente); const vu = r.voit('fishing_bobber').length > 0; r.b.activateItem(); await W(2600); return vu; };
    const jeter = (n, x, z, k = 1) => o.ordre(`summon item ${o.h.x + x} ${o.h.y}.2 ${o.h.z + z} {Item:{id:"minecraft:${n}",count:${k}}}`);
    // four : la canne est un combustible du jeu
    await o.donner('canne'); o.ordre(`setblock ${o.at(0, 0, 2)} furnace`); await a.recevoir('raw_iron', 2); await attendre(() => a.bloc(o.P(0, 0, 2))?.name === 'furnace', 3000); let f = await a.b.openFurnace(a.bloc(o.P(0, 0, 2))); await f.putInput(a.b.registry.itemsByName.raw_iron.id, null, 1).catch(() => {}); await f.putFuel(a.b.registry.itemsByName.fishing_rod.id, null, 1).catch(() => {}); await W(1500); const dedans = f.fuelItem()?.name; f.close(); await W(500); const feu = await o.est(o.P(0, 0, 2), 'furnace[lit=true]');
    t('four : la canne n\'est pas brûlée comme du bois', !feu && (a.compte('fishing_rod') === 1 || dedans === 'fishing_rod'), [a.compte('fishing_rod'), dedans, feu]);
    // par un vrai entonnoir, dans les trois fours ; témoin : une canne ordinaire, elle, brûle
    for (const [four, cru] of [['furnace', 'raw_iron'], ['blast_furnace', 'raw_iron'], ['smoker', 'beef']]) for (const nous of [true, false]) {
      o.ordre(`fill ${o.at(-1, 0, 2)} ${o.at(0, 0, 2)} air`); await W(400); o.ordre(`setblock ${o.at(0, 0, 2)} ${four}`); o.ordre(`setblock ${o.at(-1, 0, 2)} hopper[facing=east]`); await attendre(() => a.bloc(o.P(-1, 0, 2))?.name === 'hopper', 3000); await o.vider(); if (nous) await o.donner('canne'); else await a.recevoir('fishing_rod', 1); o.ordre(`item replace block ${o.at(0, 0, 2)} container.0 with ${cru} 2`);
      const c = await a.coffre(o.P(-1, 0, 2)); if (c) { await c.deposit(a.b.registry.itemsByName.fishing_rod.id, null, 1).catch(() => {}); await W(2500); c.close(); await W(300); } const lit = await o.est(o.P(0, 0, 2), four + '[lit=true]'), la = /passed/.test(await s.demander(`execute in minecraft:nuagine_iles if items block ${o.at(0, 0, 2)} container.1 fishing_rod`, /Test (passed|failed)/) || '') || /passed/.test(await s.demander(`execute in minecraft:nuagine_iles if items block ${o.at(-1, 0, 2)} container.* fishing_rod`, /Test (passed|failed)/) || '');
      if (nous) t(`${four} par entonnoir : notre Canne ne brûle pas et existe encore`, !!c && !lit && la, [!!c, lit, la]); else t(`témoin ${four} : une canne ordinaire brûle`, !!c && lit, [!!c, lit, la]);
    }
    o.ordre(`fill ${o.at(-1, 0, 2)} ${o.at(0, 0, 2)} air`);
    // pêche simple
    await o.vider(); await o.donner('canne'); await bassin(); await a.tenir('fishing_rod'); for (let k = 0; k < 3; k++) jeter('diamond', 5, k - 1, 5); await W(900); let vu = await lancer(); t('15 diamants au sol : 15 dans le sac', vu && a.compte('diamond') === 15 && o.total('diamond') === 15, [vu, a.compte('diamond'), o.total('diamond')]); t('un lancer, un usage', o.use('canne') === 1, o.use('canne'));
    // 40 piles : 32 au plus, rien ne se perd
    s.dire('clear Pecheur diamond'); for (let k = 0; k < 40; k++) o.ordre(`summon item ${o.h.x + 4 + k % 5 * .5} ${o.h.y}.2 ${o.h.z - 1 + Math.floor(k / 5) * .3} {Item:{id:"minecraft:emerald",count:1,components:{"minecraft:custom_data":{n:${k}}}}}`); await W(900); await lancer(); const n1 = a.compte('emerald'); await W(300); t('40 piles différentes : aucune perdue ni doublée', o.total('emerald') === 40 && n1 > 0, [n1, o.total('emerald')]);
    // sac plein : les objets restent au sol
    await o.vider(); await o.donner('canne'); s.dire('give Pecheur dirt 2240'); await W(700); s.dire('kill @e[type=item]'); await a.tenir('fishing_rod'); jeter('gold_ingot', 5, 0, 7); await W(700); await lancer(); t('sac plein : rien ne disparaît', o.total('gold_ingot') === 7, [a.compte('gold_ingot'), o.total('gold_ingot')]);
    // deux joueurs tirent les mêmes objets, puis un visiteur
    await o.vider(); await a.demander('/ile ouvrir', 'ouverte'); await a.demander('/ile inviter Visiteur', 'Invitation'); await b.demander('/ile accepter Pecheur', 'rejoint'); await W(4500); await o.donner('canne', 1); await o.donner('canne', 1, b); await bassin(); await o.ici(); await b.placer(o.h.x + .5, o.h.y, o.h.z + 1.5); await a.tenir('fishing_rod'); await b.tenir('fishing_rod'); await W(500); for (let k = 0; k < 6; k++) jeter('diamond', 5, k % 3 - 1, 10); await W(900); await Promise.all([lancer(a), lancer(b)]); await W(500); const deux = o.total('diamond') + b.compte('diamond'); t('deux cannes sur les mêmes objets : 60 diamants, ni plus ni moins', deux === 60, [a.compte('diamond'), b.compte('diamond'), o.total('diamond')]);
    // boutique et vente : refusés
    await o.vider(); for (const q of ['eclat', 'soie', 'petale', 'pioche', 'hache', 'canne']) await o.donner(q); const av = s.soldeBase('Pecheur'); await a.ouvrir('/vendre'); if (a.case('Tout vendre') >= 0) await a.appuyer('Tout vendre'); await W(800); await a.fermer(); t('/vendre ne prend aucun de nos objets', ['eclat', 'soie', 'petale', 'pioche', 'hache', 'canne'].every(q => a.compte(NOMS[q]) === 1), a.objets().map(x => x.name));
  }
};
