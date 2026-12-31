// Outils des robots de l'aventure. À lancer depuis <dossier de test>/bot (voir outils/tests/installer.sh d'etape-4).
const mf=require(process.cwd()+'/node_modules/mineflayer'),fs=require('fs'),{Vec3}=require(process.cwd()+'/node_modules/vec3');
const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.cwd()+'/../srv/',Q=JSON.parse(fs.readFileSync(__dirname+'/../../plugin/src/main/resources/chapitres/racines/reperes.json')),R={...Q,carillons:Q.salles.carillons.cloches,puits:Q.salles.puits.marches,souvenirs:Q.salles.souvenirs.socles,cloches:Q.salles.veilleur.cloches};
let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,x)};
const con=c=>fs.appendFileSync(SRV+'in',c+'\n');
const until=async(f,t=6000)=>{const s=Date.now();while(Date.now()-s<t){try{const v=await f();if(v)return v}catch(e){}await W(50)}return false};
const journal=async(cmd,re,t=3000)=>{const d=fs.statSync(SRV+'srv.log').size;con(cmd);let m;await until(()=>{m=fs.readFileSync(SRV+'srv.log').subarray(d).toString().replace(/\x1b\[[0-9;]*m/g,'').match(re);return m},t);return m};
const mk=n=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25570,username:n,version:'1.21.11'});b.log=[];b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('messagestr',(m,t)=>{if(t!=='game_info')b.log.push(m)});b.on('kicked',m=>console.log('KICK',n,JSON.stringify(m)));b.on('error',e=>console.log('ERR',n,e.message));b.once('spawn',()=>r(b))});
const said=(b,s,d=0,t=6000)=>until(()=>b.log.slice(d).some(m=>m.includes(s)),t);
let DX=0;const MONDE='execute in minecraft:nuagine_aventure run ';
const tp=async(b,x,y,z)=>{con(MONDE+`tp ${b.username} ${(x+DX).toFixed(2)} ${y.toFixed(2)} ${z.toFixed(2)}`);await until(()=>b.entity.position.distanceTo(new Vec3(x+DX,y,z))<1.5,2000);await W(120)};
const etat=async b=>{const m=await journal('aventure essai etat '+b.username,/essai: (.*)/);if(!m||!m[1].includes('salle='))return null;const o=Object.fromEntries(m[1].trim().split(' ').map(x=>x.split('=')));DX=512*o.copie;for(const k of['ordre','allumees','mousse'])o[k]=o[k]==='-'||!o[k]?null:JSON.parse(o[k]);return o};
const zones=b=>Object.values(b.entities).filter(e=>e.name==='interaction');
const taper=async(b,x,y,z,r=1.5)=>{const e=await until(()=>zones(b).filter(e=>Math.hypot(e.position.x-x-DX,e.position.z-z)<r&&Math.abs(e.position.y-y)<3)[0],2500);if(!e)return false;b.attack(e);return true};
// le robot ne connaît pas le nom du monde : c'est le serveur qui le dit
const monde=async b=>(await journal(`data get entity ${b.username} Dimension`,/entity data: "minecraft:(\w+)"/))?.[1];
// ---------- jouer chaque salle ----------
const lanterne=async(b,i)=>{const[x,y,z]=R.lanternes[i],s=i===5||i===0||i===4?1.6:0;await tp(b,x+.5+(s||Math.sign(-x)*1.6),y,z+.5);await W(200);const q=b.blockAt(new Vec3(x+DX,y+1,z));await b.lookAt(new Vec3(x+DX+.5,y+1.5,z+.5),true);b._client.write('block_place',{location:new Vec3(x+DX,y+1,z),direction:5,hand:0,cursorX:.5,cursorY:.5,cursorZ:.5,insideBlock:false,worldBorderHit:false,sequence:0});await W(300);return q};
const cloche=async(b,k)=>{const[x,y,z]=R.carillons[k];await tp(b,x+.5,y,z+2);return taper(b,x+.5,y,z+.5)};
const carillons=async bs=>{let f=0;const l=[].concat(bs);for(;;){const e=await etat(l[0]);if(!e||e.salle!=='carillons')return f;if(!e.ordre){await W(400);continue}const b=l[f++%l.length];await cloche(b,e.ordre[+e.place]);await W(250);if(f>60)return -1}};
const puits=async(b,de=0)=>{for(let i=de;i<R.puits.length;i++){const[x,y,z]=R.puits[i];await tp(b,x+.5,y,z+.5);await W(230)}await tp(b,.5,99,-86);await W(700)};
const brumes=async bs=>{const l=[].concat(bs);let f=0;for(const b of l)await tp(b,.5+l.indexOf(b),99,-108);for(;f<500;f++){if(f%4===0){const e=await etat(l[0]);if(!e||e.salle!=='brumes')return f}for(const b of l){const z=zones(b).filter(e=>e.position.z<-99&&e.position.z>-129&&e.position.distanceTo(b.entity.position)<40).sort((p,q)=>p.position.distanceTo(b.entity.position)-q.position.distanceTo(b.entity.position))[0];if(!z)continue;const d=z.position.distanceTo(b.entity.position);if(d>2.6)await tp(b,z.position.x-DX+1.4,99,z.position.z);b.attack(z)}await W(380)}return -1};
const souvenir=async(b,k)=>{const[x,y,z]=R.souvenirs[k];await tp(b,x+.5+(Math.abs(x)>3?-Math.sign(x)*1.5:0),99,z+.5+(Math.abs(x)>3?0:1.5));return taper(b,x+.5,y-1,z+.5,1)};
const frapper=async(b,i)=>{const[x,y,z]=R.cloches[i];await tp(b,x+.5-Math.sign(x)*1.8,99,z+.5+(x?0:1.8));return taper(b,x+.5,y,z+.5)};
const veilleur=async bs=>{const l=[].concat(bs);for(const b of l)await tp(b,2.5+l.indexOf(b),99,-168);for(let f=0;f<400;f++){const e=await etat(l[0]);if(!e||e.salle==='fin')return f;const b=l[f%l.length],m=e.mousse.findIndex(x=>x>0),k=m>=0?m:e.allumees.indexOf(1);if(k>=0)await frapper(b,k);await W(300)}return -1};
module.exports={monde,T,W,con,until,journal,mk,said,tp,etat,zones,taper,lanterne,cloche,carillons,puits,brumes,souvenir,frapper,veilleur,R,Vec3,MONDE,get DX(){return DX},fin(){console.log(ko?ko+' ECHEC(S)':'TOUT OK');process.exit(ko?1:0)}};
