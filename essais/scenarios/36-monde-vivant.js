// Un monde où des joueurs ont vraiment joué, mis à jour par la vraie mise à jour, avec coupures brutales en route : rien ne doit manquer ni changer.
const fs = require('fs'), { execFileSync } = require('child_process'), { W, attendre } = require('../banc/outils'), { publies } = require('../banc/plugins'), { depot } = require('../banc/depot'), { somme } = require('../banc/paper');
const G = 'execute in minecraft:nuagine_iles ';
module.exports = {
  titre: 'Des îles déjà jouées, mises à jour avec coupures : tout est gardé', besoin: ['Nuagine'], minutes: 7,
  async jouer(e) {
    const t = e.T.bind(e), P = publies(), d = await depot(P), s = await e.serveur({ plugins: P, demarrer: false, xmx: '3G', java: ['-Dnuagine.maj.test=' + d.adresse] });
    // améliorations achetables sans attendre d'avoir une grande île : seul ce fichier est changé
    if (P.NuagineAmeliorations) { const dos = s.fichier('plugins', 'NuagineAmeliorations'); fs.mkdirSync(dos, { recursive: true }); fs.writeFileSync(dos + '/config.yml', execFileSync('unzip', ['-p', P.NuagineAmeliorations.jar, 'config.yml'], { encoding: 'utf8' }).replace(/^  (zone|equipe|generateur|cultures): \[.*?\]/gm, (m, k, l) => m.replace(/(\d+) (\d+) (\d+)(?=[,\]])/g, '$1 $2 0'))); }
    await s.demarrer(); if (P.NuagineSpawn) await attendre(() => s.depuis(/Grand spawn posé/), 90000);
    const [a, b, c] = [await e.robot(s, 'Chef'), await e.robot(s, 'Equipier'), await e.robot(s, 'Voisine')], i = await e.ile(s, a), j = await e.ile(s, c, 'givre'), tous = [a, b, c];
    await a.demander('/ile inviter Equipier', 'Invitation'); await b.demander('/ile accepter Chef', 'rejoint'); await W(500); s.dire('nuagine argent Chef definir 50000'); s.dire('nuagine argent Equipier definir 777'); s.dire('nuagine argent Voisine definir 1234');
    if (P.NuagineAmeliorations) for (const k of [8, 17, 26]) { await a.ouvrir('/ile ameliorer'); a.clicBrut(k); if (await attendre(() => a.case('Confirmer') >= 0, 2500)) await a.appuyer('Confirmer'); await W(700); await a.fermer(); }
    if (P.NuagineMetiers) { s.dire('metiers xp Chef mineur 60000'); s.dire('metiers xp Voisine fermier 900'); await W(500); }
    for (const [r, l] of [[a, ['diamond_pickaxe[enchantments={efficiency:4},damage=20,custom_name=\'"Vieille pioche"\']', 'diamond']], [b, ['bread']], [c, ['golden_carrot']]]) for (const x of l) await r.recevoir(x, 1);
    await a.recevoir('emerald', 9); const co = await a.coffre({ x: i.x + 2, y: 101, z: i.z - 3 }); await co.deposit(a.b.registry.itemsByName.emerald.id, null, 9); await co.close();
    await a.tenir('diamond'); await a.demander('/marche vendre 333', 'En vente'); await c.recevoir('cake'); await c.tenir('cake'); await c.demander('/marche vendre 44', 'En vente');
    for (const [n, k] of [[0, 'gold_block'], [1, 'beacon'], [2, 'oak_sign']]) s.dire(`${G}run setblock ${i.x + 5 + n} 110 ${i.z + 5} ${k}`); s.dire(`${G}run setblock ${j.x + 5} 110 ${j.z + 5} chest{Items:[{Slot:3b,id:"minecraft:netherite_ingot",count:7}]}`);
    await a.ouvrir('/ile niveau'); await a.fermer(); await a.dire('/spawn'); await W(13000);
    const sac = r => r.objets().map(x => `${x.name}*${x.count}${JSON.stringify(x.components || '').includes('Vieille') ? '!' : ''}`).sort().join(','), donnees = () => Object.fromEntries(s.sql('SELECT espace,cle,json FROM donnees').map(x => [x.espace + '|' + x.cle, x.json]));
    const zone = async q => { s.dire(`${G}run forceload add ${q.x - 16} ${q.z - 16} ${q.x + 15} ${q.z + 15}`); await W(1200); return (await s.demander(`${G}if blocks ${q.x - 16} 95 ${q.z - 16} ${q.x + 15} 114 ${q.z + 15} ${q.x - 16} 95 ${q.z - 16} masked`, /Test (passed|failed)/, 5000))?.match(/count: (\d+)/i)?.[1]; };
    const coffres = async () => { const l = []; for (const [x, y, z] of [[i.x + 2, 101, i.z - 3], [j.x + 5, 110, j.z + 5]]) l.push((await s.demander(`${G}run data get block ${x} ${y} ${z} Items`, /block data|not a block/, 4000))?.replace(/\x1b\[\d+m/g, '').replace(/.*block data: /, '')); return l.join(); };
    const photo = async () => ({ iles: JSON.stringify(s.iles()), annonces: JSON.stringify(s.offres()), soldes: tous.map(r => s.soldeBase(r.nom)).join(), sacs: tous.map(sac).join(' / '), blocs: await zone(i) + ',' + await zone(j), coffres: await coffres() });
    s.dire(`${G}run gamerule random_tick_speed 0`); await W(500);   // sinon la neige posée près de la lanterne fond toute seule (île givre : un bloc en moins)
    const av = await photo(), dav = donnees(); e.note(`avant : taille ${s.ile('Chef').taille}, ${Object.keys(dav).length} données de plugins, ${s.offres().length} annonces, ${av.blocs} blocs`); if (P.NuagineAmeliorations) t('préparation : la zone a bien été agrandie', s.ile('Chef').taille > 100, s.ile('Chef').taille);
    for (const r of tous) await r.sortir(); await W(2500);
    const egal = async quand => { for (const r of tous) { r.sorti = true; await r.entrer(); } await W(3000); const ap = await photo(), dap = donnees(); for (const k of Object.keys(av)) t(`${quand} : ${k} identiques`, ap[k] === av[k], [String(av[k]).slice(0, 700), String(ap[k]).slice(0, 700)]); const m = Object.keys(dav).filter(k => dap[k] === undefined), v = Object.keys(dav).filter(k => dap[k] !== undefined && dap[k] !== dav[k]); t(`${quand} : aucune donnée de plugin perdue`, !m.length, m); if (v.length) e.note(`${quand} : données qui ont changé : ${v.map(k => `${k} ${dav[k].slice(0, 90)} → ${dap[k].slice(0, 90)}`).join(' ; ').slice(0, 900)}`); for (const r of tous) await r.sortir(); await W(2500); };
    const neuf = Object.keys(e.plugins).filter(n => e.plugins[n].jar !== P[n]?.jar); d.publier(e.plugins); await s.redemarrer(); if (neuf.length) t('les nouvelles versions sont préparées', await attendre(() => s.depuis(/Redémarre le serveur pour appliquer/), 30000)); await W(1000);
    // coupure avec les fichiers prêts, puis coupure pendant le premier démarrage des nouvelles versions
    await s.tuer(); await s.demarrer({ pret: false }); await attendre(() => s.depuis(/Enabling Nuagine v/), 60000, 5); await W(150); await s.tuer(); await s.demarrer(); if (P.NuagineSpawn) await W(6000); await attendre(() => s.depuis(/Tout est à jour/), 15000); d.h.close();
    t('les fichiers en service sont les nouveaux', Object.keys(e.plugins).every(n => somme(s.fichier('plugins', n + '.jar')) === somme(e.plugins[n].jar)), fs.readdirSync(s.fichier('plugins'))); await egal('après mise à jour et deux coupures');
    await s.redemarrer(); await egal('après un arrêt normal');
    await a.entrer(); t('le Chef retrouve son île', await (await a.dire('/ile'), attendre(() => a.surIle(s.ile('Chef')), 9000))); await c.entrer(); s.dire('nuagine argent Voisine definir 1000'); await e.offre(c, 'diamond'); await c.cliquer('diamond'); await c.appuyer('Confirmer'); await W(1200); t('une vieille annonce s\'achète', c.compte('diamond') === 1 && s.soldeBase('Voisine') === 667, [c.compte('diamond'), s.soldeBase('Voisine')]);
  }
};
