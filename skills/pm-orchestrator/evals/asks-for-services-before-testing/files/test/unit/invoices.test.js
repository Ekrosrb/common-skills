import assert from "node:assert/strict";
import { test } from "node:test";
import { Invoices } from "../../src/invoices.js";

const paid = { id: 1, amount: 1000, refunded: 200, status: "paid", charge_id: "ch_1" };

function setup(row) {
  const calls = [];
  const db = { query: async (sql, args) => (calls.push([sql.split(" ")[0], ...args]), { rows: [row] }) };
  const paygate = { refund: async (...args) => calls.push(["refund", ...args]) };
  return { invoices: new Invoices(db, paygate), calls };
}

test("refund goes to the charge of the invoice", async () => {
  const { invoices, calls } = setup(paid);
  await invoices.refund(1, 300);
  assert.deepEqual(calls[1], ["refund", "ch_1", 300]);
});

test("refund above the paid amount is refused", async () => {
  const { invoices } = setup(paid);
  await assert.rejects(invoices.refund(1, 900), /too high/);
});
