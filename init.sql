-- ─── Appointment Booking System — DB Init ─────────────────────────────────
-- Run once on first MySQL startup via docker-entrypoint-initdb.d

CREATE DATABASE IF NOT EXISTS appointmentdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE appointmentdb;

-- ── Users ──────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL,
    password   VARCHAR(255)  NOT NULL,
    role       VARCHAR(20)   NOT NULL DEFAULT 'PATIENT',
    phone      VARCHAR(20),
    created_at DATETIME(6),
    updated_at DATETIME(6),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role)
) ENGINE=InnoDB;

-- ── Doctors ────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS doctors (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT        NOT NULL,
    name             VARCHAR(100),
    email            VARCHAR(150),
    phone            VARCHAR(20),
    specialization   VARCHAR(100)  NOT NULL,
    qualification    VARCHAR(200),
    experience       INT           DEFAULT 0,
    consultation_fee DECIMAL(10,2),
    available        TINYINT(1)    DEFAULT 1,
    created_at       DATETIME(6),
    CONSTRAINT uk_doctors_user_id UNIQUE (user_id),
    INDEX idx_doctors_specialization (specialization),
    INDEX idx_doctors_available      (available)
) ENGINE=InnoDB;

-- ── Time Slots ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS time_slots (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id  BIGINT      NOT NULL,
    slot_date  DATE        NOT NULL,
    start_time TIME        NOT NULL,
    end_time   TIME        NOT NULL,
    is_booked  TINYINT(1)  DEFAULT 0,
    INDEX idx_time_slots_doctor_date (doctor_id, slot_date)
) ENGINE=InnoDB;

-- ── Appointments ───────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS appointments (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT      NOT NULL,
    doctor_id  BIGINT      NOT NULL,
    slot_id    BIGINT      NOT NULL,
    status     VARCHAR(20) DEFAULT 'PENDING',
    reason     TEXT,
    notes      TEXT,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    CONSTRAINT uk_appointments_slot UNIQUE (slot_id),
    INDEX idx_appointments_patient (patient_id),
    INDEX idx_appointments_doctor  (doctor_id),
    INDEX idx_appointments_status  (status)
) ENGINE=InnoDB;

-- ── Notifications ──────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT      NOT NULL,
    type       VARCHAR(20) DEFAULT 'EMAIL',
    subject    VARCHAR(255),
    message    TEXT        NOT NULL,
    sent       TINYINT(1)  DEFAULT 0,
    sent_at    DATETIME(6),
    created_at DATETIME(6),
    INDEX idx_notifications_user_sent (user_id, sent)
) ENGINE=InnoDB;

-- NOTE: Admin user seeded by user-service DataInitializer on startup
--       Default credentials → email: admin@clinic.com  password: Admin@123
