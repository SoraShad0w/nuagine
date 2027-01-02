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
// Brioche et galette : rien avant la fin du deuxième vœu, dans la grille comme dans le fabricateur ; possibles ensuite ; plus rien après une remise à zéro.
(async()=>{const a=await bot('Alice');await z(2500);con('gamemode survival Alice');
 const clic=async(s,b=0)=>{a.clickWindow(s,b,0).catch(()=>{});await z(250)},ou=n=>a.inventory.items().find(i=>i.name==n)?.slot,F='0 150 0';
 const grille=async(g)=>{con('clear Alice');for(const [n,q] of g)con('give Alice '+n+' '+q);await z(700);let c=1;for(const [n,q] of g){const s=ou(n);await clic(s);for(let i=0;i<q;i++)await clic(c++,1)}await z(500);const r=a.inventory.slots[0]?.name;for(let i=1;i<5;i++){await clic(i);await clic(30+i)}return r};
 const fab=async()=>{con(E+'forceload add 0 0');con(E+'setblock '+F+' air');con(E+'setblock 0 149 0 stone');await z(200);con(E+'setblock '+F+' crafter[orientation=up_north]{Items:[{Slot:0b,id:"minecraft:bread",count:1},{Slot:1b,id:"minecraft:wheat",count:1},{Slot:2b,id:"minecraft:wheat",count:1}]}');await z(300);con(E+'setblock 1 150 0 redstone_block');await z(1200);con(E+'data get block '+F+' Items');await z(500);const l=fs.readFileSync(S+'out.log','utf8').split('\n').filter(x=>/block data/.test(x)).pop();con(E+'setblock 1 150 0 air');con(E+'kill @e[type=item]');return !/bread/.test(l)};
 const B=[['bread',1],['wheat',2]],G=[['wheat',1],['wheat_seeds',3]];
 con('nuage admin zero confirmer');await z(1500);ok('etape 0 : ni brioche ni galette',!await grille(B)&&!await grille(G));ok('etape 0 : fabricateur vide',!await fab());
 con('nuage admin avancer 100');await z(4000);ok('etape 1 : toujours rien',!await grille(B)&&!await grille(G));
 con('nuage admin avancer 100');await z(4000);const r=[await grille(B),await grille(G)];ok('etape 2 : brioche et galette',r[0]=='bread'&&r[1]=='cookie',r.join());ok('etape 2 : fabricateur marche',await fab());
 con('nuage admin zero confirmer');await z(3000);ok('apres remise a zero : plus rien',!await grille(B)&&!await fab());
 console.log('ECHECS',ko);process.exit()})().catch(e=>{console.log('ERREUR',e);process.exit(1)});
