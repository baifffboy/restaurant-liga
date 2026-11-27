-- создание индекса заказа еды по id еды
CREATE INDEX CONCURRENTLY idx_order_to_dish_dish_id
    ON order_to_dish (dish_id);
