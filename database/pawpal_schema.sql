-- ============================================================
-- PawPal Veterinary Clinic - XAMPP MySQL Database Schema
-- Database name: pawpal
-- Import this file in phpMyAdmin or run via MySQL CLI.
-- Note: All initial sample data is placed here (not hardcoded
-- in the Java source code).
-- ============================================================

CREATE DATABASE IF NOT EXISTS pawpal
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pawpal;

-- 1. USERS table (authentication for Admin, Doctor, Owner)
CREATE TABLE IF NOT EXISTS users (
    email         VARCHAR(100) PRIMARY KEY,
    password_hash VARCHAR(64)  NOT NULL,
    role          VARCHAR(10)  NOT NULL,   -- ADMIN, DOCTOR, OWNER
    full_name     VARCHAR(100) NOT NULL,
    subtitle      VARCHAR(120) DEFAULT '',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. DOCTORS table (separate table for veterinarians)
--    approved = 1 -> active/approved clinic doctor
--    approved = 0 -> pending doctor signup awaiting admin approval
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_email    VARCHAR(100) UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    specialty     VARCHAR(100) NOT NULL,
    distance_km   DOUBLE       DEFAULT 2.0,
    rating        DOUBLE       DEFAULT 4.5,
    color_index   INT          DEFAULT 0,
    active        TINYINT(1)   DEFAULT 1,
    approved      TINYINT(1)   DEFAULT 1,
    phone         VARCHAR(30)  DEFAULT '',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doctors_user
        FOREIGN KEY (user_email) REFERENCES users(email)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 3. OWNERS table (separate table for pet owners)
CREATE TABLE IF NOT EXISTS owners (
    owner_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_email    VARCHAR(100) UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(30)  DEFAULT '',
    address       VARCHAR(200) DEFAULT '',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_owners_user
        FOREIGN KEY (user_email) REFERENCES users(email)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 4. PATIENTS table (separate table for pets / clinic patients)
CREATE TABLE IF NOT EXISTS patients (
    patient_id    VARCHAR(30)  PRIMARY KEY,
    owner_id      INT          NULL,
    owner_name    VARCHAR(100) NOT NULL,
    name          VARCHAR(60)  NOT NULL,
    species       VARCHAR(15)  NOT NULL,   -- DOG, CAT, BUNNY
    breed         VARCHAR(60)  DEFAULT '',
    age           VARCHAR(40)  DEFAULT '',
    mood          VARCHAR(60)  DEFAULT 'Happy & playful',
    activity_min  INT          DEFAULT 0,
    goal_min      INT          DEFAULT 60,
    vaccines      VARCHAR(60)  DEFAULT 'Not set',
    deworm        VARCHAR(60)  DEFAULT 'Not set',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_patients_owner_name (owner_name),
    CONSTRAINT fk_patients_owner
        FOREIGN KEY (owner_id) REFERENCES owners(owner_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. APPOINTMENTS table (links patients and doctors)
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id     VARCHAR(30)  NOT NULL,
    doctor_id      INT          NULL,
    place          VARCHAR(100) DEFAULT NULL,
    appt_date      VARCHAR(30)  NOT NULL,
    appt_time      VARCHAR(20)  NOT NULL,
    reason         VARCHAR(80)  NOT NULL,
    issue          TEXT,
    status         VARCHAR(15)  NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, DECLINED
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_appt_doctor_slot (doctor_id, appt_date, appt_time),
    INDEX idx_appt_patient (patient_id),
    CONSTRAINT fk_appt_patient
        FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_appt_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. MEDICAL NOTES table (written by doctors for patients)
CREATE TABLE IF NOT EXISTS medical_notes (
    note_id        INT AUTO_INCREMENT PRIMARY KEY,
    patient_id     VARCHAR(30)  NOT NULL,
    doctor_id      INT          NULL,
    doctor_name    VARCHAR(100) NOT NULL,
    note_date      VARCHAR(30)  NOT NULL,
    note_text      TEXT         NOT NULL,
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notes_patient (patient_id),
    CONSTRAINT fk_notes_patient
        FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_notes_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 7. MESSAGES table (chat between owners and doctors)
CREATE TABLE IF NOT EXISTS messages (
    message_id     INT AUTO_INCREMENT PRIMARY KEY,
    sender_email   VARCHAR(100) NOT NULL,
    receiver_email VARCHAR(100) NOT NULL,
    sender_name    VARCHAR(100) NOT NULL,
    receiver_name  VARCHAR(100) NOT NULL,
    body           TEXT         NOT NULL,
    is_read        TINYINT(1)   DEFAULT 0,
    sent_at        TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_msg_pair (sender_email, receiver_email),
    INDEX idx_msg_receiver_unread (receiver_email, is_read),
    CONSTRAINT fk_msg_sender
        FOREIGN KEY (sender_email) REFERENCES users(email)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_msg_receiver
        FOREIGN KEY (receiver_email) REFERENCES users(email)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- OPTIONAL INITIAL SEED DATA (Password for all demos: demo123)
-- SHA-256('demo123') = d3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791
-- ============================================================

INSERT IGNORE INTO users (email, password_hash, role, full_name, subtitle) VALUES
  ('admin@pawpal.local',   'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'ADMIN',  'Fatima Naeem',        'Clinic Admin'),
  ('doctor@pawpal.local',  'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'DOCTOR', 'Dr. Fatima Naeem',    'General & Dental'),
  ('murtaza@pawpal.local', 'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'DOCTOR', 'Dr. Murtaza Qureshi', 'Surgery & Ortho'),
  ('hina@pawpal.local',    'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'DOCTOR', 'Dr. Hina',            'Cats & Exotics'),
  ('owner@pawpal.local',   'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'OWNER',  'Fatima',              'Pet Parent'),
  ('daniel@pawpal.local',  'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'OWNER',  'Daniel Park',         'Owner of Oscar'),
  ('sophia@pawpal.local',  'd3ad9315b7be5dd53b31a273b3b3aba5defe700808305aa16a3062b76658a791', 'OWNER',  'Sophia Chen',         'Owner of Mochi');

INSERT IGNORE INTO owners (user_email, full_name, phone, address) VALUES
  ('owner@pawpal.local',  'Fatima',      '', ''),
  ('daniel@pawpal.local', 'Daniel Park', '', ''),
  ('sophia@pawpal.local', 'Sophia Chen', '', '');

INSERT IGNORE INTO doctors (doctor_id, user_email, full_name, specialty, distance_km, rating, color_index, active, approved, phone) VALUES
  (1, 'doctor@pawpal.local',  'Dr. Fatima Naeem',    'General & Dental', 1.2, 4.9, 0, 1, 1, '0300-1112233'),
  (2, 'murtaza@pawpal.local', 'Dr. Murtaza Qureshi', 'Surgery & Ortho',  2.4, 4.8, 1, 1, 1, '0300-2223344'),
  (3, 'hina@pawpal.local',    'Dr. Hina',            'Cats & Exotics',   3.1, 4.9, 2, 1, 1, '0300-3334455'),
  (4, NULL,                   'Dr. Omar Sheikh',     'Dermatology',      2.0, 4.5, 3, 1, 0, '0300-4445566'),
  (5, NULL,                   'Dr. Zara Anas',       'Feline Medicine',  2.0, 4.5, 4, 1, 0, '0300-5556677');

INSERT IGNORE INTO patients (patient_id, owner_id, owner_name, name, species, breed, age, mood, activity_min, goal_min, vaccines, deworm) VALUES
  ('p1', 1, 'Fatima',       'Bella',  'DOG',   'Golden Retriever',  '3 years, 2 months', 'Happy & playful', 43, 60, 'Up to date',    'Due in 20 days'),
  ('p2', 1, 'Fatima',       'Luna',   'CAT',   'British Shorthair', '2 years',           'Calm & curious',  25, 40, 'Up to date',    'Due in 6 days'),
  ('p3', 1, 'Fatima',       'Coco',   'BUNNY', 'Holland Lop',       '8 months',          'Sleepy & sweet',  18, 30, 'Due in 2 weeks','Not needed'),
  ('p4', 3, 'Sophia Chen',  'Mochi',  'DOG',   'French Bulldog',    '4 years',           'Itchy today',     30, 60, 'Up to date',    'Due in 40 days'),
  ('p5', NULL, 'Clara Hughes', 'Peanut', 'DOG','Pomeranian',        '5 years',           'Limping a bit',   12, 45, 'Up to date',    'Due in 12 days'),
  ('p6', NULL, 'Liam Brooks',  'Max',    'DOG','Labrador',          '6 years',           'Calm',            40, 60, 'Up to date',    'Due in 30 days'),
  ('p7', NULL, 'Nina Patel',   'Rocky',  'DOG','Beagle',            '3 years',           'Recovering',      20, 45, 'Due in 5 days', 'Up to date'),
  ('p8', 2, 'Daniel Park',  'Oscar',  'CAT',   'Tabby Cat',         '1 year',            'Sneezy',          22, 40, 'Up to date',    'Due in 18 days');

INSERT IGNORE INTO appointments (appointment_id, patient_id, doctor_id, place, appt_date, appt_time, reason, issue, status) VALUES
  (1,  'p4', 1,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '9:30 AM',  'Skin Check',        'Itchy skin on the belly for a week',          'APPROVED'),
  (2,  'p1', 1,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '10:00 AM', 'Vet Checkup',       'Annual checkup and ear cleaning',             'APPROVED'),
  (3,  'p5', 1,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '11:00 AM', 'Leg Exam',          'Limping on the back left leg',                'APPROVED'),
  (4,  'p6', 2,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '10:00 AM', 'Dental Check',      'Bad breath and tartar',                       'APPROVED'),
  (5,  'p7', 2,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '11:00 AM', 'Surgery Follow-up', 'Post-surgery follow-up',                      'APPROVED'),
  (6,  'p8', 3,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '9:30 AM',  'Vaccination',       'Annual vaccination',                          'APPROVED'),
  (7,  'p3', 3,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '10:30 AM', 'Weight Check',      'Nail trim and weight check',                  'APPROVED'),
  (8,  'p2', 1,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '10:00 AM', 'Vet Visit',         'Not eating well and hiding since yesterday',  'PENDING'),
  (9,  'p3', 1,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '11:30 AM', 'Vet Visit',         'Front teeth look long, chewing less',         'PENDING'),
  (10, 'p8', 1,    NULL,                 DATE_FORMAT(CURDATE(), '%b %e'), '2:00 PM',  'Vet Visit',         'Sneezing and watery eyes',                    'PENDING'),
  (11, 'p1', NULL, 'Paws & Care Salon',  DATE_FORMAT(DATE_ADD(CURDATE(), INTERVAL 5 DAY), '%b %e'), '2:00 PM', 'Grooming', 'Full groom', 'APPROVED');

INSERT IGNORE INTO medical_notes (note_id, patient_id, doctor_id, doctor_name, note_date, note_text) VALUES
  (1, 'p1', 1, 'Dr. Fatima Naeem', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '%b %e'), 'Mild ear irritation. Clean weekly with the vet-approved solution and skip swimming for 10 days.'),
  (2, 'p2', 3, 'Dr. Hina',         DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '%b %e'), 'Healthy weight. Offer wet food twice daily and keep fresh water nearby.');

INSERT IGNORE INTO messages (message_id, sender_email, receiver_email, sender_name, receiver_name, body, is_read) VALUES
  (1, 'doctor@pawpal.local', 'owner@pawpal.local',  'Dr. Fatima Naeem', 'Fatima',           'Hi Fatima, Bella''s ear looks much better. Keep up the weekly cleaning.', 1),
  (2, 'owner@pawpal.local',  'doctor@pawpal.local', 'Fatima',           'Dr. Fatima Naeem', 'Thank you, doctor! Should we still skip swimming?', 1),
  (3, 'doctor@pawpal.local', 'owner@pawpal.local',  'Dr. Fatima Naeem', 'Fatima',           'Yes, please skip it for 10 days.', 0),
  (4, 'hina@pawpal.local',   'owner@pawpal.local',  'Dr. Hina',         'Fatima',           'Luna''s weight is perfect. Wet food twice a day is enough.', 1),
  (5, 'owner@pawpal.local',  'hina@pawpal.local',   'Fatima',           'Dr. Hina',         'Great, thanks!', 1),
  (6, 'daniel@pawpal.local', 'doctor@pawpal.local', 'Daniel Park',      'Dr. Fatima Naeem', 'Oscar keeps sneezing. Is 2:00 PM available?', 0),
  (7, 'sophia@pawpal.local', 'doctor@pawpal.local', 'Sophia Chen',      'Dr. Fatima Naeem', 'Thank you for the skin check. The cream is working.', 1);
