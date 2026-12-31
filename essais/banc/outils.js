const W = ms => new Promise(r => setTimeout(r, ms));
/** Attend que f() soit vrai ; renvoie sa valeur, ou une valeur fausse une fois le délai passé. */
async function attendre(f, ms = 5000, pas = 50) { const t = Date.now(); for (;;) { let v; try { v = await f(); } catch {} if (v) return v; if (Date.now() - t > ms) return v; await W(pas); } }
/** Texte affiché par le jeu à partir d'un composant NBT ou JSON. */
function plat(n) {
  if (n == null) return ''; if (typeof n === 'string') return n; if (Array.isArray(n)) return n.map(plat).join('');
  if (n.type === 'string') return n.value; if (n.type === 'list') return plat(n.value?.value); const v = n.type === 'compound' ? n.value : n;
  return plat(v.text ?? v['']) + plat(v.extra);
}
module.exports = { W, attendre, plat };
