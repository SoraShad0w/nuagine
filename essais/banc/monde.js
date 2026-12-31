// Lecture directe des fichiers du monde, serveur arrêté : pour comparer bloc à bloc, coffres et climats compris.
const fs = require('fs'), path = require('path'), zlib = require('zlib');
function nbt(b) {
  let p = 0; const nom = () => { const n = b.readUInt16BE(p); p += 2 + n; return b.toString('utf8', p - n, p); }, N = { 1: ['readInt8', 1], 2: ['readInt16BE', 2], 3: ['readInt32BE', 4], 4: ['readBigInt64BE', 8], 5: ['readFloatBE', 4], 6: ['readDoubleBE', 8] };
  const val = t => {
    if (N[t]) { const v = b[N[t][0]](p); p += N[t][1]; return t === 4 ? v.toString() : v; } if (t === 8) return nom();
    if (t === 7 || t === 11 || t === 12) { const n = b.readInt32BE(p) * { 7: 1, 11: 4, 12: 8 }[t]; p += 4 + n; return b.subarray(p - n, p); }
    if (t === 9) { const k = b[p], n = b.readInt32BE(p + 1); p += 5; return Array.from({ length: n }, () => val(k)); }
    const o = {}; for (let k; (k = b[p++]);) { const a = nom(); o[a] = val(k); } return o;
  };
  p = 1; nom(); return val(10);
}
/** Une tranche garde ses données serrées ; lire(i) ne déplie que la case demandée. */
function cases(s, min) {
  if (!s) return null; const P = s.palette.map(x => typeof x === 'string' ? x.slice(10) : x.Name.slice(10) + (x.Properties ? '[' + Object.entries(x.Properties).sort().map(q => q.join('=')) + ']' : '')), d = s.data && Buffer.from(s.data), n = Math.max(min, 32 - Math.clz32(P.length - 1)), k = Math.floor(64 / n), m = 2 ** n - 1;
  // les deux moitiés de 32 bits, sans BigInt : bien plus rapide
  const lire = d ? i => { const o = Math.floor(i / k) * 8, j = i % k * n, bas = d.readUInt32BE(o + 4), haut = d.readUInt32BE(o); return P[j >= 32 ? haut >>> j - 32 & m : j + n <= 32 ? bas >>> j & m : (bas >>> j | haut << 32 - j) & m]; } : () => P[0];
  return { lire, egal: b => b && P.join('|') === b.P.join('|') && (d ? !!b.d && d.equals(b.d) : !b.d), P, d };
}
/** Morceaux du monde des îles : clé « x,z » -> { tranches: {y: {blocs, climats}}, boites: {« x,y,z »: contenu} }. */
function lireMonde(s, monde = 'nuagine_iles') {
  const M = new Map(), dossiers = []; const chercher = d => { for (const f of fs.readdirSync(d, { withFileTypes: true })) if (f.isDirectory()) f.name === 'region' ? dossiers.push(path.join(d, f.name)) : chercher(path.join(d, f.name)); }; chercher(s.fichier(monde));
  for (const d of dossiers) for (const f of fs.readdirSync(d).filter(f => f.endsWith('.mca'))) {
    const b = fs.readFileSync(path.join(d, f)); if (!b.length) continue;
    for (let i = 0; i < 1024; i++) { const o = b.readUIntBE(i * 4, 3) * 4096; if (!o) continue; const n = b.readUInt32BE(o), q = b.subarray(o + 5, o + 4 + n), c = nbt(b[o + 4] === 2 ? zlib.inflateSync(q) : b[o + 4] === 1 ? zlib.gunzipSync(q) : q);
      const T = {}; for (const t of c.sections || []) T[t.Y] = { blocs: cases(t.block_states, 4), climats: cases(t.biomes, 1) };
      M.set(c.xPos + ',' + c.zPos, { fini: c.Status === 'minecraft:full', tranches: T, boites: Object.fromEntries((c.block_entities || []).map(({ x, y, z, keepPacked, ...r }) => [[x, y, z], JSON.stringify(r)])) }); }
  }
  return M;
}
const bloc = (M, x, y, z) => M.get((x >> 4) + ',' + (z >> 4))?.tranches[y >> 4]?.blocs?.lire((y & 15) << 8 | (z & 15) << 4 | x & 15) ?? 'air';
const climat = (M, x, y, z) => M.get((x >> 4) + ',' + (z >> 4))?.tranches[y >> 4]?.climats?.lire((y & 15) >> 2 << 4 | (z & 15) >> 2 << 2 | (x & 15) >> 2);
/** Différences entre deux lectures : blocs [x, y, z, avant, après], climats, boites, morceaux perdus. Les morceaux nouveaux, ou pas encore finis par le jeu dans A, ne comptent pas. */
function comparer(A, B) {
  const r = { blocs: [], climats: [], boites: [], perdus: [] };
  for (const [k, a] of A) { if (!a.fini) continue; const b = B.get(k); if (!b) { r.perdus.push(k); continue; } const [X, Z] = k.split(',').map(Number);
    for (const Y of new Set([...Object.keys(a.tranches), ...Object.keys(b.tranches)])) { const u = a.tranches[Y] || {}, v = b.tranches[Y] || {};
      if (!u.blocs?.egal(v.blocs)) for (let i = 0; i < 4096; i++) { const p = u.blocs?.lire(i) ?? 'air', q = v.blocs?.lire(i) ?? 'air'; if (p !== q) r.blocs.push([X * 16 + (i & 15), Y * 16 + (i >> 8), Z * 16 + (i >> 4 & 15), p, q]); }
      if (u.climats && v.climats && !u.climats.egal(v.climats)) for (let i = 0; i < 64; i++) if (u.climats.lire(i) !== v.climats.lire(i)) r.climats.push([X * 16 + (i & 3) * 4, Y * 16 + (i >> 4) * 4, Z * 16 + (i >> 2 & 3) * 4, u.climats.lire(i), v.climats.lire(i)]); }
    for (const q of new Set([...Object.keys(a.boites), ...Object.keys(b.boites)])) if (a.boites[q] !== b.boites[q]) r.boites.push([q, a.boites[q], b.boites[q]]); }
  return r;
}
/** Le build contenu dans un jar de NuagineSpawn : zone et bloc attendu partout, air compris. */
function build(jar) {
  const d = zlib.gunzipSync(require('child_process').execFileSync('unzip', ['-p', jar, 'spawn.bin'], { maxBuffer: 1 << 26 })), e = i => d.readInt32BE(i * 4), [x0, y0, z0, W, H, L, n] = [0, 1, 2, 3, 4, 5, 6].map(e); let o = 28; const P = [];
  for (let i = 0; i < n; i++) { const k = d.readUInt16BE(o); P.push(d.toString('utf8', o + 2, o + 2 + k).replace('minecraft:', '').replace(/\[(.*)\]/, (_, q) => '[' + q.split(',').sort() + ']')); o += 2 + k; }
  const B = []; while (B.length < W * H * L) { let v = 0, k = 0, b; do { b = d[o++]; v |= (b & 127) << k; k += 7; } while (b > 127); B.push(P[v]); }
  const dedans = (x, y, z) => x >= x0 && x < x0 + W && y >= y0 && y < y0 + H && z >= z0 && z < z0 + L;
  return { x0, y0, z0, W, H, L, dedans, bloc: (x, y, z) => B[(y - y0) * W * L + (z - z0) * W + x - x0], /** Blocs du monde qui ne sont pas ceux du build (le nom, et chaque propriété écrite dans le build). */
    ecarts(M) { const r = []; for (let i = 0; i < B.length; i++) { const x = x0 + i % W, y = y0 + Math.floor(i / (W * L)), z = z0 + Math.floor(i / W) % L, m = bloc(M, x, y, z), v = B[i]; if (m === v) continue; const [a, p] = v.replace(']', '').split('['), [c, q] = m.replace(']', '').split('['); if (a !== c || (p || '').split(',').some(k => k && !(q || '').split(',').includes(k))) r.push([x, y, z, v, m]); } return r; } };
}
module.exports = { lireMonde, comparer, bloc, climat, build };
