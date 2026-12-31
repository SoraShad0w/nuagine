// Statues du podium et mur, avec de vraies îles. Il faut Nuagine avec son API et NuagineNiveaux, sur un serveur neuf.
// Usage : BANC=<dossier avec node_modules/mineflayer> node podium.js <dossier du serveur> <port> <1|2>
// 1 : crée trois îles (niveaux différents) et vérifie leurs statues. 2 : la deuxième passe devant, la troisième est supprimée (attend la relecture, une minute).
const [,,SRV,PORT,PASSE]=process.argv,fs=require('fs'),crypto=require('crypto'),mf=require(require.resolve('mineflayer',{paths:[process.env.BANC||process.cwd()]}));
const W=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const con=c=>fs.appendFileSync(SRV+'/in',c+'\n'),E='execute in minecraft:nuagine_iles ',until=async(f,t)=>{const s=Date.now();while(Date.now()-s<t){if(await f())return true;await W(300)}return false};
const lire=async(c,re,t=1500)=>{const d=fs.statSync(SRV+'/srv.log').size,s=Date.now();con(c);while(Date.now()-s<t){const m=fs.readFileSync(SRV+'/srv.log').subarray(d).toString().match(re);if(m)return m;await W(50)}return null};
const uuid=n=>{const h=crypto.createHash('md5').update('OfflinePlayer:'+n).digest();h[6]=h[6]&15|48;h[8]=h[8]&63|128;return [0,4,8,12].map(i=>h.readInt32BE(i)).join(', ')};
const bot=async n=>{const b=mf.createBot({host:'127.0.0.1',port:+PORT,username:n,version:'1.21.11'});b.journal=[];b.fen=[];b.on('messagestr',m=>b.journal.push(m));b._client.on('action_bar',p=>b.journal.push('barre : '+JSON.stringify(p.text)));b.on('windowOpen',w=>b.fen.push(w));b.on('error',e=>console.log(n,e.message));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));await new Promise(r=>b.once('spawn',r));await W(1500);return b};
const Z={1:[104,0],2:[103,-4],3:[102,4]};
const statue=async i=>{const m=await lire(E+`run data get entity @e[type=mannequin,x=57,y=${Z[i][0]},z=${Z[i][1]},dx=0,dy=1,dz=0,limit=1] profile`,/following entity data: (.*)|No entity was found/);return m?.[1]?.replace(/\x1b\[[0-9;]*m/g,'')||null};
const verifier=async(nom,l,t)=>{let v;const ok=await until(async()=>{v=[await statue(1),await statue(2),await statue(3)];return v.every((x,i)=>l[i]?x&&x.includes(uuid(l[i])):!x)},t);T(nom,ok,JSON.stringify(v)+' attendu '+l.map(uuid));let a;T(`  ${3-l.length} armure(s) aux places libres`,await until(async()=>{const m=await lire(E+'run execute if entity @e[type=armor_stand,x=50,y=98,z=-8,dx=14,dy=12,dz=16]',/Count: (\d+)|Test failed/i);a=+(m?.[1]||0);return a===3-l.length},4000),a)};
const niveau=async(b,h)=>{const p=b.entity.position.floored();con(E+`run fill ${p.x+8} ${p.y+20} ${p.z+8} ${p.x+13} ${p.y+20+h} ${p.z+13} diamond_block`);await W(500);b.once('windowOpen',w=>b.clickWindow(40,0,0).catch(()=>{}));b.chat('/ile niveau');await until(()=>b.journal.some(m=>m.includes('passe au niveau')),12000)};
const ile=async b=>{await until(()=>Math.max(Math.abs(b.entity.position.x),Math.abs(b.entity.position.z))>200,15000);await W(1500)};
(async()=>{
 if(PASSE==='1'){for(const [n,h] of [['Mirabelle_du_Lac',9],['Tomoe',5],['Lucas59',2]]){const b=await bot(n);b.chat('/ile creer cerisier');await ile(b);await niveau(b,h);b.quit();await W(300)}}
 const b=await bot('Temoin');con(E+'run tp Temoin 54.5 101 0.5');await W(1500);
 await verifier('trois statues, dans l\'ordre',['Mirabelle_du_Lac','Tomoe','Lucas59'],63000);
 if(PASSE==='1'){const e=Object.values(b.entities).find(e=>e.name==='mannequin');T('statue vue par le joueur',!!e);if(e){const d=b.journal.length;await b.activateEntityAt(e,e.position.offset(0,1,0));await b.activateEntity(e);b.attack(e);await W(900);T('clic sur une statue : rien, pas même un refus',!b.fen.length&&b.journal.length===d,b.journal.slice(d)+'')}}
 else{const [t,l]=await Promise.all([bot('Tomoe'),bot('Lucas59')]);t.chat('/ile');l.chat('/ile supprimer');await W(1500);const w=l.fen.at(-1);if(w)await l.clickWindow(w.slots.slice(0,54).findIndex(Boolean),0,0).catch(()=>{});await ile(t);await niveau(t,20);console.log('  ',t.journal.at(-1),'|',l.journal.at(-1));t.quit();l.quit();
  await verifier('nouvel ordre, place vide après une suppression',['Tomoe','Mirabelle_du_Lac'],64000)}
 console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit(ko?1:0)})();
