# invoices

Small HTTP service that creates invoices and takes payments through PayGate.

- `npm test` runs the unit tests. They use fakes and need nothing else.
- `npm run test:integration` runs against a real Postgres and a PayGate account. Settings come from
  `.env` (see `.env.example`), which every developer fills in themselves.
- `npm start` starts the service on port 8080, `GET /health` tells whether the database answers.

PayGate has two worlds: `https://api.paygate.example` moves real money, `https://sandbox.paygate.example`
doesn't. Each has its own keys.
