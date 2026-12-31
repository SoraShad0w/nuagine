import {SpecialRenderers,BlockDefinition,BlockModel,TextureAtlas,Identifier,BlockState} from 'deepslate';
import {mat4} from 'gl-matrix';
window.go=async(D,A,views)=>{
 const defs={},models={},blobs={};
 for(const k in A.defs)defs['minecraft:'+k]=BlockDefinition.fromJson(A.defs[k]);
 for(const k in A.models)models['minecraft:block/'+k]=BlockModel.fromJson(A.models[k]);
 const mg={getBlockModel:id=>models[id.toString()]??null}; for(const k in models)models[k].flatten(mg);
 for(const k in A.tex)blobs['minecraft:block/'+k]=await (await fetch('data:image/png;base64,'+A.tex[k])).blob();
 const atlas=await TextureAtlas.fromBlobs(blobs);
 const tr=/glass|short_|leaves|water|petals|tulip|grass$|allium|valley|daisy|azalea|slab|stairs|fence|lantern|chain|rod|cluster|pad|chest|lectern|anvil|grindstone|composter|pane|vine|roots|carpet|_wall|campfire|potted|fern|bluet|cornflower/;
 const res={getBlockDefinition:id=>defs[id.toString()]??null,...mg,getTextureUV:id=>atlas.getTextureUV(id),getTextureAtlas:()=>atlas.getTextureAtlas(),
  getBlockFlags:id=>{const n=id.path;return n=='grass_block'||n=='sea_lantern'?{opaque:true}:{opaque:!tr.test(n),semi_transparent:/glass|water/.test(n),self_culling:/glass|water/.test(n)}},getBlockProperties:()=>null,getDefaultBlockProperties:()=>null};

 const M=new Map();for(const b of D.blocks)M.set(b[0]+','+b[1]+','+b[2],b[3]);
 const dirs={up:[0,1,0],down:[0,-1,0],west:[-1,0,0],east:[1,0,0],north:[0,0,-1],south:[0,0,1]},parsed={},cache={},err={};
 const P=b=>parsed[b]??=(()=>{const m=b.match(/^([^[]+)(?:\[(.*)\])?/);const props=m[2]?Object.fromEntries(m[2].split(',').map(t=>t.split('='))):{};const id=Identifier.create(m[1]);return{id,props,f:res.getBlockFlags(id),state:new BlockState(id,props)}})();
 const [SX,SY,SZ]=D.size,oc=new Uint8Array(SX*SY*SZ),at3=(x,y,z)=>{x-=D.min[0];y-=D.min[1];z-=D.min[2];return x<0||y<0||z<0||x>=SX||y>=SY||z>=SZ?0:oc[(y*SZ+z)*SX+x]};
 for(const [x,y,z] of D.occ)oc[((y-D.min[1])*SZ+z-D.min[2])*SX+x-D.min[0]]=1;
 const sun=[.42,.8,.43];const ombre=(x,y,z)=>{for(let i=1;i<90;i++){if(at3(Math.floor(x+sun[0]*i*.6),Math.floor(y+sun[1]*i*.6),Math.floor(z+sun[2]*i*.6)))return 1}return 0};
 const eclaire=(o)=>{for(let i=0;i<o.length;i+=48){const A=[0,8,16,32].map(k=>[o[i+k],o[i+k+1],o[i+k+2]]);const e=[0,1,2].map(k=>A[1][k]-A[0][k]),f=[0,1,2].map(k=>A[2][k]-A[0][k]);let n=[e[1]*f[2]-e[2]*f[1],e[2]*f[0]-e[0]*f[2],e[0]*f[1]-e[1]*f[0]];const L=Math.hypot(...n)||1;n=n.map(v=>v/L);
  const c=[0,1,2].map(k=>(A[0][k]+A[2][k])/2+n[k]*.06);const nl=n[0]*sun[0]+n[1]*sun[1]+n[2]*sun[2];const sh=nl<=0.02||ombre(...c)?0:1;
  for(let j=i;j<i+48;j+=8){let k=0;for(const a of[-.3,.3])for(const b of[-.3,.3]){const ax=Math.abs(n[0])>.7?0:Math.abs(n[1])>.7?1:2;const p=[o[j],o[j+1],o[j+2]];p[ax]+=n[ax]*.3;p[(ax+1)%3]+=a;p[(ax+2)%3]+=b;k+=at3(...p.map(Math.floor))}
   const g=(1-.17*Math.min(k,3))*(sh?1.12:.74);o[j+5]*=g*(sh?1.03:.95);o[j+6]*=g;o[j+7]*=g*(sh?.95:1.08)}}};
 const buf=[[],[]];let cnt=[0,0];
 for(const [x,y,z,b] of D.blocks){if(b.startsWith('light['))continue;const p=P(b),cull={};let key=b;
  for(const d in dirs){const e=dirs[d],n=M.get((x+e[0])+','+(y+e[1])+','+(z+e[2]));let c=false;if(n){const q=P(n);c=!!q.f.opaque||(q.id.path==p.id.path&&q.f.self_culling)}cull[d]=c;key+=c?1:0}
  let t=cache[key];if(!t){const qs=[];try{qs.push(...(defs[p.id.toString()]?.getMesh(p.id,p.props,res,res,cull).quads??[]))}catch(e){err[b]=e.message}
   if(p.id.path=='water')try{qs.push(...SpecialRenderers.getBlockMesh(p.state,undefined,res,cull,false).quads)}catch(e){err[b]=e.message}
   const a=[];for(const q of qs){const n=q.normal();const l=n.y>.5?1:n.y<-.5?.55:Math.abs(n.x)>.5?.72:.85;const vs=q.vertices();for(const i of [0,1,2,0,2,3]){const v=vs[i];a.push(v.pos.x,v.pos.y,v.pos.z,v.texture[0],v.texture[1],v.color[0]*l,v.color[1]*l,v.color[2]*l)}}t=cache[key]=new Float32Array(a)}
  if(!t.length)continue;const o=new Float32Array(t);for(let i=0;i<o.length;i+=8){o[i]+=x;o[i+1]+=y;o[i+2]+=z}if(!/lantern|light|rod|water/.test(p.id.path))eclaire(o);
  const k=p.f.semi_transparent?1:0;buf[k].push(o);cnt[k]+=o.length}
 console.log('sommets',cnt[0]/8,cnt[1]/8,JSON.stringify(err).slice(0,180));
 const c=document.querySelector('canvas'),gl=c.getContext('webgl',{preserveDrawingBuffer:true,antialias:true,premultipliedAlpha:false});
 const sh=(t,s)=>{const o=gl.createShader(t);gl.shaderSource(o,s);gl.compileShader(o);return o};const pr=gl.createProgram();
 gl.attachShader(pr,sh(gl.VERTEX_SHADER,'attribute vec3 p;attribute vec2 u;attribute vec3 k;uniform mat4 m;varying vec2 U;varying vec3 K;void main(){U=u;K=k;gl_Position=m*vec4(p,1.);}'));
 gl.attachShader(pr,sh(gl.FRAGMENT_SHADER,'precision highp float;varying vec2 U;varying vec3 K;uniform sampler2D t;void main(){vec4 c=texture2D(t,U);if(c.a<.05)discard;gl_FragColor=vec4(c.rgb*K*vec3(1.05,1.,.98),c.a);}'));
 gl.linkProgram(pr);gl.useProgram(pr);
 gl.bindTexture(gl.TEXTURE_2D,gl.createTexture());gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,gl.RGBA,gl.UNSIGNED_BYTE,atlas.getTextureAtlas());for(const q of [gl.TEXTURE_MIN_FILTER,gl.TEXTURE_MAG_FILTER])gl.texParameteri(gl.TEXTURE_2D,q,gl.NEAREST);
 const G=buf.map((l,k)=>{const f=new Float32Array(cnt[k]);let o=0;for(const a of l){f.set(a,o);o+=a.length}const g=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,g);gl.bufferData(gl.ARRAY_BUFFER,f,gl.STATIC_DRAW);return g});
 const at=['p','u','k'].map(n=>gl.getAttribLocation(pr,n)),um=gl.getUniformLocation(pr,'m');
 window.shot=(e,t,f)=>{const v=mat4.create(),p=mat4.create();mat4.lookAt(v,e,t,[0,1,0]);mat4.perspective(p,f*Math.PI/180,c.width/c.height,.1,900);mat4.mul(p,p,v);gl.uniformMatrix4fv(um,false,p);
  gl.viewport(0,0,c.width,c.height);gl.clearColor(0,0,0,0);gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);gl.enable(gl.DEPTH_TEST);
  G.forEach((g,k)=>{if(k){gl.enable(gl.BLEND);gl.blendFuncSeparate(gl.SRC_ALPHA,gl.ONE_MINUS_SRC_ALPHA,gl.ONE,gl.ONE_MINUS_SRC_ALPHA);gl.depthMask(false)}else{gl.disable(gl.BLEND);gl.depthMask(true)}
   gl.bindBuffer(gl.ARRAY_BUFFER,g);[[3,0],[2,12],[3,20]].forEach(([n,o],i)=>{gl.enableVertexAttribArray(at[i]);gl.vertexAttribPointer(at[i],n,gl.FLOAT,false,32,o)});gl.drawArrays(gl.TRIANGLES,0,cnt[k]/8)});gl.depthMask(true)};
};
