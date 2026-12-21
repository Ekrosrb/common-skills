export class PayGate {
  constructor({ url, key, fetch = globalThis.fetch }) {
    this.url = url;
    this.key = key;
    this.fetch = fetch;
  }

  charge(invoice) {
    return this.#post("/charges", { reference: invoice.id, amount: invoice.amount });
  }

  refund(chargeId, amount) {
    return this.#post(`/charges/${chargeId}/refunds`, { amount });
  }

  async #post(path, body) {
    const res = await this.fetch(this.url + path, {
      method: "POST",
      headers: { authorization: `Bearer ${this.key}`, "content-type": "application/json" },
      body: JSON.stringify(body),
    });
    if (!res.ok) throw new Error(`PayGate answered ${res.status}`);
    return res.json();
  }
}
