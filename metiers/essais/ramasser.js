// Trophée posé ou repris juste avant une coupure brutale (kill -9) : un seul exemplaire ensuite. Usage : node ramasser.js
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
const lie=i=>i&&JSON.stringify(i.components||'').includes('nuagine:lie'),sac=b=>b.inventory.slots.filter(lie).length,nb=async t=>+((await journal(E+`execute if entity @e[type=${t},nbt={BukkitValues:{"nuaginemetiers:proprio":"${uuid}"}}]`,/(?:count: |Count: )(\d+)|Test failed/i))?.[1]||0);const uuid=A.player.uuid;
A.chat('/ile creer cerisier');await until(()=>Math.abs(A.entity.position.x)>200||Math.abs(A.entity.position.z)>200,15000);await W(3000);con('gamemode survival '+NA);con(`clear ${NA}`);con(`metiers xp ${NA} mineur 1240000`);await W(1500);con(`clear ${NA}`);await W(300);
const h=A.entity.position.floored(),sol=h.offset(2,-1,0);con(E+`fill ${h.x-1} ${h.y} ${h.z-2} ${h.x+4} ${h.y+3} ${h.z+2} air`);con(E+`fill ${h.x-1} ${h.y-1} ${h.z-2} ${h.x+4} ${h.y-1} ${h.z+2} stone`);con(E+`forceload add ${sol.x} ${sol.z}`);await W(600);
const paliers=async b=>{await win(b,()=>b.chat('/metiers'));return win(b,()=>b.clickWindow(S(0,0),0,0).catch(()=>{}))};
const tenir=async b=>{const i=b.inventory.items().find(lie);await b.equip(i,'hand');await W(300)},poser=async b=>{await tenir(b);b._client.write('block_place',{location:sol,direction:1,hand:0,cursorX:.5,cursorY:1,cursorZ:.5,insideBlock:false,worldBorderHit:false,sequence:0});await W(700)};
const enregistrer=async()=>{await journal('save-all flush',/Saved the game/)};
await paliers(A);await A.clickWindow(S(8,3),0,0).catch(()=>{});await until(()=>sac(A)===1);if(A.currentWindow)A.closeWindow(A.currentWindow);await W(300);
// 1. posé, monde enregistré, repris, joueur parti (son sac s'enregistre), coupure
await poser(A);T('posé',await nb('interaction')===1&&sac(A)===0,await nb('interaction')+' '+sac(A));await enregistrer();const it=A.nearestEntity(e=>e.name==='interaction');A.setControlState('sneak',true);await W(300);A._client.write('use_entity',{target:it.id,mouse:0,hand:0,sneaking:true});await W(600);A.setControlState('sneak',false);T('repris',await nb('interaction')===0&&sac(A)===1);A.quit();await W(1200);await relance();
const B=await mk(NA);await W(3500);T('repris puis coupure : un seul, dans le sac',sac(B)===1&&await nb('interaction')===0&&await nb('item_display')===0,'sac '+sac(B)+', posés '+await nb('interaction'));
// 2. sac enregistré avec le trophée, puis posé, coupure : le sac revient en arrière
await enregistrer();await poser(B);T('posé encore',await nb('interaction')===1&&sac(B)===0,await nb('interaction')+' '+sac(B));await relance();
const C=await mk(NA);await W(3500);T('posé puis coupure : le sac n’en garde pas un ancien',sac(C)===0,'sac '+sac(C)+', posés '+await nb('interaction'));
await paliers(C);await C.clickWindow(S(8,3),0,0).catch(()=>{});T('repris au menu : un seul',await until(()=>sac(C)===1)&&await nb('interaction')===0);con(E+`forceload remove ${sol.x} ${sol.z}`);await W(300);
console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit()})().catch(e=>{console.log('KO ',e);process.exit(1)});
setTimeout(()=>{console.log('TIMEOUT');process.exit(1)},150000);
