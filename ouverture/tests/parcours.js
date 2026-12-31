// Parcours d'un nouveau joueur, sur un Paper LOCAL en online-mode=false.
// node parcours.js <dossier du serveur, avec le tube « in »> <port>   -> code 1 si un contrôle échoue
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const [,,DOS,PORT]=process.argv;const W=ms=>new Promise(r=>setTimeout(r,ms));
const id=Date.now()%1e6,N='Neuf'+id,V='Voleur'+id,I='execute in minecraft:nuagine_iles run ';
const con=c=>fs.appendFileSync(DOS+'/in',c+'\n'),journal=()=>fs.readFileSync(DOS+'/srv.log','utf8').replace(/\x1b\[[0-9;]*m/g,'');
let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const jusqua=async(f,t=9000)=>{const s=Date.now();while(Date.now()-s<t){try{if(f())return true}catch(e){}await W(100)}return false};
const bot=(n,pack)=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:+PORT,username:n,version:'1.21.11'});b.log=[];b.on('messagestr',m=>b.log.push(m));
 b._client.on('add_resource_pack',p=>{if(pack){b._client.write('resource_pack_receive',{uuid:p.uuid,result:3});b._client.write('resource_pack_receive',{uuid:p.uuid,result:0})}else b._client.write('resource_pack_receive',{uuid:p.uuid,result:1})});
 b.on('kicked',m=>{b.vire=JSON.stringify(m);r(b)});b.on('error',e=>{b.vire=e.message;r(b)});b.once('spawn',()=>r(b))});
