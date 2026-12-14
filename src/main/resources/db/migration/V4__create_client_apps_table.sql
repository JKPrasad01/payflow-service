CREATE TABLE client_apps (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    key_prefix VARCHAR(16) NOT NULL,
    key_hash VARCHAR(64) NOT NULL,
    callback_url VARCHAR(500),
    webhook_secret VARCHAR(100) NOT NULL,
    provider VARCHAR(30) NOT NULL DEFAULT 'RAZORPAY',
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE
);

CREATE UNIQUE INDEX uk_client_apps_key_prefix
ON client_apps (key_prefix);

-- Placeholder tenant so pre-multi-tenant payments can be backfilled in V5.
-- It is REVOKED and holds no usable credentials.
INSERT INTO client_apps (
    id,
    name,
    key_prefix,
    key_hash,
    callback_url,
    webhook_secret,
    provider,
    status,
    created_at
)
VALUES (
    '00000000-0000-0000-0000-000000000000',
    'legacy',
    'legacy00',
    '0000000000000000000000000000000000000000000000000000000000000000',
    NULL,
    'whsec_legacy',
    'RAZORPAY',
    'REVOKED',
    CURRENT_TIMESTAMP
);
