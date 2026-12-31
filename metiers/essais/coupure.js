// Coupure brutale (kill -9) juste après un lot et un trophée : ni perdus, ni doublés. Usage : node coupure.js
const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/';
const NA=process.argv[3]||'M'+Date.now()%1e6,DEUX=process.argv[2]==='2',con=c=>fs.appendFileSync(SRV+'in',c+'\n');let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25570),username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',(m,t)=>{if(t!=='game_info')b.log.push(m)});b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.on('error',e=>console.log('ERR',e.message));b.once('spawn',()=>r(b))});
const until=async(f,t=6000)=>{const s=Date.now();while(Date.now()-s<t){try{if(f())return true}catch(e){}await W(50)}return false};
const win=(b,c)=>new Promise(r=>{const t=setTimeout(()=>r(null),3000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()}),S=(c,l)=>l*9+c;
const txt=o=>typeof o==='string'?o:Array.isArray(o)?o.map(txt).join(''):o&&typeof o==='object'?(o.type&&'value'in o&&Object.keys(o).length===2?txt(o.value):['text','extra','data'].filter(k=>k in o).map(k=>txt(o[k])).join('')||''):'';
const lore=i=>{const c=(i?.components||[]).find(x=>x.type==='lore');return c?(Array.isArray(c.data)?c.data:[c.data]).map(txt).join(' | '):''};
const journal=async(cmd,re)=>{const d=fs.statSync(SRV+'srv.log').size;con(cmd);let m;await until(()=>{m=fs.readFileSync(SRV+'srv.log').subarray(d).toString().match(re);return m},4000);return m};
const E='execute in minecraft:nuagine_iles run ';
(async()=>{const A=await mk(NA);await W(1200);con('op '+NA);
const a=(n,re)=>A.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0),dit=(s,d=0,t=5000)=>until(()=>A.log.slice(d).some(m=>m.includes(s)),t);
const {spawn}=require('child_process'),pid=()=>fs.readdirSync('/proc').filter(p=>{try{return /^\d+$/.test(p)&&fs.readlinkSync(`/proc/${p}/cwd`)===fs.realpathSync(SRV)&&/java/.test(fs.readFileSync(`/proc/${p}/comm`))}catch(e){return false}});
const relance=async()=>{const v=pid();T('serveur trouvé et coupé',v.length===1,v+'');if(v.length!==1)process.exit(1);v.forEach(p=>process.kill(+p,'SIGKILL'));await until(()=>!pid().length);spawn('bash',['-c','setsid bash serveur.sh > srv.log 2>&1 & echo $! > essai.pid'],{cwd:SRV});await W(1500);await until(()=>fs.readFileSync(SRV+'srv.log','utf8').includes('Done ('),60000);await W(800)};
con(`clear ${NA}`);await W(300);con(`metiers xp ${NA} mineur 1240000`);await until(()=>a('torch')===32);await relance();
const B=await mk(NA);await W(5000);const b=n=>B.inventory.items().filter(i=>i.name===n).reduce((s,i)=>s+i.count,0);T('lot : une fois exactement après la coupure',b('torch')===32&&b('coal')===8,b('torch')+' '+b('coal'));T('légende gardée',fs.readFileSync(SRV+'plugins/NuagineMetiers/legendes.yml','utf8').includes(NA));
const w=await win(B,()=>B.chat('/metiers'));T('niveau gardé',lore(w.slots[0]).includes('Niveau 200'),lore(w.slots[0]));console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()})().catch(e=>{console.log('KO ',e);process.exit(1)});
setTimeout(()=>{console.log('TIMEOUT');process.exit(1)},110000);
