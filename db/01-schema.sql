-- Схема БД library (запускать от роли library).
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
