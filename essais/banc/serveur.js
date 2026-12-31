// Un vrai serveur Paper local, dans son propre dossier, piloté par son entrée standard.
const fs = require('fs'), path = require('path'), { spawn, execFileSync } = require('child_process'), { DatabaseSync } = require('node:sqlite');
const { paper, TRAVAIL, CACHE } = require('./paper'), { DEPOT } = require('./plugins'), { attendre } = require('./outils');
const vivants = new Set(); process.on('exit', () => { for (const s of vivants) try { s.proc.kill('SIGKILL'); } catch {} });

// Lignes d'alerte normales sur un serveur de test ; tout le reste compte.
const BRUIT = [
  /SERVER IS RUNNING IN OFFLINE\/INSECURE MODE/, /The server will make no attempt to authenticate/, /While this makes the game possible to play without internet/,
  /To change this, set "online-mode"/, /Whilst this makes it possible to use/, /BungeeCord|Velocity/, /running (the server )?as (the )?root|administrative or root user|YOU ARE RUNNING THIS SERVER AS/i,
  /Spigot command line EULA|agreement to Mojang's EULA|do not agree to the above EULA|Failed to load eula/, /POTENTIAL RISKS|FOR MORE INFORMATION, SEE https:\/\/madelinemiller/, /running the latest build/, /behind the latest stable release|recommended that you update|papermc.io\/downloads/,
  /Can't keep up!/, /^\*+$/, /moved (too quickly|wrongly)!/, /This is most likely due to (a )?misconfiguration of the time/i
];

