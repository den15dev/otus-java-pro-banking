ALTER TABLE accounts
    ADD CONSTRAINT uniq__accounts__customer_id_currency
        UNIQUE (customer_id, currency);