// Les vrais arbres du jeu, posés par « place feature » : bûches debout + tombées = bûches de départ, 64 au plus, usure égale aux bûches.
const { W, attendre } = require('../banc/outils'), { chezSoi } = require('../aide/objets'), fs = require('fs');
const ARBRES = [['oak', 'oak'], ['fancy_oak', 'oak'], ['birch', 'birch'], ['jungle_tree', 'jungle'], ['mega_jungle_tree', 'jungle'], ['mega_spruce', 'spruce'], ['dark_oak', 'dark_oak'], ['acacia', 'acacia'], ['cherry', 'cherry'], ['mangrove', 'mangrove'], ['pale_oak', 'pale_oak'], ['huge_brown_mushroom', null]];
module.exports = {
  titre: 'Objets : la Hache sur les vrais arbres du jeu', besoin: ['Nuagine', 'NuagineObjets'], minutes: 8,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), C = s.fichier('plugins', 'NuagineObjets', 'config.yml'); fs.writeFileSync(C, fs.readFileSync(C, 'utf8').replace(/rythme: \d+/, 'rythme: 4')); const M = s.fichier('plugins', 'NuagineMetiers', 'config.yml'); if (fs.existsSync(M)) fs.writeFileSync(M, fs.readFileSync(M, 'utf8').replace(/butin-double: \d+/, 'butin-double: 0')); /* sinon une bûche de plus de temps en temps */ s.dire('nuagine recharger');
    const [a, o] = await chezSoi(e, s, 'Foret'), compter = nom => { let k = 0, bas = null; for (let y = 0; y <= 34; y++) for (let x = -7; x <= 12; x++) for (let z = -9; z <= 9; z++) if (a.bloc(o.P(x, y, z))?.name === nom) { k++; const d = Math.hypot(x, z); if (y <= 1 && (!bas || y < bas.y || y === bas.y && d < bas.d)) bas = { y, d, p: o.P(x, y, z) }; } return [k, bas?.p]; };
    for (const [forme, bois] of ARBRES) {
      const nom = bois ? bois + '_log' : 'mushroom_stem'; await o.vider(); for (const [y, z] of [[0, 17], [18, 36]]) o.ordre(`fill ${o.at(-7, y, -9)} ${o.at(12, z, 9)} air`); o.ordre(`fill ${o.at(-6, -1, -8)} ${o.at(11, -1, 8)} dirt`); await W(700); s.dire('kill @e[type=item]'); await o.ici(); await o.donner('hache');
      let n = 0, pied = null; for (let k = 0; k < 8 && !n; k++) { o.ordre(`place feature minecraft:${forme} ${o.at(3, 0, 0)}`); await W(700); [n, pied] = compter(nom); }
      if (!n || !pied) { e.note(`${forme} : arbre non posé, pas joué`); continue; }
      await a.tenir('diamond_axe'); if (pied.distanceTo(a.pos.floored()) > 4) await a.placer(pied.x - 1.5, o.h.y, pied.z + .5); const coupe = await o.couper(pied); let avant = -1, calme = 0; while (calme < 4) { await W(700); const k = compter(nom)[0]; calme = k === avant ? calme + 1 : 0; avant = k; }
      const reste = await compter(nom)[0], tombe = bois ? await o.vrai(nom) : 0, use = o.use('hache') || 0; if (!bois) { t('champignon géant : la Hache reste une hache normale', coupe && n - reste === 1, [n, reste]); continue; }
      e.note(`${forme} : ${n} bûches, ${tombe} tombées, ${reste} debout, usure ${use}`); t(`${forme} : rien de perdu ni de doublé, usure juste`, coupe && tombe + reste === n && tombe > 1 && tombe <= 64 && use === tombe, [n, tombe, reste, use]);
    }
  }
};
