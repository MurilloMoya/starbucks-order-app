-- Cópia do schema real do banco (lido do PostgreSQL em 28/11/2026), usada SÓ nos testes de integração.
-- O Testcontainers roda este script num PostgreSQL descartável antes dos testes;
-- depois o Hibernate (ddl-auto=validate) confere se as entidades (pacote model) batem com estas tabelas.

CREATE TABLE products (
    id           SERIAL PRIMARY KEY,
    name         VARCHAR(50)    NOT NULL,
    price_small  NUMERIC(18, 2) NOT NULL,
    price_medium NUMERIC(20, 2) NOT NULL,
    price_large  NUMERIC(22, 2) NOT NULL
);

CREATE TABLE orders (
    id            SERIAL PRIMARY KEY,
    customer_name VARCHAR(50) NOT NULL,
    product_id    INTEGER     NOT NULL,
    size          VARCHAR(20) NOT NULL,
    quantity      INTEGER     NOT NULL DEFAULT 1,
    created_at    TIMESTAMP DEFAULT now(),
    CONSTRAINT fk_product FOREIGN KEY (product_id) REFERENCES products (id)
);

INSERT INTO products (name, price_small, price_medium, price_large) VALUES
    ('Frappuccino Avelã',    15.90, 18.90, 21.90),
    ('Frappuccino Pistache', 16.90, 19.90, 22.90),
    ('Frappuccino Morango',  15.90, 18.90, 21.90),
    ('Moccha Chocolate',     14.90, 17.90, 20.90),
    ('Moccha Morango',       14.90, 17.90, 20.90),
    ('Moccha Café',          14.90, 17.90, 20.90),
    ('Moccha Manga',         14.90, 17.90, 20.90);
