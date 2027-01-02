// NuagineArbre : graine, placement, branches, âges, réglages, esprit, visiteur, déplacement. « arbre.js », relancer le serveur, puis « arbre.js 2 NOM » (affiché) : tout est gardé, sans double.
// Banc : NuagineAmeliorations avec ameliorations.patch, niveaux d'île demandés à 0. OUTILS = vie/tests/outils.js tant que ce dossier n'est pas dans la branche.
const {W,con,log,until,bot,lu,T,fin,ouvre,clic,fen,S,lire,solde}=require(process.env.OUTILS||'../../vie/tests/outils');
const loin=b=>Math.abs(b.entity.position.x)+Math.abs(b.entity.position.z)>200;
const nb=(b,t)=>Object.values(b.entities).filter(e=>e.name===t&&(t!=='interaction'||e.position.distanceTo(b.entity.position)<60)).length;
const maison=async b=>{b.chat('/ile');await until(()=>loin(b),12000);await W(700)};
const oui=async(b,w)=>clic(b,w.slots.slice(0,54).findIndex(i=>/Oui|Confirmer/i.test(lire(i))));
const taper=b=>b.swingArm('right');
const E='execute in minecraft:nuagine_iles run ';
(async()=>{if(process.argv[2]==='2'){const A=await bot(process.argv[3]);await W(1200);await maison(A);await W(1500);T('après redémarrage : 6 pièces et 5 pour l\'esprit',nb(A,'item_display')===11,nb(A,'item_display'));T('une seule zone de clic',nb(A,'interaction')===1,nb(A,'interaction'));
  let w=await ouvre(A,'/ile arbre');T('âge gardé',/Âge 3 sur 7/.test(lire(w.slots[S(4,1)])),lire(w.slots[S(4,1)]));T('prénom gardé',/Pépin/.test(lire(w.slots[S(4,1)])));A.closeWindow(w);
  con(`nuagine supprimer ${process.argv[3]} confirmer`);await W(1500);T('île effacée : plus aucune pièce',nb(A,'item_display')===0,nb(A,'item_display'));T('journal',!/Could not|Exception/.test(log()),log().split('\n').find(l=>/Could not|Exception/.test(l)));return fin()}
const x=Date.now()%1e5,NA='Ara'+x,NB='Arb'+x,[A,B]=await Promise.all([bot(NA),bot(NB)]);await W(1200);
A.chat('/ile creer cerisier');await until(()=>loin(A),15000);await W(1500);con(`nuagine argent ${NA} definir 500000`);
A.barre='';A._client.on('action_bar',d=>A.barre=JSON.stringify(d));A._client.on('system_chat',d=>{if(d.isActionBar)A.barre=JSON.stringify(d.content)});
const p=A.entity.position.floored(),sol=(dx,dz,o='grass_block')=>{con(E+`fill ${p.x+dx-3} ${p.y-1} ${p.z+dz-3} ${p.x+dx+3} ${p.y-1} ${p.z+dz+3} ${o}`);con(E+`fill ${p.x+dx-3} ${p.y} ${p.z+dz-3} ${p.x+dx+3} ${p.y+4} ${p.z+dz+3} air`)};
// le robot garde son regard pour lui : on l'envoie nous-mêmes
const vise=async(dx,dz,de=0)=>{const x=dx-de,h=Math.hypot(x,dz);for(let k=0;k<10;k++){A._client.write('look',{yaw:Math.atan2(-x,dz)*180/Math.PI,pitch:Math.atan2(1.62,h)*180/Math.PI,flags:{onGround:true,hasHorizontalCollision:false}});await W(50)}};
sol(0,0);sol(5,0);sol(-5,0);await W(500);con(E+`tp ${NA} ${p.x+.5} ${p.y} ${p.z+.5}`);await W(500);
let w=await ouvre(A,'/ile arbre');T('graine proposée',/Planter la graine/.test(w.slots.slice(0,45).map(lire).join()),w.slots.slice(0,45).map(lire).filter(Boolean).join('|').slice(0,200));
const g=w.slots.slice(0,45).findIndex(i=>/Planter/.test(lire(i)));await A.clickWindow(g,0,0);T('placement commencé',await lu(A,'Regarde l\'endroit voulu'));
await vise(5,0);T('aperçu montré au chef',nb(A,'item_display')===1,nb(A,'item_display')+' '+A.barre);
con(E+`fill ${p.x+40} ${p.y-1} ${p.z} ${p.x+45} ${p.y-1} ${p.z} stone`);A.setControlState('sneak',true);T('accroupi : annulé',await lu(A,'Placement annulé'));A.setControlState('sneak',false);await W(300);T('aperçu effacé',nb(A,'item_display')===0,nb(A,'item_display'));
// bord de l'île
con(E+`tp ${NA} ${p.x+40.5} ${p.y} ${p.z+.5}`);await W(700);w=await ouvre(A,'/ile arbre');A.dit=[];await A.clickWindow(g,0,0);await lu(A,'Regarde l\'endroit');await vise(45,0,40);taper(A);T('trop près du bord : refusé',await lu(A,'Trop près du bord'),A.dit.join('|'));T('rien n\'est planté',nb(A,'interaction')===0);
A.setControlState('sneak',true);await W(200);A.setControlState('sneak',false);con(E+`tp ${NA} ${p.x+.5} ${p.y} ${p.z+.5}`);await W(700);
w=await ouvre(A,'/ile arbre');A.dit=[];await A.clickWindow(g,0,0);await vise(5,0);taper(A);taper(A);taper(A);T('planté et annoncé',await lu(A,'est planté'),A.dit.join('|'));await W(700);T('une annonce malgré trois clics',A.dit.filter(m=>m.includes('est planté')).length===1);T('pousse : 1 pièce et 5 pour l\'esprit',nb(A,'item_display')===6,nb(A,'item_display'));T('une zone de clic',nb(A,'interaction')===1);
T('l\'esprit se présente',await until(()=>nb(A,'text_display')>0,5000));
// clic sur l'esprit
const esprit=()=>Object.values(A.entities).find(e=>e.name==='interaction'&&e.position.distanceTo(A.entity.position)<60);let q=esprit();con(E+`tp ${NA} ${q.position.x-1.5} ${p.y} ${q.position.z}`);await W(500);q=esprit();w=await fen(A,()=>A._client.write('use_entity',{target:q.id,mouse:0,hand:0,sneaking:false}));T('clic sur l\'esprit : menu',w&&/Branche Zone/.test(w.slots.slice(0,45).map(lire).join()),w&&w.slots.slice(0,45).map(lire).filter(Boolean).join('|').slice(0,300));
// achat d'une branche, puis assez pour l'âge 3
const c0=w.slots.slice(0,45).findIndex(i=>/Branche Zone/.test(lire(i)));const acheter=async s=>{A.dit=[];let v=await ouvre(A,'/ile arbre');v=await clic(A,s);if(!v)return false;await oui(A,v);return lu(A,'Amélioration')};
const titre=()=>A.currentWindow?A.currentWindow.slots.slice(0,45).map(lire).join():'';
w=await ouvre(A,'/ile arbre');w=await clic(A,c0);await clic(A,w.slots.slice(0,54).findIndex(i=>/Annuler/.test(lire(i))));T('Annuler ramène à l\'arbre',await until(()=>/Branche Zone/.test(titre()),3000));w=await clic(A,c0);A.closeWindow(w);await W(1500);T('fermer ne rouvre rien',!A.currentWindow);
const avant=await solde(A);T('achat depuis l\'arbre',await acheter(c0),A.dit.join('|'));T('après l\'achat, retour à l\'arbre à jour',await until(()=>/Niveau 1 sur 5/.test(titre()),3000),titre());T('prix payé une fois',avant-await solde(A)===2500,avant-await solde(A));T('âge 2 : fête',await lu(A,'âge 2',12000));T('ambiance offerte',await lu(A,'Pluie de cerisier'));await W(500);T('âge 2 : 2 pièces et 5',nb(A,'item_display')===7,nb(A,'item_display'));
w=await ouvre(A,'/ile ambiance');T('ambiance débloquée dans son menu',/Débloquée/.test(lire(w.slots[S(1,0)])+lire(w.slots[S(0,1)])),lire(w.slots[S(0,1)]));A.closeWindow(w);w=await ouvre(A,'/ile ameliorer');T('/ile ameliorer ouvre l\'arbre',/Branche Zone.*Niveau 1 sur 5/.test(w.slots.slice(0,45).map(lire).join()));A.closeWindow(w);
for(let k=0;k<3;k++)await acheter(c0+2*0+(k===0?S(0,2)-S(0,0):k===1?S(7,0)-S(0,0):S(7,2)-S(0,0)));T('âge 3 après quatre achats, malgré la fête en cours',await lu(A,'âge 3',12000),A.dit.join('|'));await W(9000);T('âge 3 : 6 pièces et 5',nb(A,'item_display')===11,nb(A,'item_display'));
// réglages
w=await ouvre(A,'/ile arbre');w=await clic(A,w.slots.slice(0,54).findIndex(i=>/Réglages/.test(lire(i))));T('réglages ouverts',w&&/Déplacer/.test(w.slots.slice(0,45).map(lire).join()));w=await clic(A,S(8,1));T('taille : âge 2 affiché',w&&/celle de l'âge 2/.test(lire(w.slots[S(8,1)])),w&&lire(w.slots[S(8,1)]));await W(400);T('pièces de l\'âge 2',nb(A,'item_display')===7,nb(A,'item_display'));w=await fen(A,()=>A.clickWindow(S(8,1),1,0));T('taille rendue',w&&/la vraie/.test(lire(w.slots[S(8,1)])));
w=await clic(A,S(8,2));A.dit=[];w=await clic(A,w.slots.slice(0,45).findIndex(i=>/Pépin/.test(lire(i))));T('prénom choisi',await lu(A,'Pépin'));w=await clic(A,S(8,3));T('bulles coupées',w&&/Coupées/.test(lire(w.slots[S(8,3)])));w=await clic(A,S(8,3));A.closeWindow(w);
// déplacer, puis attendre
w=await ouvre(A,'/ile arbre');w=await clic(A,w.slots.slice(0,54).findIndex(i=>/Réglages/.test(lire(i))));A.dit=[];con(E+`tp ${NA} ${p.x+.5} ${p.y} ${p.z+.5}`);await A.clickWindow(S(8,0),0,0);await vise(-5,0);taper(A);T('déménagé',await lu(A,'a déménagé'),A.dit.join('|'));await W(500);T('toujours 11 pièces',nb(A,'item_display')===11,nb(A,'item_display'));T('esprit au nouvel endroit',nb(A,'interaction')===1&&esprit().position.x<p.x+1);
w=await ouvre(A,'/ile arbre');w=await clic(A,w.slots.slice(0,54).findIndex(i=>/Réglages/.test(lire(i))));A.dit=[];await A.clickWindow(S(8,0),0,0);T('attente entre deux déplacements',await lu(A,'Tu pourras le déplacer'),A.dit.join('|'));A.closeWindow(A.currentWindow||w);
// visiteur
A.chat('/ile ouvrir');await W(400);B.chat('/ile visiter '+NA);await until(()=>loin(B),12000);await W(1200);T('visiteur : voit l\'arbre',nb(B,'item_display')===11,nb(B,'item_display'));q=Object.values(B.entities).find(e=>e.name==='interaction'&&e.position.distanceTo(B.entity.position)<60);con(E+`tp ${NB} ${q.position.x+1.2} ${p.y} ${q.position.z}`);await W(500);B.dit=[];B._client.write('use_entity',{target:q.id,mouse:1,hand:0,sneaking:false});T('visiteur : l\'esprit se présente',await lu(B,'l\'esprit de l\'arbre de '+NA),B.dit.join('|'));T('visiteur : pas de menu',!B.currentWindow);T('visiteur : pas de refus',!B.dit.some(m=>m.includes('ne peux pas')));
// loin, puis retour
B.chat('/spawn');A.chat('/spawn');await until(()=>!loin(A)&&!loin(B),12000);await W(1200);await maison(A);await W(1200);T('retour : pas de double',nb(A,'item_display')===11&&nb(A,'interaction')===1,nb(A,'item_display')+' '+nb(A,'interaction'));
T('journal',!/Could not|Exception/.test(log()),log().split('\n').find(l=>/Could not|Exception/.test(l)));console.log('SUITE',NA);fin()})();
