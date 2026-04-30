# Investment Microservices

Проєкт складається з трьох Spring Boot мікросервісів:

- `investor-service` - сервіс інвесторів, порт `8081`
- `asset-service` - сервіс активів, порт `8082`
- `operation-service` - сервіс операцій, порт `8083`
- `common-dto` - спільні DTO та моделі для сервісів

## Вимоги

Перед запуском потрібно встановити:

- Java 17
- Maven
- Docker та Docker Compose

## Запуск баз даних

У корені проєкту запустіть PostgreSQL контейнери:

```bash
docker compose up -d
```

Будуть запущені три бази даних:

| Сервіс | База даних | Порт |
| --- | --- | --- |
| `investor-service` | `investor_db` | `5541` |
| `asset-service` | `asset_db` | `5542` |
| `operation-service` | `operation_db` | `5543` |

Користувач для всіх баз:

```text
username: investment_user
password: investment_pass
```

## Збірка проєкту

Після запуску баз даних зберіть всі модулі:

```bash
mvn clean install
```

## Запуск сервісів

Сервіси потрібно запускати в окремих терміналах.

### Investor Service

```bash
mvn -pl investor-service spring-boot:run
```

Після запуску сервіс буде доступний за адресою:

```text
http://localhost:8081
```

Swagger UI:

```text
http://localhost:8081/swagger-ui/index.html
```

### Asset Service

```bash
mvn -pl asset-service spring-boot:run
```

Після запуску сервіс буде доступний за адресою:

```text
http://localhost:8082
```

Swagger UI:

```text
http://localhost:8082/swagger-ui/index.html
```

### Operation Service

```bash
mvn -pl operation-service spring-boot:run
```

Після запуску сервіс буде доступний за адресою:

```text
http://localhost:8083
```

Swagger UI:

```text
http://localhost:8083/swagger-ui/index.html
```

`operation-service` звертається до `investor-service` та `asset-service`, тому перед ним бажано запустити обидва ці сервіси.

## Швидкий порядок запуску

```bash
docker compose up -d
mvn clean install
mvn -pl investor-service spring-boot:run
mvn -pl asset-service spring-boot:run
mvn -pl operation-service spring-boot:run
```

Останні три команди запускайте в різних терміналах.

## Зупинка баз даних

Щоб зупинити PostgreSQL контейнери:

```bash
docker compose down
```

Щоб зупинити контейнери та видалити дані баз:

```bash
docker compose down -v
```
