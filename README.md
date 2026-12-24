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

Импортируйте [коллекцию Postman](mediaportal.postman_collection.json) и выберите **Run collection**, чтобы выполнить все 16 запросов. Коллекция автоматически подставляет ID и удаляет созданные записи в конце каждого сценария. Если порт приложения изменился, обновите `baseUrl` в коллекции.

Если установлен Node.js с `npx`, после запуска приложения можно прогнать коллекцию через Newman из корня проекта.

```sh
npx --yes newman@6 run mediaportal.postman_collection.json
```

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

### Рейтинг и кеширование

`GET /api/popular` возвращает до 10 самых просматриваемых материалов за сегодня. Просмотры статей, видео и подкастов хранятся в одном Sorted Set в Redis. В полночь по Москве рейтинг обнуляется.

Если ответ уже есть в кеше, Spring пропускает `getById`. Поэтому просмотры считаем в контроллере, чтобы учесть и повторные запросы.

Redis хранит ответ 10 минут. При обновлении или удалении материала приложение очищает его кеш. Удалённый материал также пропадает из рейтинга.

## Тесты

Для тестов нужны JDK 21, PostgreSQL и Redis. Оба сервиса можно запустить командой `docker compose up -d --wait db redis`. Если порт 6379 занят, задайте `REDIS_PORT` в `.env`.

- Linux / macOS — `sh mvnw test`
- Windows (PowerShell) — `.\mvnw.cmd test`

## Где что реализовано

| Требование | Где смотреть |
|---|---|
| CRUD статей, видео и подкастов | [Контроллеры](src/main/java/mediaportal/controller) принимают HTTP-запросы, [сервисы](src/main/java/mediaportal/service) выполняют операции с контентом |
| Внедрение зависимостей через конструктор | Например, Spring передаёт в [ArticleController](src/main/java/mediaportal/controller/ArticleController.java) два сервиса — `ArticleService` и `PopularityService`. Сам [ArticleService](src/main/java/mediaportal/service/ArticleService.java) получает `ArticleRepository` |
| Валидация и обработка ошибок | [DTO запросов и ответов](src/main/java/mediaportal/dto), [ApiExceptionHandler](src/main/java/mediaportal/exception/ApiExceptionHandler.java) |
| PostgreSQL, JPA и Flyway | [Миграции](src/main/resources/db/migration), [сущности](src/main/java/mediaportal/entity) и [репозитории](src/main/java/mediaportal/repository) |
| Подкасты и эпизоды | Связь описана в [Podcast](src/main/java/mediaportal/entity/Podcast.java), обновление выпусков по номеру — в [PodcastService](src/main/java/mediaportal/service/PodcastService.java) |
| Модульные и интеграционные тесты | [Тесты сервисов](src/test/java/mediaportal/service), [тесты API и репозитория](src/test/java/mediaportal) |
| Запуск в Docker | [Dockerfile](Dockerfile) и [compose.yaml](compose.yaml) |
| Документация и проверка API | [Swagger UI](http://localhost:8080/swagger-ui/index.html) после запуска, [коллекция Postman](mediaportal.postman_collection.json) |
| Redis (дополнительное задание) | Дневной топ-10 через Sorted Set в [PopularityService](src/main/java/mediaportal/service/PopularityService.java). Кеширование и сброс кеша через `@Cacheable` и `@CacheEvict` в сервисах, например в [ArticleService](src/main/java/mediaportal/service/ArticleService.java) |

### Зависимости Maven

В [pom.xml](pom.xml) подключены стартеры. Вместе с ними Maven подтягивает и другие библиотеки.

| Стартер | Что приходит вместе с ним |
|---|---|
| `spring-boot-starter-webmvc` | Spring MVC, Tomcat и Jackson |
| `spring-boot-starter-data-jpa` | Spring Data JPA и Hibernate ORM |
| `spring-boot-starter-validation` | Hibernate Validator |
| `spring-boot-starter-data-redis` | Spring Data Redis и клиент Lettuce |
| `springdoc-openapi-starter-webmvc-ui` | springdoc и Swagger UI |
| `spring-boot-starter-webmvc-test` | JUnit, Mockito и MockMvc |

Драйвер PostgreSQL и модуль `flyway-database-postgresql` подключены отдельно.
