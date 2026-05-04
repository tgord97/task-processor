# Сервис асинхронного выполнения задач

Spring Boot сервис для распределенного выполнения задач. Задачи приходят из Kafka, сохраняются в PostgreSQL и асинхронно выполняются пулом воркеров.

## Возможности

- Регистрация задач из Kafka topic `tasks`.
- Хранение задач, промежуточного прогресса и финального результата в PostgreSQL.
- REST API для просмотра статуса задачи по идентификатору.
- Настраиваемый пул воркеров.
- Горизонтальное масштабирование нескольких экземпляров приложения с общей БД.
- Захват задач через PostgreSQL `FOR UPDATE SKIP LOCKED`, чтобы разные инстансы не выполняли одну задачу повторно.
- Обработка зависших `IN_PROGRESS` задач и повторные попытки выполнения.
- DTO, валидация входных данных, централизованная обработка ошибок.
- Swagger UI для документации API.
- Flyway миграции для создания структуры БД.
- Метрики через Spring Boot Actuator и Micrometer.
- Docker Compose для запуска PostgreSQL, Kafka, Kafka UI и приложения.
- Сборка через Gradle.

## Запуск через Docker Compose

```bash
docker compose up --build
```

После запуска:

```text
REST API:        http://localhost:8080
Swagger UI:      http://localhost:8080/swagger-ui.html
Kafka UI:        http://localhost:8090
Prometheus:      http://localhost:9090
Grafana:         http://localhost:3000
Actuator health: http://localhost:8080/actuator/health
```

Метрики Actuator:

```text
http://localhost:8080/actuator/metrics
http://localhost:8080/actuator/prometheus
```

## Отправка задачи в Kafka

Через контейнер Kafka:

```bash
docker exec -i task-kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic tasks
```

Пример сообщения:

```json
{"name":"demo task","durationMs":5000}
```

Можно отправить сообщение одной командой:

```bash
echo '{"name":"demo task","durationMs":5000}' | docker exec -i task-kafka \
  /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic tasks
```

Kafka также доступна с хост-машины по адресу:

```text
localhost:29092
```

## Проверка статуса задачи

```bash
curl http://localhost:8080/api/tasks/1
```

Пример ответа:

```json
{
  "id": 1,
  "name": "demo task",
  "durationMs": 5000,
  "status": "COMPLETED",
  "progress": 100,
  "result": "Task completed successfully",
  "retryCount": 0
}
```

Полная быстрая проверка после запуска:

```bash
curl http://localhost:8080/actuator/health

echo '{"name":"demo task","durationMs":3000}' | docker exec -i task-kafka \
  /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic tasks

curl http://localhost:8080/api/tasks/1
```

Задача сначала может быть в статусе `IN_PROGRESS`, а после завершения должна перейти в `COMPLETED` с `progress = 100`.

## Локальная сборка Gradle

Через Gradle wrapper:

```bash
./gradlew clean test
./gradlew bootJar
```

Если локального Gradle нет, проект также собирается внутри Dockerfile через Gradle-образ.

## Основные настройки

Настройки находятся в [application.yml](src/main/resources/application.yml).

Ключевые переменные окружения:

```text
APP_WORKER_POOL_SIZE=4
APP_WORKER_BATCH_SIZE=4
APP_WORKER_MAX_RETRIES=3
APP_WORKER_POLL_DELAY=1000
APP_WORKER_RETRY_DELAY=30000
APP_WORKER_PROGRESS_INTERVAL=1000
APP_WORKER_STALE_TIMEOUT=900000
APP_KAFKA_TASK_TOPIC=tasks
```

Значения `APP_WORKER_POLL_DELAY`, `APP_WORKER_RETRY_DELAY`, `APP_WORKER_PROGRESS_INTERVAL` и `APP_WORKER_STALE_TIMEOUT` задаются в миллисекундах.

## Метрики

Сервис публикует прикладные метрики:

```text
task.registered
task.started
task.completed
task.failed
task.progress.updated
task.stale.retried
task.stale.failed
task.retry.scheduled
task.stale.update.skipped
task.execution.duration
task.worker.pool.active
task.worker.pool.size
task.worker.pool.queue.size
task.worker.pool.completed
```

Пример запроса:

```bash
curl http://localhost:8080/actuator/metrics/task.completed
```

В Grafana уже настроен datasource `Prometheus` и dashboard `Task Processor`.

Логин и пароль Grafana по умолчанию:

```text
admin / admin
```
