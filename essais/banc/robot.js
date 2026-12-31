// Un joueur : se connecte, lit le chat, clique dans les menus en lisant le nom des boutons, comme une personne.
const mineflayer = require('mineflayer'), crypto = require('crypto'), http = require('http'), { Vec3 } = require('vec3');
const { W, attendre, plat } = require('./outils');
const REPONSE = { charge: 0, refuse: 1, echec: 2, accepte: 3, telecharge: 4 };
const lireUrl = u => new Promise((ok, non) => http.get(u, r => { const l = []; r.on('data', d => l.push(d)); r.on('end', () => ok({ code: r.statusCode, corps: Buffer.concat(l) })); }).on('error', non));

class Robot {
  /** pack : 'refuse' (défaut), 'accepte', 'echec' ou 'muet' (ne répond jamais). */
  constructor(srv, nom, { pack = 'refuse', attente = 30000 } = {}) { Object.assign(this, { srv, nom, pack, attente }); this.dit = []; this.barre = []; this.packs = []; this.sorties = []; this.jetons = 8; this.jetonsA = Date.now(); }
  async entrer() {
    // resource_pack : le module de mineflayer accepterait le pack à notre place
    const b = this.b = mineflayer.createBot({ host: '127.0.0.1', port: this.srv.port, username: this.nom, auth: 'offline', version: '1.21.11', checkTimeoutInterval: 120000, logErrors: false, plugins: { resource_pack: false } });
    this.sorti = false; this.motif = null;
    b.on('messagestr', (m, pos) => (pos === 'game_info' ? this.barre : this.dit).push(m));
    b._client.on('action_bar', p => this.barre.push(plat(p.text)));
    b.on('kicked', r => { this.motif = typeof r === 'string' ? r : plat(r) || JSON.stringify(r); }); b.on('error', e => { this.erreur = e.message; }); b.on('end', () => { this.sorti = true; });
    b._client.on('add_resource_pack', p => this.#pack(p));
    if (!await attendre(() => this.sorti || this.pret, this.attente) || this.sorti) { const m = this.motif || this.erreur || 'délai dépassé'; try { b.end(); } catch {} throw Error(`${this.nom} n'arrive pas à entrer : ${m}`); }
    await W(300);
    return this;
  }
  get pret() { return !!(this.b.entity && this.b.health > 0 && this.b.inventory); }
  async #pack(p) {
    this.packs.push(p); const rep = r => { try { this.b._client.write('resource_pack_receive', { uuid: p.uuid, result: REPONSE[r] }); } catch {} };
    if (this.pack === 'muet') return; if (this.pack === 'refuse') return rep('refuse'); rep('accepte');
    if (this.pack === 'echec') return rep('echec');
    try { const r = await lireUrl(p.url), sha1 = crypto.createHash('sha1').update(r.corps).digest('hex'); this.packLu = { url: p.url, code: r.code, taille: r.corps.length, bon: r.code === 200 && sha1 === p.hash }; if (!this.packLu.bon) return rep('echec'); rep('telecharge'); rep('charge'); }
    catch (e) { this.packLu = { url: p.url, erreur: e.message, bon: false }; rep('echec'); }
  }
  /** Sort proprement ; attend que le serveur l'ait vu partir. */
  async sortir() { if (this.sorti) return; const n = this.srv.lignes.length; this.b.end(); await attendre(() => this.srv.depuis(new RegExp(`${this.nom} (lost connection|left the game)`), n), 4000); await W(150); }
  /** Coupe la connexion sans prévenir (câble arraché). */
  couper() { this.b._client.socket.destroy(); }

  // ---------- parler ----------
  /** Le jeu expulse au-delà d'environ dix messages rapprochés : on garde un rythme humain. */
  async dire(t) { for (;;) { const d = Date.now(); this.jetons = Math.min(8, this.jetons + (d - this.jetonsA) / 1050); this.jetonsA = d; if (this.jetons >= 1) break; await W(100); } this.jetons--; this.b.chat(t); }
  repere() { return this.dit.length; }
  lu(s, ms = 4000, n = 0) { return attendre(() => this.dit.slice(n).find(m => s instanceof RegExp ? s.test(m) : m.includes(s)), ms); }
  /** Commande, puis réponse attendue dans le chat. */
  async demander(c, s, ms = 4000) { const n = this.repere(); await this.dire(c); return this.lu(s, ms, n); }
  async solde() { const m = await this.demander('/solde', 'Tu as '); return m ? +m.replace(/[^0-9]/g, '') : NaN; }

  /** Solde sans les récompenses annoncées dans le chat (quêtes) : elles changent chaque jour. */
  async soldeNet() { const n = await this.solde(); return n - this.dit.filter(m => m.includes('Quête réussie')).reduce((x, m) => x + +(m.match(/\+([\d\s]+)/)?.[1].replace(/\s/g, '') || 0), 0); }

