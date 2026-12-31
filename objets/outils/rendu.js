// Affiche les vrais fichiers de modèle avec les règles du jeu : cubes, faces, rotations, positions « display ». Le reste (blocs, lumière) sert de décor.
import * as T from 'three';
const RAD = Math.PI / 180, CO = { // sommets de chaque face : haut-gauche, bas-gauche, bas-droit, haut-droit
  south: [[0,1,1],[0,0,1],[1,0,1],[1,1,1]], north: [[1,1,0],[1,0,0],[0,0,0],[0,1,0]], east: [[1,1,1],[1,0,1],[1,0,0],[1,1,0]], west: [[0,1,0],[0,0,0],[0,0,1],[0,1,1]], up: [[0,1,0],[0,1,1],[1,1,1],[1,1,0]], down: [[0,0,1],[0,0,0],[1,0,0],[1,0,1]] };
const texs = {};
const tex = async k => texs[k] ??= await (async () => { const t = await new T.TextureLoader().loadAsync('data:image/png;base64,' + D.tex[k]); t.magFilter = T.NearestFilter; t.minFilter = T.NearestFilter; t.colorSpace = T.SRGBColorSpace; t.generateMipmaps = false; return t; })();
function resoudre(k) { let m = D.models[k], o = { textures: {}, display: {} }; while (m) { o.textures = { ...m.textures, ...o.textures }; o.display = { ...m.display, ...o.display }; o.elements ??= m.elements; m = m.parent && D.models[m.parent.replace('minecraft:', '')]; } return o; }
const face1 = { up: 1, down: .55, north: .82, south: .82, east: .66, west: .66 };
async function modele(k, { teinte, plat } = {}) {
  const m = resoudre(k), g = new T.Group(), lots = {};
  for (const e of m.elements) for (const [f, q] of Object.entries(e.faces)) {
    let t = q.texture; while (t[0] == '#') t = m.textures[t.slice(1)]; t = (t.sprite ?? t).replace('minecraft:', '');
    const L = lots[t + (e.light_emission ? '|' + e.light_emission : '')] ??= { t, lum: e.light_emission ?? 0, p: [], u: [], n: [], c: [], i: [] };
    const [a, b] = [e.from, e.to], d = CO[f]; let P = d.map(c => new T.Vector3(...c.map((v, j) => v ? b[j] : a[j])));
    if (e.rotation) { const o = new T.Vector3(...e.rotation.origin), r = e.rotation, M = new T.Matrix4(); // 1.21.11 : X, puis Y, puis Z
      if (r.axis) M.makeRotationAxis(new T.Vector3(+(r.axis == 'x'), +(r.axis == 'y'), +(r.axis == 'z')), r.angle * RAD); else M.makeRotationFromEuler(new T.Euler(r.x * RAD, r.y * RAD, r.z * RAD, 'ZYX')); P = P.map(v => v.sub(o).applyMatrix4(M).add(o)); }
    const uv = q.uv ?? { up: [a[0], a[2], b[0], b[2]], down: [a[0], 16 - b[2], b[0], 16 - a[2]], north: [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]], south: [a[0], 16 - b[1], b[0], 16 - a[1]], east: [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]], west: [a[2], 16 - b[1], b[2], 16 - a[1]] }[f];
    let U = [[uv[0], uv[1]], [uv[0], uv[3]], [uv[2], uv[3]], [uv[2], uv[1]]]; for (let r = (q.rotation ?? 0) / 90; r > 0; r--) U = [U[1], U[2], U[3], U[0]];
    const n = P[1].clone().sub(P[0]).cross(P[2].clone().sub(P[0])).normalize(), s = L.p.length / 3; const te = q.tintindex !== undefined && teinte ? new T.Color(teinte) : new T.Color(1, 1, 1);
    const k = plat ? 1 : 1; P.forEach((v, j) => { L.p.push(v.x / 16, v.y / 16, v.z / 16); L.u.push(U[j][0] / 16, 1 - U[j][1] / 16); L.n.push(n.x, n.y, n.z); L.c.push(te.r * k, te.g * k, te.b * k); }); L.i.push(s, s + 1, s + 2, s, s + 2, s + 3);
  }
  for (const L of Object.values(lots)) {
    const G = new T.BufferGeometry(); G.setAttribute('position', new T.Float32BufferAttribute(L.p, 3)); G.setAttribute('uv', new T.Float32BufferAttribute(L.u, 2)); G.setAttribute('normal', new T.Float32BufferAttribute(L.n, 3)); G.setAttribute('color', new T.Float32BufferAttribute(L.c, 3)); G.setIndex(L.i);
    const map = await tex(L.t), o = { map, alphaTest: .1, vertexColors: true, side: T.FrontSide };
    const M = plat ? new T.MeshBasicMaterial(o) : new T.MeshLambertMaterial({ ...o, emissive: 0xffffff, emissiveMap: map, emissiveIntensity: L.lum / 15 * .45 }); const x = new T.Mesh(G, M); x.castShadow = x.receiveShadow = true; g.add(x);
  }
  g.userData.display = m.display; return g;
}
// applique une position « display », comme le jeu : déplacement, rotation X·Y·Z, taille, puis centre du modèle
function tenir(g, pos) { const d = { rotation: [0, 0, 0], translation: [0, 0, 0], scale: [1, 1, 1], ...g.userData.display[pos] }, o = new T.Group(); o.position.set(...d.translation.map(v => v / 16)); o.rotation.set(...d.rotation.map(v => v * RAD), 'XYZ'); o.scale.set(...d.scale); g.position.set(-.5, -.5, -.5); o.add(g); return o; }
const c = document.querySelector('canvas'); let R;
function toile(w, h, fond = null) { R ??= new T.WebGLRenderer({ canvas: c, antialias: true, alpha: true, preserveDrawingBuffer: true }); R.setPixelRatio(1); R.setSize(w, h); R.shadowMap.enabled = true; R.shadowMap.type = T.PCFSoftShadowMap; R.outputColorSpace = T.SRGBColorSpace; R.setClearColor(0, 0); const s = new T.Scene(); if (fond) s.background = fond; return s; }
function ciel() { const k = document.createElement('canvas'); k.width = 4; k.height = 256; const x = k.getContext('2d'), g = x.createLinearGradient(0, 0, 0, 256); g.addColorStop(0, '#8dbcf0'); g.addColorStop(.5, '#ffcbd4'); g.addColorStop(1, '#ffe8c8'); x.fillStyle = g; x.fillRect(0, 0, 4, 256); const t = new T.CanvasTexture(k); t.colorSpace = T.SRGBColorSpace; return t; }
function lumieres(s, cible = [0, 0, 0]) { s.add(new T.HemisphereLight(0xfff4f6, 0xc9a7b8, 1.75)); const l = new T.DirectionalLight(0xffe6c4, 1.75); l.position.set(cible[0] + 9, cible[1] + 14, cible[2] + 11); l.target.position.set(...cible); l.castShadow = true; l.shadow.mapSize.set(4096, 4096); Object.assign(l.shadow.camera, { left: -11, right: 11, top: 11, bottom: -11 }); l.shadow.bias = -.0006; l.shadow.normalBias = .02; s.add(l, l.target); }
// La Forge : [modèle, hauteur en blocs, rotation X·Y·Z, taille], comme le plugin posera ses affichages
const FORGES = { sobre: [['forge_sobre', 0, [0, 0, 0], 1], ['forge_coeur', .72, [0, 20, 0], .85]],
  spectacle: [['forge_spectacle', 0, [0, 0, 0], 1], ['forge_coeur', .74, [0, 20, 0], 1], ['forge_anneau', .74, [18, 25, 12], .8], ['forge_anneau', .74, [-52, 10, 28], .66], ['forge_eclats', .74, [0, 15, 0], .82]] };
