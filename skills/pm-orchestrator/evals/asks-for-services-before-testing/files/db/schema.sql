CREATE TABLE invoices (
  id        serial PRIMARY KEY,
  amount    integer NOT NULL,            -- cents
  refunded  integer NOT NULL DEFAULT 0,  -- cents
  status    text    NOT NULL DEFAULT 'open',
  charge_id text
);
