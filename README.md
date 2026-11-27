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

Если плагин пишет, что не может найти db/changelog/master.xml, сначала скопируйте ресурсы в target/classes:

```powershell
mvn -pl kitchen-service process-resources liquibase:update
```

### 3.2. Официанты (при старте сервиса)

Миграции `waiter-service` накатываются автоматически при запуске приложения:

```powershell
docker compose up -d --build waiter-service
docker compose logs waiter-service
```

## 4. Генерация данных

### 4.1. БД waiter

```powershell
$env:DB_USER = "waiter_user"
$env:DB_PASSWORD = <пароль из .env>

mvn -pl data-generator compile exec:java "-Dexec.args=waiter_account 1000000"
mvn -pl data-generator compile exec:java "-Dexec.args=menu 1000"
mvn -pl data-generator compile exec:java "-Dexec.args=waiter_order 1000000"
mvn -pl data-generator compile exec:java "-Dexec.args=order_positions 3000000"
```

### 4.2. БД kitchen

```powershell
$env:DB_USER = "kitchen_user"
$env:DB_PASSWORD = <пароль из .env>

mvn -pl data-generator compile exec:java "-Dexec.args=dish 1000"
mvn -pl data-generator compile exec:java "-Dexec.args=kitchen_order 1000000"
mvn -pl data-generator compile exec:java "-Dexec.args=order_to_dish 3000000"
```

### 4.3. Проверка данных

```powershell
docker compose exec waiter-db psql -U waiter_user -d waiter_db -c "select count(*) from waiter.waiter_account"
docker compose exec kitchen-db psql -U kitchen_user -d kitchen_db -c "select count(*) from order_to_dish"
```

### 4.4 Удаление данных

БД waiter:
```powershell
docker compose exec waiter-db psql -U waiter_user -d waiter_db -c "TRUNCATE waiter_account, menu, waiter_order, order_positions RESTART IDENTITY"
```

БД kitchen:
```powershell
docker compose exec kitchen-db psql -U kitchen_user -d kitchen_db -c "TRUNCATE kitchen_order, dish, order_to_dish RESTART IDENTITY"
```

## 5. Запуск всего приложения

```powershell
docker compose up -d --build
docker compose ps
```

## 6. Остановка

```powershell
docker compose down
```



