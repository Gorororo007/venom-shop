-- ============================================
-- Скрипт создания БД для продуктового магазина Venom
-- PostgreSQL
-- ============================================

-- Создание базы данных (выполнить в pgAdmin4)
-- CREATE DATABASE venom_shop;
-- \c venom_shop;

-- Удаление таблиц если существуют (для пересоздания)
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS order_details CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS suppliers CASCADE;
DROP TABLE IF EXISTS employees CASCADE;
DROP TABLE IF EXISTS customers CASCADE;

-- Таблица: Покупатели (Customers)
CREATE TABLE customers (
    customer_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    address TEXT,
    password VARCHAR(255) NOT NULL, -- для авторизации
    role VARCHAR(20) DEFAULT 'CUSTOMER' -- роли: CUSTOMER, ADMIN
);

-- Таблица: Сотрудники (Employees)
CREATE TABLE employees (
    employee_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    position VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- для авторизации
    role VARCHAR(20) DEFAULT 'EMPLOYEE' -- роли: EMPLOYEE, ADMIN
);

-- Таблица: Категории (Categories)
CREATE TABLE categories (
    category_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

-- Таблица: Поставщики (Suppliers)
CREATE TABLE suppliers (
    supplier_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20) NOT NULL,
    address TEXT
);

-- Таблица: Товары (Products)
CREATE TABLE products (
    product_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    category_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price > 0),
    stock_quantity INTEGER NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    description TEXT,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE RESTRICT,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id) ON DELETE RESTRICT
);

-- Таблица: Заказы (Orders)
CREATE TABLE orders (
    order_id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    employee_id BIGINT,
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, PROCESSING, COMPLETED, CANCELLED
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE RESTRICT,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE SET NULL
);

-- Таблица: Детали заказа (Order Details)
CREATE TABLE order_details (
    order_detail_id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    price DECIMAL(10, 2) NOT NULL CHECK (price > 0),
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE RESTRICT,
    UNIQUE(order_id, product_id) -- один товар может быть только один раз в заказе
);

-- Таблица: Платежи (Payments)
CREATE TABLE payments (
    payment_id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    payment_method VARCHAR(50) NOT NULL, -- CASH, CARD, ONLINE
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, COMPLETED, FAILED
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- Создание индексов для оптимизации запросов
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
CREATE INDEX idx_orders_employee_id ON orders(employee_id);
CREATE INDEX idx_orders_order_date ON orders(order_date);
CREATE INDEX idx_order_details_order_id ON order_details(order_id);
CREATE INDEX idx_order_details_product_id ON order_details(product_id);
CREATE INDEX idx_products_category_id ON products(category_id);
CREATE INDEX idx_products_supplier_id ON products(supplier_id);
CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_employees_email ON employees(email);

-- Вставка тестовых данных
-- Категории
INSERT INTO categories (name, description) VALUES
('Овощи', 'Свежие овощи и зелень'),
('Фрукты', 'Свежие фрукты и ягоды'),
('Молочные продукты', 'Молоко, сыр, йогурты'),
('Мясо и птица', 'Свежее мясо и птица'),
('Хлеб и выпечка', 'Хлеб, булочки, пироги');

-- Поставщики
INSERT INTO suppliers (name, contact_person, phone, address) VALUES
('ООО "Свежие овощи"', 'Иван Петров', '+7-900-123-45-67', 'г. Москва, ул. Садовая, 10'),
('ЗАО "Фруктовый рай"', 'Мария Сидорова', '+7-900-234-56-78', 'г. Краснодар, ул. Фруктовая, 5'),
('ИП "Молочная ферма"', 'Петр Козлов', '+7-900-345-67-89', 'г. Подольск, ул. Молочная, 15'),
('ООО "Мясной двор"', 'Анна Волкова', '+7-900-456-78-90', 'г. Москва, ул. Мясная, 20'),
('Пекарня "Свежий хлеб"', 'Дмитрий Соколов', '+7-900-567-89-01', 'г. Москва, ул. Хлебная, 3');

-- Товары
INSERT INTO products (name, category_id, supplier_id, price, stock_quantity, description) VALUES
('Помидоры', 1, 1, 150.00, 100, 'Свежие помидоры, 1 кг'),
('Огурцы', 1, 1, 120.00, 80, 'Свежие огурцы, 1 кг'),
('Яблоки', 2, 2, 100.00, 150, 'Красные яблоки, 1 кг'),
('Бананы', 2, 2, 90.00, 120, 'Спелые бананы, 1 кг'),
('Молоко', 3, 3, 80.00, 200, 'Молоко 3.2%, 1 л'),
('Сыр', 3, 3, 350.00, 50, 'Твердый сыр, 1 кг'),
('Курица', 4, 4, 250.00, 60, 'Куриная тушка, 1 кг'),
('Говядина', 4, 4, 450.00, 40, 'Говядина вырезка, 1 кг'),
('Хлеб белый', 5, 5, 50.00, 100, 'Белый хлеб, 1 шт'),
('Булочки', 5, 5, 30.00, 150, 'Сдобные булочки, 1 шт');

-- Тестовый покупатель (пароль: customer123, захеширован BCrypt)
INSERT INTO customers (name, phone, email, address, password, role) VALUES
('Иван Иванов', '+7-900-111-22-33', 'customer@example.com', 'г. Москва, ул. Тестовая, 1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER');

-- Тестовые сотрудники (пароли: employee123 и admin123, захешированы BCrypt)
-- ВАЖНО: Пароль для всех тестовых пользователей: 123456 (захеширован BCrypt)
-- Хеш пароля "123456": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO employees (name, position, phone, email, password, role) VALUES
('Петр Петров', 'Менеджер', '+7-900-222-33-44', 'employee@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EMPLOYEE'),
('Админ Админов', 'Администратор', '+7-900-333-44-55', 'admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');

