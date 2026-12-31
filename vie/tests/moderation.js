// Modération : ce qu'un modérateur peut faire, sur qui, et ce qu'un joueur muet ne peut plus écrire.
const {W,con,log,until,bot,lu,T,fin,Vec3,BANC}=require('./outils');const fs=require('fs');
(async()=>{const s=Date.now()%1e5,N=k=>k+s,[M,A,F,O]=await Promise.all(['Mod','Jou','Fon','Ope'].map(k=>bot(N(k))));await W(1500);
con(`grade donner ${N('Mod')} moderateur`);con(`grade donner ${N('Fon')} fondateur`);con(`op ${N('Ope')}`);await W(800);for(const b of [M,A,F,O])b.attendu=false;
const banni=n=>JSON.parse(fs.readFileSync(BANC+'/srv/banned-players.json','utf8')).some(x=>x.name===n);
// l'équipe et les opérateurs sont protégés, de toutes les façons d'écrire
for(const q of ['Fon','Ope'])for(const c of ['exclure','bannir','BANNIR','nuaginechat:bannir','muet']){await W(700);M.dit.length=0;M.chat(`/${c} ${q==='Fon'?N(q).toLowerCase():N(q)} 10m essai`);T(`${c} ${q} refusé`,await lu(M,"membre de l'équipe")||c==='BANNIR'&&!banni(N(q)),M.dit.join('|'))}
for(const c of ['ban','kick','minecraft:ban','minecraft:kick','Minecraft:Ban','ban-ip','minecraft:ban-ip','execute as @a run kick','bukkit:ban','pardon-ip','op','deop'])for(const q of [N('Ope'),'@a']){M.chat(`/${c} ${/ip/.test(c)&&q==='@a'?'127.0.0.1':q}`);await W(1050)}      // plus vite, le jeu éjecte pour spam
await W(1500);T('commandes du jeu fermées au modérateur',![M,A,F,O].some(b=>b.exclu)&&!banni(N('Ope'))&&!banni(N('Jou')),[M,A,F,O].map(b=>b.exclu).join('|'));T('opérateur toujours opérateur',fs.readFileSync(BANC+'/srv/ops.json','utf8').includes(N('Ope')));
M.dit.length=0;M.chat('/bannir @a');T('sélecteur inconnu',await lu(M,'Joueur inconnu'));
// un joueur ordinaire n'a rien
A.chat(`/bannir ${N('Mod')}`);A.chat(`/exclure ${N('Mod')}`);await W(600);T('joueur ordinaire : refusé',!M.exclu&&!banni(N('Mod')));
// muet : chat, panneau, livre
const p=A.entity.position.floored(),I=`execute as ${N('Jou')} at @s run `;con(`gamemode creative ${N('Jou')}`);A.chat('/ile creer cerisier');await until(()=>Math.abs(A.entity.position.x)+Math.abs(A.entity.position.z)>200,12000);await W(1500);
const q=A.entity.position.floored().offset(1,0,1),D=`execute in minecraft:nuagine_iles run `;
const panneau=async t=>{con(`${D}setblock ${q.x} ${q.y} ${q.z} air`);await W(200);con(`${D}setblock ${q.x} ${q.y} ${q.z} oak_sign`);await W(300);const k=log().length;await A.activateBlock(A.blockAt(q)).catch(()=>{});await W(400);A._client.write('update_sign',{location:q,isFrontText:true,text1:t,text2:'',text3:'',text4:''});await W(500);con(`${D}data get block ${q.x} ${q.y} ${q.z} front_text`);await W(400);return log().slice(k).includes(t)};
const livre=async t=>{con(`item replace entity ${N('Jou')} hotbar.0 with writable_book`);A.setQuickBarSlot(0);await W(400);const k=log().length;A._client.write('edit_book',{hand:0,pages:[t],title:undefined});await W(500);con(`data get entity ${N('Jou')} SelectedItem`);await W(400);return log().slice(k).includes(t)};
con(`item replace entity ${N('Jou')} hotbar.1 with air`);A.setQuickBarSlot(1);T('panneau : écrit avant la sourdine',await panneau('coucou1'));T('livre : écrit avant la sourdine',await livre('chapitre1'));A.setQuickBarSlot(1);
M.chat(`/muet ${N('Jou')} 10m essai`);T('muet',await lu(A,'plus écrire pendant 10 min'));A.dit.length=0;T('panneau refusé au muet',!await panneau('coucou2')&&await lu(A,'Tu ne peux pas écrire'),A.dit.join('|'));A.dit.length=0;T('livre refusé au muet',!await livre('chapitre2')&&await lu(A,'Tu ne peux pas écrire'),A.dit.join('|'));
M.chat(`/parole ${N('Jou')}`);await lu(A,'à nouveau écrire');A.setQuickBarSlot(1);T('panneau : rendu avec la parole',await panneau('coucou3'));
// exclure, bannir, débannir
A.attendu=true;M.chat(`/exclure ${N('Jou')} trop de bruit`);T('exclu, avec la raison',await until(()=>/exclu de Yunori/.test(A.exclu||'')&&/trop de bruit/.test(A.exclu),3000),A.exclu);await W(800);
const A2=await bot(N('Jou'));await W(1200);A2.attendu=true;T('exclu : peut revenir',!A2.exclu);M.chat(`/bannir ${N('Jou')} 2h triche`);T('banni pour 2 h',await until(()=>/banni de Yunori pendant 2 h/.test(A2.exclu||''),3000)&&banni(N('Jou')),A2.exclu);
M.dit.length=0;M.chat(`/debannir ${N('Jou').toUpperCase()}`);T('débanni, sans se soucier des majuscules',await lu(M,'peut revenir')&&!banni(N('Jou')));M.dit.length=0;M.chat(`/debannir ${N('Jou')}`);T('pas banni',await lu(M,"n'est pas banni"));
M.chat(`/bannir ${N('Jou')} pub`);T('hors ligne : banni pour toujours',await until(()=>banni(N('Jou')),2000)&&await lu(M,'pour toujours'));M.chat(`/debannir ${N('Jou')}`);await W(400);
// décisions de la console ou d'un Fondateur : un modérateur ne peut ni les lever ni les remplacer
for(const [q,poser] of [['console',()=>con(`bannir ${N('Jou')} triche`)],['jeu',()=>con(`ban ${N('Jou')} triche`)],['Fondateur',()=>F.chat(`/bannir ${N('Jou')} triche`)]]){poser();await until(()=>banni(N('Jou')),2000);await W(900);
 M.dit.length=0;M.chat(`/debannir ${N('Jou')}`);const x=await lu(M,"décision de l'équipe");M.dit.length=0;await W(900);M.chat(`/bannir ${N('Jou')} 10m`);T(`banni par ${q} : ni levé ni raccourci`,x&&await lu(M,"décision de l'équipe")&&JSON.parse(fs.readFileSync(BANC+'/srv/banned-players.json','utf8')).find(b=>b.name===N('Jou'))?.expires==='forever');
 if(q==='jeu')con(`pardon ${N('Jou')}`);else if(q==='console')con(`debannir ${N('Jou')}`);else F.chat(`/debannir ${N('Jou')}`);T(`${q} : levé par son auteur`,await until(()=>!banni(N('Jou')),2000))}
const A3=await bot(N('Jou'));await W(1200);con(`muet ${N('Jou')} 1h`);await lu(A3,'plus écrire');M.dit.length=0;M.chat(`/parole ${N('Jou')}`);let ref=await lu(M,"décision de l'équipe");M.dit.length=0;await W(900);M.chat(`/muet ${N('Jou')} 1m`);T('muet par la console : ni levé ni raccourci',ref&&await lu(M,"décision de l'équipe"));con(`parole ${N('Jou')}`);T('parole rendue par la console',await lu(A3,'à nouveau écrire'));
// équipe hors ligne, puis grade retiré
F.attendu=true;F.end();O.end();await W(800);for(const q of ['Fon','Ope']){M.dit.length=0;M.chat(`/bannir ${N(q)}`);T(`${q} hors ligne : protégé`,await lu(M,"membre de l'équipe")&&!banni(N(q)))}
con(`grade retirer ${N('Mod')}`);await W(500);M.chat(`/bannir ${N('Fon')}`);await W(500);T('droits partis avec le grade',!banni(N('Fon')));con(`deop ${N('Ope')}`);
T('journal',/exclut|bannit/.test(log())&&!/Could not pass|Exception/.test(log()));fin()})();
