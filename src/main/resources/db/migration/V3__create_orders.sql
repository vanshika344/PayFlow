CREATE TABLE orders (
                        id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        merchant_id BIGINT       NOT NULL REFERENCES merchants(id),
                        amount      BIGINT       NOT NULL CHECK (amount > 0),  -- paise
                        currency    VARCHAR(3)   NOT NULL DEFAULT 'INR',
                        receipt     VARCHAR(100) NOT NULL,
                        status      VARCHAR(20)  NOT NULL CHECK (status IN ('CREATED','PAID','FAILED')),
                        created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                        UNIQUE (merchant_id, receipt)
);