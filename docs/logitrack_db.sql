-- =====================================================================
--  LogiTrack - database script (MySQL 8)
--  Creates the schema and loads demo data for the viva.
--  Run:  mysql -u root -p < docs/logitrack_db.sql   (or open in MySQL Workbench and execute)
--
--  Demo logins (passwords are stored as BCrypt hashes):
--    Admin            admin@logitrack.com            / admin123
--    Shipper          shipper@punecomponents.com     / user123
--    Shipper          sneha@deccanfoods.com          / user123
--    Transport owner  ops@swiftcargo.com             / trans123
--    Transport owner  booking@deccanroadways.com     / trans123
--    Transport owner  desk@bharatfreight.com         / trans123
-- =====================================================================

DROP DATABASE IF EXISTS logitrack_db;
CREATE DATABASE logitrack_db;
USE logitrack_db;

-- ---------------------------------------------------------------------
-- users : one login table for all roles
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_on    DATETIME(6),
    last_updated  DATETIME(6),
    full_name     VARCHAR(60)  NOT NULL,
    email         VARCHAR(80)  NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    phone         VARCHAR(15),
    company_name  VARCHAR(80),
    city          VARCHAR(40),
    role          VARCHAR(20)  NOT NULL,          -- ROLE_ADMIN / ROLE_USER / ROLE_TRANSPORTER
    status        BIT(1)       NOT NULL           -- 1 = active, 0 = soft deleted
);

-- ---------------------------------------------------------------------
-- shipments : one shipper (user) -> many shipments
-- ---------------------------------------------------------------------
CREATE TABLE shipments (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_on      DATETIME(6),
    last_updated    DATETIME(6),
    title           VARCHAR(100) NOT NULL,
    cargo_type      VARCHAR(40),
    weight_kg       DOUBLE       NOT NULL,
    quantity        INT          NOT NULL,
    pickup_city     VARCHAR(40)  NOT NULL,
    pickup_address  VARCHAR(255),
    drop_city       VARCHAR(40)  NOT NULL,
    drop_address    VARCHAR(255),
    pickup_date     DATE,
    budget          DOUBLE,
    status          VARCHAR(20)  NOT NULL,        -- OPEN, BOOKED, DISPATCHED, IN_TRANSIT, DELIVERED, CANCELLED
    owner_id        BIGINT       NOT NULL,
    CONSTRAINT fk_shipment_owner FOREIGN KEY (owner_id) REFERENCES users(id)
);

-- ---------------------------------------------------------------------
-- quotations : one shipment -> many quotations
-- business rule: one quotation per transporter per shipment
-- ---------------------------------------------------------------------
CREATE TABLE quotations (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_on      DATETIME(6),
    last_updated    DATETIME(6),
    shipment_id     BIGINT       NOT NULL,
    transporter_id  BIGINT       NOT NULL,
    price           DOUBLE       NOT NULL,
    estimated_days  INT          NOT NULL,
    vehicle_type    VARCHAR(40),
    remarks         VARCHAR(255),
    status          VARCHAR(20)  NOT NULL,        -- PENDING, ACCEPTED, REJECTED
    CONSTRAINT uk_quote_shipment_transporter UNIQUE (shipment_id, transporter_id),
    CONSTRAINT fk_quote_shipment    FOREIGN KEY (shipment_id)    REFERENCES shipments(id),
    CONSTRAINT fk_quote_transporter FOREIGN KEY (transporter_id) REFERENCES users(id)
);

-- ---------------------------------------------------------------------
-- bookings : created from the accepted quotation (1:1 with shipment)
-- ---------------------------------------------------------------------
CREATE TABLE bookings (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_on           DATETIME(6),
    last_updated         DATETIME(6),
    booking_number       VARCHAR(20) UNIQUE,
    shipment_id          BIGINT NOT NULL UNIQUE,
    quotation_id         BIGINT NOT NULL UNIQUE,
    transporter_id       BIGINT NOT NULL,
    agreed_price         DOUBLE NOT NULL,
    vehicle_number       VARCHAR(20),
    vehicle_type         VARCHAR(40),
    vehicle_capacity_kg  DOUBLE,
    driver_name          VARCHAR(60),
    driver_phone         VARCHAR(15),
    dispatched_on        DATETIME(6),
    receiver_name        VARCHAR(60),
    delivered_quantity   INT,
    delivery_remarks     VARCHAR(255),
    delivered_on         DATETIME(6),
    status               VARCHAR(20) NOT NULL,    -- CONFIRMED, DISPATCHED, DELIVERED
    CONSTRAINT fk_booking_shipment    FOREIGN KEY (shipment_id)    REFERENCES shipments(id),
    CONSTRAINT fk_booking_quotation   FOREIGN KEY (quotation_id)   REFERENCES quotations(id),
    CONSTRAINT fk_booking_transporter FOREIGN KEY (transporter_id) REFERENCES users(id)
);

