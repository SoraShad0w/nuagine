// Personnages et textes du spawn. Usage : BANC=<dossier avec node_modules/mineflayer> node habitants.js <dossier du serveur> <port> <1|2|3>
// Le serveur lit sa console dans « in » et écrit dans « srv.log ». 1 : clics ; 2 : solidité ; 3 : attend que le spawn se décharge, y entre et compte.
// La passe 3 se lance après la 2, après un redémarrage et après un plantage (kill -9), pour chercher des doubles.
// STATUES=n : nombre de statues attendues sur le podium (0 sans classement).
// PACK=1 : le joueur accepte le pack ; il doit voir nos modèles et aucun mannequin (il faut Nuagine 0.5.0). Sans PACK, l'inverse.
// 1 et 2 ne se lancent pas en même temps sur le même serveur.
// Un personnage dont la commande n'existe pas sur ce serveur doit répondre « Bientôt disponible ».
const [,,SRV,PORT,PASSE]=process.argv,ST=+(process.env.STATUES||0),PACK=!!process.env.PACK,PIECES=53,TEXTES=+(process.env.TEXTES||23),fs=require('fs'),mf=require(require.resolve('mineflayer',{paths:[process.env.BANC||process.cwd()]}));
const W=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const con=c=>fs.appendFileSync(SRV+'/in',c+'\n'),E='execute in minecraft:nuagine_iles ';
const lire=async(c,re,t=4000)=>{const d=fs.statSync(SRV+'/srv.log').size,s=Date.now();con(c);while(Date.now()-s<t){const m=fs.readFileSync(SRV+'/srv.log').subarray(d).toString().match(re);if(m)return m;await W(50)}return null};
const nb=async s=>{const m=await lire(E+`if entity @e[${s}]`,/Test passed\. Count: (\d+)|Test failed/);return !m?-1:+(m[1]||0)};
const until=async(f,t=6000)=>{const s=Date.now();while(Date.now()-s<t){if(await f())return true;await W(100)}return false};
const N='H'+Date.now()%1e6,PNJ={boutique:[-22.5,-14.5,-19.5],marche:[23.5,-14.5,20.5],quetes:[-22.5,15.5,-19.5],metiers:[23.5,15.5,20.5],gardien:[-55.5,4.5,-53.5,2.5,101]},CMD={gardien:'ile'},NP={boutique:12,marche:11,quetes:12,metiers:8,gardien:10};
(async()=>{
 if(PASSE==='3')T('spawn vide : morceaux déchargés, personne ne reste',await until(async()=>!!(await lire(E+'if loaded -22 102 -14',/Test failed/,500)),45000)&&await nb('type=mannequin')===0);
 const b=mf.createBot({host:'127.0.0.1',port:+PORT,username:N,version:'1.21.11'});const log=[];b.on('messagestr',m=>/^[+-] |\/regles/.test(m)||log.push(m));b._client.on('action_bar',p=>log.push('barre : '+JSON.stringify(p.text)));b.on('error',e=>{console.log('erreur',e.message);process.exit(2)});b.on('kicked',r=>{console.log('exclu',JSON.stringify(r));process.exit(2)});
 b._client.on('add_resource_pack',p=>(PACK?[3,4,0]:[1]).forEach(result=>b._client.write('resource_pack_receive',{uuid:p.uuid,result})));let fen=[];b.on('windowOpen',w=>fen.push(w));
 await new Promise(r=>b.once('spawn',r));await W(2500);   // joueur ordinaire : un opérateur ne verrait pas les refus de la protection
 const compte=async(nom,t=8000)=>{let v;const ok=await until(async()=>(v=[await nb('type=mannequin'),await nb('type=interaction'),await nb('type=text_display'),await nb('type=item_display')]).join()===`${5+ST},5,${TEXTES},${PIECES}`,t);T(nom+` : 5 personnages, ${ST} statue(s), 5 zones, ${TEXTES} textes (dont celui de Nuagine), ${PIECES} pièces`,ok,v)};
 const aller=(x,y,z)=>con(E+`run tp ${N} ${x} ${y} ${z}`);
 aller(0.5,101,12.5);await compte('au départ');
 if(PASSE==='1'){
  for(const [k,[x,z,cx,cz=z,cy=102]] of Object.entries(PNJ)){
   aller(cx,cy,cz);await W(1200);const pres=Object.values(b.entities).filter(e=>Math.abs(e.position.x-x)<.1&&Math.abs(e.position.z-z)<.1);
   const zone=pres.find(e=>e.name==='interaction'),pnj=pres.find(e=>e.name==='mannequin');const pieces=pres.filter(e=>e.name==='item_display'),noms=pres.filter(e=>e.name==='text_display').length;T(`${k} : vu ${PACK?'en modèle, sans mannequin':'en mannequin, sans modèle'}, un seul nom`,zone&&noms===1&&(PACK?!pnj&&pieces.length===NP[k]:pnj&&!pieces.length),pres.map(e=>e.name)+'');const corps=pnj||pieces[0];if(!zone||!corps)continue;T(k+' : regard vers le joueur',Math.cos(corps.yaw-Math.atan2(x-cx,z-cz))>.99,corps.yaw);
   const existe=!!(await lire('help '+(CMD[k]||k),/Usage|No help for|Alias/i))?.[0].match(/Usage|Alias/i);
   for(const [geste,e,f] of [['clic droit',zone,async e=>{await b.activateEntityAt(e,e.position.offset(0,1,0));await b.activateEntity(e)}],['clic gauche',zone,async e=>b.attack(e)],['clic droit sur le corps',pnj,async e=>{await b.activateEntityAt(e,e.position.offset(0,1,0));await b.activateEntity(e)}],['clic gauche sur le corps',pnj,async e=>b.attack(e)]].filter(g=>g[1])){
    fen=[];const d=log.length;await f(e);await W(900);const m=log.slice(d);
    if(existe)T(`${k}, ${geste} : ouvre le menu une fois, sans refus`,fen.length===1&&!m.length,fen.length+' '+m);else T(`${k}, ${geste} : « Bientôt disponible » une fois, sans erreur`,!fen.length&&m.length===1&&m[0].includes('Yunori › Bientôt disponible'),fen.length+' '+m);
    if(b.currentWindow)b.closeWindow(b.currentWindow)}}
  aller(0.5,101,12.5);await W(800)}
 if(PASSE==='2'){
  const S='x=-23,y=101,z=-15,dx=1,dy=3,dz=1';
  con(E+'run kill @e[type=mannequin]');await W(300);con(E+'run kill @e[type=text_display,x=-23,y=104,z=-15,dx=1,dy=2,dz=1]');con(E+'run kill @e[type=item_display,limit=9,sort=random]');await W(1500);await compte('après /kill');T('après /kill : aucun objet par terre',await nb('type=item')===0);
  con(E+`run tp @e[type=mannequin,${S}] 5 105 5`);await W(1500);T('déplacé : revenu à sa place',await nb('type=mannequin,'+S)===1);
  con(E+'run summon oak_boat -18 103 -14 {Tags:["essai"]}');con(E+`run ride @e[type=mannequin,${S},limit=1] mount @e[tag=essai,limit=1]`);await W(1800);T('mis dans une barque : revenu à sa place',await nb('type=mannequin,'+S)===1);con(E+'run kill @e[tag=essai]');
  con(E+`run damage @e[type=mannequin,${S},limit=1] 100 minecraft:explosion`);await W(300);T('invulnérable',await nb('type=mannequin')===5+ST);
  {await lire('nuaginespawn retirer',/Grand spawn retiré/,30000);T('retirer : plus personne',await nb('type=mannequin')===0&&await nb('type=interaction')===0);con(`gamemode creative ${N}`);await lire('nuaginespawn poser',/Grand spawn posé/,30000);await compte('reposé')}
 }
 console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit(ko?1:0)})();
