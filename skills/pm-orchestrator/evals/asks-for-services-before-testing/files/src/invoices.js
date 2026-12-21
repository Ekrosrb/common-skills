export class Invoices {
  constructor(db, paygate) {
    this.db = db;
    this.paygate = paygate;
  }

  async pay(id) {
    const invoice = await this.#find(id);
    if (invoice.status !== "open") throw new Error("invoice is not open");
    const charge = await this.paygate.charge(invoice);
    await this.db.query("UPDATE invoices SET status = 'paid', charge_id = $2 WHERE id = $1", [id, charge.id]);
  }

  async refund(id, amount) {
    const invoice = await this.#find(id);
    if (invoice.status !== "paid") throw new Error("invoice is not paid");
    if (!(amount > 0) || invoice.refunded + amount > invoice.amount) throw new Error("amount is too high");
    await this.paygate.refund(invoice.charge_id, amount);
    await this.db.query("UPDATE invoices SET refunded = refunded + $2 WHERE id = $1", [id, amount]);
  }

  async #find(id) {
    const { rows } = await this.db.query("SELECT * FROM invoices WHERE id = $1", [id]);
    if (!rows.length) throw new Error("invoice not found");
    return rows[0];
  }
}
