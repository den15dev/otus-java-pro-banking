ALTER TABLE transactions
    ADD COLUMN sender_first_name VARCHAR(100) NULL,
    ADD COLUMN sender_middle_name VARCHAR(100) NULL,
    ADD COLUMN sender_last_name VARCHAR(100) NULL;