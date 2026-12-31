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
// Le blé tombe parfois hors de portée du robot : on compte l'inventaire ET le sol, côté serveur, sans les codes de couleur.
(async()=>{const a=await bot('Alice');await z(2000);con('gamemode survival Alice');a.chat('/ile');await z(6000);const q=a.entity.position.floored();ok('sur son ile',Math.abs(q.x)>200||Math.abs(q.z)>200,q);
 const X=q.x+1,Y=q.y,Z=q.z,lignes=()=>fs.readFileSync(S+'out.log','utf8').replace(/\x1b?\[[0-9;]*m/g,'').split('\n');
 const recolter=async(age)=>{con('clear Alice');con('kill @e[type=item]');con(E+`setblock ${X} ${Y-1} ${Z} farmland[moisture=7]`);con(E+`setblock ${X} ${Y} ${Z} wheat[age=${age}]`);await z(900);const n=lignes().length;await a.dig(a.blockAt(new Vec3(X,Y,Z)));await z(700);
  con('clear Alice wheat 0');con('execute as @e[type=item] run data get entity @s Item');await z(500);const L=lignes().slice(n-1).join('\n');return +(L.match(/Found (\d+) matching/)||[0,0])[1]+[...L.matchAll(/\{[^}]*"minecraft:wheat"[^}]*\}/g)].reduce((x,m)=>x+ +(m[0].match(/count: (\d+)/)||[0,1])[1],0)};
 con('nuage admin zero confirmer');await z(1000);const sans=[];for(let i=0;i<3;i++)sans.push(await recolter(7));ok('sans bonus : 1',sans.every(x=>x==1),sans);
 con('nuage admin avancer 100');await z(1000);const avec=[];for(let i=0;i<8;i++)avec.push(await recolter(7));ok('avec bonus : 2',avec.every(x=>x==2),avec);
 const jeune=await recolter(3);ok('pas mur : rien',jeune==0,jeune);console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});