// Rend des images du build (voir README). Vues : [oeil, cible, angle] en coordonnees du monde.
const {chromium}=require('playwright'),fs=require('fs');const S=__dirname+'/.cache/assets/minecraft/';
const V={vue:[[20,146,104],[0,103,-6],50],arrivee:[[.5,102.6,12.5],[.5,105,-10],75],dessus:[[0,240,1],[0,100,0],42],derriere:[[60,128,-70],[0,102,0],50],pav:[[-6,104,-6],[-22,104,-16],70],ouest:[[-38,106,4],[-59,106,0],65],est:[[42,107,5],[60,105,0],65],place:[[9,116,30],[0,104,-12],65],pavi:[[13,102.6,12],[23,102.6,16],75],quetes:[[-9,107,6],[-22,107,15],70],forge:[[8,106,24],[22,106,14],65],arbre:[[16,112,-6],[1,113,-29],70],cascade:[[-36,96,66],[-12,96,36],60],dessous:[[-50,70,60],[0,92,0],55]};
(async()=>{const b=await chromium.launch({args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--disable-dev-shm-usage','--js-flags=--max-old-space-size=8000']});const p=await b.newPage({viewport:{width:1600,height:900}});p.on('console',m=>console.log(m.text().slice(0,200)));p.on('pageerror',e=>console.log('ERR',e.message));
await p.setContent('<style>body{margin:0;background:linear-gradient(#8fb7e8,#f6c3d5 60%,#ffe3cf)}</style><canvas width=1600 height=900></canvas>');await p.addScriptTag({path:__dirname+'/.cache/b.js'});
const D=JSON.parse(fs.readFileSync(__dirname+'/../spawn.json'));const tr=/glass|leaves|water|petals|tulip|short_grass|allium|valley|daisy|azalea|slab|stairs|fence|lantern$|chain|rod|cluster|pad|chest|lectern|anvil|grindstone|composter|light|pane|vine|roots|carpet|_wall|campfire|potted|fern|bluet|cornflower/;
const O=new Set(D.blocks.filter(b=>{const n=b[3].split('[')[0];return n=='sea_lantern'||n=='glowstone'||!tr.test(n)}).map(b=>b[0]+','+b[1]+','+b[2]));
D.occ=D.blocks.filter(b=>!/short_|petals|glass|lantern|light|chain|vine|roots|tulip|allium|valley|daisy|carpet|fern|tall_|water|potted|campfire|bluet|cornflower|pad|slab|stairs|fence|trapdoor/.test(b[3])).map(b=>b.slice(0,3));D.blocks=D.blocks.filter(([x,y,z])=>![[1,0,0],[-1,0,0],[0,1,0],[0,-1,0],[0,0,1],[0,0,-1]].every(([a,b,c])=>O.has((x+a)+','+(y+b)+','+(z+c))));console.log('visibles',D.blocks.length);
const A={defs:{},models:{},tex:{}};
for(const f of new Set(D.blocks.map(b=>b[3].split('[')[0]))){const q=S+'blockstates/'+f+'.json';if(fs.existsSync(q))A.defs[f]=JSON.parse(fs.readFileSync(q));else console.log('BLOC INCONNU',f)}
for(const f of fs.readdirSync(S+'models/block'))if(f.endsWith('.json'))A.models[f.slice(0,-5)]=JSON.parse(fs.readFileSync(S+'models/block/'+f));
for(const f of fs.readdirSync(S+'textures/block'))if(f.endsWith('.png'))A.tex[f.slice(0,-4)]=fs.readFileSync(S+'textures/block/'+f,'base64');
await p.evaluate(([D,A])=>go(D,A),[D,A]);
for(const n of (process.argv[2]?process.argv[2].split(','):Object.keys(V))){await p.evaluate(v=>shot(...v),V[n]);await p.screenshot({path:__dirname+'/.cache/'+n+'.png'});}
await b.close()})();
