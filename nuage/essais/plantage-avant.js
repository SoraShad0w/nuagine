const mf=require('mineflayer'),fs=require('fs'),{Vec3}=require('vec3');const S=(process.env.SRV||'.')+'/';
const con=c=>fs.appendFileSync(S+'in',c+'\n'),z=ms=>new Promise(r=>setTimeout(r,ms));let ko=0;
const ok=(n,v,x='')=>{if(!v)ko++;console.log(v?'OK  ':'KO  ',n,x)};
const J=()=>JSON.parse(fs.readFileSync(S+'plugins/NuagineNuage/nuage.json'));
const bot=n=>new Promise((r,k)=>{const b=mf.createBot({host:'127.0.0.1',port:+(process.env.PORT||25599),username:n,version:'1.21.11',auth:'offline',plugins:{resource_pack:false}});b.log=[];b.on('messagestr',m=>b.log.push(m));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.on('error',k);b.on('kicked',m=>console.log('KICK',JSON.stringify(m)));b.once('spawn',()=>r(b))});
const open=async(b,c)=>{const p=new Promise(r=>b.once('windowOpen',r));b.chat(c);return Promise.race([p,z(4000).then(()=>null)])};
const D=(b)=>J().donneurs[b.player.uuid]||Object.values(J().donneurs).find(d=>d.nom==b.username);
const nb=(b,n)=>b.inventory.items().filter(i=>i.name==n).reduce((a,i)=>a+i.count,0);
const E='execute in minecraft:nuagine_iles run ';const som=x=>x.avance.reduce((a,b)=>a+b)/3;
const sol=b=>Object.values(b.entities).filter(e=>e.name=='item').map(e=>e.getDroppedItem()).filter(Boolean);
(async()=>{const a=await bot('Alice'),b=await bot('Bob');await z(2500);
 const neuf=async()=>{con('nuage admin zero confirmer');con('gamemode survival @a');con('clear @a');con('kill @e[type=item]');con(E+'tp @a 0.5 101 74.5');await z(3200);a.log.length=b.log.length=0};
await neuf();con('give Alice wheat 64');await z(400);con('save-all');await z(1500);
 if(process.argv[2]=='achat'){con('nuage admin avancer 1')}
 await open(a,'/nuage');await a.clickWindow(29,1,0);await z(900);a.closeWindow(a.currentWindow);await open(a,'/nuage boutique');await a.clickWindow(10,0,0);await z(2600);
 console.log('avant plantage : ble',nb(a,'wheat'),'petales',nb(a,'pink_petals'),'points',D(a).points,'gouttes',D(a).gouttes);
 // mesure : 25 sauvegardes
 con('clear Alice wheat');con('give Alice cobblestone 640');require('child_process').execSync('kill -9 '+fs.readFileSync(S+'java.pid'));process.exit()})()