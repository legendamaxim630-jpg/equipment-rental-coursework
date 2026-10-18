DROP DATABASE IF EXISTS equipment_rental_db;
CREATE DATABASE equipment_rental_db;
USE equipment_rental_db;

CREATE TABLE client (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(150)
);

CREATE TABLE equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(100) NOT NULL,
    inventory_number VARCHAR(50) NOT NULL UNIQUE,
    daily_price DECIMAL(10,2) NOT NULL,
    total_quantity INT NOT NULL,
    available_quantity INT NOT NULL
);

CREATE TABLE rental_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    f1 DOUBLE NOT NULL,
    f2 DOUBLE NOT NULL,
    f3 DOUBLE NOT NULL,
    priority_index DOUBLE NOT NULL,
    CONSTRAINT fk_rental_request_client
        FOREIGN KEY (client_id) REFERENCES client(id),
    CONSTRAINT fk_rental_request_equipment
        FOREIGN KEY (equipment_id) REFERENCES equipment(id)
);

CREATE TABLE rental_contract (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id BIGINT NOT NULL UNIQUE,
    contract_number VARCHAR(50) NOT NULL UNIQUE,
    contract_date DATE NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_rental_contract_request
        FOREIGN KEY (request_id) REFERENCES rental_request(id)
);

INSERT INTO client (full_name, phone, email) VALUES
('Іван Петренко', '+380501112233', 'ivan.petrenko@gmail.com'),
('Олена Коваль', '+380671234567', 'olena.koval@gmail.com');

INSERT INTO equipment (name, category, inventory_number, daily_price, total_quantity, available_quantity) VALUES
('Проєктор Epson X500', 'Проєктори', 'EQ-001', 500.00, 5, 3),
('Ноутбук Lenovo ThinkPad', 'Ноутбуки', 'EQ-002', 700.00, 4, 2),
('Акустична система JBL', 'Аудіообладнання', 'EQ-003', 350.00, 6, 6);

INSERT INTO rental_request (client_id, equipment_id, start_date, end_date, quantity, status, f1, f2, f3, priority_index) VALUES
(1, 1, '2026-10-20', '2026-10-22', 1, 'СТВОРЕНО', 80, 70, 60, 71.5),
(2, 2, '2026-10-21', '2026-10-25', 1, 'ПІДТВЕРДЖЕНО', 60, 75, 55, 64.0);

INSERT INTO rental_contract (request_id, contract_number, contract_date, total_price) VALUES
(2, 'RC-2026-001', '2026-10-18', 2800.00);