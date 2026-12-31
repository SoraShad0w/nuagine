// La Houe : récolte et replante, sans plant perdu ni récolte doublée ; rien chez un autre ; rien en double après une coupure.
const fs = require('fs'), { W, attendre } = require('../banc/outils'), { Vec3 } = require('../banc/robot'), { chezSoi, lever } = require('../aide/objets');
const CULTURES = [['wheat', 7, 'farmland', 'wheat', 1, 1], ['carrots', 7, 'farmland', 'carrot', 1, 4], ['potatoes', 7, 'farmland', 'potato', 1, 4], ['beetroots', 3, 'farmland', 'beetroot', 1, 1], ['nether_wart', 3, 'soul_sand', 'nether_wart', 1, 3]];
module.exports = {
  titre: 'Objets : la Houe des semis', besoin: ['Nuagine', 'NuagineObjets'], minutes: 6,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), M = s.fichier('plugins', 'NuagineMetiers', 'config.yml'); if (fs.existsSync(M)) fs.writeFileSync(M, fs.readFileSync(M, 'utf8').replace(/butin-double: \d+/, 'butin-double: 0')); s.dire('nuagine recharger'); NOMS_HOUE();
    const [a, o] = await chezSoi(e, s, 'Semeur'), b = await e.robot(s, 'Curieux'), houe = async (r = a, n = 1) => { s.dire(`objets donner ${r.nom} houe ${n}`); return attendre(() => r.compte('diamond_hoe') >= n, 8000); };
    // les robots ne savent pas cliquer sur une plante : on envoie le clic du vrai jeu
    const clic = (p, r = a) => r.b._client.write('block_place', { location: p, direction: 1, hand: 0, cursorX: .5, cursorY: .5, cursorZ: .5, insideBlock: false, worldBorderHit: false, sequence: 0 }), usure = () => a.objets('diamond_hoe')[0]?.durabilityUsed || 0;
    const champ = async (c, age, sol, n) => { await o.plat(); for (let k = 0; k < n; k++) { const x = 2 + (k % 2), z = (k >> 1) - 2; o.ordre(`setblock ${o.at(x, -1, z)} ${sol}`); o.ordre(`setblock ${o.at(x, 0, z)} ${c}[age=${age}]`); } await W(600); return Array.from({ length: n }, (_, k) => o.P(2 + (k % 2), 0, (k >> 1) - 2)); };
    for (const [c, mur, sol, fruit, min, max] of CULTURES) {
      await o.vider(); await o.ici(); const l = await champ(c, mur, sol, 8); await houe(); await a.tenir('diamond_hoe'); for (const p of l) { clic(p); await W(650); } await W(600);
      let jeune = 0, vide = 0; for (const p of l) { if (await o.est(p, `${c}[age=0]`)) jeune++; else if (await o.est(p, 'air')) vide++; } const f = await o.vrai(fruit), g = c === 'wheat' ? await o.vrai('wheat_seeds') : c === 'beetroots' ? await o.vrai('beetroot_seeds') : 0;
      t(`${c} : 8 plants récoltés et replantés, récolte normale, usure 8`, jeune + vide === 8 && (vide === 0 || g === 0) && f >= 8 * min && f <= 8 * max && usure() === 8, [jeune, vide, f, g, usure()]); if (vide) e.note(`${c} : ${vide} plants sans graine dans la récolte, non replantés`);
    }
    // pas mûr, puis rafale
    await o.vider(); await o.ici(); let l = await champ('carrots', 6, 'farmland', 1); await houe(); await a.tenir('diamond_hoe'); clic(l[0]); await W(700); t('pas encore mûr : rien', await o.est(l[0], 'carrots[age=6]') && usure() === 0, usure());
    l = await champ('carrots', 7, 'farmland', 8); await a.tenir('diamond_hoe'); for (let k = 0; k < 5; k++) for (const p of l) clic(p); await W(1500); let r = 0; for (const p of l) if (await o.est(p, 'carrots[age=0]')) r++; t('40 clics d\'un coup : un seul plant, une usure', r === 1 && usure() === 1, [r, usure()]);
    // sac plein : la récolte reste au sol
    await o.vider(); l = await champ('carrots', 7, 'farmland', 1); await houe(); s.dire('give Semeur dirt 2240'); await W(800); s.dire('kill @e[type=item]'); await a.tenir('diamond_hoe'); clic(l[0]); await W(900); const n0 = await o.vrai('carrot'); t('sac plein : la récolte est au sol, le plant replanté', n0 >= 1 && n0 <= 4 && await o.est(l[0], 'carrots[age=0]'), n0);
    // réparer avec une soie, table de forgeron
    await o.vider(); await houe(); await o.donner('forge'); await o.plat(); await o.poserSur(o.P(2, 0, 2), 'blast_furnace'); await a.tenir('diamond_hoe'); s.dire('item modify entity Semeur weapon.mainhand {function:"minecraft:set_damage",damage:0.4}'); await W(600); const u0 = usure(); await o.donner('soie', 2); await a.tenir('diamond_hoe'); await a.ouvrir('/objets'); await a.appuyer('Réparer'); await W(700); await a.fermer(); t('réparée avec une soie : un quart rendu', u0 > 1500 && Math.abs(u0 - usure() - 1000) < 2 && a.compte('feather') === 1, [u0, usure(), a.compte('feather')]);
    // chez un autre, protection levée
    await a.demander('/ile ouvrir', 'ouverte'); await b.dire('/ile visiter Semeur'); await W(5000); const leve = await lever(s, b); s.dire('clear Curieux'); await W(400); l = await champ('carrots', 7, 'farmland', 1); await houe(b); await b.placer(o.h.x + .5, o.h.y, o.h.z + .5); await a.placer(o.h.x - 4.5, o.h.y, o.h.z + .5); await b.tenir('diamond_hoe'); const la = () => Math.hypot(b.pos.x - o.h.x, b.pos.z - o.h.z) < 3; await W(2000); const i0 = la(); clic(l[0], b); await W(1000); t('visiteur, protection levée : le plant reste mûr', leve && i0 && la() && await o.est(l[0], 'carrots[age=7]'), [leve, i0, la()]); await b.sortir();
    // coupures : monde sauvé avant ou non
    for (const [quoi, sauve] of [['coupure aussitôt', false], ['monde sauvé puis coupure', true]]) {
      const sauver = async () => { const n = s.lignes.length; s.dire('save-all flush'); await attendre(() => s.depuis(/Saved the game/, n), 20000); }; await o.vider(); await o.ici(); l = await champ('nether_wart', 3, 'soul_sand', 4); await houe(); await sauver(); await a.tenir('diamond_hoe'); for (const p of l) { clic(p); await W(650); } if (sauve) await sauver(); await s.tuer(); a.sorti = true; await s.demarrer(); await a.entrer(); await a.dire('/ile'); await W(5000); await o.ici(); await W(1500);
      let murs = 0, petits = 0; for (const p of l) { if (await o.est(p, 'nether_wart[age=3]')) murs++; else if (await o.est(p, 'nether_wart')) petits++; } const f = await o.vrai('nether_wart'), h = await o.vrai('diamond_hoe'); t(`${quoi} : aucun plant à la fois récolté et mûr, une houe`, h === 1 && murs + petits === 4 && f <= 3 * petits && (murs < 4 || f === 0), [murs, petits, f, h]); if (sauve) t(`${quoi} : rien de perdu`, petits === 4 && f >= 4, [petits, f]);
    }
  }
};
function NOMS_HOUE() { require('../aide/objets').NOMS.houe = 'diamond_hoe'; }
