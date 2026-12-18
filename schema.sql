CREATE SCHEMA IF NOT EXISTS clotherjava;
CREATE TABLE IF NOT EXISTS clotherjava.clothes (
    id SERIAL PRIMARY KEY,
    type VARCHAR(32) NOT NULL,
    name VARCHAR(120) NOT NULL,
    size VARCHAR(16) NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    color VARCHAR(60) NOT NULL,
    fit VARCHAR(60),
    wash_style VARCHAR(60),
    sleeve_type VARCHAR(60),
    collar_style VARCHAR(60)
);
