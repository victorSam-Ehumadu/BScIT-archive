-- =====================================================================
--  PHARMACY INVENTORY MANAGEMENT SYSTEM (PIMS)
--  HealthFirst Pharmacy  |  PROGRAMMING 732
--
--  Run this script once before starting the application:
--      mysql -u root -p < database.sql
--  or open it in MySQL Workbench and execute the whole script.
-- =====================================================================

DROP DATABASE IF EXISTS pims_db;
CREATE DATABASE pims_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pims_db;

-- ---------------------------------------------------------------------
-- Table 1: users  (login credentials and roles)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id     INT             NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)     NOT NULL UNIQUE,
    password    VARCHAR(255)    NOT NULL,   -- SHA-256 hash, never plain text
    role        ENUM('Admin','Cashier') NOT NULL DEFAULT 'Cashier',
    full_name   VARCHAR(100)    NOT NULL,
    PRIMARY KEY (user_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 2: suppliers
-- ---------------------------------------------------------------------
CREATE TABLE suppliers (
    supplier_id     INT             NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100)    NOT NULL,
    contact_person  VARCHAR(100),
    phone           VARCHAR(20),
    email           VARCHAR(100),
    address         TEXT,
    PRIMARY KEY (supplier_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 3: medicines  (the core inventory table)
-- ---------------------------------------------------------------------
CREATE TABLE medicines (
    medicine_id         INT             NOT NULL AUTO_INCREMENT,
    name                VARCHAR(150)    NOT NULL,
    company             VARCHAR(100),
    medicine_type       VARCHAR(50),
    price               DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    quantity_in_stock   INT             NOT NULL DEFAULT 0,
    reorder_level       INT             NOT NULL DEFAULT 10,
    expiry_date         DATE,
    supplier_id         INT,
    PRIMARY KEY (medicine_id),
    CONSTRAINT fk_medicine_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_medicine_name (name),
    INDEX idx_medicine_expiry (expiry_date)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 4: sales  (transaction header)
-- ---------------------------------------------------------------------
CREATE TABLE sales (
    sale_id         INT             NOT NULL AUTO_INCREMENT,
    sale_date       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount    DECIMAL(10,2)   NOT NULL DEFAULT 0.00,
    user_id         INT,
    PRIMARY KEY (sale_id),
    CONSTRAINT fk_sale_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_sale_date (sale_date)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 5: sale_items  (normalised line items)
-- ---------------------------------------------------------------------
CREATE TABLE sale_items (
    sale_item_id    INT             NOT NULL AUTO_INCREMENT,
    sale_id         INT             NOT NULL,
    medicine_id     INT,
    quantity_sold   INT             NOT NULL,
    price_at_sale   DECIMAL(10,2)   NOT NULL,
    PRIMARY KEY (sale_item_id),
    CONSTRAINT fk_item_sale
        FOREIGN KEY (sale_id) REFERENCES sales(sale_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_medicine
        FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
--  SAMPLE DATA
-- =====================================================================

-- Passwords below are SHA-256 hashes.
--   admin123 -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   cash123  -> c246650737293ddc18fc357393db78d1ecc9d1fd1af95469115e4a29f983359a
INSERT INTO users (username, password, role, full_name) VALUES
('admin',   '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin',   'System Administrator'),
('manager', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Admin',   'Naledi Khumalo'),
('cashier', 'c246650737293ddc18fc357393db78d1ecc9d1fd1af95469115e4a29f983359a', 'Cashier', 'Sipho Dlamini'),
('cashier2','c246650737293ddc18fc357393db78d1ecc9d1fd1af95469115e4a29f983359a', 'Cashier', 'Ayesha Patel');

INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
('MediSupply SA',        'Thabo Nkosi',    '031 555 0101', 'orders@medisupply.co.za',  '14 Umgeni Road, Durban, 4001'),
('PharmaDirect Pty Ltd', 'Karen Botha',    '011 555 0187', 'sales@pharmadirect.co.za', '88 Rivonia Road, Sandton, 2196'),
('CareChem Distributors','Riaan van Wyk',  '021 555 0143', 'info@carechem.co.za',      '3 Dock Road, Cape Town, 8001'),
('Ubuntu Health Supplies','Zanele Mbeki',  '031 555 0179', 'zanele@ubuntuhealth.co.za','102 Berea Road, Durban, 4001');

-- Expiry dates are relative to the day the script is run, so the Expiry
-- Report always has something meaningful to show.
INSERT INTO medicines (name, company, medicine_type, price, quantity_in_stock, reorder_level, expiry_date, supplier_id) VALUES
('Paracetamol 500mg',    'Adcock Ingram',  'Tablet',    24.50,  320,  50, DATE_ADD(CURDATE(), INTERVAL 420 DAY), 1),
('Ibuprofen 200mg',      'Aspen Pharmacare','Tablet',   38.90,  180,  40, DATE_ADD(CURDATE(), INTERVAL 300 DAY), 1),
('Amoxicillin 250mg',    'Sandoz',         'Capsule',   96.00,   64,  25, DATE_ADD(CURDATE(), INTERVAL 210 DAY), 2),
('Cough Syrup 100ml',    'Adcock Ingram',  'Syrup',     72.25,   45,  20, DATE_ADD(CURDATE(), INTERVAL  25 DAY), 1),
('Vitamin C 1000mg',     'Bettaway',       'Tablet',    59.99,  210,  60, DATE_ADD(CURDATE(), INTERVAL 500 DAY), 3),
('Insulin Glargine',     'Sanofi',         'Injection', 412.00,  12,  15, DATE_ADD(CURDATE(), INTERVAL  18 DAY), 2),
('Hydrocortisone Cream', 'Aspen Pharmacare','Cream',    88.40,    8,  15, DATE_ADD(CURDATE(), INTERVAL 150 DAY), 2),
('Cetirizine 10mg',      'Cipla',          'Tablet',    45.75,  140,  30, DATE_ADD(CURDATE(), INTERVAL 365 DAY), 3),
('Metformin 500mg',      'Merck',          'Tablet',    68.30,   95,  30, DATE_ADD(CURDATE(), INTERVAL 270 DAY), 4),
('Saline Eye Drops',     'Alcon',          'Drops',     54.10,   30,  20, DATE_ADD(CURDATE(), INTERVAL  12 DAY), 3),
('Salbutamol Inhaler',   'GSK',            'Inhaler',  189.00,   22,  10, DATE_ADD(CURDATE(), INTERVAL 240 DAY), 4),
('Omeprazole 20mg',      'Cipla',          'Capsule',   77.60,    0,  25, DATE_ADD(CURDATE(), INTERVAL 330 DAY), 4),
('Antiseptic Ointment',  'Bayer',          'Cream',     63.25,   54,  20, DATE_ADD(CURDATE(), INTERVAL   5 DAY), 1),
('Multivitamin Syrup',   'Pharma Dynamics','Syrup',     81.00,   38,  15, DATE_SUB(CURDATE(), INTERVAL  10 DAY), 3),
('Loratadine 10mg',      'Sandoz',         'Tablet',    49.95,  120,  35, DATE_ADD(CURDATE(), INTERVAL 400 DAY), 2);

-- A few historical sales so the Sales and Item-Wise reports are not empty.
INSERT INTO sales (sale_date, total_amount, user_id) VALUES
(DATE_SUB(NOW(), INTERVAL 5 DAY), 269.35, 3),
(DATE_SUB(NOW(), INTERVAL 3 DAY), 508.00, 3),
(DATE_SUB(NOW(), INTERVAL 1 DAY), 233.14, 4),
(NOW(),                           192.90, 3);

INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale) VALUES
(1, 1,  5,  24.50),
(1, 4,  2,  72.25),
(1, 10, 1,  54.10),
(2, 6,  1, 412.00),
(2, 11, 1, 189.00),
(3, 2,  3,  38.90),
(3, 5,  1,  59.99),
(3, 8,  1,  45.75),
(4, 3,  2,  96.00),
(4, 9,  1,  68.30);

-- Keep stock consistent with the sample sales above.
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 5 WHERE medicine_id = 1;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 3 WHERE medicine_id = 2;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 2 WHERE medicine_id = 3;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 2 WHERE medicine_id = 4;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 1 WHERE medicine_id = 5;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 1 WHERE medicine_id = 6;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 1 WHERE medicine_id = 8;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 1 WHERE medicine_id = 9;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 1 WHERE medicine_id = 10;
UPDATE medicines SET quantity_in_stock = quantity_in_stock - 1 WHERE medicine_id = 11;

-- Quick verification
SELECT 'Users'     AS table_name, COUNT(*) AS records FROM users
UNION ALL SELECT 'Suppliers',  COUNT(*) FROM suppliers
UNION ALL SELECT 'Medicines',  COUNT(*) FROM medicines
UNION ALL SELECT 'Sales',      COUNT(*) FROM sales
UNION ALL SELECT 'Sale Items', COUNT(*) FROM sale_items;
