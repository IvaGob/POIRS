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

## Запуск через Docker Compose

У корені проєкту можна запустити всю систему однією командою:

```bash
docker compose up --build
```

Будуть запущені:

- три PostgreSQL контейнери;
- Redis для кешування `asset-service`;
- `investor-service`;
- `asset-service`;
- `operation-service`.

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

Порти сервісів:

| Сервіс | URL |
| --- | --- |
| `investor-service` | `http://localhost:8081` |
| `asset-service` | `http://localhost:8082` |
| `operation-service` | `http://localhost:8083` |
| Redis | `localhost:6379` |

Перевірка доступності `asset-service`:

```bash
curl http://localhost:8082/api/assets/health
```

## Збірка проєкту

Для локальної збірки без Docker:

```bash
mvn clean install
```

## Локальний запуск сервісів через Maven

Якщо сервіси запускаються через Maven, спочатку потрібно підняти інфраструктуру:

```bash
docker compose up -d investor-postgres asset-postgres operation-postgres redis
```

Після цього сервіси потрібно запускати в окремих терміналах.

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
docker compose up -d investor-postgres asset-postgres operation-postgres redis
mvn clean install
mvn -pl investor-service spring-boot:run
mvn -pl asset-service spring-boot:run
mvn -pl operation-service spring-boot:run
```

Останні три команди запускайте в різних терміналах.

## Тестування Redis кешу

Кешування налаштоване в `asset-service` для методу отримання активу за ID:

```text
GET http://localhost:8082/api/assets/1
```

### 1. Очистити кеш перед першим заміром

```bash
docker exec redis redis-cli FLUSHALL
```

### 2. Заміряти час відповіді без кешу

У PowerShell використовуйте `curl.exe`, бо `curl` може бути alias для `Invoke-WebRequest`:

```powershell
curl.exe -w "`nTime: %{time_total}s`n" -o NUL -s http://localhost:8082/api/assets/1
```

Альтернативний PowerShell-варіант:

```powershell
(Measure-Command {
    Invoke-RestMethod http://localhost:8082/api/assets/1 | Out-Null
}).TotalMilliseconds
```

Перший запит після `FLUSHALL` виконується без кешу і звертається до PostgreSQL.

### 3. Заміряти час відповіді з кешем

Повторіть той самий запит кілька разів:

```powershell
(Measure-Command {
    Invoke-RestMethod http://localhost:8082/api/assets/1 | Out-Null
}).TotalMilliseconds
```

Другий і наступні запити мають брати дані з Redis, тому час відповіді зазвичай менший.

Перевірити, що ключ збережений у Redis:

```bash
docker exec redis redis-cli KEYS "*"
```

### 4. Перезапуск контейнерів

Перезапуск без видалення даних:

```bash
docker compose restart
```

Після перезапуску перевірте сервіси:

```bash
curl http://localhost:8082/api/assets/health
curl http://localhost:8082/api/assets/1
```

Повна зупинка і повторний запуск:

```bash
docker compose down
docker compose up --build
```

Повна зупинка з видаленням даних PostgreSQL volume:

```bash
docker compose down -v
docker compose up --build
```

## Зупинка контейнерів

Щоб зупинити контейнери:

```bash
docker compose down
```

Щоб зупинити контейнери та видалити дані баз:

```bash
docker compose down -v
```

## Lab 6: Kubernetes та Minikube

Kubernetes manifests розміщені в директорії `k8s/`.

Структура:

- `01-db-investors.yaml` - PostgreSQL для інвесторів, service `db-investors`.
- `02-db-assets.yaml` - PostgreSQL для активів, service `db-assets`.
- `03-db-operations.yaml` - PostgreSQL для операцій, service `db-operations`.
- `04-redis.yaml` - Redis, service `redis-service`.
- `05-investor-service.yaml` - `investor-service`.
- `06-asset-service.yaml` - `asset-service` з `replicas: 2`.
- `07-operation-service.yaml` - `operation-service` з `NodePort` `30083`.

### 1. Запуск Minikube

```powershell
minikube start
kubectl get nodes
```

### 2. Збірка Docker images для Minikube

У PowerShell перемкніть Docker CLI на Docker daemon Minikube:

```powershell
minikube docker-env | Invoke-Expression
```

Після цього зберіть images з кореня проєкту:

```powershell
docker build -t poirs-investor-service:latest -f investor-service/Dockerfile .
docker build -t poirs-asset-service:latest -f asset-service/Dockerfile .
docker build -t poirs-operation-service:latest -f operation-service/Dockerfile .
```

Ці image names використовуються в Kubernetes manifests.

### 3. Застосування всіх manifests

```powershell
kubectl apply -f k8s
```

Або з директорії `k8s/`:

```powershell
kubectl apply -f .
```

### 4. Перевірка стану Pod та Service

```powershell
kubectl get pods
kubectl get deployments
kubectl get services
```

Перегляд логів:

```powershell
kubectl logs deployment/investor-service
kubectl logs deployment/asset-service
kubectl logs deployment/operation-service
```

Якщо у deployment кілька pod, наприклад у `asset-service`, можна дивитися всі логи:

```powershell
kubectl logs -l app=asset-service
```

### 5. Доступ до operation-service з host machine

`operation-service` відкритий як `NodePort` на порту `30083`.

```powershell
minikube service operation-service
```

Або отримати URL без відкриття браузера:

```powershell
minikube service operation-service --url
```

Перевірка health endpoint:

```powershell
curl.exe "$(minikube service operation-service --url)/api/operations/health"
```

Також можна використовувати адресу Minikube напряму:

```powershell
minikube ip
curl.exe http://$(minikube ip):30083/api/operations/health
```

### 6. Scaling

Динамічно масштабувати `investor-service` до 3 replicas:

```powershell
kubectl scale deployment/investor-service --replicas=3
kubectl get pods -l app=investor-service
```

`asset-service` вже має `replicas: 2` у manifest, щоб перевірити load balancing та high availability:

```powershell
kubectl get pods -l app=asset-service
```

### 7. Rolling Update

Спочатку потрібно зібрати нову версію image, наприклад `v2`:

```powershell
docker build -t poirs-operation-service:v2 -f operation-service/Dockerfile .
```

Оновити image у deployment:

```powershell
kubectl set image deployment/operation-service operation-service=poirs-operation-service:v2
kubectl rollout status deployment/operation-service
```

Перевірити історію rollout:

```powershell
kubectl rollout history deployment/operation-service
```

Відкотити оновлення:

```powershell
kubectl rollout undo deployment/operation-service
```

У `07-operation-service.yaml` задана стратегія `RollingUpdate`:

```yaml
strategy:
  type: RollingUpdate
  rollingUpdate:
    maxUnavailable: 0
    maxSurge: 1
```

Це означає, що Kubernetes спочатку створює новий Pod з новою версією image, чекає його готовності, і лише після цього прибирає старий Pod.

### 8. Self-Healing

Видаліть один Pod вручну:

```powershell
$pod = kubectl get pod -l app=asset-service -o jsonpath="{.items[0].metadata.name}"
kubectl delete pod $pod
kubectl get pods -l app=asset-service -w
```

Deployment автоматично створить новий Pod, щоб повернути потрібну кількість replicas.

### 9. Очищення Kubernetes ресурсів

```powershell
kubectl delete -f k8s
```
