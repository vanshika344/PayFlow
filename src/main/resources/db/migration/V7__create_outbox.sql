CREATE TABLE outbox_events (
                               id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               merchant_id     BIGINT       NOT NULL REFERENCES merchants(id),
                               event_type      VARCHAR(50)  NOT NULL,
                               payload         VARCHAR(500) NOT NULL,
                               status          VARCHAR(20)  NOT NULL CHECK (status IN ('PENDING','SENT','FAILED')),
                               attempts        INT          NOT NULL DEFAULT 0,
                               next_attempt_at TIMESTAMPTZ  NOT NULL,
                               created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);