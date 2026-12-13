ALTER TABLE transactions
    ADD COLUMN decline_reason VARCHAR(50),
    DROP COLUMN completed_at;