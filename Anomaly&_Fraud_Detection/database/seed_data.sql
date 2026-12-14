-- ============================================================
-- Optional Seed Data for MPLAD Fraud Detection
-- Note: The Spring Boot backend also auto-seeds sample data
-- on first startup via DataInitializer.java if tables are empty.
-- ============================================================

USE mplad_fraud_db;

INSERT IGNORE INTO constituencies (name, state, mp_name, total_budget_allocated) VALUES
('Pune', 'Maharashtra', 'Murlidhar Mohol', 50000000.0),
('Varanasi', 'Uttar Pradesh', 'Narendra Modi', 50000000.0),
('Jaipur Rural', 'Rajasthan', 'Rao Rajendra Singh', 50000000.0),
('Bengaluru South', 'Karnataka', 'Tejasvi Surya', 50000000.0);

INSERT IGNORE INTO vendors (name, gst_number, registration_state, risk_flag) VALUES
('Apex Infra Builders', '27AABCA1234F1Z5', 'Maharashtra', FALSE),
('Ganga Civil Works', '09AABCG5678K1Z2', 'Uttar Pradesh', FALSE),
('Rapid Road Contractors', '08AABCR9999M1Z9', 'Rajasthan', TRUE),
('Deccan Solar Solutions', '29AABCD4321P1Z1', 'Karnataka', FALSE);
