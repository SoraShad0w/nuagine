// D'où vient la soie : signaux.sh <dossier> soie.js, à lancer avec puis sans NuagineNuage.jar dans plugins/.
const mf=require('mineflayer'),fs=require('fs');const W=ms=>new Promise(r=>setTimeout(r,ms)),con=c=>fs.appendFileSync('../srv/in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,x)};
const until=async(f,t=6000)=>{const s=Date.now();while(Date.now()-s<t){if(f())return true;await W(50)}return false};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',m=>b.log.push(m));b.on('error',e=>console.log('ERR',e.message));b.once('spawn',()=>r(b))});
const E='amethyst_shard',P='nautilus_shell',nb=(b,n)=>b.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0),sig=(b,t,n=1)=>con(`signal ${b.username} ${t} ${n}`);
(async()=>{const S='feather',k=Date.now()%1e5,A=await mk('N'+k),avec=fs.existsSync('../srv/plugins/NuagineNuage.jar');await W(2500);con('clear '+A.username);await W(500);console.log(avec?'avec le Grand Nuage':'sans le Grand Nuage');
const menu=async()=>{const w=await new Promise(r=>{A.once('windowOpen',r);A.chat('/objets')});await W(500);const t=JSON.stringify(w.slots[50]);A.closeWindow(w);return t};
for(let i=0;i<4;i++)sig(A,'PECHE');await W(1000);T('4 prises : rien',nb(A,S)===0);sig(A,'PECHE');await W(1500);T(avec?'5e prise : toujours rien':'5e prise : 1 soie',nb(A,S)===(avec?0:1),nb(A,S));
for(let i=0;i<30;i++)sig(A,'PECHE');await W(1500);T(avec?'la pêche ne donne pas de soie':'5 soies par jour au plus',nb(A,S)===(avec?0:5),nb(A,S));
const t=await menu();T('le menu dit d’où elle vient',avec?t.includes('Grand Nuage'):t.includes('pêchant'));
if(avec){con('nuage admin zero confirmer');await W(1500);con(`give ${A.username} bone_meal 50`);await W(800);await new Promise(r=>{A.once('windowOpen',r);A.chat('/nuage')});await W(500);await A.clickWindow(24,1,0).catch(()=>{});T('vrai don de 100 points : 5 soies',await until(()=>nb(A,S)===5,30000),nb(A,S));
// après le dernier vœu, « le rêve » (NuagineNuage 1.0.2) : la barre se remplit pendant le don
const B=await mk('N'+k+'b');await W(2000);con('clear '+B.username);for(let i=0;i<2;i++){con('nuage admin avancer 100');await W(3500)}con('nuage admin avancer 90');con(`give ${B.username} wheat 128`);await W(1000);await new Promise(r=>{B.once('windowOpen',r);B.chat('/nuage')});await W(500);await B.clickWindow(18,1,0).catch(()=>{});T('après le dernier vœu : 100 points donnés, 5 soies',await until(()=>nb(B,S)===5,30000)&&nb(B,'wheat')===28,nb(B,S)+' soies, blé restant '+nb(B,'wheat'));T('le rêve recommence',B.log.some(m=>m.includes('beau rêve')));
await B.clickWindow(18,1,0).catch(()=>{});await W(14000);T('pas plus de 5 par jour',nb(B,S)===5&&nb(B,'wheat')===28,nb(B,S))}
else{for(let i=0;i<3;i++)sig(A,'DON',100);await W(1500);T('pêche et dons ensemble : 5 au plus',nb(A,S)===5,nb(A,S))}
console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit(ko?1:0)})();
