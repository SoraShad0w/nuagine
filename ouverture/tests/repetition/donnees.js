const {fs,Vec3,W,con,T,mk,until,said,open,win,fermer,S,E,nb,est,sol,ile,coffre,menus,fin,journal}=require('./commun');(async()=>{const P=process.argv[2];
const e=JSON.parse(fs.readFileSync('etat.json'));const A=await mk('Ancien');await W(1500);const s=await sol(A),att=P==='3'?JSON.parse(fs.readFileSync('etat3.json')).sol:e.sol;T('pétales '+att,s===att,s);
T('objets du sac',nb(A,'iron_ingot')===e.fer);await ile(A);T('coffre intact',await coffre(A,e.C)===e.coffre);const h=e.h;T('blocs de l\'île',await est(h.x+1,h.y+3,h.z,'gold_block')&&await est(h.x+5,h.y+6,h.z,'diamond_block'));
const f=new Vec3(h.x+3,h.y,h.z+2);
const m=await menus(A);for(const k in e.menus){T('menu '+k,!!m[k]);const a=(e.menus[k]||[]),b=(m[k]||[]);const d=b.filter(x=>!a.includes(x)).concat(a.filter(x=>!b.includes(x)).map(x=>'  avant: '+x));if(d.length)console.log('    diff '+d.length+' : '+d.slice(0,4).map(x=>x.slice(0,150)).join('\n      '))}
T('zone niveau 1 gardée',/Niveau 1 sur 5/.test(m['/ile ameliorer'].join()));T('annonce gardée',/bread/.test(m['/marche'].join()),'');
if(P==='2'){con('objets donner Ancien eclat 5');con('give Ancien dirt 1');await W(600);con(E+`fill ${f.x-1} ${f.y} ${f.z-1} ${f.x+1} ${f.y+5} ${f.z+1} air`);con(E+`fill ${f.x-1} ${f.y-1} ${f.z-1} ${f.x+1} ${f.y-1} ${f.z+1} dirt`);con(E+`tp Ancien ${h.x+.5} ${h.y} ${h.z+.5}`);await W(1200);
 let w=await open(A,'/objets');T('menu /objets',!!w);await A.clickWindow(S(5,3),0,0).catch(()=>{});T('Forge achetée, 1 500 pétales',await until(()=>nb(A,'blast_furnace')===1));await fermer(A);T('solde -1500',await sol(A)===s-1500);
 await A.equip(A.inventory.items().find(i=>i.name==='blast_furnace'),'hand');await A.lookAt(f.offset(.5,0,.5),true);await A.placeBlock(A.blockAt(f.offset(0,-1,0)),new Vec3(0,1,0)).catch(()=>{});await W(1500);T('Forge posée sur l\'ancienne île',await est(f.x,f.y,f.z,'barrier'));
 w=await win(A,()=>A.activateBlock(A.blockAt(f)).catch(()=>{}));T('clic sur la Forge',!!w);await fermer(A);await W(12000);fs.writeFileSync('etat3.json',JSON.stringify({sol:s-1500}))}
if(P==='3'){T('Forge toujours là',await est(f.x,f.y,f.z,'barrier'));const w=await win(A,()=>A.activateBlock(A.blockAt(f)).catch(()=>{}));T('clic sur la Forge',!!w);await fermer(A);
 const r=await journal(E+`execute positioned ${f.x} ${f.y} ${f.z} if entity @e[type=item_display,distance=..2]`,/Count: (\d+)|failed/);T('images de la Forge',[2,5].includes(+r?.[1]),r?.[1])}
A.quit();await W(1200);fin()})();
