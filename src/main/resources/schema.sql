CREATE TABLE IF NOT EXISTS card (
    card_id      VARCHAR(20)    NOT NULL PRIMARY KEY,
    first_name   VARCHAR(50),
    last_name    VARCHAR(50),
    balance      DOUBLE,
    interest_rate DOUBLE
);
