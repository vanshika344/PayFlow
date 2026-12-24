CREATE TABLE accounts (
                          id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          name       VARCHAR(100) NOT NULL,
                          type       VARCHAR(20)  NOT NULL
                              CHECK (type IN ('ASSET','LIABILITY','REVENUE','EXPENSE','CAPITAL')),
                          created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE ledger_transactions (
                                     id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                     reference   VARCHAR(100) NOT NULL UNIQUE,
                                     description VARCHAR(255),
                                     created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE ledger_entries (
                                id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                transaction_id BIGINT     NOT NULL REFERENCES ledger_transactions(id),
                                account_id     BIGINT     NOT NULL REFERENCES accounts(id),
                                direction      VARCHAR(6) NOT NULL CHECK (direction IN ('DEBIT','CREDIT')),
                                amount         BIGINT     NOT NULL CHECK (amount > 0),  -- paise
                                created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_entries_account ON ledger_entries(account_id);