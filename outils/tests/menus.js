// Chaque bouton des menus illustrés et classiques : ouverture, Retour, Fermer, et aucun objet ne sort d'un menu. Usage : menus.js
const mf=require('mineflayer'),fs=require('fs');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/';
const con=c=>fs.appendFileSync(SRV+'in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const mk=(n,pack)=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>{for(const q of pack?[3,0]:[1])b._client.write('resource_pack_receive',{uuid:p.uuid,result:q})});b.on('messagestr',(m,t)=>{if(t!=='game_info')b.log.push(m)});b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.once('spawn',()=>r(b))});
const win=(b,c)=>new Promise(r=>{const t=setTimeout(()=>r(null),2500);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()});
const S=(c,l)=>l*9+c,open=(b,c)=>win(b,()=>b.chat(c)),cl=(b,s,q=0)=>win(b,()=>b.clickWindow(s,q,0).catch(()=>{}));
const plat=w=>w?JSON.stringify(w.title):'',noms=w=>w?JSON.stringify(w.slots.slice(0,54).map(i=>i&&i.components)):'';
// menu reconnu par sa police avec le pack, par son titre sans
const est=(w,pack,cle,titre)=>!!w&&plat(w).includes(pack?cle:titre);
(async()=>{for(const pack of [true,false]){
 const n=(pack?'Avec':'Sans')+Date.now()%1e6,A=await mk(n,pack),m=pack?' (pack)':' (sans)';con('op '+n);await W(800);let w;      // op : sinon exclu pour messages trop rapides
 A.chat('/ile creer cerisier');await W(6000);const P=async()=>open(A,'/menu');w=await P();T('menu principal'+m,est(w,pack,'nuagine:principal','Yunori'),plat(w).slice(0,200));
 const but=async(nom,c,l,cle,titre)=>{await P();const v=A.currentWindow.slots.slice(0,54);let s=pack?S(c,l):v.findIndex(i=>i&&JSON.stringify(i.components).includes(nom));const r=await cl(A,s);T('principal > '+nom+m,est(r,pack,cle,titre),plat(r).slice(0,160));return r};
 for(const b of [['Boutique',0,0,'nuagine:boutique','Boutique'],['Marché',1,3,'nuagine:marche','Marché'],['Visites',8,2,'nuagine:visites','Visites'],['Équipe',7,5,'nuagine:equipe','Équipe'],['Mon île',4,1,'nuagine:gestion','Mon île'],['Classement',3,5,'nuagine_niveaux:classement','Classement'],['Métiers',7,0,'nuagine_metiers:metiers','Métiers'],['Quêtes',1,5,'nuagine_quetes:quetes','Quêtes']]){
  const r=await but(...b);if(!r)continue;const s=r.slots.slice(0,54);
  if(b[0]==='Métiers'||b[0]==='Quêtes'){
   T('  objets présents'+m,s.filter(Boolean).length>10,s.filter(Boolean).length);const avant=noms(r);
   for(let k=0;k<45;k++)if(s[k])await A.clickWindow(k,k%2,0).catch(()=>{});await W(400);
   const metiers=b[0]==='Métiers';      // une carte de métier ouvre ses paliers, tout le reste est inerte
   T('  45 cases cliquées : '+(metiers?'aucun objet ne sort':'rien ne bouge')+m,A.currentWindow&&(metiers||A.currentWindow.id===r.id&&noms(A.currentWindow)===avant)&&!A.inventory.items().length&&!A.inventory.selectedItem);
   if(metiers){await open(A,'/metiers');const z=await cl(A,pack?0:s.findIndex(Boolean));T('  carte > paliers'+m,est(z,pack,'nuagine_metiers:paliers_mineur','Mineur'),plat(z).slice(0,160));T('  paliers > Retour'+m,est(await cl(A,S(0,5)),pack,'nuagine_metiers:metiers','Métiers'),plat(A.currentWindow).slice(0,160))}
   if(pack){const pleines=b[0]==='Métiers'?45:27;T('  infobulle sur toute la carte',s.slice(0,pleines).filter(Boolean).length===pleines,s.slice(0,pleines).filter(Boolean).length)}
   else{const ic=s.slice(0,9).filter(Boolean).length;T('  objets non doublés',ic===3,ic)}
  }
  const q=await cl(A,S(0,5));T('  Retour'+m,b[0]==='Équipe'?est(q,pack,'nuagine:gestion','Mon île'):est(q,pack,'nuagine:principal','Yunori'),plat(q).slice(0,120));
 }
 for(const c of ['/metiers','/quetes','/menu']){w=await open(A,c);let f=0;A.once('windowClose',()=>f=1);await A.clickWindow(c==='/menu'?S(6,5):S(8,5),0,0).catch(()=>{});await W(500);T(c+' > Fermer'+m,f===1)}
 A.end();await W(500)}
console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit(ko?1:0)})().catch(e=>{console.log('KO ',e);process.exit(1)});
