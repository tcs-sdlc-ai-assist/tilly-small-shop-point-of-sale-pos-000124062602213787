-- ============================================================
-- V2: Seed data for Tilly POS
-- ============================================================

-- Seed categories
INSERT INTO categories (name, sort_order, active) VALUES ('Drinks', 1, 1);
INSERT INTO categories (name, sort_order, active) VALUES ('Snacks', 2, 1);
INSERT INTO categories (name, sort_order, active) VALUES ('Bakery', 3, 1);

-- Seed products (prices in minor units / cents)
-- Drinks (category_id = 1)
INSERT INTO products (name, category_id, price_minor, stock_qty, active) VALUES ('Espresso', 1, 350, NULL, 1);
INSERT INTO products (name, category_id, price_minor, stock_qty, active) VALUES ('Latte', 1, 450, NULL, 1);
INSERT INTO products (name, category_id, price_minor, stock_qty, active) VALUES ('Water', 1, 150, 50, 1);

-- Snacks (category_id = 2)
INSERT INTO products (name, category_id, price_minor, stock_qty, active) VALUES ('Cookie', 2, 250, 30, 1);

-- Bakery (category_id = 3)
INSERT INTO products (name, category_id, price_minor, stock_qty, active) VALUES ('Croissant', 3, 300, 20, 1);
INSERT INTO products (name, category_id, price_minor, stock_qty, active) VALUES ('Muffin', 3, 350, 25, 1);

-- Seed users with BCrypt hashed PINs
-- Owner  PIN: 1234  ->  BCrypt($2a$10$, cost=10)
-- Cashier PIN: 0000  ->  BCrypt($2a$10$, cost=10)
INSERT INTO users (name, pin_hash, role) VALUES ('Owner',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'owner');
INSERT INTO users (name, pin_hash, role) VALUES ('Cashier', '$2a$10$dXJ3SW6G7P50lGmMQgel6uVktDQd2BZjvCgSc/XyU3IzKBIBs0Rq2', 'cashier');
