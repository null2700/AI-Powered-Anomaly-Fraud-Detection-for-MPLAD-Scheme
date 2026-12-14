-- ============================================================
-- MPLAD Anomaly & Fraud Detection - MySQL Database Schema
-- ============================================================
-- Run this script once in MySQL Workbench or MySQL CLI:
--   mysql -u root -p < database/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS mplad_fraud_db;
USE mplad_fraud_db;

-- 1. Users table (for JWT Login & Role-Based Access Control)
-- Roles: ROLE_AUDITOR (full audit access) or ROLE_OFFICER (upload & view)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL
);

-- 2. Constituencies table (MP constituencies receiving MPLAD funds)
CREATE TABLE IF NOT EXISTS constituencies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    state VARCHAR(100) NOT NULL,
    mp_name VARCHAR(100) NOT NULL,
    total_budget_allocated DOUBLE NOT NULL DEFAULT 50000000.0
);

-- 3. Vendors table (Contractors executing MPLAD works)
CREATE TABLE IF NOT EXISTS vendors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    gst_number VARCHAR(30) NOT NULL UNIQUE,
    registration_state VARCHAR(100) NOT NULL,
    risk_flag BOOLEAN NOT NULL DEFAULT FALSE
);

-- 4. MPLAD Works table (Core financial & project records)
CREATE TABLE IF NOT EXISTS mplad_works (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bill_number VARCHAR(50) NOT NULL,
    project_title VARCHAR(200) NOT NULL,
    category VARCHAR(80) NOT NULL,
    allocated_amount DOUBLE NOT NULL,
    actual_spend DOUBLE NOT NULL,
    expected_end_date DATE NOT NULL,
    actual_end_date DATE NULL,
    status VARCHAR(40) NOT NULL,
    constituency_id BIGINT NOT NULL,
    vendor_id BIGINT NOT NULL,
    anomaly_flag BOOLEAN NOT NULL DEFAULT FALSE,
    anomaly_score DOUBLE NOT NULL DEFAULT 0.0,
    anomaly_reason VARCHAR(500) NULL,
    duplicate_flag BOOLEAN NOT NULL DEFAULT FALSE,
    uploaded_by VARCHAR(50) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_work_constituency FOREIGN KEY (constituency_id) REFERENCES constituencies(id),
    CONSTRAINT fk_work_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id)
);

-- 5. Audit Alerts table (Flags raised by duplicate checks or Python AI model)
CREATE TABLE IF NOT EXISTS audit_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_id BIGINT NOT NULL,
    alert_type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message VARCHAR(500) NOT NULL,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    resolved_by VARCHAR(50) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_work FOREIGN KEY (work_id) REFERENCES mplad_works(id) ON DELETE CASCADE
);

-- 6. Audit Run Logs table (History of @Scheduled & manual audit runs)
CREATE TABLE IF NOT EXISTS audit_run_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    run_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    triggered_by VARCHAR(50) NOT NULL,
    total_records_scanned INT NOT NULL,
    duplicates_found INT NOT NULL,
    ai_anomalies_found INT NOT NULL,
    notes VARCHAR(500) NULL
);
