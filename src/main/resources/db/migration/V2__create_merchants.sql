CREATE TABLE merchants (
                           id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           name         VARCHAR(100) NOT NULL,
                           email        VARCHAR(150) NOT NULL UNIQUE,
                           api_key_hash VARCHAR(64)  NOT NULL UNIQUE,
                           account_id   BIGINT       NOT NULL REFERENCES accounts(id),
                           created_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);