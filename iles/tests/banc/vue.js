// vue.js : île de Photo préparée par un robot, puis le vrai client la photographie. Port 25599.
const B=process.env.Q,{spawn,execSync}=require('child_process'),{Serveur}=require(B+'/banc/serveur'),{Robot}=require(B+'/banc/robot'),A=require(B+'/banc/arbre'),{publies}=require(B+'/banc/plugins'),{W,attendre}=A,V=process.env.V;
const X=c=>{try{execSync('DISPLAY=:12 '+c,{shell:'/bin/bash'})}catch(e){console.log(e.message)}},photo=n=>X(`import -window root ${V}/img/${n}.png`),taper=async t=>{X('xdotool key t');await W(700);X(`xdotool type --delay 30 '${t}'`);await W(300);X('xdotool key Return')};
(async()=>{const p=publies(process.env.LOT),e={plugins:p,serveur:async o=>{const s=new Serveur({nom:'vue',port:25599,plugins:p,...o});return s}};
const s=await e.serveur({});const o={...e};A.serveur({...e,serveur:async()=>s});await attendre(()=>s.proc&&s.depuis(/Done \(/),120000);await attendre(()=>s.depuis(/Grand spawn posé/),90000);
const r=new Robot(s,'Photo');await r.entrer();await r.dire('/ile creer cerisier');await attendre(()=>A.estLoin(r),20000);await W(2000);await A.argent(s,r,2000000);console.log('planté',(await A.planter(s,r)).ok);
for(let n=0;n<16;n++){let k=n%4;while(A.lire(s,'Photo').niveaux[k]>=[5,4,5,4][k])k=(k+1)%4;await A.acheter(s,r,k)}await W(9000);await A.allumer(r,'cerisier');const a=A.lire(s,'Photo').arbre;console.log(JSON.stringify(a));await r.sortir();
spawn('setsid',['bash',V+'/mc/joue.sh','Photo','3','1','12'],{stdio:'ignore',detached:true});await attendre(()=>s.lignes.filter(l=>/Photo joined the game/.test(l)).length>1,120000);await W(25000);
s.dire('gamerule minecraft:advance_time false');await taper('/ile');await W(6000);const E='execute in minecraft:nuagine_iles run ';
const vue=async(n,x,y,z,ty)=>{s.dire('gamemode spectator Photo');s.dire(E+`tp Photo ${a.x+x} ${a.y+y} ${a.z+z} facing ${a.x+.5} ${a.y+ty} ${a.z+.5}`);X('xdotool key F1');await W(8000);photo(n);X('xdotool key F1');await W(300)};
await vue('arbre-cerisier',-17,7,13,7);s.dire('gamemode survival Photo');s.dire(E+`tp Photo ${a.x-4.5} ${a.y} ${a.z+.5}`);await W(1500);
await taper('/ile arbre');await W(3000);X('xdotool mousemove 1900 1060');await W(800);photo('menu-arbre');X('xdotool key Escape');await W(800);await taper('/ile ambiance');await W(3000);X('xdotool mousemove 1900 1060');await W(800);photo('menu-ambiance');X('xdotool key Escape');await W(500);
console.log(s.erreurs.slice(0,5));
const r2=JSON.stringify({});await taper('/spawn');await W(1000);X('pkill -f "username Photo"');await W(3000);const q=new Robot(s,'Photo');await q.entrer();await A.allumer(q,'lucioles');await q.sortir();
const j=s.lignes.filter(l=>/Photo joined the game/.test(l)).length;spawn('setsid',['bash',V+'/mc/joue.sh','Photo','3','1','12'],{stdio:'ignore',detached:true});await attendre(()=>s.lignes.filter(l=>/Photo joined the game/.test(l)).length>j,120000);await W(20000);await taper('/ile');await W(6000);await vue('arbre-lucioles',-17,7,13,7);
X('pkill -f "username Photo"');await s.arreter();console.log('fini',s.erreurs.slice(0,5));process.exit()})().catch(e=>{console.log(e);process.exit(1)});