-- ---------------------------------------------------------------------
-- tracking_checkpoints : one booking -> many checkpoints (nodes)
-- ---------------------------------------------------------------------
CREATE TABLE tracking_checkpoints (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_on    DATETIME(6),
    last_updated  DATETIME(6),
    booking_id    BIGINT      NOT NULL,
    sequence_no   INT         NOT NULL,
    name          VARCHAR(60) NOT NULL,
    location      VARCHAR(60),
    reached       BIT(1)      NOT NULL,
    reached_at    DATETIME(6),
    remarks       VARCHAR(255),
    CONSTRAINT fk_checkpoint_booking FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- ---------------------------------------------------------------------
-- invoices : generated on delivery (1:1 with booking)
-- ---------------------------------------------------------------------
CREATE TABLE invoices (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_on      DATETIME(6),
    last_updated    DATETIME(6),
    invoice_number  VARCHAR(30) UNIQUE,
    booking_id      BIGINT NOT NULL UNIQUE,
    amount          DOUBLE NOT NULL,
    tax_percent     DOUBLE,
    tax_amount      DOUBLE,
    total_amount    DOUBLE NOT NULL,
    issued_on       DATE,
    payment_status  VARCHAR(20) NOT NULL,         -- UNPAID, PAID
    CONSTRAINT fk_invoice_booking FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- =====================================================================
--  SAMPLE DATA
-- =====================================================================

-- passwords: admin123 / user123 / trans123 (BCrypt)
INSERT INTO users (id, created_on, last_updated, full_name, email, password, phone, company_name, city, role, status) VALUES
(1, '2026-11-25 10:00:00', '2026-11-25 10:00:00', 'LogiTrack Admin', 'admin@logitrack.com',
    '$2a$10$Fy0ydYe8eCkAPq2JhaI/quCBbpjFuVbgUy9qOQbTPQASIVmcfyxn6', '9800000001', 'LogiTrack', 'Pune', 'ROLE_ADMIN', 1),
(2, '2026-11-26 10:00:00', '2026-11-26 10:00:00', 'Rahul Deshpande', 'shipper@punecomponents.com',
    '$2a$10$/EeXiLvv3.hSS/Gh106BkOjntlkCkeht0bVmA/0W6347Rb/ejv0La', '9822000002', 'Pune Components Pvt. Ltd.', 'Pune', 'ROLE_USER', 1),
(3, '2026-11-27 10:00:00', '2026-11-27 10:00:00', 'Sneha Kulkarni', 'sneha@deccanfoods.com',
    '$2a$10$/EeXiLvv3.hSS/Gh106BkOjntlkCkeht0bVmA/0W6347Rb/ejv0La', '9820000003', 'Deccan Foods', 'Mumbai', 'ROLE_USER', 1),
(4, '2026-11-26 11:00:00', '2026-11-26 11:00:00', 'Vikram Patil', 'ops@swiftcargo.com',
    '$2a$10$XQoWTOhHYDeEy3avEZz.ruMMSA/BD66AwYoe6Bxe.RUEkZZL5jth.', '9850000004', 'Swift Cargo Movers', 'Pune', 'ROLE_TRANSPORTER', 1),
(5, '2026-11-26 12:00:00', '2026-11-26 12:00:00', 'Imran Shaikh', 'booking@deccanroadways.com',
    '$2a$10$XQoWTOhHYDeEy3avEZz.ruMMSA/BD66AwYoe6Bxe.RUEkZZL5jth.', '9848000005', 'Deccan Roadways', 'Hyderabad', 'ROLE_TRANSPORTER', 1),
(6, '2026-11-26 13:00:00', '2026-11-26 13:00:00', 'Suresh Reddy', 'desk@bharatfreight.com',
    '$2a$10$XQoWTOhHYDeEy3avEZz.ruMMSA/BD66AwYoe6Bxe.RUEkZZL5jth.', '9860000006', 'Bharat Freight Lines', 'Solapur', 'ROLE_TRANSPORTER', 1);

INSERT INTO shipments (id, created_on, last_updated, title, cargo_type, weight_kg, quantity, pickup_city, pickup_address,
                       drop_city, drop_address, pickup_date, budget, status, owner_id) VALUES
-- demo shipment from the project plan: 3 quotations waiting (25,000 / 22,000 / 27,000)
(1, '2026-12-12 09:30:00', '2026-12-12 09:30:00', 'Engineering components', 'Machinery / Components', 8000, 120,
    'Pune', 'Plot 14, MIDC Bhosari', 'Hyderabad', 'Unit 7, Gachibowli Industrial Area', '2026-12-22', 26000, 'OPEN', 2),
-- open request with no quotation yet (for the transporter demo)
(2, '2026-12-13 11:00:00', '2026-12-13 11:00:00', 'Packaged food cartons', 'FMCG', 3500, 400,
    'Mumbai', 'Warehouse 3, Bhiwandi', 'Bengaluru', 'DC 2, Hoskote', '2026-12-24', 30000, 'OPEN', 3),
-- completed earlier
(3, '2026-12-01 10:00:00', '2026-12-03 18:30:00', 'Steel brackets', 'Machinery / Components', 6000, 60,
    'Pune', 'Plot 14, MIDC Bhosari', 'Nagpur', 'Butibori MIDC', '2026-12-02', 20000, 'DELIVERED', 2),
-- currently on the road
(4, '2026-12-09 15:00:00', '2026-12-11 12:00:00', 'Control panels', 'Electronics', 1200, 40,
    'Pune', 'Plot 14, MIDC Bhosari', 'Goa', 'Verna Industrial Estate', '2026-12-11', 16000, 'IN_TRANSIT', 2);

INSERT INTO quotations (id, created_on, last_updated, shipment_id, transporter_id, price, estimated_days, vehicle_type, remarks, status) VALUES
(1, '2026-12-12 12:00:00', '2026-12-12 12:00:00', 1, 4, 25000, 3, 'Truck (10 T)', 'Loading included', 'PENDING'),
(2, '2026-12-12 13:00:00', '2026-12-12 13:00:00', 1, 5, 22000, 3, 'Truck (10 T)', 'GPS-enabled truck, return load available', 'PENDING'),
(3, '2026-12-12 14:00:00', '2026-12-12 14:00:00', 1, 6, 27000, 2, 'Truck (16 T)', 'Express delivery in 2 days', 'PENDING'),
(4, '2026-12-01 12:00:00', '2026-12-01 16:00:00', 3, 4, 18000, 2, 'Truck (10 T)', NULL, 'ACCEPTED'),
(5, '2026-12-01 13:00:00', '2026-12-01 16:00:00', 3, 6, 19500, 2, 'Truck (10 T)', NULL, 'REJECTED'),
(6, '2026-12-09 17:00:00', '2026-12-10 10:00:00', 4, 5, 15000, 2, 'Pickup (3.5 T)', 'Fragile handling', 'ACCEPTED');

INSERT INTO bookings (id, created_on, last_updated, booking_number, shipment_id, quotation_id, transporter_id, agreed_price,
                      vehicle_number, vehicle_type, vehicle_capacity_kg, driver_name, driver_phone, dispatched_on,
                      receiver_name, delivered_quantity, delivery_remarks, delivered_on, status) VALUES
(1, '2026-12-01 16:00:00', '2026-12-03 18:30:00', 'LT-BK-00001', 3, 4, 4, 18000,
    'MH 12 AB 1234', 'Truck (10 T)', 10000, 'Ramesh Jadhav', '9822012345', '2026-12-02 08:00:00',
    'Anil Kale', 60, 'Received in good condition', '2026-12-03 18:30:00', 'DELIVERED'),
(2, '2026-12-10 10:00:00', '2026-12-11 12:00:00', 'LT-BK-00002', 4, 6, 5, 15000,
    'TS 09 XY 4321', 'Pickup (3.5 T)', 3500, 'Salim Khan', '9848012345', '2026-12-11 07:30:00',
    NULL, NULL, NULL, NULL, 'DISPATCHED');

INSERT INTO tracking_checkpoints (id, created_on, last_updated, booking_id, sequence_no, name, location, reached, reached_at, remarks) VALUES
(1, '2026-12-02 08:00:00', '2026-12-02 08:30:00', 1, 1, 'Picked up',              'Pune',       1, '2026-12-02 08:30:00', 'Loaded 60 boxes'),
(2, '2026-12-02 08:00:00', '2026-12-02 15:00:00', 1, 2, 'In transit',             'Aurangabad', 1, '2026-12-02 15:00:00', NULL),
(3, '2026-12-02 08:00:00', '2026-12-03 09:00:00', 1, 3, 'In transit',             'Amravati',   1, '2026-12-03 09:00:00', NULL),
(4, '2026-12-02 08:00:00', '2026-12-03 17:45:00', 1, 4, 'Arrived at destination', 'Nagpur',     1, '2026-12-03 17:45:00', NULL),
(5, '2026-12-11 07:30:00', '2026-12-11 08:00:00', 2, 1, 'Picked up',              'Pune',       1, '2026-12-11 08:00:00', NULL),
(6, '2026-12-11 07:30:00', '2026-12-11 12:00:00', 2, 2, 'In transit',             'Kolhapur',   1, '2026-12-11 12:00:00', 'On schedule'),
(7, '2026-12-11 07:30:00', '2026-12-11 07:30:00', 2, 3, 'In transit',             'Belagavi',   0, NULL, NULL),
(8, '2026-12-11 07:30:00', '2026-12-11 07:30:00', 2, 4, 'Arrived at destination', 'Goa',        0, NULL, NULL);

INSERT INTO invoices (id, created_on, last_updated, invoice_number, booking_id, amount, tax_percent, tax_amount, total_amount, issued_on, payment_status) VALUES
(1, '2026-12-03 18:30:00', '2026-12-04 10:00:00', 'LT-INV-00001', 1, 18000, 18, 3240, 21240, '2026-12-03', 'PAID');

-- quick check
SELECT id, full_name, email, role FROM users;
