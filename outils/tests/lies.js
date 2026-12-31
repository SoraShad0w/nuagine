// Objets liés au joueur (clé nuagine:lie) : refusés au marché, même rangés dans un autre objet, et jamais repris par la boutique. Usage : lies.js
const mf=require('mineflayer'),fs=require('fs');const W=ms=>new Promise(r=>setTimeout(r,ms)),con=c=>fs.appendFileSync(process.cwd()+'/../srv/in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const L='custom_data={PublicBukkitValues:{"nuagine:lie":1b}}',LI='components:{"minecraft:custom_data":{PublicBukkitValues:{"nuagine:lie":1b}}}';
(async()=>{const n='V'+Date.now()%1e6,A=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});A.log=[];A.on('messagestr',(m,t)=>{if(t!=='game_info')A.log.push(m)});A._client.on('add_resource_pack',p=>A._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));await new Promise(r=>A.once('spawn',r));await W(1200);con('op '+n);
const until=async(f,t=3000)=>{const s=Date.now();while(Date.now()-s<t){if(f())return true;await W(50)}return false},main=()=>A.inventory.slots[36];
const essai=async(nom,objet,re,garde)=>{con(`item replace entity ${n} hotbar.0 with air`);await until(()=>!main());con(`item replace entity ${n} hotbar.0 with ${objet}`);T(nom+' : objet reçu',await until(()=>main()));A.setQuickBarSlot(0);await W(150);const d=A.log.length;A.chat('/marche vendre 50');const v=await until(()=>A.log.slice(d).some(m=>re.test(m)));await W(150);T(nom,v&&!!main()===garde,A.log.slice(d).join(' / '))};
await essai('objet lié refusé',`diamond[${L}]`,/Cet objet est lié à toi/,true);
await essai('lié dans une boîte',`shulker_box[container=[{slot:0,item:{id:"minecraft:dirt"}},{slot:5,item:{id:"minecraft:diamond",${LI}}}]]`,/Il y a dedans un objet lié/,true);
await essai('lié dans un sac',`bundle[bundle_contents=[{id:"minecraft:diamond",${LI}}]]`,/Il y a dedans/,true);
await essai('lié dans un sac dans une boîte',`shulker_box[container=[{slot:0,item:{id:"minecraft:bundle",components:{"minecraft:bundle_contents":[{id:"minecraft:diamond",${LI}}]}}}]]`,/Il y a dedans/,true);
await essai('flèche liée dans une arbalète',`crossbow[charged_projectiles=[{id:"minecraft:arrow",${LI}}]]`,/Il y a dedans/,true);
await essai('boîte ordinaire acceptée','shulker_box[container=[{slot:0,item:{id:"minecraft:dirt"}}]]',/En vente/,false);
await essai('autre marque acceptée','diamond[custom_data={PublicBukkitValues:{"autre:cle":1b}}]',/En vente/,false);
con(`item replace entity ${n} hotbar.0 with diamond[${L}] 3`);await W(400);const w=await new Promise(r=>{A.once('windowOpen',r);A.chat('/vendre')});await W(200);T('boutique : diamants liés non proposés',!w.slots.slice(0,36).some(i=>i?.name==='diamond'));A.closeWindow(w);await W(200);
const w2=await new Promise(r=>{A.once('windowOpen',r);A.chat('/marche')});await W(200);const w3=await new Promise(r=>{A.once('windowOpen',r);A.clickWindow(37,0,0).catch(()=>{})});await W(200);const d=A.log.length;A.clickWindow(54+27,0,0).catch(()=>{});T('menu de mise en vente : refusé au choix',await until(()=>A.log.slice(d).some(m=>m.includes('lié à toi'))),A.log.slice(d).join('/'));
console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()})().catch(e=>{console.log('KO ',e);process.exit(1)});
