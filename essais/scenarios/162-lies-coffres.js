// Objets liés : ni rangés ailleurs, ni fabriqués, ni vendus, ni perdus.
const { calme, creer, inviter, NEUFS, W, attendre } = require('../aide-7c'), { METIERS, BLOCS, total, outils } = require('../lies-7c'), { Vec3 } = require('vec3');
module.exports = {
  titre: 'Objets liés : ni rangés ailleurs, ni fabriqués, ni vendus, ni perdus', besoin: NEUFS, minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(); await calme(s); const a = await e.robot(s, 'Titree'), b = await e.robot(s, 'Voleur'); await creer(s, a); await inviter(a, b);
    const { vrai, sac, un, vider, prendre, main, p, q, F } = await outils(e, s, a); for (const m of Object.keys(METIERS)) s.dire(`metiers xp Titree ${m} ${total(160)}`); await W(1500);
    // rangements : coffre, boîte, distributeur, enclume, four, meule, établi, sac d'objets
    await vider(); await prendre('Mineur', 75);
    for (const bloc of ['chest', 'shulker_box', 'hopper', 'dispenser', 'furnace', 'anvil', 'grindstone', 'crafting_table', 'barrel', 'smithing_table', 'crafter']) {
      F(`setblock ${q.x} ${q.y} ${q.z} ${bloc}`); await a.b.unequip('hand').catch(() => {}); await W(200); let w; try { w = await Promise.race([a.b.openBlock(a.b.blockAt(q)), W(2000).then(() => null)]); } catch {} if (!w) { t(`${bloc} s'ouvre`, false); continue; }
      const place = () => w.slots.findIndex((x, k) => k >= w.inventoryStart && x && (x.components || []).some(c => c.type === 'custom_data')), k = place(); if (k >= 0) { await a.clicBrut(k, 0, 1); await W(150); if (place() >= 0) { await a.clicBrut(place()); await a.clicBrut(0); await a.clicBrut(k); await W(150); } for (let n = 0; n < 9; n++) await a.clicBrut(0, n, 2); await a.clicBrut(0, 40, 2); } await a.fermer(); await W(400);
      const n = await vrai(); t(`${bloc} : l'objet reste dans le sac`, n === 1 && k >= 0, [k, n]); if (n !== 1) { await vider(); await prendre('Mineur', 75); } }
    F(`setblock ${q.x} ${q.y} ${q.z} air`);
    await vider(); await prendre('Mineur', 75); await main(); a.b.setQuickBarSlot((a.b.quickBarSlot + 3) % 9); F(`setblock ${q.x + 1} ${q.y} ${q.z} redstone_block`); F(`setblock ${q.x} ${q.y} ${q.z} oak_shelf[facing=west,powered=true]`); await W(500); await a.b.lookAt(q.offset(0, .5, .5), true); await a.b.activateBlock(a.b.blockAt(q), new Vec3(-1, 0, 0)).catch(() => {}); await W(500); t('étagère alimentée : elle n\'échange pas la barre', await vrai() === 1); F(`setblock ${q.x + 1} ${q.y} ${q.z} air`); F(`setblock ${q.x} ${q.y} ${q.z} air`);
    // curseur : fermeture sac plein, puis déconnexion objet au curseur
    await vider(); await prendre('Mineur', 75); let k = a.b.inventory.slots.findIndex(x => x === un()); await a.clicBrut(k); s.dire('give Titree dirt 2304'); await W(700); a.b._client.write('close_window', { windowId: 0 }); await W(700); const sol = await s.compter('type=item,nbt={Item:{components:{"minecraft:custom_data":{PublicBukkitValues:{"nuagine:lie":1b}}}}}'); t('curseur chargé, sac plein, menu fermé : l\'objet ne tombe pas au sol', !sol, sol); F('kill @e[type=item]'); await vider();
    await prendre('Mineur', 75); k = a.b.inventory.slots.findIndex(x => x === un()); await a.clicBrut(k); await W(200); a.couper(); await W(1200); t('coupé avec l\'objet au curseur : il ne tombe pas au sol', !await s.compter('type=item,nbt={Item:{components:{"minecraft:custom_data":{PublicBukkitValues:{"nuagine:lie":1b}}}}}')); await a.entrer(); await W(500);
    // fabrication, vente, jet, mort
    await vider(); s.dire('metiers xp Titree fermier 1'); await prendre('Fermier', 75); const obj = un().name; await a.clicBrut(a.b.inventory.slots.findIndex(x => x === un())); await a.clicBrut(1); await W(200); const res = a.b.inventory.slots[0]; await a.clicBrut(0, 0, 1); await a.clicBrut(1); await W(200); await a.clicBrut(20); await W(300); t(`${obj} dans la grille de fabrication : rien ne se fabrique`, !res && await vrai() === 1, [res?.name, sac().length]);
    await vider(); await prendre('Mineur', 75); await main(); await a.dire('/marche vendre 100'); await W(600); t('le marché le refuse', !s.offres().length && await vrai() === 1); await a.ouvrir('/vendre'); t('la boutique ne le propose pas', !a.boutons().some(x => /pickaxe|compass|troph/i.test(x)), a.boutons()); await a.fermer(); await a.b.tossStack(un()).catch(() => {}); await W(600); t('il ne se jette pas', await vrai() === 1);
    s.dire('kill Titree'); await W(2500); t('à la mort, il ne tombe pas', !await s.compter('type=item,nbt={Item:{components:{"minecraft:custom_data":{PublicBukkitValues:{"nuagine:lie":1b}}}}}'));
  }
};
