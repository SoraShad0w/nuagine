// Outils communs aux scénarios des objets liés. Objets liés de métier : aucune façon de les consommer, les transformer, les donner ou les perdre ; lots uniques.
const { ILES, W, attendre, } = require('./aide-7c'), { Vec3 } = require('vec3');
const cout = n => n <= 25 ? Math.round(24 * Math.pow(n, 1.5)) : 3000 + 45 * (n - 25), total = v => { let t = 0; for (let n = 1; n < v; n++) t += cout(n); return t; };
const METIERS = { mineur: 'Mineur', bucheron: 'Bûcheron', fermier: 'Fermier', eleveur: 'Éleveur', chasseur: 'Chasseur', pecheur: 'Pêcheur' };
const BLOCS = ['campfire', 'soul_campfire', 'composter', 'flower_pot', 'decorated_pot', 'oak_shelf[facing=west]', 'chiseled_bookshelf[facing=west]', 'jukebox', 'lectern[facing=west]', 'cauldron', 'water_cauldron[level=3]', 'beehive', 'crafter', 'chest', 'hopper', 'dispenser', 'cake', 'farmland', 'dirt', 'water', 'respawn_anchor', 'bell', 'note_block'];
exports.METIERS = METIERS; exports.BLOCS = BLOCS; exports.total = total;
exports.outils = async (e, s, a) => {
    const sac = () => a.b.inventory.slots.slice(5, 46).filter(x => x && (x.components || []).some(c => c.type === 'custom_data' && /nuagine:lie|"lie"/.test(JSON.stringify(c.data)))), un = () => sac()[0], vider = async () => { await a.fermer(); s.dire(`clear ${a.nom}`); await attendre(() => !a.objets().length && !sac().length, 3000) || (await a.sortir(), await a.entrer(), await W(1500)); }, vrai = async () => { const l = await s.demander(`clear ${a.nom} *[custom_data~{PublicBukkitValues:{"nuagine:lie":1b}}] 0`, new RegExp(`Found \\d+ matching|No items were found on player.*${a.nom}`)); return +(l?.match(/Found (\d+)/)?.[1] || 0); };
    const prendre = async (metier, niveau) => { for (let k = 0; k < 3 && !un(); k++) { await a.ouvrir('/metiers'); await a.cliquer(metier); await a.appuyer(`Niveau ${niveau}`); await attendre(un, 1500); await a.fermer(); } return !!un(); };
    const main = async () => { const i = un(); if (!i) return false; await a.b.equip(i, 'hand').catch(() => {}); await W(80); return true; }, p = a.pos.floored(), q = p.offset(2, 0, 0), F = c => s.dire(ILES + c);
    F(`fill ${p.x - 3} ${p.y - 1} ${p.z - 3} ${p.x + 4} ${p.y - 1} ${p.z + 3} stone`); F(`fill ${p.x - 3} ${p.y} ${p.z - 3} ${p.x + 4} ${p.y + 2} ${p.z + 3} air`); await W(500);
    return { vrai, sac, un, vider, prendre, main, p, q, F };
};
