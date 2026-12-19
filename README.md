# Медиапортал

REST API для статей, видео и подкастов на Spring Boot и PostgreSQL. Эпизоды можно добавлять, редактировать и удалять в одном запросе на обновление подкаста.

## Как запустить

Для запуска нужен Docker с Compose. Команда выполняется из корня проекта.

```sh
docker compose up --build -d
```

Базовый адрес API — `http://localhost:8080`. Документация доступна в [Swagger UI](http://localhost:8080/swagger-ui/index.html) и в формате [OpenAPI JSON](http://localhost:8080/v3/api-docs).

Если порт 5432 уже занят локальным PostgreSQL, перед запуском скопируйте [.env.example](.env.example) в `.env` и укажите `DB_PORT=5433`. Порт приложения задаётся там же через `APP_PORT`.

Для остановки выполните `docker compose down`. Данные сохраняются в томе PostgreSQL.

## Как проверить

Импортируйте [коллекцию Postman](mediaportal.postman_collection.json) и выберите **Run collection**, чтобы выполнить все 15 запросов. Коллекция автоматически подставляет ID и удаляет созданные записи в конце каждого сценария. Если порт приложения изменился, обновите `baseUrl` в коллекции.

### Пример обновления эпизода

В Swagger UI создайте подкаст через `POST /api/podcasts`.

```json
{
  "title": "PostgreSQL на практике",
  "episodes": [
    {
      "episodeNumber": 7,
      "title": "Как работают индексы B-tree",
      "audioUrl": "https://example.org/postgresql/07-btree.mp3",
      "durationSeconds": 300
    }
  ]
}
```

Подставьте `id` подкаста из ответа в `PUT /api/podcasts/{id}`. Отправьте тот же JSON, изменив `durationSeconds` с 300 на 420. Запрос `GET /api/podcasts/{id}` вернёт седьмой выпуск с прежним ID и новой длительностью в 420 секунд.

PUT заменяет весь список эпизодов. Сервис сопоставляет выпуски по `episodeNumber` внутри подкаста. Если номер повторяется, API вернёт `400`. Пустой список `"episodes": []` удалит все выпуски и сохранит сам подкаст.

## Тесты

Для тестов нужны JDK 21 и PostgreSQL. Чтобы запустить только базу, выполните `docker compose up -d --wait db`.

- Linux / macOS — `sh mvnw test`
- Windows (PowerShell) — `.\mvnw.cmd test`
