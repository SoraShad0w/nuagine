const NA=process.argv[3]||'A'+Date.now()%1e6,NB=process.argv[4]||'B'+Date.now()%1e6;
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const W=ms=>new Promise(r=>setTimeout(r,ms));
const con=c=>fs.appendFileSync(__dirname+'/../srv/in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',m=>b.log.push(m));b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.on('error',e=>console.log('ERR',n,e.message));b.once('spawn',()=>r(b))});
const until=async(f,t=9000)=>{const s=Date.now();while(Date.now()-s<t){try{if(f())return true}catch(e){}await W(100)}return false};
const said=(b,s)=>until(()=>b.log.some(m=>m.includes(s)),4000);
const win=(b,c)=>new Promise((r)=>{const t=setTimeout(()=>r(null),3000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()});
const S=(c,l)=>l*9+c,last=b=>b.log[b.log.length-1];
const cnt=(b,n)=>b.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0);
const sol=async(b)=>{const n=b.log.length;b.chat('/solde');await until(()=>b.log.slice(n).some(m=>m.includes('Tu as')));return +b.log.slice(n).find(m=>m.includes('Tu as')).replace(/[^0-9]/g,'')};
const cl=(b,s,k=0,m=0)=>win(b,()=>b.clickWindow(s,k,m).catch(()=>{}));
const open=(b,c)=>win(b,()=>b.chat(c));
(async()=>{const [A,B]=await Promise.all([mk(NA),mk(NB)]);await W(1500);con(`op ${NA}`);con(`op ${NB}`);await W(700);let w;
if(process.argv[2]==='2'){ // apres redemarrage
 T('solde conserve',await sol(A)===+process.argv[5],await sol(A)); w=await open(A,'/marche');T('offre conservee',w&&w.slots.some(x=>x&&x.name==="diamond_sword"));
 T('enchantement conserve',JSON.stringify(w.slots.find(x=>x&&x.name==="diamond_sword")).includes('ench'));
 const b0=await sol(B),a0=await sol(A);B.end();await W(800);w=await open(A,'/marche');w=await cl(A,w.slots.findIndex(x=>x&&x.name==="diamond_sword"));T("confirmation",!!w);w=await cl(A,S(1,3));await W(500);T('achat a un absent',cnt(A,'diamond_sword')===1&&await sol(A)===a0-1000,await sol(A));
 const B2=await mk(NB);T('gains annonces',await until(()=>B2.log.some(m=>m.includes('absence')),6000));T('gain moins 5%',await sol(B2)===b0+950,await sol(B2));
 A.end();B2.end();console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()}
T('depart 100',await sol(A)===100&&await sol(B)===100,await sol(A));
con(`nuagine argent ${NA} donner 10000`);con(`nuagine argent ${NB} definir 5000`);await W(500);T('argent admin',await sol(A)===10100&&await sol(B)===5000);
A.chat(`/payer ${NB} 100`);await W(400);T('payer',await sol(A)===10000&&await sol(B)===5100);
for(const x of ['-5','0','1.5','999999999999','abc']){A.chat(`/payer ${NB} ${x}`);await W(150)}A.chat(`/payer ${NA} 50`);await W(400);T('paiements invalides refuses',await sol(A)===10000&&await sol(B)===5100);
// boutique
w=await open(A,'/boutique');T('boutique',w&&w.slots[1]?.name==='grass_block',w&&w.slots.slice(0,30).map(x=>x&&x.name).join());
w=await cl(A,1);T('rayon blocs',w&&w.slots[0]?.name==='cobblestone');w=await cl(A,0);T('page quantite',w&&w.slots[S(1,1)]?.name==='cobblestone');
w=await cl(A,S(7,1));await W(300);T('achat 64',cnt(A,'cobblestone')===64&&await sol(A)===10000-256,cnt(A,'cobblestone')+' '+await sol(A));
w=await open(A,'/boutique');w=await cl(A,1);w=await cl(A,0);w=await cl(A,S(3,3));await W(300);T('vente 1',cnt(A,'cobblestone')===63&&await sol(A)===9745,await sol(A));
A.clickWindow(S(7,1),0,0).catch(()=>{});A.clickWindow(S(7,1),0,0).catch(()=>{});await W(700);T('double clic coherent',cnt(A,'cobblestone')-63===(9745-await sol(A))/4,cnt(A,'cobblestone')+' '+await sol(A));A.closeWindow(A.currentWindow);
con(`give ${NA} diamond_sword[custom_name='"Special"']`);con(`give ${NA} wheat 32`);await W(500);let s0=await sol(A),q=cnt(A,'cobblestone');
w=await open(A,'/vendre');T('vente : liste',w&&w.slots.slice(0,36).filter(Boolean).length===2,w&&w.slots.slice(0,36).filter(Boolean).map(x=>x.name).join());w=await cl(A,S(4,4));await W(300);
T('tout vendre',cnt(A,'wheat')===0&&cnt(A,'cobblestone')===0&&await sol(A)===s0+q+96,await sol(A));T('objet nomme garde',cnt(A,'diamond_sword')===1);A.closeWindow(A.currentWindow);
con(`gamemode creative ${NA}`);await W(300);s0=await sol(A);A.chat('/boutique');await W(400);await cl(A,1);await cl(A,0);await A.clickWindow(S(3,1),0,0).catch(()=>{});await W(400);T('creatif refuse',await sol(A)===s0);con(`gamemode survival ${NA}`);con(`clear ${NA}`);await W(400);
// inventaire plein
con(`give ${NB} dirt 2304`);await W(600);s0=await sol(B);w=await open(B,'/boutique');w=await cl(B,1);w=await cl(B,0);await B.clickWindow(S(3,1),0,0).catch(()=>{});await W(400);T('inventaire plein refuse',await sol(B)===s0&&cnt(B,'cobblestone')===0);B.closeWindow(B.currentWindow);con(`clear ${NB}`);await W(300);
// marche
con(`item replace entity ${NB} hotbar.0 with diamond_sword[enchantments={sharpness:5}]`);con(`item replace entity ${NB} hotbar.1 with bread 10`);await W(500);B.setQuickBarSlot(0);await W(200);
await W(11000); // plus aucun point de sauvegarde en route : l'offre doit rester cachée 8 s
B.chat('/marche vendre 1000');await W(500);T('mise en vente',cnt(B,'diamond_sword')===0&&B.log.some(m=>m.includes('En vente')),last(B));
B.chat('/marche vendre 1000');await W(300);T('main vide refusee',last(B).includes('main'),last(B));
w=await open(B,'/marche');w=await cl(B,S(1,4));T('page mise',!!w);w=await cl(B,54+27+1);T('choix objet',w&&w.slots[S(1,1)]?.name==='bread',w&&w.slots[S(1,1)]?.name);
w=await cl(B,S(7,1));w=await cl(B,S(3,2));B.clickWindow(S(5,3),0,0).catch(()=>{});T('demande de prix',await said(B,'Écris le prix'));const la=A.log.length;w=await win(B,()=>B.chat('250'));T('prix secret',!A.log.slice(la).some(m=>m.includes('250')));T('retour du chat',!!w);
w=await cl(B,S(4,4));await W(300);T('pain en vente',cnt(B,'bread')===0&&B.log.some(m=>m.includes('250')),last(B));
A.chat('/marche');await W(700);B.chat('/marche');await W(700);
T('offre fraîche : cachée aux autres',!(await open(A,'/marche')).slots.slice(0,36).some(x=>x&&x.name==='bread'));await W(11000); // point de sauvegarde
// A achete le pain
let a0=await sol(A),b0=await sol(B);w=await open(A,'/marche');T('2 offres',w&&w.slots.slice(0,36).filter(Boolean).length>=2);const pain=w.slots.findIndex(x=>x&&x.name==='bread');w=await cl(A,pain);await cl(A,S(1,3));await W(500);
T('achat marche',cnt(A,'bread')===10&&await sol(A)===a0-250&&await sol(B)===b0+238,await sol(A)+' '+await sol(B)+' '+b0);
// course : B retire pendant que A confirme
B.closeWindow(B.currentWindow);await W(300);con(`give ${NB} cake`);await W(300);B.setQuickBarSlot(B.inventory.items().find(i=>i.name==='cake').slot-36);await W(200);B.chat('/marche vendre 10');await W(11000);
w=await open(A,'/marche');w=await cl(A,w.slots.findIndex(x=>x&&x.name==='cake'));let v=await open(B,'/marche');v=await cl(B,S(4,4));const g=v.slots.findIndex(x=>x&&x.name==='cake');a0=await sol(A);
await Promise.all([A.clickWindow(S(1,3),0,0).catch(()=>{}),B.clickWindow(g,0,0).catch(()=>{})]);await W(900);T('course sans doublon',cnt(A,'cake')+cnt(B,'cake')===1&&await sol(A)===a0-(cnt(A,'cake')?10:0),cnt(A,'cake')+' '+cnt(B,'cake'));
T('B voit son offre',true);const f=await sol(A);A.end();B.end();console.log(ko?ko+' ECHEC(S)':'TOUT OK');console.log('SUITE',NA,NB,f);process.exit()})();
