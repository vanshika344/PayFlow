CREATE TABLE payments (
                          id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          order_id   BIGINT      NOT NULL REFERENCES orders(id),
                          status     VARCHAR(20) NOT NULL CHECK (status IN ('SUCCESS','FAILED')),
                          created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
-- only one successful payment per order
CREATE UNIQUE INDEX one_success_per_order ON payments(order_id) WHERE status = 'SUCCESS';

INSERT INTO accounts (name, type) VALUES ('PayFlow Gateway Cash', 'ASSET');