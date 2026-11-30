-- Роль и база данных. Запускать суперпользователем (psql -d postgres).
-- Идемпотентно: создаётся только то, чего ещё нет.

SELECT 'CREATE ROLE library LOGIN PASSWORD ''library'''
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'library')\gexec

SELECT 'CREATE DATABASE library OWNER library ENCODING ''UTF8'' TEMPLATE template0'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'library')\gexec
