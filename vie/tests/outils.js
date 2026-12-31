// Outils communs. Le banc attend deux dossiers voisins : bot/ (mineflayer) et srv/ (serveur lancé, entrée dans le tube « in », journal log.txt).
const path=require('path'),fs=require('fs');const BANC=process.env.BANC;if(!BANC)throw Error('BANC=dossier du banc de test');
const mf=require(path.join(BANC,'bot/node_modules/mineflayer'));
const W=ms=>new Promise(r=>setTimeout(r,ms)),con=c=>fs.writeFileSync(path.join(BANC,'srv/in'),c+'\n');
const log=()=>fs.readFileSync(path.join(BANC,'srv/log.txt'),'utf8');
const until=async(f,t=4000)=>{for(const d=Date.now();Date.now()-d<t;){const v=f();if(v)return v;await W(50)}return f()};
// texte d'un message NBT tel que le jeu l'affiche (un nom vide désigne un texte seul)
const plat=n=>{if(n==null)return'';if(typeof n==='string')return n;if(Array.isArray(n))return n.map(plat).join('');if(n.type==='string')return n.value;const v=n.type?n.value:n;if(n.type==='list')return plat(v.value);if(Array.isArray(v))return plat(v);return plat(v.text??v[''])+plat(v.extra)};
// refuse le pack ; bot(nom,true) dit l'avoir chargé. Le module resource_pack de mineflayer l'accepterait toujours : on le coupe.
// depuis : adresse locale (127.0.0.x), pour jouer deux connexions différentes.
const bot=async(nom,pack=false,depuis='127.0.0.1')=>{const b=mf.createBot({connect:c=>c.setSocket(require('net').connect({host:'127.0.0.1',port:25570,localAddress:depuis})),host:'127.0.0.1',port:25570,username:nom,auth:'offline',version:'1.21.11',plugins:{resource_pack:false}});b.dit=[];b.on('message',(m,pos)=>{if(pos!=='chat')b.dit.push(m.toString())});b._client.on('player_chat',d=>b.dit.push(plat(d.unsignedChatContent)));b.on('kicked',r=>{b.exclu=plat(r)||JSON.stringify(r);if(!b.attendu)console.log('EJECTE',nom,JSON.stringify(r))});b.on('error',e=>console.log('ERREUR',nom,e.message));
  b._client.on('add_resource_pack',d=>{for(const r of pack?[3,0]:[1])b._client.write('resource_pack_receive',{uuid:d.uuid,result:r})});b.sons=[];b._client.on('sound_effect',d=>b.sons.push(JSON.stringify(d.sound)));b._client.on('entity_sound_effect',d=>b.sons.push(JSON.stringify(d.sound)));
  await new Promise(r=>b.once('spawn',r));return b};
const lu=(b,s,t)=>until(()=>b.dit.some(x=>x.includes(s)),t);
let ko=0,n=0;const T=(nom,ok,d='')=>{n++;if(!ok)ko++;console.log((ok?'ok    ':'ECHEC ')+nom+(ok?'':'  '+d))};
const fin=()=>{console.log(ko?`${ko} ECHEC(S) sur ${n}`:`TOUT OK (${n})`);process.exit(ko?1:0)};
const cadre=b=>Object.values(b.scoreboards||{});
setTimeout(()=>{console.log('TROP LONG');process.exit(2)},+(process.env.MAX||70)*1000).unref();
process.on('unhandledRejection',e=>{console.log('PLANTAGE',e);process.exit(2)});
const {Vec3}=require(path.join(BANC,'bot/node_modules/vec3'));
// menus : ouvrir avec une commande ou un clic, lire le nom et les lignes d'une case
const fen=(b,f)=>new Promise(r=>{const t=setTimeout(()=>r(null),3000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});f()});
const ouvre=(b,c)=>fen(b,()=>b.chat(c)),clic=(b,s)=>fen(b,()=>b.clickWindow(s,0,0).catch(()=>{})),S=(c,l)=>l*9+c;
const tout=o=>o==null?'':typeof o!=='object'?String(o):Array.isArray(o)?o.map(tout).join(' '):Object.values(o).map(tout).join(' ');
const lire=i=>!i?'':tout((i.components||[]).filter(c=>/name|lore/.test(c.type)).map(c=>c.data));
const solde=async b=>{b.dit=[];b.chat('/solde');const m=await until(()=>b.dit.find(x=>x.includes('Tu as ')));return +m.replace(/[^0-9]/g,'')};
const compte=(b,n)=>b.inventory.items().filter(i=>i.name===n).reduce((a,i)=>a+i.count,0);
module.exports={Vec3,fen,ouvre,clic,S,lire,solde,compte,BANC,W,con,log,until,bot,lu,T,fin,cadre};
