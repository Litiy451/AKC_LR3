# AKC_LR3 — Библиотека: RESTful веб-сервис

Лабораторная работа «RESTful веб-сервис». Приложение «Библиотека» из ЛР2 (авторы и книги, PostgreSQL) предоставляет REST API в форматах JSON и XML. XML-ответы содержат инструкцию `xml-stylesheet`, поэтому браузер сам превращает их в HTML-страницы с таблицами и навигацией (XSLT 1.0).

Документы по заданиям: [сравнение JAX-RS и Spring REST](docs/01-jax-rs-vs-spring-rest.md), [спецификация API](docs/02-rest-api.md).

## Модель предметной области

**Авторы** (`author`) и их **книги** (`book`), связь 1:N: у автора много книг, у книги один автор. При удалении автора его книги удаляются каскадно.

| Author       | Тип          | Описание                |
|--------------|--------------|-------------------------|
| `id`         | SERIAL, PK   | идентификатор           |
| `first_name` | VARCHAR(100) | имя, обязательно        |
| `last_name`  | VARCHAR(100) | фамилия, обязательно    |
| `birth_year` | INTEGER      | год рождения            |
| `country`    | VARCHAR(100) | страна                  |

| Book           | Тип          | Описание                            |
|----------------|--------------|-------------------------------------|
| `id`           | SERIAL, PK   | идентификатор                       |
| `title`        | VARCHAR(255) | название, обязательно               |
| `isbn`         | VARCHAR(20)  | ISBN, уникальный                    |
| `publish_year` | INTEGER      | год издания                         |
| `pages`        | INTEGER      | число страниц                       |
| `author_id`    | INTEGER, FK  | ссылка на `author(id)`, обязательно |

## Стек

Spring Boot 4.2.0 (Spring MVC, Spring Data JPA, Bean Validation), Hibernate 7, Jackson 3 (JSON и `jackson-dataformat-xml`), PostgreSQL, JDK 26, Maven. Тесты: JUnit 5, MockMvc.

Структура:

- `vi.dev.entity`, `vi.dev.repository`, `vi.dev.service` — слой данных и бизнес-логики (из ЛР2);
- `vi.dev.rest` — контроллеры `AuthorRestController`, `BookRestController`, DTO, `RestExceptionHandler`, `StylesheetXmlHttpMessageConverter`;
- `src/main/resources/static` — `xsl/library.xsl`, `css/style.css`, `index.html`.

## Подготовка базы данных

Нужен PostgreSQL на `localhost:5432`. Скрипты из каталога `db/` (пароль роли `library` — `library`):

```bash
psql -d postgres -f db/00-create-db.sql                     # роль и база library (суперпользователь)
psql -h localhost -U library -d library -f db/01-schema.sql # таблицы (пересоздаются)
psql -h localhost -U library -d library -f db/02-data.sql   # 6 авторов и 12 книг
```

Параметры подключения — `src/main/resources/application.properties`.

Для автотестов нужна отдельная база `library_test` (рабочая `library` тестами не затрагивается):

```bash
psql -d postgres -f db/00-create-test-db.sql   # роль library и база library_test (суперпользователь)
```

Схему и тестовые данные в `library_test` тесты создают сами при старте (`src/test/resources/db/test-schema-data.sql`).

## Запуск

```bash
mvn spring-boot:run     # приложение на http://localhost:8080
mvn test                # тесты (база library_test, каждый тест откатывается)
```

## REST API

| Метод  | URI                        | Описание                  | Успех                  |
|--------|----------------------------|---------------------------|------------------------|
| GET    | `/api/authors`             | список авторов            | 200                    |
| POST   | `/api/authors`             | создать автора            | 201 + `Location`       |
| GET    | `/api/authors/{id}`        | автор по id               | 200                    |
| PUT    | `/api/authors/{id}`        | заменить автора           | 200                    |
| DELETE | `/api/authors/{id}`        | удалить автора с книгами  | 204                    |
| GET    | `/api/authors/{id}/books`  | книги автора              | 200                    |
| GET    | `/api/books`               | список книг               | 200                    |
| POST   | `/api/books`               | создать книгу             | 201 + `Location`       |
| GET    | `/api/books/{id}`          | книга по id               | 200                    |
| PUT    | `/api/books/{id}`          | заменить книгу            | 200                    |
| DELETE | `/api/books/{id}`          | удалить книгу             | 204                    |

Ошибки: 400 — валидация или неверное тело, 404 — не найдено, 409 — дубликат ISBN, 406/415 — неподдерживаемые `Accept`/`Content-Type`. Тело ошибки — `{"status":…,"message":…,"details":[…]}` (JSON) или `<error>…</error>` (XML). Подробности и примеры представлений — в [docs/02-rest-api.md](docs/02-rest-api.md).

