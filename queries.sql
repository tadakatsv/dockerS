-- 1. JOIN: Показати клієнтів з їхніми контрактами та назвами тарифів
SELECT c.name AS client_name, t.name AS tariff_name, t.monthly_fee, con.valid_until
FROM clients c
         JOIN contracts con ON c.id = con.client_id
         JOIN tariff_plans t ON con.tariff_id = t.id;

-- 2. GROUP BY: Скільки клієнтів підключено до кожної зони
SELECT ca.name AS area, COUNT(cr.id) AS total_requests
FROM connection_requests cr
         JOIN connected_areas ca ON cr.area_id = ca.id
GROUP BY ca.name;

-- 3. BETWEEN: Знайти всі рахунки, виставлені в травні 2025
SELECT *
FROM invoices
WHERE issued_date BETWEEN '2025-05-01' AND '2025-05-31';

-- 4. LIKE: Пошук клієнтів за частковим збігом у імені
SELECT *
FROM clients
WHERE name ILIKE '%ів%';

-- 5. HAVING: Зони, де більше ніж 2 заявки на підключення
SELECT area_id, COUNT(*) AS request_count
FROM connection_requests
GROUP BY area_id
HAVING COUNT(*) > 2;

-- 6. NOT IN: Контракти, по яких ще не виставлено рахунків
SELECT *
FROM contracts
WHERE id NOT IN (SELECT contract_id FROM invoices);

-- 7. EXISTS: Клієнти, які мають хоча б один активний контракт
SELECT *
FROM clients c
WHERE EXISTS (
    SELECT 1
    FROM contracts con
    WHERE con.client_id = c.id AND con.is_active = TRUE
);

-- 8. UNION: Усі заявки на підключення та ремонти (спрощено)
SELECT client_id, contract_id, request_date AS date, status
FROM connection_requests
UNION
SELECT client_id, contract_id, submitted_date AS date, status
FROM repair_requests;

-- 9. ALL: Знайти рахунки з сумою більшою за всі середні тарифи
SELECT *
FROM invoices
WHERE amount_due > ALL (SELECT monthly_fee FROM tariff_plans);