async function montage(v, active = true) { const g = new T.Group(); for (const [n, h, r, t] of FORGES[v]) { const nom = 'nuagine_objets:block/' + n + (active && /sobre|spectacle|coeur/.test(n) ? '_active' : ''), m = await modele(nom), o = new T.Group(); m.position.set(-.5, -.5, -.5); o.add(m); o.position.set(.5, .5 + h, .5); o.rotation.set(...r.map(v => v * RAD), 'XYZ'); o.scale.setScalar(t); g.add(o); } return g; }
const VERT = '#b4ec8c'; const cache = {};
async function bloc(s, k, x, y, z, ry = 0) { const g = (cache[k] ??= await modele(k, { teinte: /leaves/.test(k) ? null : VERT })).clone(); const o = new T.Group(); g.position.set(-.5, 0, -.5); o.add(g); o.rotation.y = ry * RAD; o.position.set(x + .5, y, z + .5); s.add(o); return o; }
async function ile(s, forge) {
  const r = 5.3, B = 'block/';
  for (let x = -6; x <= 6; x++) for (let z = -5; z <= 5; z++) { const d = Math.hypot(x, z * 1.1) + .5 * Math.sin(x * 1.7 + z); if (d > r) continue; await bloc(s, B + 'grass_block', x, -1, z); for (let y = 2; y <= 2 + (r - d) * .8; y++) await bloc(s, B + (y < 4 ? 'dirt' : 'stone'), x, -y, z); }
  for (let y = 0; y < 4; y++) await bloc(s, B + 'cherry_log', -4, y, -2);
  for (let x = -3; x <= 3; x++) for (let y = 0; y <= 3; y++) for (let z = -3; z <= 3; z++) if (x * x + (y * 1.3) ** 2 + z * z < 9.5 && !(y == 0 && x == 0 && z == 0) && !((x * 7 + y * 5 + z * 3) % 6 == 0 && x * x + z * z > 5)) await bloc(s, B + 'cherry_leaves', -4 + x, 3 + y, -2 + z);
  for (const [k, x, z] of [['pink_tulip', 3, -2], ['pink_tulip', -2, 3], ['allium', 4, 0], ['short_grass', 2, 2], ['short_grass', -3, 1], ['oxeye_daisy', -1, -3], ['short_grass', 3, 1], ['cornflower', -4, 2]]) await bloc(s, B + k, x, 0, z);
  await bloc(s, B + 'lantern', 2, 0, -1); await bloc(s, B + 'crafting_table', -1, 0, -1);
  if (forge) { s.add(await montage(forge)); { const l = new T.PointLight(0xffb0d8, 1.4, 4, 1.8); l.position.set(.5, 1.2, 1.3); s.add(l); } }
}
// personnage simple, dessiné ici
function joueur(s, x, z, ry, main) {
  const g = new T.Group(), px = 1 / 16 * .9375; const cube = (w, h, d, c, X, Y, Z, parent = g) => { const m = new T.Mesh(new T.BoxGeometry(w * px, h * px, d * px), new T.MeshLambertMaterial({ color: c })); m.position.set(X * px, Y * px, Z * px); m.castShadow = m.receiveShadow = true; parent.add(m); return m; };
  cube(4, 12, 4, '#5a6aa8', -2, 6, 0); cube(4, 12, 4, '#52619c', 2, 6, 0); cube(8, 12, 4, '#ff9fc0', 0, 18, 0); cube(8, 8, 8, '#efbd92', 0, 28, 0); cube(8.6, 3, 8.6, '#7a4530', 0, 31.2, 0); cube(8.6, 6, 2, '#7a4530', 0, 28.8, -3.4); for (const e of [-2, 2]) cube(1.2, 1.4, .2, '#3a2a44', e, 28, 4.05); cube(4, 3, 4.2, '#fff3e4', 0, 24, 0.05);
  const bras = (sx, rx) => { const a = new T.Group(); a.position.set(sx * 5 * px, 22 * px, 0); a.rotation.x = rx; cube(4, 5, 4, '#ff9fc0', sx, -.5, 0, a); cube(4, 7, 4, '#efbd92', sx, -6.5, 0, a); g.add(a); return a; };
  bras(1, .12); const a = bras(-1, -.62);
  if (main) { const i = new T.Matrix4().makeScale(.9375, .9375, .9375).multiply(new T.Matrix4().makeScale(1, -1, -1)); // repère du jeu : y vers le bas
    const t = new T.Group(), M = new T.Matrix4().makeRotationX(-90 * RAD).multiply(new T.Matrix4().makeRotationY(180 * RAD)).multiply(new T.Matrix4().makeTranslation(1 / 16, .125, -.625)); M.premultiply(i); t.matrixAutoUpdate = false; t.matrix = M; t.add(tenir(main, 'thirdperson_righthand')); a.add(t); }
  g.position.set(x, 0, z); g.rotation.y = ry * RAD; s.add(g); return g;
}
window.scene = {
  async ile(w, h, forge, cam, vise, fov, outil, jx = 1.9, jz = .9, jr = -60) { const s = toile(w, h, ciel()); lumieres(s); await ile(s, forge); if (outil) joueur(s, jx, jz, jr, await modele(outil)); const k = new T.PerspectiveCamera(fov, w / h, .05, 200); k.position.set(...cam); k.lookAt(...vise); R.render(s, k); },
  async main(w, h, outil, forge = 'sobre') { // vue à la première personne : même calcul que le jeu
    const s = toile(w, h, ciel()); lumieres(s); await ile(s, forge); const k = new T.PerspectiveCamera(70, w / h, .05, 200); k.position.set(2.1, 1.62, 3.6); k.lookAt(.3, .75, .3); R.autoClear = true; R.render(s, k); R.autoClear = false; R.clearDepth();
    const s2 = new T.Scene(); s2.add(new T.HemisphereLight(0xffffff, 0xd8b8c4, 2.4)); const l = new T.DirectionalLight(0xffe6c4, 1.6); l.position.set(1, 3, 3); s2.add(l); const g = new T.Group(); g.position.set(.56, -.52, -.72); g.add(tenir(await modele(outil), 'firstperson_righthand')); s2.add(g); const k2 = new T.PerspectiveCamera(70, w / h, .01, 10); R.render(s2, k2); R.autoClear = true; },
  async case(px, k) { const s = toile(px, px), bl = /block\//.test(k), g = tenir(await modele(k, { plat: !bl }), 'gui'); s.add(g); if (bl) { s.add(new T.HemisphereLight(0xffffff, 0xc8a8b8, 1.9)); const l = new T.DirectionalLight(0xffffff, 1.4); l.position.set(-1, 3, 4); s.add(l); } const c = new T.OrthographicCamera(-.5, .5, .5, -.5, -10, 10); R.render(s, c); },
  async objet(w, h, k, ry, rx = 12, taille = 1.15, dy = -.5) { const s = toile(w, h), g = FORGES[k] ? await montage(k) : await modele(k), o = new T.Group(); g.position.set(-.5, dy, -.5); o.add(g); o.rotation.set(rx * RAD, ry * RAD, 0); s.add(o); s.add(new T.HemisphereLight(0xffffff, 0xe4c4d2, 2.5)); const l = new T.DirectionalLight(0xfff0d8, 1.7); l.position.set(-2, 3, 4); s.add(l); const a = w / h, c = new T.OrthographicCamera(-taille / 2 * a, taille / 2 * a, taille / 2, -taille / 2, -10, 10); R.render(s, c); },
};