const dit=(b,s,t=5000)=>jusqua(()=>b.log.some(m=>m.includes(s)),t);
const fen=(b,f)=>new Promise(r=>{const t=setTimeout(()=>r(null),4000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});f()});
const loin=b=>Math.max(Math.abs(b.entity.position.x),Math.abs(b.entity.position.z))>200;
const coffre=b=>b.findBlock({matching:k=>k.name==='chest',maxDistance:12});
const ouvrir=(b,c)=>Promise.race([b.openContainer(b.blockAt(c)).catch(()=>null),W(4000).then(()=>null)]);
const compte=(w,n)=>w.containerItems().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0);
(async()=>{
let [A,B]=await Promise.all([bot(N,true),bot(V,false)]);await W(2500);
T('arrive au spawn',A.entity.position.distanceTo(new Vec3(.5,101,12.5))<5,A.entity.position);
T('message de bienvenue',await dit(A,'Bienvenue'),A.log.join('|'));
T('pack accepté : pas d\'avertissement',!A.log.some(m=>m.includes('Pack non chargé')));T('pack refusé : reste connecté et prévenu',!B.vire&&await dit(B,'Pack non chargé'),B.vire);
let w=await fen(B,()=>B.chat('/menu'));T('menu sans le pack',w&&w.slots.slice(0,54).filter(Boolean).length>5);if(w)B.closeWindow(w);
// droits d'un joueur ordinaire
for(const c of['op '+V,'gamemode creative','nuagine argent '+V+' donner 999','co lookup u:'+N,'stop','give '+V+' diamond']){B.log.length=0;B.chat('/'+c);await jusqua(()=>B.log.length,3000);T('interdit : /'+c.split(' ')[0],B.log.length>0&&!/a maintenant|Made|Gave|lookup results|recherche -/i.test(B.log.join()),B.log.join('|'))}
T('toujours en survie',B.game.gameMode==='survival');
// création de l'île par les menus
w=await fen(A,()=>A.chat('/menu'));const g=w&&await fen(A,()=>A.clickWindow(4*9+3,0,0).catch(()=>{}));T('menu -> choix de l\'île',g);
if(g)A.clickWindow(9+1,0,0).catch(()=>{});T('île créée',await jusqua(()=>loin(A),12000),A.log.join('|'));await jusqua(()=>coffre(A),12000);
const c=coffre(A);T('coffre de départ',c);if(!c)throw Error('pas de coffre');const C=c.position,h=A.entity.position.floored();
w=await ouvrir(A,C);T('coffre rempli',w&&compte(w,'lava_bucket')===1);if(w)w.close();await W(300);
const sol=h.offset(1,-1,1);await A.dig(A.blockAt(sol)).catch(()=>{});await W(500);T('casse chez soi',A.blockAt(sol).type===0);
// visiteur
A.chat('/ile ouvrir');await W(300);B.chat('/ile visiter '+N);T('visite',await jusqua(()=>B.entity.position.distanceTo(A.entity.position)<12,9000));await jusqua(()=>coffre(B),9000);
T('visiteur : coffre fermé',!(await ouvrir(B,C)));const s2=h.offset(-1,-1,1);await Promise.race([B.dig(B.blockAt(s2)).catch(()=>{}),W(4000)]);await W(400);T('visiteur : ne casse pas',A.blockAt(s2).type!==0);
// Nether coupé
const x=h.x,y=h.y+12,z=h.z;con(I+`fill ${x} ${y} ${z} ${x+3} ${y+4} ${z} obsidian`);con(I+`fill ${x+1} ${y+1} ${z} ${x+2} ${y+3} ${z} air`);con(I+`setblock ${x+1} ${y+1} ${z} fire`);con(I+`tp ${N} ${x+1.5} ${y+1} ${z+.5}`);
await W(1000);con(I+`execute if block ${x+1} ${y+2} ${z} nether_portal run say PORTAIL${id}`);T('portail allumé (sinon le test suivant ne prouve rien)',await jusqua(()=>journal().includes('PORTAIL'+id),3000));await W(6000);con(I+`execute positioned ${x} ${y} ${z} if entity @a[name=${N},distance=..20] run say ICI${id}`);T('le portail ne fait pas sortir (serveur : toujours dans nuagine_iles)',await jusqua(()=>journal().includes('ICI'+id),3000)&&loin(A)&&A.entity.position.y>y,A.game.dimension);con(I+`fill ${x} ${y} ${z} ${x+3} ${y+4} ${z} air`);await W(500);A.chat('/ile');await W(5000);
// vol par un membre, puis enquête et réparation avec CoreProtect
con(I+`item replace block ${C.x} ${C.y} ${C.z} container.20 with diamond 5`);A.chat('/ile inviter '+V);await dit(B,'invite');B.chat('/ile accepter '+N);await dit(A,'rejoint');await W(5000);
w=await ouvrir(B,C);T('membre : coffre ouvert',w);if(w){const d=w.containerItems().find(i=>i.name==='diamond');if(d)await w.withdraw(d.type,null,5).catch(e=>console.log(e.message));w.close()}
await W(4000);if(/CoreProtect/.test(journal())){let n=journal().length;con(`co lookup u:${V} a:container t:1h`);T('journal : vol retrouvé',await jusqua(()=>/diamond/i.test(journal().slice(n)),9000),journal().slice(n));
 n=journal().length;for(let e=0;e<6;e++){n=journal().length;con(`co rollback u:${V} a:container t:1h r:#nuagine_iles`);await W(3000);if(!/occup|busy/i.test(journal().slice(n)))break};w=await ouvrir(A,C);T('journal : coffre réparé',w&&compte(w,'diamond')===5,journal().slice(n));if(w)w.close()}
// retour au spawn, puis reconnexion
A.chat('/spawn');T('/spawn',await jusqua(()=>!loin(A),8000));A.chat('/ile');await jusqua(()=>loin(A),8000);await W(1500);A.quit();await W(2500);A=await bot(N,true);await W(2500);T('reconnexion : toujours chez soi',loin(A),A.entity.position);
// liste blanche
con('whitelist on');await W(500);const X=await bot('Inconnu'+id,true);T('liste blanche : inconnu refusé',/not white-?listed|prépare son ouverture/i.test(X.vire||''),X.vire);con('whitelist off');
fs.writeFileSync(DOS+'/parcours.json',JSON.stringify({N,C,h}));
console.log(ko?ko+' ÉCHEC(S)':'TOUT EST BON');process.exit(ko?1:0)})().catch(e=>{console.log('ARRÊT',e.message);process.exit(1)});
setTimeout(()=>{console.log('TROP LONG');process.exit(1)},110000);
