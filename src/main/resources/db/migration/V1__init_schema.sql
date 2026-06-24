-- V1__init_schema.sql
-- Creates the core Tilly POS schema (7 tables + indexes).
-- SQLite conventions: INTEGER for booleans (0/1), TEXT for datetimes.

CREATE TABLE categories (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT    NOT NULL,
    sort_order INTEGER NOT NULL,
    active     INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE products (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT    NOT NULL,
    category_id   INTEGER NOT NULL REFERENCES categories(id),
    price_minor   INTEGER NOT NULL CHECK(price_minor > 0),
    stock_qty     INTEGER,
    active        INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE users (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    name     TEXT NOT NULL UNIQUE,
    pin_hash TEXT NOT NULL,
    role     TEXT NOT NULL CHECK(role IN ('cashier','owner'))
);

CREATE TABLE sessions (
    token      TEXT PRIMARY KEY,
    user_id    INTEGER NOT NULL REFERENCES users(id),
    created_at TEXT    NOT NULL,
    expires_at TEXT    NOT NULL
);

CREATE TABLE sales (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    cashier_id     INTEGER NOT NULL REFERENCES users(id),
    subtotal_minor INTEGER NOT NULL,
    discount_minor INTEGER NOT NULL DEFAULT 0,
    tax_minor      INTEGER NOT NULL DEFAULT 0,
    total_minor    INTEGER NOT NULL,
    status         TEXT    NOT NULL CHECK(status IN ('PENDING','COMPLETED','REFUNDED','VOIDED')),
    created_at     TEXT    NOT NULL
);

CREATE TABLE sale_items (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    sale_id          INTEGER NOT NULL REFERENCES sales(id),
    product_id       INTEGER NOT NULL REFERENCES products(id),
    name_snapshot    TEXT    NOT NULL,
    unit_price_minor INTEGER NOT NULL,
    qty              INTEGER NOT NULL,
    line_total_minor INTEGER NOT NULL
);

CREATE TABLE payments (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    sale_id      INTEGER NOT NULL REFERENCES sales(id),
    method       TEXT    NOT NULL CHECK(method IN ('CASH','CARD')),
    amount_minor INTEGER NOT NULL,
    change_minor INTEGER NOT NULL DEFAULT 0
);

-- Indexes
CREATE INDEX idx_sales_created_status ON sales(created_at, status);
CREATE INDEX idx_products_active ON products(active);
CREATE INDEX idx_sessions_user_id ON sessions(user_id);