### Форматы

- Вход — по `Content-Type`, выход — по `Accept`: `application/json` или `application/xml`.
- Без `Accept` (например, `curl`) и при `Accept: */*` — JSON.
- Допускается и `text/xml`. Если `Accept` содержит `application/xml`, а JSON не запрошен выше (как у браузера: `text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8`), — XML.
- Каждый XML-ответ (в том числе ошибка) начинается с `<?xml version="1.0" encoding="UTF-8"?>` и `<?xml-stylesheet type="text/xsl" href="/xsl/library.xsl"?>`; JSON не затрагивается. Файл `.xsl` отдаётся с типом `application/xml`.

### Примеры curl: JSON

```bash
# чтение
curl http://localhost:8080/api/authors
curl http://localhost:8080/api/authors/1
curl http://localhost:8080/api/authors/1/books
curl http://localhost:8080/api/books/1

# создание (201 + Location)
curl -i -X POST http://localhost:8080/api/authors \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Антон","lastName":"Чехов","birthYear":1860,"country":"Россия"}'

curl -i -X POST http://localhost:8080/api/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"Палата № 6","isbn":"978-0-00-000000-1","publishYear":1892,"pages":60,"authorId":1}'

# изменение (полная замена)
curl -X PUT http://localhost:8080/api/books/13 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Палата № 6","isbn":"978-0-00-000000-1","publishYear":1892,"pages":64,"authorId":1}'

# удаление (204)
curl -i -X DELETE http://localhost:8080/api/books/13
```

### Примеры curl: XML

```bash
# чтение
curl -H 'Accept: application/xml' http://localhost:8080/api/authors
curl -H 'Accept: application/xml' http://localhost:8080/api/authors/1/books

# создание: XML на входе и на выходе
curl -i -X POST http://localhost:8080/api/authors \
  -H 'Content-Type: application/xml' -H 'Accept: application/xml' \
  -d '<author><firstName>Николай</firstName><lastName>Гоголь</lastName><birthYear>1809</birthYear><country>Россия</country></author>'

curl -i -X POST http://localhost:8080/api/books \
  -H 'Content-Type: application/xml' -H 'Accept: application/xml' \
  -d '<book><title>Нос</title><isbn>978-0-00-000000-2</isbn><publishYear>1836</publishYear><pages>40</pages><authorId>1</authorId></book>'

# изменение
curl -X PUT http://localhost:8080/api/authors/7 \
  -H 'Content-Type: application/xml' -H 'Accept: application/xml' \
  -d '<author><firstName>Николай</firstName><lastName>Гоголь</lastName><country>Российская империя</country></author>'

# удаление
curl -i -X DELETE http://localhost:8080/api/authors/7

# ошибка в XML
curl -H 'Accept: application/xml' http://localhost:8080/api/books/99999
```

Идентификаторы в примерах (`13`, `7`) зависят от состояния БД: берите их из заголовка `Location` ответа на POST.

## Просмотр в браузере

Откройте http://localhost:8080/ и перейдите по ссылкам либо сразу http://localhost:8080/api/authors или http://localhost:8080/api/books. Браузер получает XML и применяет `library.xsl`: таблицы данных и навигация «список авторов ↔ автор ↔ его книги (`/api/authors/{id}/books`) ↔ книга ↔ её автор»; ссылки на оба списка есть в шапке каждой страницы. Ошибки (например, `/api/books/99999`) тоже оформляются этим XSL. XSL выполняется браузером, поэтому открывать страницы нужно по HTTP с того же хоста, а не из файла.

## Тесты

Тесты работают с PostgreSQL-базой `library_test` (`src/test/resources/application.properties`): при старте контекста схема пересоздаётся и заполняется теми же 6 авторами и 12 книгами, каждый тест выполняется в транзакции и откатывается. Перед первым запуском создайте базу: `psql -d postgres -f db/00-create-test-db.sql`.

- `RestApiTest` — CRUD в JSON и XML (в т. ч. `text/xml`), ошибки 400/404/405/406/409/415;
- `XmlStylesheetTest` — наличие объявления XML и `xml-stylesheet` в XML-ответах (и отсутствие в JSON);
- `ContentNegotiationTest` — браузерный `Accept` даёт `application/xml`, без `Accept` — JSON;
- `XslTransformTest` — реальные XML-ответы прогоняются через `library.xsl` (`javax.xml.transform`), проверяются данные и ссылки навигации.
