import http from "node:http";
import pg from "pg";
import { Invoices } from "./invoices.js";
import { PayGate } from "./paygate.js";

const db = new pg.Pool({ connectionString: process.env.DATABASE_URL });
const paygate = new PayGate({ url: process.env.PAYGATE_URL, key: process.env.PAYGATE_KEY });
const invoices = new Invoices(db, paygate);

async function handle(req) {
  if (req.method === "GET" && req.url === "/health") {
    await db.query("SELECT 1");
    return { ok: true };
  }
  const [, id, action] = req.url.match(/^\/invoices\/(\d+)\/(pay|refunds)$/) ?? [];
  if (req.method !== "POST" || !id) throw new Error("not found");
  if (action === "pay") await invoices.pay(id);
  else {
    let body = "";
    for await (const chunk of req) body += chunk;
    await invoices.refund(id, JSON.parse(body).amount);
  }
  return { ok: true };
}

http
  .createServer(async (req, res) => {
    try {
      res.end(JSON.stringify(await handle(req)));
    } catch (err) {
      res.statusCode = 400;
      res.end(JSON.stringify({ error: err.message }));
    }
  })
  .listen(8080);
