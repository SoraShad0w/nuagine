// Générateur de minerais : tirage mesuré à chaque palier sur des milliers de blocs, comparé à config.yml.
const { calme, creer, NEUFS, ILES, W, attendre, argent, donnees, jarre, monter } = require('../aide-7c');
module.exports = {
  titre: 'Générateur : les six paliers donnent les minerais promis', besoin: NEUFS, minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), s = await e.serveur(), _ = await calme(s), a = await e.robot(s, 'Mineuse'), i = await creer(s, a); await monter(s, a); await argent(s, a, 1000000); const TOURS = +(process.env.TOURS || 10), lignes = jarre(e.plugins.NuagineAmeliorations.jar, 'config.yml').split('\ngenerateur:')[1].split('\n').filter(l => /^\s+- /.test(l)).map(l => { const m = l.replace(/^\s+- /, '').trim().split(/\s+/), o = {}; for (let k = 0; k < m.length; k += 2) o[m[k].toLowerCase()] = +m[k + 1]; return o; });
    const x = i.x - 16, z = i.z - 16, B = y => `${x} ${y} ${z} ${x + 31} ${y} ${z + 31}`, fill = async c => { const l = await s.demander(`${ILES}fill ${c}`, /Successfully filled|No blocks were filled|That position|not loaded/, 5000); return +(l?.match(/filled (\d+)/)?.[1] || 0); }, ORES = Object.keys(lignes.at(-1));
    for (let v = 0; v < lignes.length; v++) {
      if (v) { await a.ouvrir('/ile ameliorer'); await a.cliquer('Générateur de minerais'); await a.cliquer('Confirmer'); await attendre(() => donnees(s, 'NuagineAmeliorations')[i.id]?.generateur === v, 3000); }
      const eu = {}; let total = 0; for (let k = 0; k < TOURS; k++) { await fill(B(140) + ' stone'); await fill(B(141) + ' water'); await fill(B(140) + ' lava[level=2]'); for (const o of [...ORES, 'cobblestone', 'stone']) { const n = await fill(`${B(140)} bedrock replace ${o}`); eu[o] = (eu[o] || 0) + n; total += n; } }
      await fill(B(141) + ' air'); await fill(B(140) + ' air'); const parts = Object.fromEntries(ORES.map(o => [o, +(100 * (eu[o] || 0) / total).toFixed(2)])); e.note(`palier ${v}, ${total} blocs : ${ORES.map(o => `${o.replace('_ore', '')} ${parts[o]} (prévu ${lignes[v][o] || 0})`).join(', ')}`);
      // écart accepté : quatre écarts-types
      t(`palier ${v} : proportions de config.yml`, total >= 1000 * TOURS && ORES.every(o => { const p = (lignes[v][o] || 0) / 100; return p ? Math.abs(eu[o] / total - p) < 4 * Math.sqrt(p * (1 - p) / total) : !eu[o]; }), [total, parts]);
    }
  }
};
