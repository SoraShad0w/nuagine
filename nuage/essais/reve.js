const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const S=(process.env.SRV||'.')+'/';
const con=c=>fs.appendFileSync(S+'in',c+'\n'),z=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;
const ok=(n,v,x='')=>{if(!v)ko++;console.log(v?'OK  ':'KO  ',n,x)};
const J=()=>JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/nuage.json'));
const bot=n=>new Promise((r,k)=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25599),username:n,version:'1.21.11',auth:'offline',plugins:{resource_pack:false}});b.log=[];b.on('messagestr',m=>b.log.push(m));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('error',k);b.on('kicked',m=>console.log('KICK',JSON.stringify(m)));b.once('spawn',()=>r(b))});
const open=async(b,c)=>{const p=new Promise(r=>b.once('windowOpen',r));b.chat(c);return Promise.race([p,z(4000).then(()=>null)])};
const D=(b)=>{const e=J(),u=b.player?.uuid||Object.keys(e.donneurs).find(k=>e.donneurs[k].nom==b.username),d=e.donneurs[u];let x={};try{x=JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/depenses.json'))}catch(_){};return d&&{...d,gouttes:d.gouttes-(x.partie==e.partie&&x.par?.[u]||0)}};
const pt=async()=>{const f=S+'plugins/NuagineNuage/nuage.json',t=Date.now();for(;;){let m=0;try{m=fs.statSync(f).mtimeMs}catch(_){};if(Date.now()-Math.max(t,m)>=11000)return;await z(200)}};   // attend que le dernier point de sauvegarde soit passe
const nb=(b,n)=>b.inventory.items().filter(i=>i.name==n).reduce((a,i)=>a+i.count,0);
const E='execute in minecraft:nuagine_iles run ';const som=x=>x.avance.reduce((a,b)=>a+b)/3;
const sol=b=>Object.values(b.entities).filter(e=>e.name=='item').map(e=>e.getDroppedItem()).filter(Boolean);
const dernier=()=>fs.readFileSync(S+'out.log','utf8').split('\n').filter(l=>/ACTION Alice DON/.test(l)).map(l=>l.replace(/.*DON /,''));
// Apres le dernier voeu : dons sans fin, meme limite par jour, meme signal, rien de complet, une fete quand la barre est pleine.
(async()=>{const a=await bot('Alice'),b=await bot('Bob');await z(2500);const dit=(x,m)=>x.log.filter(l=>l.includes(m)).length;
 con('nuage admin zero confirmer');con('gamemode survival @a');con('clear @a');con('nuage admin avancer 100');await z(3000);con('nuage admin avancer 100');await pt();ok('tous les voeux exauces',J().etape==2);
 con('give @a wheat 100');con('give @a cherry_log 60');con('give @a cobblestone 100');await z(800);const g0=D(a).gouttes,n0=dernier().length;
 let w=await open(a,'/nuage');ok('trois dons ouverts',w.slots[18]?.name=='wheat'&&w.slots[21]?.name=='cherry_log'&&w.slots[24]?.name=='cobblestone',[18,21,24].map(i=>w.slots[i]?.name).join());
 await a.clickWindow(18,0,0);await z(600);await a.clickWindow(21,0,0);await z(600);await a.clickWindow(24,1,0);await z(600);
 ok('objets pris : 16, 16, 52',nb(a,'wheat')==84&&nb(a,'cherry_log')==44&&nb(a,'cobblestone')==48,[nb(a,'wheat'),nb(a,'cherry_log'),nb(a,'cobblestone')].join());
 await a.clickWindow(18,1,0);await z(600);ok('limite de 100 par jour',nb(a,'wheat')==84&&dit(a,'pour aujourd')==1);await pt();await pt();
 let d=D(a);ok('100 points, 20 gouttes',d.points==100&&d.gouttes-g0==20,JSON.stringify(d));ok('signal DON : 100',dernier().slice(n0).reduce((x,n)=>x+ +n,0)==100,dernier().slice(n0).join());
 ok('barre : 100 sur 600',Math.abs(J().reve-1/6)<.002,J().reve);ok('pas de cadeau',dit(a,'Cadeau du nuage')==0);
 // barre presque pleine : le dernier don passe en entier et le reve recommence
 con('nuage admin avancer 80');await z(500);const pet=b.log.length;await open(b,'/nuage');await b.clickWindow(24,1,0);await z(800);ok('Bob donne tout, meme quand la barre se remplit',nb(b,'cobblestone')==0);
 await b.clickWindow(18,0,0);await z(600);ok('menu ouvert : limite respectee ensuite',nb(b,'wheat')==100);
 ok('fete annoncee une fois a chacun',dit(a,'beau rêve')==1&&dit(b,'beau rêve')==1,dit(a,'beau rêve')+' '+dit(b,'beau rêve'));await pt();const e=J();ok('le reve recommence, le reste est garde',e.reves==1&&Math.abs(e.reve-(1/6+.8+1/6-1))<.004&&e.etape==2,e.reves+' '+e.reve);
 ok('ni bonus ni cadeau',!e.donneurs[b.player.uuid].cadeaux[2]);con('give Bob wheat 3');a.closeWindow(a.currentWindow);w=await open(a,'/nuage noms');ok('les noms s ouvrent',!!w);
 console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});
