// Donne à chaque robot sa propre connexion (127.0.0.x), sans toucher au banc : adresses({ Robot: '127.0.0.2' }).
const mineflayer = require('mineflayer'), net = require('net'), table = new Map(), origine = mineflayer.createBot;
mineflayer.createBot = o => { const ici = table.get(o.username); return origine(!ici ? o : { ...o, connect: c => c.setSocket(net.connect({ host: '127.0.0.1', port: o.port, localAddress: ici })) }); };
module.exports = t => { for (const [nom, ip] of Object.entries(t)) table.set(nom, ip); };
