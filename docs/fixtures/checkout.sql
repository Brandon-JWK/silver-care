CREATE DATABASE p03_fixture;
CREATE USER 'p03_app'@'127.0.0.1' IDENTIFIED BY 'p03-local-fixture-only';
GRANT SELECT, INSERT, UPDATE, DELETE ON p03_fixture.* TO 'p03_app'@'127.0.0.1';
USE p03_fixture;
CREATE TABLE client (
 client_id INT PRIMARY KEY AUTO_INCREMENT, full_name VARCHAR(100), email VARCHAR(100), password VARCHAR(100),
 phone VARCHAR(24), address VARCHAR(160), emergency_contact_name VARCHAR(100), emergency_contact_phone VARCHAR(24), medical_info TEXT
);
CREATE TABLE service_category (category_id INT PRIMARY KEY AUTO_INCREMENT, category_name VARCHAR(80), description TEXT);
CREATE TABLE service (
 service_id INT PRIMARY KEY AUTO_INCREMENT, service_name VARCHAR(120), description TEXT, price DECIMAL(10,2),
 category_id INT, image_path VARCHAR(160)
);
CREATE TABLE caregiver (caregiver_id INT PRIMARY KEY AUTO_INCREMENT);
CREATE TABLE feedback (feedback_id INT PRIMARY KEY AUTO_INCREMENT, client_id INT, service_id INT, rating INT, comments TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE booking (
 booking_id INT PRIMARY KEY AUTO_INCREMENT, client_id INT, status VARCHAR(32), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 scheduled_date DATE, scheduled_time TIME, gst_rate DECIMAL(6,4), remarks VARCHAR(255), caregiver_id INT, promo_id INT,
 subtotal DECIMAL(10,2), discount_amount DECIMAL(10,2), gst_amount DECIMAL(10,2), total_amount DECIMAL(10,2),
 payment_status VARCHAR(32), payment_ref VARCHAR(160), paid_at DATETIME
);
CREATE TABLE booking_details (
 detail_id INT PRIMARY KEY AUTO_INCREMENT, booking_id INT, service_id INT, quantity INT DEFAULT 1, unit_price DECIMAL(10,2)
);
CREATE TABLE promotion (
 promo_id INT PRIMARY KEY AUTO_INCREMENT, promo_code VARCHAR(64), title VARCHAR(100), description TEXT, start_date DATE,
 end_date DATE, is_active INT, discount_type VARCHAR(12), discount_value DECIMAL(10,2), min_subtotal DECIMAL(10,2),
 banner_text VARCHAR(120), banner_image_path VARCHAR(180), theme_primary VARCHAR(20), theme_accent VARCHAR(20)
);
CREATE TABLE service_status (
 booking_id INT PRIMARY KEY, status VARCHAR(32), updated_at DATETIME
);
INSERT INTO client (full_name,email,password,phone,address)
 VALUES ('Fictional Review Client','p03-fixture@example.invalid','p03-demo-login','00000000','Fictional address');
INSERT INTO service_category VALUES (1,'Fictional Care','Synthetic review category');
INSERT INTO service VALUES (1,'Fictional Home Visit','Synthetic review service',100.00,1,NULL);
INSERT INTO caregiver VALUES (1);
