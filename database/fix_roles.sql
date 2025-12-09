-- ============================================
-- Скрипт для исправления ролей в существующей БД
-- Используйте этот скрипт, если у вас проблемы с доступом к админ-панели
-- ============================================

-- Обновляем все роли в верхний регистр для сотрудников
UPDATE employees 
SET role = UPPER(role) 
WHERE role IS NOT NULL;

-- Обновляем все роли в верхний регистр для покупателей
UPDATE customers 
SET role = UPPER(role) 
WHERE role IS NOT NULL;

-- Убеждаемся, что есть администратор
-- Если нет админа, создаем его (пароль: admin123)
-- Хеш пароля "admin123": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO employees (name, position, phone, email, password, role)
SELECT 'Админ Админов', 'Администратор', '+7-900-333-44-55', 'admin@example.com', 
       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM employees WHERE email = 'admin@example.com'
);

-- Проверяем текущие роли
SELECT 'Сотрудники:' as info;
SELECT employee_id, name, email, role FROM employees;

SELECT 'Покупатели:' as info;
SELECT customer_id, name, email, role FROM customers;

