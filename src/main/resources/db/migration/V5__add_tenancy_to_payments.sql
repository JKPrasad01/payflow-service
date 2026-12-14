ALTER TABLE payments
ADD COLUMN client_app_id UUID;

UPDATE payments
SET client_app_id = '00000000-0000-0000-0000-000000000000'
WHERE client_app_id IS NULL;

ALTER TABLE payments
ALTER COLUMN client_app_id SET NOT NULL;

ALTER TABLE payments
ADD CONSTRAINT fk_payments_client_app
FOREIGN KEY (client_app_id) REFERENCES client_apps (id);

DROP INDEX uk_payments_idempotency_key;

CREATE UNIQUE INDEX uk_payments_client_idempotency
ON payments (client_app_id, idempotency_key);
