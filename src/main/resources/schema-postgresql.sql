CREATE TABLE IF NOT EXISTS card (
    card_id       VARCHAR(255) PRIMARY KEY,
    first_name    VARCHAR(255),
    last_name     VARCHAR(255),
    balance       DOUBLE PRECISION,
    interest_rate DOUBLE PRECISION
);
