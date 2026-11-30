-- Схема и тестовые данные для базы library_test; выполняется при старте тестов (spring.sql.init).
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS author;

CREATE TABLE author (
    id         SERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    birth_year INTEGER,
    country    VARCHAR(100)
);

CREATE TABLE book (
    id           SERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    isbn         VARCHAR(20) UNIQUE,
    publish_year INTEGER,
    pages        INTEGER,
    author_id    INTEGER NOT NULL REFERENCES author(id) ON DELETE CASCADE
);

INSERT INTO author (id, first_name, last_name, birth_year, country) VALUES
    (1, 'Лев',      'Толстой',     1828, 'Россия'),
    (2, 'Фёдор',    'Достоевский', 1821, 'Россия'),
    (3, 'Михаил',   'Булгаков',    1891, 'Россия'),
    (4, 'Джордж',   'Оруэлл',      1903, 'Великобритания'),
    (5, 'Габриэль', 'Гарсиа Маркес', 1927, 'Колумбия'),
    (6, 'Рэй',      'Брэдбери',    1920, 'США');

INSERT INTO book (title, isbn, publish_year, pages, author_id) VALUES
    ('Война и мир',               '978-5-17-090633-5', 1869, 1300, 1),
    ('Анна Каренина',             '978-5-17-082421-9', 1877,  864, 1),
    ('Преступление и наказание',  '978-5-17-090123-1', 1866,  592, 2),
    ('Идиот',                     '978-5-17-090124-8', 1869,  640, 2),
    ('Мастер и Маргарита',        '978-5-17-090456-0', 1967,  480, 3),
    ('Собачье сердце',            '978-5-17-090457-7', 1925,  192, 3),
    ('1984',                      '978-5-17-090789-9', 1949,  320, 4),
    ('Скотный двор',              '978-5-17-090790-5', 1945,  144, 4),
    ('Сто лет одиночества',       '978-5-17-091012-1', 1967,  448, 5),
    ('Любовь во время чумы',      '978-5-17-091013-8', 1985,  464, 5),
    ('451 градус по Фаренгейту',  '978-5-17-091200-2', 1953,  256, 6),
    ('Марсианские хроники',       '978-5-17-091201-9', 1950,  352, 6);

SELECT setval(pg_get_serial_sequence('author', 'id'), (SELECT max(id) FROM author));
SELECT setval(pg_get_serial_sequence('book', 'id'), (SELECT max(id) FROM book));
