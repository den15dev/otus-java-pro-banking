ALTER TABLE transactions
    ADD COLUMN recipient_first_name VARCHAR(100) NULL,
    ADD COLUMN recipient_middle_name VARCHAR(100) NULL,
    ADD COLUMN recipient_last_name VARCHAR(100) NULL;