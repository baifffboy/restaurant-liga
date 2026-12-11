INSERT INTO waiter_account (waiter_id, name, employment_date)
VALUES (1, 'Иванов Иван', NOW())
ON CONFLICT (waiter_id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('waiter_account', 'waiter_id'),
              (SELECT MAX(waiter_id) FROM waiter_account));

INSERT INTO menu (dish_name, dish_cost) VALUES
    ('Пицца Маргарита', 450.00),
    ('Борщ', 320.00),
    ('Паста Карбонара', 520.00);