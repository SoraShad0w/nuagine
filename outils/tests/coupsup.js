// Coupure pendant une suppression d'île : tout est supprimé, ou rien. Usage : coupsup.js '[0,20,3000]' (délais en ms)
const {spawn,execSync}=require('child_process'),fs=require('fs'),mf=require('mineflayer');const W=ms=>new Promise(r=>setTimeout(r,ms)),D=process.cwd()+'/../srv/',E='execute in minecraft:nuagine_iles run ';
const log=()=>fs.readFileSync(D+'srv.log','utf8'),con=c=>fs.appendFileSync(D+'in',c+'\n'),pid=()=>{try{return execSync("pgrep -f '[p]aper.jar nogui'").toString().trim().split('\n')}catch(e){return[]}};
const until=async(f,t=60000)=>{const s=Date.now();while(Date.now()-s<t){if(f())return true;await W(50)}return false};
const start=async()=>{fs.writeFileSync(D+'srv.log','');spawn('bash',['-c','setsid bash serveur.sh > srv.log 2>&1 &'],{cwd:D});await until(()=>log().includes('Done ('));await W(1000)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',m=>b.log.push(m));b.on('error',()=>{});b.once('spawn',()=>r(b))});
const base=(id,us)=>JSON.parse(execSync('python3 -',{input:`import sqlite3,json
c=sqlite3.connect('${D}plugins/Nuagine/donnees.db');k={x for x, in c.execute('select cle from infos')}
print(json.dumps([c.execute('select count(*) from iles where id=${id}').fetchone()[0],int('nettoyer:${id}' in k)]+[int('vider:'+u in k) for u in ${JSON.stringify(us)}]))`}).toString());
const bloc=async(x,z)=>{con(E+`forceload add ${x} ${z}`);await W(700);const d=fs.statSync(D+'srv.log').size;con(E+`execute if block ${x} 100 ${z} grass_block`);let m;await until(()=>m=fs.readFileSync(D+'srv.log').subarray(d).toString().match(/Test (passed|failed)/),4000);con(E+'forceload remove all');return m?.[1]==='passed'};
const diam=b=>b.inventory.items().filter(i=>i.name==='diamond').reduce((a,i)=>a+i.count,0);
(async()=>{let ko=0;for(const att of JSON.parse(process.argv[2])){const s=Date.now()%1e7,na='S'+s,nb='M'+s;let A=await mk(na),B=await mk(nb);await W(1000);A.chat('/ile creer cerisier');await until(()=>log().includes(na+') construite'));await W(2500);
 A.chat('/ile inviter '+nb);await W(600);B.chat('/ile accepter '+na);await W(800);const p=A.entity.position.floored(),id=+log().match(new RegExp(`Île (\\d+) \\(${na}\\) construite`))[1],us=[A.player.uuid,B.player.uuid];
 for(const n of [na,nb])con(`give ${n} diamond 7`);await W(600);const avant=[diam(A),diam(B)];B.end();await W(500);const l=log().length;con('save-all flush');await until(()=>log().slice(l).includes('Saved the game'));await W(300);
 con(`nuagine supprimer ${na} confirmer`);await W(att);process.kill(+pid()[0],'SIGKILL');await until(()=>!pid().length);A.end();const [ile,net,va,vb]=base(id,us);
 // rien : île là, aucune tâche. tout : île partie ; les tâches restantes sont refaites au démarrage
 const rien=ile&&!net&&!va&&!vb;await start();A=await mk(na);B=await mk(nb);await W(1500);const da=diam(A),db=diam(B);await until(()=>!base(id,us)[1],40000);const sol=await bloc(p.x,p.z);
 const ok=avant[0]===7&&avant[1]===7&&(rien?da===7&&db===7&&sol:!ile&&vb&&da===0&&db===0&&!sol);if(!ok)ko++;
 console.log(ok?'OK':'KO',att,'ms |',rien?'rien supprimé':'supprimée','| base île,nettoyer,vider chef,vider membre :',ile,net,va,vb,'| diamants avant',avant+'','après',da,db,'| sol',sol);A.end();B.end();await W(400)}
console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()})();
