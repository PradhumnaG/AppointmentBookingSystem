-- ─── Appointment Booking System — DB Init ────────────────────────────────────

CREATE DATABASE IF NOT EXISTS appointmentdb;
USE appointmentdb;

-- Users
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('PATIENT','DOCTOR','ADMIN') NOT NULL DEFAULT 'PATIENT',
    phone      VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role  (role)
);

-- Doctors
CREATE TABLE IF NOT EXISTS doctors (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT NOT NULL UNIQUE,
    specialization VARCHAR(100) NOT NULL,
    qualification  VARCHAR(200),
    experience     INT DEFAULT 0,
    consultation_fee DECIMAL(10,2),
    available      BOOLEAN DEFAULT TRUE,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_specialization (specialization),
    INDEX idx_available      (available),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Time Slots
CREATE TABLE IF NOT EXISTS time_slots (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id  BIGINT NOT NULL,
    slot_date  DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time   TIME NOT NULL,
    is_booked  BOOLEAN DEFAULT FALSE,
    INDEX idx_doctor_date (doctor_id, slot_date),
    FOREIGN KEY (doctor_id) REFERENCES doctors(id)
);

-- Appointments
CREATE TABLE IF NOT EXISTS appointments (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id   BIGINT NOT NULL,
    doctor_id    BIGINT NOT NULL,
    slot_id      BIGINT NOT NULL UNIQUE,
    status       ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED') DEFAULT 'PENDING',
    reason       TEXT,
    notes        TEXT,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_patient (patient_id),
    INDEX idx_doctor  (doctor_id),
    INDEX idx_status  (status),
    FOREIGN KEY (patient_id) REFERENCES users(id),
    FOREIGN KEY (doctor_id)  REFERENCES doctors(id),
    FOREIGN KEY (slot_id)    REFERENCES time_slots(id)
);

-- Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    type       ENUM('EMAIL','SMS','PUSH') DEFAULT 'EMAIL',
    subject    VARCHAR(255),
    message    TEXT NOT NULL,
    sent       BOOLEAN DEFAULT FALSE,
    sent_at    TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_sent (user_id, sent)
);

-- ─── Seed Admin User (password: Admin@123) ─────────────────────────────────
INSERT IGNORE INTO users (name, email, password, role, phone) VALUES
('Admin', 'admin@clinic.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'ADMIN', '9000000000');
