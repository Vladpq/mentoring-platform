ALTER TABLE reviews
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';

CREATE TABLE outbox_events
(
    id           BIGSERIAL PRIMARY KEY,
    topic        VARCHAR(100) NOT NULL,
    event_key    VARCHAR(100) NOT NULL,
    payload      TEXT         NOT NULL,
    published_at TIMESTAMP
);