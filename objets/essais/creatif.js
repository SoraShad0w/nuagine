const mf=require('mineflayer'),fs=require('fs');const W=ms=>new Promise(r=>setTimeout(r,ms)),SRV=process.argv[2];let ko=0;const T=(n,c,x='')=>{if(!c)ko++;console.log(c?'OK ':'KO ',n,c?'':x)};
const con=c=>fs.appendFileSync(SRV+'/in',c+'\n'),log=()=>fs.readFileSync(SRV+'/srv.log','utf8'),until=async(f,t=8000)=>{const s=Date.now();while(Date.now()-s<t){if(f())return true;await W(60)}return false};
const N='Crea',mk=()=>new Promise(r=>{const b=mf.createBot({host:'127.0.0.1',port:25577,username:N,version:'1.21.11'});b.log=[];b.on('messagestr',m=>b.log.push(m));b.on('error',e=>console.log(e.message));b._client.on('add_resource_pack',p=>b._client.write('resource_pack_receive',{uuid:p.uuid,result:1}));b.once('spawn',()=>r(b))});
const donnes=re=>(log().match(new RegExp('Donné à '+N+' : \\d+ '+re,'g'))||[]).length,pleins=b=>b.inventory.items().length;
(async()=>{let b=await mk();await W(2500);con('gamemode creative '+N);await W(600);con('clear '+N);await W(600);
con(`objets donner ${N} pioche 1`);T('créatif : pioche reçue',await until(()=>donnes('pioche')===1&&pleins(b)===1),b.inventory.items().map(i=>i.name));
con(`objets donner ${N} forge 3`);T('créatif : 3 forges reçues',await until(()=>donnes('forge')===3),donnes('forge'));
await W(12000);T('rien de plus ensuite',donnes('pioche')===1&&donnes('forge')===3&&pleins(b)===4,pleins(b));
con('clear '+N);await W(400);for(let i=0;i<9;i++)con(`item replace entity ${N} hotbar.${i} with stone 64`);for(let i=0;i<27;i++)con(`item replace entity ${N} inventory.${i} with stone 64`);await W(1200);
con(`objets donner ${N} hache 1`);T('sac plein : prévenu, rien par terre',await until(()=>b.log.some(m=>/inventaire est plein/.test(m)))&&donnes('hache')===0);
b.quit();await W(2500);b=await mk();await W(4500);T('toujours en attente après retour',donnes('hache')===0);con('clear '+N);await W(600);con(`objets donner ${N} eclat 1`);T('place faite : hache et éclat reçus une fois',await until(()=>donnes('hache')===1&&donnes('eclat')===1,15000));
con('gamemode spectator '+N);await W(500);con(`objets donner ${N} canne 1`);await W(2500);T('spectateur : rien reçu',donnes('canne')===0);con('gamemode creative '+N);await W(500);con(`objets donner ${N} eclat 1`);T('retour créatif : canne reçue',await until(()=>donnes('canne')===1,15000));
con('gamemode survival '+N);await W(500);con(`objets donner ${N} soie 2`);T('survie : toujours bon',await until(()=>donnes('soie')===1));
const win=c=>new Promise(r=>{const t=setTimeout(()=>r(null),4000);b.once('windowOpen',w=>{clearTimeout(t);r(w)});c()});
const w=await win(()=>b.chat('/objets'));T('menu Forge ouvert',!!w);let m=null,ou=-1;const n0=b.log.length;for(const s of [45,0,53,49]){if(!w.slots[s]&&s!==45)continue;m=await win(()=>b.clickWindow(s,0,0).catch(()=>{}));if(m){ou=s;break}}
await W(800);T('bouton Retour ouvre un menu',!!m,'aucun');console.log('   case',ou,'titre',JSON.stringify(m?.title||'').replace(/[^\x20-\x7eéèà]/g,'').slice(0,160),'| cases',(m?.slots||[]).slice(0,54).filter(Boolean).length);
T('aucune erreur au journal',!/generated an exception|menu inconnu|Exception/.test(log()),(log().match(/.*(Exception|inconnu).*/)||[])[0]);
console.log(ko?ko+' ECHEC':'TOUT OK');process.exit(ko?1:0)})();setTimeout(()=>{console.log('TIMEOUT');process.exit(1)},100000);
