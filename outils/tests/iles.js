const NA='A'+Date.now()%1e6,NB='B'+Date.now()%1e6;
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const W=ms=>new Promise(r=>setTimeout(r,ms));
const con=c=>fs.appendFileSync(__dirname+'/../srv/in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',m=>b.log.push(m));b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.on('error',e=>console.log('ERR',n,e.message));b.once('spawn',()=>r(b))});
const until=async(f,t=9000)=>{const s=Date.now();while(Date.now()-s<t){try{if(f())return true}catch(e){}await W(100)}return false};
const said=(b,s)=>until(()=>b.log.some(m=>m.includes(s)),4000);
const win=(b,c)=>new Promise((r)=>{const t=setTimeout(()=>r(null),3000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()});
(async()=>{const [A,B]=await Promise.all([mk(`${NA}`),mk(`${NB}`)]);await W(2500);
T('arrivée au spawn',A.entity.position.distanceTo(new Vec3(.5,101,12.5))<4,A.entity.position);
A.chat('/ile creer cerisier');T('création île',await until(()=>Math.abs(A.entity.position.x)>200||Math.abs(A.entity.position.z)>200),A.log.join('|'));await until(()=>A.findBlock({matching:b=>b.name==='chest',maxDistance:10}),15000);
if(!A.findBlock({matching:b=>b.name==='chest',maxDistance:10})){console.log('pas de blocs',Object.keys(A.world.async.columns).slice(0,8),A.entity.position)}const h=A.entity.position.floored(),o=h.offset(-2,-1,-1);console.log('   île',h+'','sol',A.blockAt(o)?.name);
const ch=A.findBlock({matching:b=>b.name==='chest',maxDistance:10});T('coffre de départ',ch);
if(ch){const c=await A.openContainer(ch);T('contenu coffre',c.containerItems().some(i=>i.name==='lava_bucket')&&c.containerItems().length>=8,c.containerItems().map(i=>i.name));const l=c.containerItems().find(i=>i.name==='lava_bucket');await c.withdraw(l.type,null,1);await c.close()}
T('arbre',await until(()=>A.findBlocks({matching:b=>b.name==='cherry_leaves',maxDistance:14,count:99}).length>20,6000));
const dig=async(b,p)=>{const k=b.blockAt(p);try{await b.lookAt(p.offset(.5,1,.5));await Promise.race([b.dig(k),W(6000)])}catch(e){}await W(700);return A.blockAt(p).type===0};
T('le chef casse',await dig(A,h.offset(1,-1,1)));
B.chat(`/ile visiter ${NA}`);T('île fermée refusée',await said(B,'fermée'));
A.chat('/ile ouvrir');await W(400);B.chat(`/ile visiter ${NA}`);T('visite île ouverte',await until(()=>B.entity.position.distanceTo(A.entity.position)<8));await until(()=>B.blockAt(ch.position)?.name==='chest',15000);
T('visiteur ne casse pas',!(await dig(B,h.offset(0,-1,-1))));
let w=await Promise.race([B.openContainer(B.blockAt(ch.position)).catch(()=>null),W(2500).then(()=>null)]);T('visiteur n\'ouvre pas le coffre',!w);
A.chat(`/ile inviter ${NB}`);await said(B,'invite');B.chat(`/ile accepter ${NA}`);T('invitation acceptée',await said(A,'rejoint'));await W(4500);
T('membre casse',await dig(B,h.offset(0,-1,-1)));
// menus
w=await win(A,()=>A.chat('/menu'));T('menu principal',w&&w.slots.slice(0,54).filter(Boolean).length>0);
if(w){const n=A.inventory.items().length;await A.clickWindow(0,0,1).catch(()=>{});await A.clickWindow(6,0,1).catch(()=>{});await W(600);T('objet de menu non volable',A.inventory.items().length===n);
 let g=await win(A,()=>A.clickWindow(3*9+0,0,0).catch(()=>{}));A.closeWindow(A.currentWindow);await W(300)}
w=await win(A,()=>A.chat('/menu'));let g=await win(A,()=>A.clickWindow(4+1*9,0,0).catch(()=>{}));T('menu gestion',g&&g!==w,g&&g.title);
// vide
con(`execute in minecraft:nuagine_iles as ${NB} at @s run tp @s `+(h.x+20)+' 60 '+h.z);T('chute dans le vide récupérée',await until(()=>B.entity.position.y>98,15000),B.entity.position);T('B en vie',B.health>0 && !require('fs').readFileSync('/tmp/claude-0/s/395465141339/scratchpad/srv/srv.log','utf8').split('\n').some(l=>l.includes(NB+' fell')));
// expulsion chef
B.chat(`/ile transferer ${NA}`);T('membre ne transfère pas',await said(B,'Seul le chef'));
A.chat(`/ile transferer ${NB}`);T('transfert',await said(A,'nouveau chef'));await W(300);
B.chat(`/ile retirer ${NA}`);T('retrait',await said(A,'Tu as quitté'));T('retiré renvoyé au spawn',await until(()=>Math.abs(A.entity.position.x)<60&&Math.abs(A.entity.position.z)<60));
A.chat('/ile creer dune');T('délai de recréation',await said(A,'pourras créer'));
con(`give ${NB} diamond 3`);await W(500);w=await win(B,()=>B.chat('/ile supprimer'));T('confirmation',w);const cc=w&&w.slots.slice(0,54).findIndex(Boolean);
if(w){await B.clickWindow(cc,0,0).catch(()=>{});T('suppression',await said(B,'effacée'));await W(1500);T('inventaire vidé',B.inventory.items().length===0);T('retour spawn',Math.abs(B.entity.position.x)<60&&Math.abs(B.entity.position.z)<60)}
con(`execute in minecraft:nuagine_iles run forceload add ${h.x} ${h.z}`);await W(16000);con(`execute in minecraft:nuagine_iles if block ${ch.position.x} ${ch.position.y} ${ch.position.z} air run say NETTOYE`);T('blocs effacés',await said(A,'NETTOYE'));con('execute in minecraft:nuagine_iles run forceload remove all');
B.chat('/ile creer givre');await said(B,'pourras');console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()})();
setTimeout(()=>{console.log('TIMEOUT');process.exit()},100000);
