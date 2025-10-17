-- Очистка всіх таблиць перед вставкою
--TRUNCATE TABLE invoices, repair_requests, connection_requests, new_line_requests, contracts, materials, connected_areas, tariff_plans, clients RESTART IDENTITY CASCADE;

-- 1. Додавання клієнтів
INSERT INTO clients (name, address, contact_info) VALUES
                                                      ('Іван Петренко', 'вул. Шевченка, 12', 'ivan@example.com'),
                                                      ('Марія Іванова', 'пр. Перемоги, 25', 'maria@example.com'),
                                                      ('Олег Коваль', 'вул. Січових Стрільців, 8', 'oleg@example.com');

-- 2. Додавання тарифів
INSERT INTO tariff_plans (name, monthly_fee, speed, description) VALUES
                                                                     ('Старт', 200.00, '50 Мбіт/с', 'Базовий тариф для дому'),
                                                                     ('Турбо', 300.00, '100 Мбіт/с', 'Для відео та ігор'),
                                                                     ('Бізнес', 500.00, '300 Мбіт/с', 'Для компаній');

-- 3. Додавання зон покриття (включаючи підключені)
INSERT INTO connected_areas (name, is_connected) VALUES
                                                     ('Центр', TRUE),
                                                     ('Північний район', FALSE),
                                                     ('Південний район', FALSE);

-- 4. Додавання матеріалів
INSERT INTO materials (name, quantity) VALUES
                                           ('Кабель UTP', 500),
                                           ('Конектор RJ-45', 1000),
                                           ('Маршрутизатор TP-Link', 50);

-- 5. Додавання контрактів
INSERT INTO contracts (client_id, tariff_id, valid_until, is_active) VALUES
                                                                         (1, 2, '2026-01-01', TRUE),
                                                                         (2, 1, '2025-12-01', TRUE),
                                                                         (3, 3, '2026-06-01', TRUE);

-- 6. Додавання заявок на підключення
INSERT INTO connection_requests (client_id, area_id, contract_id, request_date, status) VALUES
    (2, 2, 2, '2024-06-03', 'Опрацьовується');

-- 7. Додавання заявок на ремонт
INSERT INTO repair_requests (client_id, area_id, contract_id, submitted_date, priority, status) VALUES
                                                                                                    (1, 1, 1, '2024-06-08', 'Високий', 'Очікує'),
                                                                                                    (3, 3, 3, '2024-06-09', 'Низький', 'Завершено');

-- 8. Додавання заявок на нову лінію
INSERT INTO new_line_requests (client_id, area_id, submitted_date, status, materials_needed, comment) VALUES
                                                                                                          (2, 2, '2024-06-10', 'Очікує', '100 м кабелю, 10 конекторів', 'Приватний сектор — немає лінії'),
                                                                                                          (3, 3, '2024-06-10', 'Очікує', '150 м кабелю, 15 конекторів', 'Новий будинок на околиці');

-- 9. Додавання рахунків
INSERT INTO invoices (contract_id, amount_due, issued_date, is_paid) VALUES
                                                                         (1, 300.00, '2024-06-01', FALSE),
                                                                         (2, 200.00, '2024-06-02', TRUE),
                                                                         (3, 500.00, '2024-06-03', FALSE);
