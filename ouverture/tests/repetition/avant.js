const {fs,W,con,T,mk,until,said,open,win,fermer,S,E,nb,est,sol,loin,coffre,menus,fin,textes}=require('./commun');(async()=>{
const [A,B]=await Promise.all([mk('Ancien'),mk('Voisine')]);await W(2000);con('nuagine argent Ancien definir 20000');
A.chat('/ile creer cerisier');T('île créée',await until(()=>loin(A),15000));await W(2000);await A.waitForChunksToLoad();
const h=A.entity.position.floored();let c;await until(()=>c=A.findBlock({matching:k=>k.name==='chest',maxDistance:12}));const C=c.position;
con(E+`item replace block ${C.x} ${C.y} ${C.z} container.20 with diamond 5`);con(E+`setblock ${h.x+1} ${h.y+3} ${h.z} gold_block`);
con('metiers xp Ancien mineur 700');con('give Ancien bread 10');con('give Ancien iron_ingot 7');await W(800);
let w=await open(A,'/ile niveau');console.log(textes(w).join('\n'));await fermer(A);
w=await open(A,'/ile ameliorer');console.log(textes(w).join('\n'));await fermer(A);
await A.equip(A.inventory.items().find(i=>i.name==='bread'),'hand');await W(300);A.chat('/marche vendre 250');T('annonce posée',await said(A,'En vente'));
await W(12000);w=await open(B,'/marche');T('annonce vue par l\'autre',w&&w.slots.some(x=>x&&x.name==='bread'));await fermer(B);
fs.writeFileSync('etat.json',JSON.stringify({h,C,sol:await sol(A),coffre:await coffre(A,C),fer:nb(A,'iron_ingot'),menus:await menus(A)},null,1));
const e=JSON.parse(fs.readFileSync('etat.json'));console.log(e.sol,e.coffre,Object.entries(e.menus).map(([k,v])=>k+':'+(v?v.length:'-')).join(' '));T('menus ouverts',Object.values(e.menus).every(Boolean));
A.quit();B.quit();await W(1500);fin()})();
