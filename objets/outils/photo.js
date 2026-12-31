const { chromium } = require('playwright'), fs = require('fs'), C = __dirname + '/.cache/';
(async () => { const { D, vues } = JSON.parse(fs.readFileSync(C + 'entree.json')), b = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] }), p = await b.newPage();
  p.on('pageerror', e => console.log('ERREUR', e.message)); p.on('console', m => m.type() == 'error' && console.log(m.text()));
  await p.setContent('<canvas></canvas>'); await p.evaluate(d => { window.D = d; }, D); await p.addScriptTag({ path: C + 'b.js' });
  for (const [nom, f, ...a] of vues) { const u = await p.evaluate(async ([f, a]) => { await window.scene[f](...a); return document.querySelector('canvas').toDataURL('image/png'); }, [f, a]); fs.writeFileSync(C + 'r/' + nom + '.png', Buffer.from(u.split(',')[1], 'base64')); }
  await b.close(); })().catch(e => { console.error(e.message); process.exit(1); });
