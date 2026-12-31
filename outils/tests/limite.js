// Limite de vente avec les réglages d'origine (diamant = 40). Usage : limite.js 1, arrêt, compteurs de B datés de la veille, démarrage, limite.js 2 A B
const mf=require('mineflayer'),fs=require('fs');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/',CFG=SRV+'plugins/Nuagine/config.yml';
const con=c=>fs.appendFileSync(SRV+'in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,x)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',(m,t)=>{if(t!=='game_info')b.log.push(m)});b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.once('spawn',()=>r(b))});
const until=async(f,t=8000)=>{const s=Date.now();while(Date.now()-s<t){if(await f())return true;await W(60)}return false};
const said=async(b,cmd,re,t=8000)=>{const d=b.log.length;b.chat(cmd);let m;await until(()=>m=b.log.slice(d).map(x=>x.replace(/[\s\u00a0\u202f]/g,' ').match(re)).find(Boolean),t);return m};
const cnt=(b,n)=>b.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0);
const menu=async b=>{const p=new Promise(r=>{const t=setTimeout(()=>r(null),12000);b.once('windowOpen',w=>{clearTimeout(t);r(w)})});b.chat('/vendre');const w=await p;return w?JSON.stringify(w.slots[40]?.components||'').replace(/[\s\u00a0\u202f]/g,' '):''};
const ferme=b=>{if(b.currentWindow)b.closeWindow(b.currentWindow)};
// lu dans le journal : le solde bouge aussi avec les primes de quête
const recu=b=>+(fs.readFileSync(SRV+'srv.log','utf8').split('\n').filter(l=>l.includes('Vente : '+b.username+' ')).pop()?.match(/} \+(\d+)/)?.[1]??-1);
/** Donne n diamants, compare le menu à « attendu », vend tout, compare le solde. */
const vend=async(b,nom,n,attendu)=>{con(`clear ${b.username}`);con(`give ${b.username} diamond ${n}`);await until(()=>cnt(b,'diamond')===n);const m=await menu(b),f=attendu.toLocaleString('fr').replace(/[\s\u00a0\u202f]/g,' ');
 T(nom+' : annoncé',m.includes(f),m.includes(f)?'':'attendu '+f+' dans '+m.slice(0,900));if(b.currentWindow)b.clickWindow(40,0,0).catch(()=>{});await until(()=>cnt(b,'diamond')===0);await W(200);ferme(b);const s=recu(b);T(nom+' : reçu '+attendu,s===attendu,s)};
const ile=async b=>{b.chat('/ile creer cerisier');await until(()=>fs.readFileSync(SRV+'srv.log','utf8').includes(b.username+') construite'),30000);await W(4500)};
const encore=async(b,q)=>{con(`clear ${b.username}`);con(`give ${b.username} diamond 1`);await until(()=>cnt(b,'diamond')===1);const m=await menu(b);ferme(b);T('au prix normal : encore '+q,m.includes('encore '+q),m.includes('encore '+q)?'':m.slice(0,900))};
(async()=>{const t=Date.now()%1e5;if(process.argv[2]==='2'){const A=await mk(process.argv[3]),B=await mk(process.argv[4]);await W(1500);await vend(A,'compteur gardé après redémarrage',25,100);await vend(B,'nouveau jour, prix normal',25,1000);console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()}
const [A,B,C,D]=await Promise.all(['LA','LB','LC','LD'].map(x=>mk(x+t)));await W(1000);await Promise.all([ile(A),ile(C)]);
await vend(A,'première tranche',375,15000);await vend(A,'à cheval sur deux tranches',375,8000);await vend(A,'dernière tranche',250,1000);
con(`clear ${A.username}`);con(`give ${A.username} cobblestone 1`);await until(()=>cnt(A,'cobblestone')===1);await menu(A);const dit=()=>A.log.some(m=>m.includes('vends-en plus'));A.clickWindow(40,0,0).catch(()=>{});if(!await until(dit,8000)){console.log('   ATTENTION : premier clic sans réponse , deuxième essai');ferme(A);await menu(A);A.clickWindow(40,0,0).catch(()=>{});await until(dit,8000)}ferme(A);T('objet gardé',cnt(A,'cobblestone')===1&&A.log.some(m=>m.includes("vends-en plus")),cnt(A,'cobblestone')+' pierre, dernier message : '+A.log.at(-1));
const inv=async(x,y)=>{x.chat('/ile inviter '+y.username);await W(600);y.chat('/ile accepter '+x.username);await until(()=>y.log.some(m=>m.includes("rejoint l'équipe")));await W(4000)};await Promise.all([inv(A,B),inv(C,D)]);
await vend(B,'tranche partagée avec le coéquipier',25,100);
con(`metiers xp ${D.username} mineur 400`);await W(300);await encore(C,'20 000');
const org=fs.readFileSync(CFG,'utf8');try{fs.writeFileSync(CFG,org.replace(/^economie:\n/m,'economie:\n  limite: {anciennete: 0}\n'));con('nuagine recharger');await W(600);await encore(C,'24 000');await encore(D,'20 000')}finally{fs.writeFileSync(CFG,org);con('nuagine recharger');await W(400)}
con(`give ${C.username} diamond 250`);con(`clear ${D.username}`);con(`give ${D.username} diamond 250`);await until(()=>cnt(C,'diamond')===251&&cnt(D,'diamond')===250);await Promise.all([menu(C),menu(D)]);C.clickWindow(40,0,0).catch(()=>{});D.clickWindow(40,0,0).catch(()=>{});await W(1200);ferme(C);ferme(D);
const g=recu(C)+recu(D);T('ventes simultanées : 20 040 brut → 20 012',g===20012,g);
{const p=new Promise(r=>B.once('windowOpen',r));B.chat('/ile quitter');const w=await p,k=w.slots.slice(0,54).findIndex(i=>i&&JSON.stringify(i.components).includes('Confirmer'));if(k<0)console.log('   boutons',JSON.stringify(w.slots.slice(0,54).filter(Boolean).map(i=>i.components[0]?.data?.value?.text?.value)));B.clickWindow(k,0,0).catch(()=>{})}await until(()=>B.log.some(m=>m.includes('quitté')||m.includes('partie')));await W(800);await ile(B);await vend(B,"changer d'île ne remet rien à zéro",500,19300);
console.log(ko?ko+' ECHEC(S)':'TOUT OK');console.log('SUITE',A.username,B.username);process.exit()})().catch(e=>{console.log('KO ',e);process.exit(1)});