  // ---------- inventaire ----------
  objets(nom) { return this.b.inventory.items().filter(i => !nom || i.name === nom); }
  compte(nom) { const tout = [...this.b.inventory.slots.slice(5, 46)].filter(i => i && i.name === nom).reduce((s, i) => s + i.count, 0); return tout; }
  async tenir(nom) { const i = this.b.inventory.items().find(i => i.name === nom); if (!i) return false; await this.b.equip(i, 'hand'); await W(100); return true; }
  async recevoir(objet, n = 1) { const nom = objet.replace(/\[.*/s, ''), a = this.compte(nom); this.srv.dire(`give ${this.nom} ${objet} ${n}`); return attendre(() => this.compte(nom) >= a + n, 4000); }

  // ---------- menus ----------
  static nomDe(i) { if (!i) return ''; const c = (i.components || []).find(c => c.type === 'custom_name') || (i.components || []).find(c => c.type === 'item_name'); return c ? plat(c.data) : ''; }
  static lignesDe(i) { const c = (i?.components || []).find(c => c.type === 'lore'); return c ? (Array.isArray(c.data) ? c.data : [c.data]).map(plat) : []; }
  get menu() { const w = this.b.currentWindow; return w ? { w, cases: w.slots.slice(0, w.inventoryStart), titre: plat(w.title) || JSON.stringify(w.title) } : null; }
  #fenetre(f, ms = 3000) { return new Promise(r => { const ok = () => { clearTimeout(t); setTimeout(() => r(this.menu), 120); }, t = setTimeout(() => { this.b.off('windowOpen', ok); r(null); }, ms); this.b.once('windowOpen', ok); f(); }); }
  async ouvrir(c) { await this.#rythme(); return this.#fenetre(() => this.b.chat(c)); }
  async #rythme() { while (this.jetons < 1) { const d = Date.now(); this.jetons = Math.min(8, this.jetons + (d - this.jetonsA) / 1050); this.jetonsA = d; await W(50); } this.jetons--; }
  /** Case d'un bouton (nom exact, ou début) ou d'un objet réel (type). */
  case(quoi) { const c = this.menu?.cases || []; const ex = c.findIndex(i => i && Robot.nomDe(i) === quoi); if (ex >= 0) return ex; const de = c.findIndex(i => i && Robot.nomDe(i).startsWith(quoi)); return de >= 0 ? de : c.findIndex(i => i && i.name === quoi); }
  boutons() { return [...new Set((this.menu?.cases || []).filter(Boolean).map(i => Robot.nomDe(i) || i.name))]; }
  /** Clic brut : la réponse du serveur suffit, un refus n'est pas une erreur. */
  clicBrut(s, bouton = 0, mode = 0) { return Promise.race([this.b.clickWindow(s, bouton, mode).catch(() => {}), W(1500)]); }
  /** Clique et renvoie le menu qui s'ouvre, ou null si rien ne s'ouvre. */
  async cliquer(quoi, { ms = 3000 } = {}) { const s = typeof quoi === 'number' ? quoi : this.case(quoi); if (s < 0) throw Error(`${this.nom} ne trouve pas « ${quoi} » ; visibles : ${this.boutons().join(', ') || 'aucun menu'}`); return this.#fenetre(() => this.clicBrut(s), ms); }
  /** Clique un bouton qui n'ouvre rien ensuite. */
  async appuyer(quoi) { const s = typeof quoi === 'number' ? quoi : this.case(quoi); if (s < 0) throw Error(`${this.nom} ne trouve pas « ${quoi} » ; visibles : ${this.boutons().join(', ') || 'aucun menu'}`); await this.clicBrut(s); await W(200); }
  fermer() { if (this.b.currentWindow) this.b.closeWindow(this.b.currentWindow); return W(150); }

  // ---------- entités ----------
  /** Entités vues par ce joueur, d'un type donné, près d'un point s'il est donné. */
  voit(type, p, r = .3) { return Object.values(this.b.entities).filter(x => x.name === type && (!p || Math.hypot(x.position.x - p[0], x.position.y - p[1], x.position.z - p[2]) < r)); }
  /** Clic droit (les deux paquets qu'envoie le vrai jeu) ou gauche sur une entité. */
  async toucher(x, gauche) { if (gauche) return this.b.attack(x); await this.b.activateEntityAt(x, x.position.offset(0, 1, 0)); await this.b.activateEntity(x); }
  async placer(x, y, z) { this.srv.dire(`execute in minecraft:nuagine_iles run tp ${this.nom} ${x} ${y} ${z}`); return attendre(() => Math.hypot(this.pos.x - x, this.pos.z - z) < 1, 4000); }

  // ---------- monde ----------
  get pos() { return this.b.entity.position; }
  auSpawn() { return Math.abs(this.pos.x) < 100 && Math.abs(this.pos.z) < 100 && this.pos.y > 80; }
  surIle(i, r = 6) { return !!i && Math.abs(this.pos.x - i.ax) < r && Math.abs(this.pos.z - i.az) < r && Math.abs(this.pos.y - i.ay) < 6; }
  trouver(nom, d = 12) { return this.b.findBlock({ matching: b => b.name === nom, maxDistance: d }); }
  bloc(p) { return this.b.blockAt(new Vec3(p.x, p.y, p.z)); }
  /** Marche droit vers un bloc jusqu'à l'avoir à portée de main. */
  async approcher(p, d = 3.2, ms = 5000) { const loin = () => Math.hypot(this.pos.x - p.x - .5, this.pos.z - p.z - .5) > d; const t = Date.now(); while (loin() && Date.now() - t < ms) { await this.b.lookAt(new Vec3(p.x + .5, this.pos.y + 1.6, p.z + .5), true); this.b.setControlState('forward', true); this.b.setControlState('jump', this.b.entity.isCollidedHorizontally); await W(50); } this.b.clearControlStates(); await W(200); return !loin(); }
  /** Essaie de casser un bloc ; vrai si le serveur confirme qu'il a disparu. */
  async casser(p, ms = 12000) { const k = this.bloc(p), avant = k?.name; if (!k || k.type === 0) return false; try { await Promise.race([this.b.dig(k, true), W(ms).then(() => { throw Error('trop long'); })]); } catch { try { this.b.stopDigging(); } catch {} } await W(600); return this.bloc(p)?.name !== avant; }
  async coffre(p, ms = 2500) { let c; try { c = await Promise.race([this.b.openContainer(this.bloc(p)), W(ms).then(() => null)]); } catch {} if (!c) await this.fermer(); return c || null; }
}
module.exports = { Robot, Vec3 };
