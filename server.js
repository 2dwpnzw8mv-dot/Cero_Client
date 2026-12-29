// RUBY badge presence server. Run: node server.js  (keeps data in memory only)
const http = require("node:http");
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/;
const online = new Map(); // uuid -> last ping time
http.createServer((req, res) => {
  if (req.method !== "POST" || req.url !== "/ping") return res.writeHead(404).end();
  let body = "";
  req.on("data", c => { body += c; if (body.length > 20000) req.destroy(); });
  req.on("end", () => {
    try {
      const { uuid, see } = JSON.parse(body);
      if (!UUID.test(uuid) || !Array.isArray(see)) throw new Error();
      const now = Date.now();
      if (online.size > 50000) online.clear();
      online.set(uuid, now);
      const users = see.slice(0, 400).filter(id => now - (online.get(id) || 0) < 90000);
      res.writeHead(200, { "content-type": "application/json" }).end(JSON.stringify({ users }));
    } catch { res.writeHead(400).end(); }
  });
}).listen(process.env.PORT || 8080);
