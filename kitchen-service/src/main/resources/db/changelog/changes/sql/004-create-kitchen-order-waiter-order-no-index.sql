-- создание индекса заказа кухни по номер узаказа оффицианта
CREATE INDEX CONCURRENTLY idx_kitchen_order_waiter_order_no
    ON kitchen_order (waiter_order_no);
