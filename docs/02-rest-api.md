# Задание 2. Проектирование REST API «Библиотека»

Приложение из ЛР2 (сущности `Author`, `Book`, репозитории, сервисы, схема БД `db/*.sql`) перенесено без изменений. Thymeleaf-интерфейс не переносится: в ЛР3 интерфейсом служит REST API (JSON и XML) и XSL-страницы поверх XML.

## Ресурсы и методы

| Метод | URI | Описание | Успех | Ошибки |
|---|---|---|---|---|
| GET | `/api/authors` | список авторов | 200 | |
| POST | `/api/authors` | создать автора | 201 + `Location: /api/authors/{id}` | 400 |
| GET | `/api/authors/{id}` | автор по id | 200 | 404 |
| PUT | `/api/authors/{id}` | заменить автора | 200 | 400, 404 |
| DELETE | `/api/authors/{id}` | удалить автора (вместе с его книгами) | 204 | 404 |
| GET | `/api/authors/{id}/books` | книги автора | 200 | 404 |
| GET | `/api/books` | список книг | 200 | |
| POST | `/api/books` | создать книгу | 201 + `Location: /api/books/{id}` | 400, 409 |
| GET | `/api/books/{id}` | книга по id | 200 | 404 |
| PUT | `/api/books/{id}` | заменить книгу | 200 | 400, 404, 409 |
| DELETE | `/api/books/{id}` | удалить книгу | 204 | 404 |

## Коды ответов

| Код | Когда |
|---|---|
| 200 OK | успешные GET и PUT (в теле — актуальное представление) |
| 201 Created | успешный POST; тело — созданный ресурс, заголовок `Location` — его URI |
| 204 No Content | успешный DELETE, тела нет |
| 400 Bad Request | ошибка валидации полей, нечитаемое тело, нечисловой `id` в пути, не указан или не существует `authorId` у книги |
| 404 Not Found | автор или книга с таким `id` не найдены, неизвестный URI |
| 405 Method Not Allowed | метод не поддерживается для URI; заголовок `Allow` перечисляет допустимые методы |
| 406 Not Acceptable | `Accept` не допускает ни JSON, ни XML |
| 409 Conflict | книга с таким ISBN уже существует |
| 415 Unsupported Media Type | `Content-Type` тела не JSON и не XML |

## Форматы

- Входные и выходные данные: `application/json` и `application/xml` (а также `text/xml`). Формат запроса задаётся `Content-Type`, формат ответа — `Accept`.
- Без `Accept` (например, `curl`) ответ — JSON. Если `Accept` содержит `text/html`/`application/xhtml+xml`/`application/xml`, а JSON явно не запрошен (браузер), возвращается XML, который браузер преобразует через XSL (задания 4–6).
- Ошибка возвращается в том же формате, который запросил клиент.
- Поля со значением `null` в ответ не включаются.
- Кодировка — UTF-8.

## Представления (DTO)

Наружу отдаются DTO, а не JPA-сущности (ленивые связи, циклические ссылки).

**author**

| Поле | Тип | Примечание |
|---|---|---|
| `id` | integer | только чтение (при POST/PUT игнорируется, при PUT берётся из URI) |
| `firstName` | string | обязательное, ≤ 100 |
| `lastName` | string | обязательное, ≤ 100 |
| `birthYear` | integer | 0..2100, необязательное |
| `country` | string | ≤ 100, необязательное |
| `booksCount` | integer | только чтение, число книг автора |

**book**

| Поле | Тип | Примечание |
|---|---|---|
| `id` | integer | только чтение |
| `title` | string | обязательное, ≤ 255 |
| `isbn` | string | ≤ 20, уникальный, необязательное |
| `publishYear` | integer | 0..2100, необязательное |
| `pages` | integer | > 0, необязательное |
| `authorId` | integer | обязательное, автор должен существовать |
| `authorName` | string | только чтение («Имя Фамилия»), при записи игнорируется |

Поля «только чтение» (`id`, `booksCount`, `authorName`) во входных данных игнорируются.

### Автор (JSON)

```json
{
  "id": 1,
  "firstName": "Лев",
  "lastName": "Толстой",
  "birthYear": 1828,
  "country": "Россия",
  "booksCount": 2
}
```

### Автор (XML)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<author>
  <id>1</id>
  <firstName>Лев</firstName>
  <lastName>Толстой</lastName>
  <birthYear>1828</birthYear>
  <country>Россия</country>
  <booksCount>2</booksCount>
</author>
```

### Список авторов

JSON — объект с массивом, а не голый массив:

```json
{
  "authors": [
    { "id": 1, "firstName": "Лев", "lastName": "Толстой", "birthYear": 1828, "country": "Россия", "booksCount": 2 }
  ]
}
```

XML:

```xml
<authors>
  <author>
    <id>1</id>
    <firstName>Лев</firstName>
    <lastName>Толстой</lastName>
    <birthYear>1828</birthYear>
    <country>Россия</country>
    <booksCount>2</booksCount>
  </author>
</authors>
```

### Книга (JSON)

```json
{
  "id": 1,
  "title": "Война и мир",
  "isbn": "978-5-17-090633-5",
  "publishYear": 1869,
  "pages": 1300,
  "authorId": 1,
  "authorName": "Лев Толстой"
}
```

### Книга (XML)

```xml
<book>
  <id>1</id>
  <title>Война и мир</title>
  <isbn>978-5-17-090633-5</isbn>
  <publishYear>1869</publishYear>
  <pages>1300</pages>
  <authorId>1</authorId>
  <authorName>Лев Толстой</authorName>
</book>
```

### Список книг

JSON: `{"books": [ {…}, {…} ]}`. XML:

```xml
<books>
  <book>…</book>
  <book>…</book>
</books>
```

`GET /api/authors/{id}/books` возвращает то же представление `books`, дополненное необязательными полями автора `authorId` и `authorName` (они есть и у пустого списка; в `GET /api/books` их нет):

```json
{ "authorId": 1, "authorName": "Лев Толстой", "books": [ {…} ] }
```

```xml
<books>
  <authorId>1</authorId>
  <authorName>Лев Толстой</authorName>
  <book>…</book>
</books>
```

XSL использует `authorName` для заголовка страницы «Книги автора: …».

### Ошибка

`status` — HTTP-код, `message` — краткое описание, `details` — список подробностей (например, по одному сообщению на каждое невалидное поле; может быть пустым и тогда не выводится).

JSON:

```json
{
  "status": 400,
  "message": "Ошибка валидации",
  "details": ["lastName: Фамилия обязательна"]
}
```

XML:

```xml
<error>
  <status>400</status>
  <message>Ошибка валидации</message>
  <details>
    <detail>lastName: Фамилия обязательна</detail>
  </details>
</error>
```

## Принятые решения

- `PUT` — полная замена ресурса; идентификатор берётся из URI, `id` в теле игнорируется.
- Удаление автора каскадно удаляет его книги (как в ЛР2, `ON DELETE CASCADE`).
- Ссылка книги на несуществующего автора — это ошибка тела запроса, поэтому 400, а не 404.
- Дубликат ISBN при создании и изменении — 409 (проверка в сервисе плюс защита от гонки ограничением `UNIQUE` в БД).
- Пустой ISBN (`""`) нормализуется в `null`, как в ЛР2.
- Все ответы для списков отсортированы так же, как в ЛР2: авторы — по фамилии и имени, книги — по названию.