class Serveur {
  constructor({ nom, port, plugins, xmx = '2G', java = [], proprietes = {} }) {
    Object.assign(this, { nom, port, xmx, java, proprietes }); this.dossier = path.join(TRAVAIL, 'serveurs', nom);
    this.lignes = []; this.alertes = []; this.erreurs = []; this.retards = 0; this.tolere = [];
    fs.rmSync(this.dossier, { recursive: true, force: true }); fs.mkdirSync(path.join(this.dossier, 'plugins'), { recursive: true });
    for (const d of ['libraries', 'versions', 'cache']) { fs.mkdirSync(path.join(CACHE, d), { recursive: true }); fs.symlinkSync(path.join(CACHE, d), path.join(this.dossier, d)); }
    // les réglages du vrai serveur, sauf ce que des robots locaux ne permettent pas
    const p = Object.fromEntries(fs.readFileSync(path.join(DEPOT, 'serveur', 'server.properties'), 'utf8').split('\n').filter(l => /^[^#].*=/.test(l)).map(l => [l.slice(0, l.indexOf('=')), l.slice(l.indexOf('=') + 1)]));
    Object.assign(p, { 'online-mode': 'false', 'server-ip': '127.0.0.1', 'server-port': port, 'enforce-secure-profile': 'false', 'white-list': 'false' }, proprietes);
    fs.writeFileSync(path.join(this.dossier, 'server.properties'), Object.entries(p).map(([k, v]) => `${k}=${v}`).join('\n') + '\n');
    fs.writeFileSync(path.join(this.dossier, 'bukkit.yml'), 'settings:\n  connection-throttle: -1\n');
    this.installer(plugins);
    // port du pack propre à chaque serveur, pour pouvoir en lancer plusieurs à la fois ; le reste de config.yml est celui du jar
    if (plugins.Nuagine) { const c = execFileSync('unzip', ['-p', plugins.Nuagine.jar, 'config.yml'], { encoding: 'utf8' }); fs.mkdirSync(this.fichier('plugins', 'Nuagine')); fs.writeFileSync(this.fichier('plugins', 'Nuagine', 'config.yml'), c.replace(/^(  port: )\d+/m, `$1${this.portPack = port + 1000}`)); }
  }
  /** plugins : { Nom: {jar} } ; remplace ceux déjà présents du même nom. */
  installer(plugins) { for (const [n, p] of Object.entries(plugins)) fs.copyFileSync(p.jar, path.join(this.dossier, 'plugins', n + '.jar')); }
  fichier(...f) { return path.join(this.dossier, ...f); }

  async demarrer({ pret = true } = {}) {
    if (this.proc) throw Error('déjà lancé');
    const debut = Date.now(); this.debutLignes = this.lignes.length;
    // eula.agree : lancer ces essais suppose d'accepter https://aka.ms/MinecraftEULA
    const proc = this.proc = spawn('java', [`-Xms${this.xmx}`, `-Xmx${this.xmx}`, '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8', '-Dcom.mojang.eula.agree=true', ...this.java, '-jar', paper(), 'nogui'], { cwd: this.dossier, stdio: ['pipe', 'pipe', 'pipe'] });
    vivants.add(this); const journal = fs.createWriteStream(this.fichier('console.txt'), { flags: 'a' });
    for (const flux of [proc.stdout, proc.stderr]) { let reste = ''; flux.setEncoding('utf8'); flux.on('data', d => { journal.write(d); const l = (reste + d).split(/\r?\n/); reste = l.pop(); l.forEach(x => this.#lire(x)); }); }
    proc.stdin.on('error', () => {});
    this.fin = new Promise(r => proc.once('exit', (code, signal) => { vivants.delete(this); if (this.proc === proc) this.proc = null; r({ code, signal }); }));
    if (!pret) return this;
    if (!await attendre(() => !this.proc || this.depuis(/Done \([\d.,]+s\)!/), 180000) || !this.proc) throw Error(`Le serveur ${this.nom} ne démarre pas, voir ${this.fichier('console.txt')}`);
    this.duree = Date.now() - debut; return this;
  }
  #lire(brut) {
    const l = brut.replace(/\x1b\[[0-9;]*m/g, '').replace(/^> ?/, ''); if (!l.trim()) return; this.lignes.push(l);
    if (/Can't keep up!/.test(l)) this.retards++;
    const m = l.match(/^\[[\d:]+ (\w+)\]:? ?(.*)$/), niveau = m?.[1], texte = m ? m[2] : l;
    if (BRUIT.some(r => r.test(texte)) || this.tolere.some(r => r.test(texte))) return;
    if (niveau === 'ERROR' || niveau === 'FATAL' || /Could not pass event|^(Caused by: )?[\w.$]+(Exception|Error)\b/.test(texte)) this.erreurs.push(l); else if (niveau === 'WARN') this.alertes.push(l);
  }
  /** Première ligne correspondante depuis le dernier démarrage (ou depuis un repère pris avec lignes.length). */
  depuis(r, repere = this.debutLignes) { for (let i = repere; i < this.lignes.length; i++) if (r.test(this.lignes[i])) return this.lignes[i]; return null; }
  dire(c) { this.proc?.stdin.write(c + '\n'); }
  /** Envoie une commande et attend une ligne de réponse. */
  async demander(c, r, ms = 5000) { const n = this.lignes.length; this.dire(c); return attendre(() => this.depuis(r, n), ms); }
  /** Nombre d'entités chargées dans le monde des îles, d'après le serveur. */
  async compter(filtre) { const l = await this.demander(`execute in minecraft:nuagine_iles if entity @e[${filtre},x=0]`, /Test (passed|failed)/); return l ? +(l.match(/Count: (\d+)/i)?.[1] ?? (/passed/.test(l) ? 1 : 0)) : NaN; }
  async arreter() { if (!this.proc) return; this.dire('stop'); const t = setTimeout(() => { this.erreurs.push(`[banc] ${this.nom} ne s'arrête pas en 60 s`); this.proc?.kill('SIGKILL'); }, 60000); const f = await this.fin; clearTimeout(t); return f; }
  /** Coupure brutale, comme une panne de courant chez l'hébergeur. */
  async tuer() { this.proc?.kill('SIGKILL'); return this.fin; }
  async redemarrer() { await this.arreter(); return this.demarrer(); }

  /** Lecture directe de la base de Nuagine. */
  sql(q, ...v) { const d = new DatabaseSync(this.fichier('plugins', 'Nuagine', 'donnees.db'), { readOnly: true }); try { d.exec('PRAGMA busy_timeout=2000'); return d.prepare(q).all(...v); } finally { d.close(); } }
  soldeBase(nom) { return this.sql('SELECT solde FROM comptes WHERE nom=?', nom)[0]?.solde; }
  petales() { return this.sql('SELECT COALESCE(SUM(solde),0) s FROM comptes')[0].s; }
  iles() { return this.sql('SELECT json FROM iles').map(x => JSON.parse(x.json)); }
  ile(chef) { return this.iles().find(i => i.nomChef === chef); }
  offres() { return this.sql('SELECT json FROM marche').map(x => JSON.parse(x.json)); }
}
module.exports = { Serveur };
