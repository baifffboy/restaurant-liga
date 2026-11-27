-- создание индекса аккаунта оффицианта по его имени
CREATE INDEX CONCURRENTLY idx_waiter_account_name
    ON waiter_account (name);