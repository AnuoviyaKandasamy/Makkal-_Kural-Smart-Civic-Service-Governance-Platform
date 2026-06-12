-- =======================================================
-- Makkal Kural - Civic Governance Portal
-- Enterprise Grade Optimized Database Schema
-- =======================================================

CREATE DATABASE IF NOT EXISTS makkal_kural CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE makkal_kural;

-- 1. DEPARTMENTS
CREATE TABLE IF NOT EXISTS departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. ZONES & WARDS
CREATE TABLE IF NOT EXISTS zones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS wards (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ward_number VARCHAR(20) NOT NULL,
    zone_id INT,
    FOREIGN KEY (zone_id) REFERENCES zones(id) ON DELETE CASCADE,
    UNIQUE(ward_number, zone_id)
);

-- 3. USERS
CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(120)  NOT NULL,
    email         VARCHAR(180)  NOT NULL UNIQUE,
    role          ENUM('CITIZEN','STAFF','ADMIN') NOT NULL DEFAULT 'CITIZEN',
    password      VARCHAR(255)  NOT NULL,
    phone         VARCHAR(20),
    address       TEXT,
    government_id VARCHAR(60),
    department_id INT,
    zone_id       INT,
    ward_id       INT,
    is_available  BOOLEAN NOT NULL DEFAULT TRUE,
    last_login    DATETIME,
    status        ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    security_q1   VARCHAR(255),
    security_a1   VARCHAR(255),
    security_q2   VARCHAR(255),
    security_a2   VARCHAR(255),
    security_q3   VARCHAR(255),
    security_a3   VARCHAR(255),
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (zone_id) REFERENCES zones(id),
    FOREIGN KEY (ward_id) REFERENCES wards(id)
);

-- 4. COMPLAINTS
CREATE TABLE IF NOT EXISTS complaints (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    title          VARCHAR(200) NOT NULL,
    category       VARCHAR(100) NOT NULL,
    description    TEXT NOT NULL,
    location       VARCHAR(300),
    latitude       DECIMAL(10,7),
    longitude      DECIMAL(10,7),
    priority       ENUM('LOW','MEDIUM','HIGH','URGENT') DEFAULT 'MEDIUM',
    status         ENUM('OPEN','ASSIGNED','IN_PROGRESS','RESOLVED','REJECTED','ESCALATED','CLOSED') DEFAULT 'OPEN',
    image_path     VARCHAR(500),
    department_id  INT,
    zone_id        INT,
    ward_id        INT,
    assigned_to    INT,
    assigned_date  DATETIME,
    completed_date DATETIME,
    ai_category    VARCHAR(100),
    ai_priority    VARCHAR(50),
    ai_sentiment   VARCHAR(50),
    ai_summary     TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (assigned_to) REFERENCES users(id),
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (zone_id) REFERENCES zones(id),
    FOREIGN KEY (ward_id) REFERENCES wards(id)
);

-- 5. COMPLAINT HISTORY / ACTIVITY LOGS
CREATE TABLE IF NOT EXISTS complaint_history (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL,
    changed_by   INT NOT NULL,
    old_status   VARCHAR(50),
    new_status   VARCHAR(50),
    remarks      TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE,
    FOREIGN KEY (changed_by) REFERENCES users(id)
);

-- 6. NOTIFICATIONS
CREATE TABLE IF NOT EXISTS notifications (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    title       VARCHAR(200),
    message     TEXT,
    type        ENUM('INFO', 'SUCCESS', 'WARNING', 'DANGER') DEFAULT 'INFO',
    is_read     BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 7. FEEDBACK
CREATE TABLE IF NOT EXISTS feedback (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    complaint_id INT NOT NULL UNIQUE,
    user_id      INT NOT NULL,
    rating       INT CHECK (rating >= 1 AND rating <= 5),
    comments     TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 8. AUDIT LOGS
CREATE TABLE IF NOT EXISTS audit_logs (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT,
    action      VARCHAR(255) NOT NULL,
    entity_type VARCHAR(50),
    entity_id   INT,
    old_value   JSON,
    new_value   JSON,
    ip_address  VARCHAR(45),
    user_agent  TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 9. EMAIL LOGS
CREATE TABLE IF NOT EXISTS email_logs (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    recipient   VARCHAR(180) NOT NULL,
    subject     VARCHAR(255) NOT NULL,
    template    VARCHAR(100),
    status      ENUM('PENDING', 'SENT', 'FAILED') DEFAULT 'PENDING',
    error_msg   TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- INDEXING
CREATE INDEX idx_comp_status ON complaints(status);
CREATE INDEX idx_comp_user ON complaints(user_id);
CREATE INDEX idx_notif_user ON notifications(user_id, is_read);
CREATE INDEX idx_audit_user ON audit_logs(user_id);

-- SEED DATA
INSERT IGNORE INTO departments (id, name) VALUES
(1, 'Sanitation'), (2, 'Roads'), (3, 'Water Supply'), (4, 'Electricity'), (5, 'Public Health');

INSERT IGNORE INTO zones (id, name) VALUES
(1, 'North Zone'), (2, 'South Zone'), (3, 'East Zone'), (4, 'West Zone');

INSERT IGNORE INTO wards (id, ward_number, zone_id) VALUES
(1, 'W-001', 1), (2, 'W-002', 1), (3, 'W-003', 2);

-- Default admin (Password: Admin@123)
INSERT IGNORE INTO users (name, email, role, password, status)
VALUES ('Administrator', 'admin@makkalkural.gov.in', 'ADMIN', '$2a$10$7EqJtq98hPqEX7fNZaFWoOa1ml6lFnUHkT7lx6U8ELV5Lf9yiqfIe', 'ACTIVE');