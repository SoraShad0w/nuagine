const {W,con,log,until,bot,lu,T,fin}=require('./outils');
(async()=>{const NA='Tab'+Date.now()%1e5,A=await bot(NA);const L=new Map();let titre,entete;
A._client.on('packet',(d,m)=>{if(m.name==='scoreboard_score')L.set(d.itemName,{v:d.value,t:JSON.stringify(d.display_name??d.displayName??d)});if(m.name==='reset_score')L.delete(d.entity_name??d.entityName);if(m.name==='scoreboard_objective')titre=JSON.stringify(d);if(m.name==='playerlist_header')entete=JSON.stringify(d)});
for(let k=0;k<2;k++){A.chat('/tableau');await W(1500)}A.dit.length=0;await W(1500);      // caché puis remontré : tout est renvoyé, même si le premier envoi est arrivé avant l'écoute
const txt=()=>[...L.values()].sort((a,b)=>b.v-a.v).map(x=>x.t).join('\n');
T('titre',/Yunori/.test(titre||''),titre);T('pétales',/Pétales/.test(txt()),txt());T('en ligne',/En ligne/.test(txt()));T('en-tête',/parmi les nuages/.test(entete||''),entete);
L.clear();A.chat('/tableau');T('caché',await lu(A,'Tableau de score caché'));await W(1500);T('plus de lignes',L.size===0,txt());A.end();await W(500);
const B=await bot(NA);let k=0;B._client.on('scoreboard_score',()=>k++);await W(3000);T('choix gardé après reconnexion',k===0,k);B.chat('/tableau');T('remis',await lu(B,'Tableau de score affiché'));await W(500);T('lignes de retour',k>3,k);
T('aucune erreur au journal',!/Exception/.test(log()));fin()})();
