// Raccourcis pour les essais de NuagineObjets : terrain plat, arbre, comptes qui réunissent sac et sol.
const { W, attendre } = require('../banc/outils'), { Vec3 } = require('../banc/robot');
const I = 'execute in minecraft:nuagine_iles run ', NOMS = { eclat: 'amethyst_shard', petale: 'nautilus_shell', soie: 'feather', forge: 'blast_furnace', pioche: 'diamond_pickaxe', hache: 'diamond_axe', canne: 'fishing_rod', houe: 'diamond_hoe' };
/** Le terrain d'un robot : h = la case de ses pieds. o.at(x,y,z) pour une commande, o.P(x,y,z) pour un point. */
async function terrain(e, s, r, h = r.pos.floored()) {
  const P = (x, y, z) => h.offset(x, y, z), at = (x, y, z) => `${h.x + x} ${h.y + y} ${h.z + z}`, ordre = c => s.dire(I + c);
  const o = {
    h, P, at, ordre, noms: NOMS,
    est: async (p, b) => /passed/.test(await s.demander(`${I}execute if block ${p.x} ${p.y} ${p.z} ${b}`, /Test (passed|failed)/) || ''),
    vider: async () => { await r.fermer(); s.dire('kill @e[type=item]'); await W(150); s.dire(`clear ${r.nom}`); await attendre(() => !r.objets().length, 4000); },
    plat: async () => { ordre(`fill ${at(-6, 0, -6)} ${at(8, 14, 8)} air`); ordre(`fill ${at(-6, -1, -6)} ${at(8, -1, 8)} dirt`); await W(300); s.dire('kill @e[type=item]'); await attendre(() => r.bloc(P(8, -1, 8))?.name === 'dirt' && r.bloc(P(-1, -1, 0))?.name === 'dirt', 8000); await W(300); },
    ici: () => r.placer(h.x + .5, h.y, h.z + .5),
    donner: async (q, n = 1, qui = r) => { const a = qui.compte(NOMS[q]); s.dire(`objets donner ${qui.nom} ${q} ${n}`); return attendre(() => qui.compte(NOMS[q]) >= a + n, 8000); },
    /** Arbre écrit d'un coup : n bûches, chapeau de feuilles qui ont poussé. */
    arbre: async (x = 2, z = 0, n = 6, bois = 'oak') => { ordre(`fill ${at(x - 1, n - 2, z - 1)} ${at(x + 1, n, z + 1)} ${bois}_leaves[persistent=false,distance=1]`); ordre(`fill ${at(x, 0, z)} ${at(x, n - 1, z)} ${bois}_log`); await attendre(() => r.bloc(P(x, n - 1, z))?.name === bois + '_log', 4000); await W(200); },
    /** Bûches encore debout autour du terrain. */
    debout: (nom = 'oak_log') => { let k = 0; for (let x = -6; x <= 8; x++) for (let z = -6; z <= 8; z++) for (let y = 0; y <= 14; y++) if (r.bloc(P(x, y, z))?.name === nom) k++; return k; },
    /** Sac et sol réunis, vus par ce robot. */
    total: nom => r.compte(nom) + Object.values(r.b.entities).filter(x => x.name === 'item').reduce((k, x) => { let i; try { i = x.getDroppedItem(); } catch {} return k + (i?.name === nom ? i.count : 0); }, 0),
    /** Compte sûr, demandé au serveur : sac, puis objets au sol (le sac vu par un robot peut garder un objet fantôme). */
    vrai: async (nom, qui = r) => { const l = await s.demander(`clear ${qui.nom} ${nom} 0`, /Found (\d+) matching|No items were found/); let n = +(l?.match(/Found (\d+)/)?.[1] || 0); await s.demander('scoreboard objectives add sol dummy', /objective/i); s.dire('scoreboard players set #t sol 0'); s.dire('scoreboard players reset @e[type=item] sol'); ordre(`execute as @e[type=item,nbt={Item:{id:"minecraft:${nom}"}}] store result score @s sol run data get entity @s Item.count`); s.dire('scoreboard players operation #t sol += @e[type=item] sol'); const m = await s.demander('scoreboard players get #t sol', /#t has (-?\d+)/); return n + +(m?.match(/#t has (-?\d+)/)?.[1] || 0); },
    use: (q, qui = r) => qui.objets(NOMS[q])[0]?.durabilityUsed,
    user: async (q, part) => { await r.tenir(NOMS[q]); s.dire(`item modify entity ${r.nom} weapon.mainhand {function:"minecraft:set_damage",damage:${part}}`); await W(500); },
    couper: async (p, qui = r) => { await qui.b.lookAt(p.offset(.5, .5, .5), true); await Promise.race([qui.b.dig(qui.bloc(p), true).catch(() => {}), W(9000)]); return attendre(() => qui.bloc(p)?.name === 'air', 3000); },
    poserSur: async (p, nom, qui = r) => { await qui.tenir(nom); await qui.b.lookAt(p.offset(.5, 0, .5), true); await qui.b.placeBlock(qui.bloc(p.offset(0, -1, 0)), new Vec3(0, 1, 0)).catch(() => {}); await W(400); },
  };
  return o;
}
/** Île neuve, sac vide, terrain plat. */
async function chezSoi(e, s, nom) { const r = await e.robot(s, nom); await e.ile(s, r); await W(1200); const o = await terrain(e, s, r); await o.vider(); await o.plat(); await o.ici(); return [r, o]; }
/** Protection levée pour ce robot : sans elle, un essai « chez un autre » ne prouverait que la protection de Nuagine. */
async function lever(s, r) { await s.demander(`op ${r.nom}`, /server operator|Nothing changed/); await W(300); return !!await r.demander('/nuagine bypass', 'Protection ignorée'); }
module.exports = { lever, terrain, chezSoi, NOMS, I };
