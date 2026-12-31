// Îles anciennes (créées par la version publiée) et neuves (créées par la version testée) : climat, neige, aube rose, pêche.
const { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins');
const G = 'execute in minecraft:nuagine_iles ';
module.exports = {
  titre: 'Îles anciennes et neuves : climat, neige, aube rose, pêche', besoin: ['Nuagine'], minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur({ plugins: publies() }), G1 = await e.robot(s, 'AncienGivre'), C1 = await e.robot(s, 'AncienCerise'), g = await e.ile(s, G1, 'givre'), c = await e.ile(s, C1, 'cerisier');
    const vrai = async q => (await s.demander(`${G}if ${q}`, /Test (passed|failed)/, 3000))?.includes('passed'), climat = async i => { s.dire(`${G}run forceload add ${i.x - 16} ${i.z - 16} ${i.x + 15} ${i.z + 15}`); await W(1500); for (const b of ['snowy_plains', 'plains', 'cherry_grove', 'desert', 'savanna', 'snowy_taiga', 'ice_spikes', 'grove', 'the_void', 'badlands']) if (await vrai(`biome ${i.x} 101 ${i.z} minecraft:${b}`)) return b; return '?'; };
    // neige et blocs posés par le joueur
    const pose = [[g.x + 6, 104, g.z + 6, 'snow_block'], [g.x + 6, 105, g.z + 6, 'snow[layers=3]'], [g.x + 7, 104, g.z + 6, 'packed_ice'], [c.x + 6, 104, c.z + 6, 'cherry_leaves[persistent=true]']]; for (const [x, y, z, b] of pose) { s.dire(`${G}run setblock ${x} ${y} ${z} ${b}`); }
    const compter = async () => { const m = []; for (const [x, y, z, b] of pose) if (!await vrai(`block ${x} ${y} ${z} ${b}`)) m.push(b); return m; };
    const avant = [await climat(g), await climat(c)], n = await s.demander(`${G}if blocks ${g.x - 16} 95 ${g.z - 16} ${g.x + 15} 108 ${g.z + 15} ${g.x - 16} 95 ${g.z - 16} masked`, /Test passed/, 4000); await s.demander('save-all flush', /Saved the game/, 20000);
    await G1.sortir(); await C1.sortir(); await s.arreter(); s.installer(e.plugins); await s.demarrer(); await W(4000);
    const apres = [await climat(g), await climat(c)]; e.note(`climat des îles anciennes : ${avant.join(', ')} → ${apres.join(', ')}`); const compte = l => l?.match(/count: (\d+)/i)?.[1], n2 = await s.demander(`${G}if blocks ${g.x - 16} 95 ${g.z - 16} ${g.x + 15} 108 ${g.z + 15} ${g.x - 16} 95 ${g.z - 16} masked`, /Test passed/, 4000);
    t('île ancienne : climat inchangé', avant.join() === apres.join(), [avant, apres]); t('île ancienne : neige, glace et feuilles posées toujours là', !(await compter()).length, await compter()); t('île ancienne : même nombre de blocs', compte(n) > 500 && compte(n) === compte(n2), [compte(n), compte(n2)]); e.note('blocs de l\'île ancienne : ' + compte(n2));
    if (e.plugins.NuagineDecor) t('l\'aube rose est active', !!s.depuis(/Aube rose active/));
    // îles neuves
    const neuves = {}; for (const k of ['cerisier', 'dune', 'givre']) { const r = await e.robot(s, 'Neuf' + k), i = await e.ile(s, r, k); neuves[k] = [r, i, await climat(i)]; if (e.plugins.NuagineDecor) t(`île neuve (${k}) : le joueur voit l'aube rose`, /aube/.test(r.b.game.dimension), r.b.game.dimension); }
    e.note('climat des îles neuves : ' + Object.entries(neuves).map(([k, v]) => `${k} ${v[2]}`).join(', '));
    // la pêche : un bassin à côté du joueur
    await G1.entrer(); await G1.dire('/ile'); await attendre(() => G1.surIle(g), 9000);
    for (const [quoi, r, i] of [['île neuve', neuves.cerisier[0], neuves.cerisier[1]], ['île ancienne', G1, g]]) {
      const [x, z] = [i.x + 20, i.z + 20]; s.dire(`${G}run fill ${x - 4} 99 ${z - 4} ${x + 4} 103 ${z + 4} stone`); s.dire(`${G}run fill ${x - 3} 100 ${z - 3} ${x + 3} 103 ${z + 3} water`); s.dire(`${G}run setblock ${x} 104 ${z - 4} stone`); s.dire(`${G}run tp ${r.nom} ${x + .5} 105 ${z - 3.5} 0 35`); await W(2500);
      await r.recevoir('fishing_rod[enchantments={lure:3}]'); await r.tenir('fishing_rod'); const av = r.objets().length; await r.b.look(Math.PI, -.7, true); await W(300); let pris = null; for (let k = 0; k < 3 && !pris; k++) { try { await Promise.race([r.b.fish(), W(45000).then(() => { throw Error('rien en 45 s'); })]); await W(1500); const o = r.objets().filter(q => q.name !== 'fishing_rod'); pris = o.length ? o.map(q => q.name) : null; } catch (x) { pris = null; try { r.b.activateItem(); } catch {} await W(800); } }
      t(`${quoi} : la pêche donne quelque chose`, !!pris, pris); if (pris) e.note(`${quoi} : pêché ${pris.join(', ')}`);
    }
  }
};
