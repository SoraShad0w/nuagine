// La dalle à deux du puits : l'un la tient, les pétales portent l'autre, puis l'inverse. Une minute.
const C=require('./commun.js'),{T,W,con,until,mk,said,tp,etat}=C;
(async()=>{const id=Date.now()%1e5;let a=await mk('Da'+id);const b=await mk('Db'+id);await W(800);a.chat('/aventure inviter '+b.username);await said(b,"t'invite");b.chat('/aventure accepter');await W(600);a.chat('/aventure partir');await until(()=>etat(a),4000);await W(6500);con('aventure essai salle '+a.username+' 2');await W(2500);await etat(a);
T('Kitsu explique la dalle',await said(a,'dalle rose',0,9000));const entrer=b=>tp(b,1.7,73,-70.8);
await entrer(b);await W(1500);T('sans personne sur la dalle, rien ne porte',b.entity.position.y<74,b.entity.position);
await tp(a,-2.5,73,-66.5);const t=Date.now();let h=0;await until(()=>{h=Math.max(h,b.entity.position.y);return b.entity.position.y>88.5&&b.entity.onGround},9000);T('porté jusqu\'à la troisième lanterne',Math.abs(b.entity.position.y-89)<1.2&&b.entity.onGround,b.entity.position+' en '+(Date.now()-t)+' ms, plus haut '+h.toFixed(1));
await tp(b,1.5,89,-83.5);
const immobile=async()=>{await W(900);let m=0;const y=a.entity.position.y;for(let i=0;i<30;i++){m=Math.max(m,Math.abs(a.entity.position.y-y));await W(100)}return m<.6};
await entrer(a);await until(()=>a.entity.position.y>80,5000);con(C.MONDE+`tp ${a.username} ~ 20 ~`);T('tombé en plein vol : ramené, plus porté',await until(()=>a.entity.position.y>60&&a.entity.onGround,4000)&&await immobile(),a.entity.position);
await entrer(a);await until(()=>a.entity.position.y>80,5000);a.quit();await W(900);a=await mk('Da'+id);await W(1500);a.chat('/aventure reprendre');await W(2500);T('déconnecté en plein vol : de retour à sa lanterne, plus porté',!!await etat(a)&&await immobile(),a.entity.position);
await entrer(a);T('la dalle du haut porte celui du bas',await until(()=>a.entity.position.y>88.5&&a.entity.onGround,9000),a.entity.position);
for(let i=16;i<25;i++){const[x,y,z]=C.R.puits[i];await tp(b,x+.5,y,z+.5);await W(200)}await tp(b,.5,99,-86);await W(900);T('la salle est réussie et payée',(await etat(a)).salle==='brumes'&&await said(b,'130 points',0,3000));
for(const x of[a,b])x.chat('/aventure quitter');await W(800);C.fin()})();
