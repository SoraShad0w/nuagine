// Gestes de donjon pour les scénarios 210 à 219, d'après aventure/outils/tests/commun.js (branche aventure). Rien de l'histoire n'est affiché ici.
const fs = require('fs'), { execFileSync } = require('child_process'), { W, attendre } = require('./banc/outils'), { Vec3 } = require('./banc/robot');
const M = 'execute in minecraft:nuagine_aventure run ', reperes = {}, lireJar = (jar, f) => JSON.parse(execFileSync('unzip', ['-p', jar, f], { encoding: 'utf8', maxBuffer: 1 << 26 }));
class Donjon {
  constructor(e, s) { this.e = e; this.s = s; const jar = e.plugins.NuagineAventure.jar; const Q = reperes[jar] ||= lireJar(jar, 'chapitres/racines/reperes.json'); this.c = lireJar(jar, 'chapitres/racines/chapitre.json'); this.R = { ...Q, carillons: Q.salles.carillons.cloches, puits: Q.salles.puits.marches, souvenirs: Q.salles.souvenirs.socles, cloches: Q.salles.veilleur.cloches }; this.verrou = Promise.resolve(); }
  pret(n = 2) { return attendre(() => this.s.depuis(new RegExp(`Donjon prêt : racines, copie ${n}`)), 150000, 200); }
  async entrer(nom, o) { const r = await this.e.robot(this.s, nom, o); this.suivre(r); return r; }
  /** cette version de mineflayer lit la poussée dans l'ancien format : à rebrancher après chaque connexion */
  suivre(r) { const b = r.b; b._client.on('entity_velocity', p => { if (b.entity && p.entityId === b.entity.id) setImmediate(() => b.entity.velocity.set(p.velocity.x, p.velocity.y, p.velocity.z)); }); return r; }
  async revenir(r) { await r.entrer(); return this.suivre(r); }
  /** État de la partie d'un joueur, ou null. Une question à la fois. */
  etat(r) { const f = async () => { const l = await this.s.demander('aventure essai etat ' + r.nom, new RegExp(`essai: (joueur=${r.nom} |aucune partie)`), 4000); if (!l || !l.includes('salle=')) return null; const o = Object.fromEntries(l.slice(l.indexOf('joueur=')).trim().split(' ').map(x => x.split('='))); r.dx = 512 * o.copie; for (const k of ['ordre', 'allumees', 'mousse']) o[k] = !o[k] || o[k] === '-' ? null : JSON.parse(o[k]); return o; }; const p = this.verrou.then(f); this.verrou = p.catch(() => {}); return p; }
  async monde(r) { return (await this.s.demander(`data get entity ${r.nom} Dimension`, new RegExp(`${r.nom} has the following entity data: "minecraft:`), 4000))?.match(/minecraft:(\w+)"/)?.[1]; }
  async aller(r, x, y, z) { this.s.dire(M + `tp ${r.nom} ${(x + r.dx).toFixed(2)} ${y.toFixed(2)} ${z.toFixed(2)}`); await attendre(() => r.pos.distanceTo(new Vec3(x + r.dx, y, z)) < 1.5, 2500); await W(120); }
  zones(r) { return Object.values(r.b.entities).filter(x => x.name === 'interaction'); }
  async taper(r, x, y, z, d = 1.5) { const q = await attendre(() => this.zones(r).find(q => Math.hypot(q.position.x - x - r.dx, q.position.z - z) < d && Math.abs(q.position.y - y) < 3), 2500); if (!q) return false; r.b.attack(q); return true; }
  async partir(r) { const n = r.repere(); await r.dire('/aventure partir'); const ok = await r.lu(/En route|dernière lanterne/, 8000, n); if (!ok) return null; await attendre(() => r.pos.y > 60 && Math.abs(r.pos.x) > -1 && this.etat(r), 4000); const o = await this.etat(r); await W(3500); await attendre(() => r.b.blockAt(r.pos.floored().offset(0, -1, 0))?.boundingBox === 'block', 8000); return o; }
  async grouper(chef, l) { for (const r of l) { const n = r.repere(); await chef.dire('/aventure inviter ' + r.nom); await r.lu("t'invite", 5000, n); await r.dire('/aventure accepter'); await chef.lu(r.nom + ' rejoint', 5000); } }
  // attend sa place : la copie d'avant est peut-être encore en remise à neuf
  async partirFile(r, e, max = 180) { const t0 = Date.now(); let n = r.repere(), o = await this.partir(r); while (!o && Date.now() - t0 < max * 1000) { await r.lu(/Le donjon est libre/, 20000, n); n = r.repere(); o = await this.partir(r); } if (o && e) e.note(`${r.nom} : au donjon après ${Math.round((Date.now() - t0) / 1000)} s`); return o; }
  // pétales gagnés sans les primes de niveau d'Aventurier que le plugin Métiers ajoute (25 × niveau, 250 au plus)
  solde(nom) {
    const { s } = this, v = s.soldeBase(nom) || 0, x = s.sql("SELECT json FROM donnees WHERE espace='NuagineMetiers' AND cle=(SELECT uuid FROM comptes WHERE nom=?)", nom)[0], pts = x ? JSON.parse(x.json).AVENTURIER || 0 : 0;
    let n = 1, t = 0, p = 0; const cout = n => n <= 25 ? Math.round(24 * n ** 1.5) : 3000 + 45 * (n - 25); while (t + cout(n) <= pts) { t += cout(n++); p += Math.min(25 * n, 250); } return v - p;
  }
  async sauter(r, k) { this.s.dire(`aventure essai salle ${r.nom} ${k}`); await W(1600); return this.etat(r); }
  // ---------- jouer les salles ----------
  async lanterne(r, i) { const [x, y, z] = this.R.lanternes[i], s = [0, 4, 5].includes(i) ? 1.6 : 0; await this.aller(r, x + .5 + (s || Math.sign(-x) * 1.6), y, z + .5); await W(200); await r.b.lookAt(new Vec3(x + r.dx + .5, y + 1.5, z + .5), true); r.b._client.write('block_place', { location: new Vec3(x + r.dx, y + 1, z), direction: 5, hand: 0, cursorX: .5, cursorY: .5, cursorZ: .5, insideBlock: false, worldBorderHit: false, sequence: 0 }); await W(400); }
  async cloche(r, k) { const [x, y, z] = this.R.carillons[k]; await this.aller(r, x + .5, y, z + 2); return this.taper(r, x + .5, y, z + .5); }
  async carillons(l) { for (let f = 0; f < 90;) { const o = await this.etat(l[0]); if (o?.salle !== 'carillons') return f; if (!o.ordre) { await W(400); continue; } await this.cloche(l[f++ % l.length], o.ordre[+o.place]); await W(250); } return -1; }
  async puits(r, de = 0) { for (let i = de; i < this.R.puits.length; i++) { const [x, y, z] = this.R.puits[i]; await this.aller(r, x + .5, y, z + .5); await W(230); } await this.aller(r, .5, 99, -86); await W(800); return (await this.etat(r))?.salle !== 'puits'; }
  async brumes(l) { for (const r of l) await this.aller(r, .5 + l.indexOf(r), 99, -108); for (let f = 0; f < 500; f++) { if (f % 4 === 0) { const o = await this.etat(l[0]); if (o?.salle !== 'brumes') return f; } await Promise.all(l.map(async r => { const z = this.zones(r).filter(q => q.position.z < -99 && q.position.z > -129 && q.position.distanceTo(r.pos) < 40).sort((p, q) => p.position.distanceTo(r.pos) - q.position.distanceTo(r.pos))[0]; if (!z) return; if (z.position.distanceTo(r.pos) > 2.6) await this.aller(r, z.position.x - r.dx + 1.4, 99, z.position.z); r.b.attack(z); })); await W(380); } return -1; }
  async souvenir(r, k) { const [x, y, z] = this.R.souvenirs[k], c = Math.abs(x) > 3; await this.aller(r, x + .5 + (c ? -Math.sign(x) * 1.5 : 0), 99, z + .5 + (c ? 0 : 1.5)); return this.taper(r, x + .5, y - 1, z + .5, 1); }
  async veilleur(l, max = 400) { for (const r of l) await this.aller(r, 2.5 + l.indexOf(r), 99, -168); for (let f = 0; f < max; f++) { const o = await this.etat(l[0]); if (!o || o.salle === 'fin') return f; for (const q of l) if (q.pos.z > -166) await this.aller(q, 2.5, 99, -168); const r = l[f % l.length], m = (o.mousse || []).findIndex(x => x > 0), k = m >= 0 ? m : (o.allumees || []).indexOf(1); if (k >= 0) { const [x, y, z] = this.R.cloches[k]; await this.aller(r, x + .5 - Math.sign(x) * 1.8, 99, z + .5 + (x ? 0 : 1.8)); await this.taper(r, x + .5, y, z + .5); } await W(300); } return -1; }
  /** Ce que la base retient de ce joueur. */
  fiche(r) { const x = this.s.sql('SELECT json FROM donnees WHERE espace=? AND cle=?', 'NuagineAventure', r.b._client.uuid)[0]; return x ? JSON.parse(x.json) : {}; }
}
module.exports = { Donjon, W, attendre, M };
