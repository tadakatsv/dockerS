DROP TABLE IF EXISTS invoices, repair_requests, connection_requests, new_line_requests,
    contracts, materials, connected_areas, tariff_plans, clients CASCADE;


-- Створення таблиці клієнтів
CREATE TABLE clients (
                         id SERIAL PRIMARY KEY,
                         name TEXT NOT NULL,
                         address TEXT NOT NULL,
                         contact_info TEXT
);

-- Таблиця тарифів
CREATE TABLE tariff_plans (
                              id SERIAL PRIMARY KEY,
                              name TEXT NOT NULL,
                              monthly_fee NUMERIC(10, 2) NOT NULL,
                              speed TEXT,
                              description TEXT
);


-- Таблиця контрактів
CREATE TABLE contracts (
                           id SERIAL PRIMARY KEY,
                           client_id INTEGER NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
                           tariff_id INTEGER NOT NULL REFERENCES tariff_plans(id) ON DELETE RESTRICT,
                           valid_until DATE NOT NULL,
                           is_active BOOLEAN DEFAULT TRUE
);

-- Зони покриття
CREATE TABLE connected_areas (
                                 id SERIAL PRIMARY KEY,
                                 name TEXT NOT NULL
);

-- Заявки на підключення
CREATE TABLE connection_requests (
                                     id SERIAL PRIMARY KEY,
                                     client_id INTEGER NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
                                     area_id INTEGER NOT NULL REFERENCES connected_areas(id) ON DELETE CASCADE,
                                     contract_id INTEGER REFERENCES contracts(id) ON DELETE SET NULL,
                                     request_date DATE NOT NULL,
                                     status TEXT NOT NULL
);

-- Заявки на ремонт
CREATE TABLE repair_requests (
                                 id SERIAL PRIMARY KEY,
                                 client_id INTEGER NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
                                 area_id INTEGER NOT NULL REFERENCES connected_areas(id) ON DELETE CASCADE,
                                 contract_id INTEGER REFERENCES contracts(id) ON DELETE SET NULL,
                                 submitted_date DATE NOT NULL,
                                 priority TEXT,
                                 status TEXT
);

-- Таблиця матеріалів
CREATE TABLE materials (
                           id SERIAL PRIMARY KEY,
                           name TEXT NOT NULL,
                           quantity INTEGER NOT NULL
);

-- Рахунки
CREATE TABLE invoices (
                          id SERIAL PRIMARY KEY,
                          contract_id INTEGER NOT NULL REFERENCES contracts(id) ON DELETE CASCADE,
                          amount_due NUMERIC(10, 2) NOT NULL,
                          issued_date DATE NOT NULL,
                          is_paid BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE new_line_requests (
                                   id SERIAL PRIMARY KEY,
                                   client_id INT NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
                                   area_id INT NOT NULL REFERENCES connected_areas(id) ON DELETE CASCADE,
                                   submitted_date DATE NOT NULL DEFAULT CURRENT_DATE,
                                   materials_needed TEXT,
                                   comment TEXT,
                                   status VARCHAR(50) DEFAULT 'Очікує'
);

