# Медиапортал

REST API для статей, видео и подкастов. Spring Boot, PostgreSQL и Redis.

## Запуск

Для запуска из корня проекта нужен Docker с Compose.

```sh
docker compose up --build -d
```

[Swagger UI](http://localhost:8080/swagger-ui/index.html) · [OpenAPI JSON](http://localhost:8080/v3/api-docs) · API — `http://localhost:8080`

Если порт занят, нужно скопировать [.env.example](.env.example) в `.env` и изменить `APP_PORT`, `DB_PORT` или `REDIS_PORT`.

Остановка приложения с сохранением данных PostgreSQL — `docker compose down`.

## API

Формат данных — JSON. Вместо `{type}` используется `articles`, `videos` или `podcasts`.

| Метод | Путь | Действие |
|---|---|---|
| GET | `/api/{type}` | Получить список |
| POST | `/api/{type}` | Создать материал |
| GET | `/api/{type}/{id}` | Получить материал и засчитать просмотр |
| PUT | `/api/{type}/{id}` | Обновить материал |
| DELETE | `/api/{type}/{id}` | Удалить материал |
| GET | `/api/popular` | Получить топ-10 по просмотрам с начала дня по Москве |

## Проверка API

[Коллекцию Postman](mediaportal.postman_collection.json) можно запустить через **Run collection** или через Newman (нужен Node.js с `npx`).

```sh
npx --yes newman@6 run mediaportal.postman_collection.json
```

Ожидаемый результат — 16 запросов, 26 проверок, 0 ошибок. При смене порта приложения необходимо обновить `baseUrl` в коллекции.

### Пример в Swagger UI

1. Создать подкаст через `POST /api/podcasts`.

   ```json
   {
     "title": "PostgreSQL на практике",
     "episodes": [
       {"episodeNumber": 7, "title": "Индексы B-tree", "audioUrl": "https://example.org/7.mp3", "durationSeconds": 300}
     ]
   }
   ```

2. В `PUT /api/podcasts/{id}` подставить ID подкаста и отправить тот же JSON с `"durationSeconds": 420`.
3. Через `GET /api/podcasts/{id}` проверить, что ID выпуска сохранился, а длительность стала 420 секунд.

## Тесты

- 7 модульных тестов проверяют логику сервисов, в том числе обновление эпизодов по номеру и обработку отсутствующих записей.
- 9 интеграционных тестов проверяют запуск Spring, CRUD через API, ответы `400` и `404`, сохранение и удаление эпизодов в PostgreSQL, кеш и подсчёт просмотров в Redis.

Для локального запуска нужен JDK 21.

- Если сервисы ещё не запущены — `docker compose up -d --wait db redis`
- Linux / macOS — `sh mvnw test`
- Windows PowerShell — `.\mvnw.cmd test`

Тесты и коллекция Postman также запускаются в [GitHub Actions](https://github.com/SincN/mediaportal/actions/workflows/ci.yml).

## Где что реализовано

| Требование | Код |
|---|---|
| CRUD и внедрение зависимостей через конструктор | [Контроллеры](src/main/java/mediaportal/controller), [сервисы](src/main/java/mediaportal/service), [репозитории](src/main/java/mediaportal/repository) |
| Валидация и ошибки | [DTO](src/main/java/mediaportal/dto), [ApiExceptionHandler](src/main/java/mediaportal/exception/ApiExceptionHandler.java) |
| PostgreSQL и JPA | [Миграции Flyway](src/main/resources/db/migration), [сущности](src/main/java/mediaportal/entity) |
| Redis | [Топ-10 за день по Москве](src/main/java/mediaportal/service/PopularityService.java) через Sorted Set, [кеш на 10 минут](src/main/java/mediaportal/service/ArticleService.java) |
| Тесты | [Модульные](src/test/java/mediaportal/service), [интеграционные](src/test/java/mediaportal) |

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
