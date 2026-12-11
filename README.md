# restaurant

## Запуск баз данных

```powershell
docker compose up -d waiter-db kitchen-db
docker compose ps
```

## 3. Накатка миграций

### 3.1. Кухня (maven-плагин Liquibase)

```powershell
mvn -pl kitchen-service liquibase:update
```

### 3.2. Официанты (при старте сервиса)

Миграции `waiter-service` накатываются автоматически при запуске приложения:

```powershell
docker compose up -d --build waiter-service
docker compose logs waiter-service
```

## 3. БД

### 4.1. БД waiter

```powershell
docker compose -it psql waiter-db -U ${waiter_user} -d ${waiter_db}

select * from waiter_account;
select * from menu;

.\mvnw -pl kitchen-service process-resources liquibase:status
.\mvnw -pl kitchen-service process-resources liquibase:update
.\mvnw -pl kitchen-service process-resources liquibase:rollback "-Dliquibase.rollbackCount=1"
```

### 4.2. БД kitchen

```powershell
docker compose -it psql kitchen-db -U ${kitchen_user} -d ${kitchen_db}

select dish_id, short_name, balance from dish order by dish_id;

.\mvnw -pl kitchen-service process-resources liquibase:status
.\mvnw -pl kitchen-service process-resources liquibase:update
.\mvnw -pl kitchen-service process-resources liquibase:rollback "-Dliquibase.rollbackCount=1"
```

### 4.3 Удаление данных

БД waiter:
```powershell
docker compose exec waiter-db psql -U waiter_user -d waiter_db -c "TRUNCATE waiter_account, menu, waiter_order, order_positions RESTART IDENTITY"
```

БД kitchen:
```powershell
docker compose exec kitchen-db psql -U kitchen_user -d kitchen_db -c "TRUNCATE kitchen_order, dish, order_to_dish RESTART IDENTITY"
```

## 5. Остановка

```powershell
docker compose down
```

## 6. Ссылки на актуаторы, сваггеры

Swagger официанта	http://localhost:8081/swagger-ui/index.html	REST API waiter-service, схема DTO, ручной вызов
Swagger кухни	http://localhost:8082/swagger-ui/index.html	REST API kitchen-service
OpenAPI JSON	http://localhost:8081/v3/api-docs, http://localhost:8082/v3/api-docs	из чего строится Swagger
Kafka UI	http://localhost:8090	топики, XML-сообщения, consumer groups, lag
Actuator официанта	http://localhost:8081/actuator	health, info, liquibase, metrics, loggers, prometheus
Actuator кухни	http://localhost:8082/actuator	health, info, liquibase, metrics, loggers, prometheus

## 7. Сброс данных.

```powershell
docker compose down -v
Remove-Item -Recurse -Force C:\liga\volume\waiter, C:\liga\volume\kitchen
```

## 8. Тестирование User Story

Позитивный сценарий

| №   | Запрос                                                                              | Шаг юзер стори                                                                                                        | Что проверить после                                                                                                                |
| --- | ----------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| 1.1 | POST :8081/api/v1/orders/draft {"tableNumber":5,"waiterId":1} -> 201, status: NEW   | Официант 1: создаётся waiter_order со статусом «создан»                                                               | select * from waiter_order order by order_no desc;                                                                                 |
| 1.2 | POST :8081/api/v1/orders/{{orderId}}/positions {"menuItemId":1,"quantity":2} -> 200 | Официант 2: позиция из menu добавляется в order_positions, перед этим идёт синхронный запрос на кухню по dishName     | select * from order_positions where order_no = <id>;. В логах кухни виден вызов /api/v1/kitchen/orders/check                       |
| 1.3 | то же с {"menuItemId":3,"quantity":1}                                               | ещё одна позиция                                                                                                      |                                                                                                                                    |
| 1.4 | POST :8081/api/v1/orders/{{orderId}}/confirm -> 202, CONFIRMED                      | Официант 4: статус «подтверждён», заказ уходит на кухню через брокер                                                  | Kafka UI, Topics, kitchen.orders, Messages: XML по схеме kitchen-order.xsd, ключ сообщения равен номеру заказа                     |
| 1.5 | GET :8081/api/v1/orders/{{orderId}} -> CONFIRMED                                    |                                                                                                                       |                                                                                                                                    |
| —   | (кухня обработала сообщение)                                                        | Кухня 1: листенер Kafka создаёт kitchen_order со статусом CREATED и заполняет order_to_dish, блюда ищутся по dishName | select * from kitchen_order; select * from order_to_dish; select short_name, balance from dish; Остаток пиццы уменьшился с 10 до 8 |
| 1.6 | PATCH :8082/api/v1/kitchen/orders/{{orderId}}/start -> 200, IN_WORK                 | Кухня 2: заказ взят в работу                                                                                          | select status from kitchen_order where waiter_order_no = <id>;                                                                     |
| 1.7 | ещё раз /start -> 409                                                               | защита от неверного перехода статуса                                                                                  |                                                                                                                                    |
| 1.8 | PATCH :8082/api/v1/kitchen/orders/{{orderId}}/complete -> 200, DONE                 | Кухня 3: заказ выполнен, отправляется сообщение официанту                                                             | Kafka UI, waiter.orders.ready                                                                                                      |
| 1.9 | GET :8081/api/v1/orders/{{orderId}} -> ACCEPTED_FROM_KITCHEN                        | Официант (финал): статус «принят от кухни»                                                                            | select order_no, status from waiter_order;                                                                                         |

Негативный сценарий

| №   | Запрос                                                              | Результат                                                                                      |
| --- | ------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| 2.1 | POST /orders/draft                                                  | 201, сохраняется badOrderId                                                                    |
| 2.2 | POST /orders/{{badOrderId}}/positions {"menuItemId":2,"quantity":3} | 200. Синхронная проверка смотрит только, есть ли блюдо, количество на этом шаге не проверяется |
| 2.3 | POST /orders/{{badOrderId}}/confirm                                 | 202, CONFIRMED                                                                                 |
| 2.4 | GET /orders/{{badOrderId}}                                          | REJECTED_BY_KITCHEN                                                                            |
| 2.5 | POST /positions в отклонённый заказ                                 | 409 «нельзя добавлять позиции: статус REJECTED_BY_KITCHEN»                                     |

Ошибки

| №   | Запрос                                                              | Результат                                                                                      |
| --- | ------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------- |
| 2.1 | POST /orders/draft                                                  | 201, сохраняется badOrderId                                                                    |
| 2.2 | POST /orders/{{badOrderId}}/positions {"menuItemId":2,"quantity":3} | 200. Синхронная проверка смотрит только, есть ли блюдо, количество на этом шаге не проверяется |
| 2.3 | POST /orders/{{badOrderId}}/confirm                                 | 202, CONFIRMED                                                                                 |
| 2.4 | GET /orders/{{badOrderId}}                                          | REJECTED_BY_KITCHEN                                                                            |
| 2.5 | POST /positions в отклонённый заказ                                 | 409 «нельзя добавлять позиции: статус REJECTED_BY_KITCHEN»                                     |
