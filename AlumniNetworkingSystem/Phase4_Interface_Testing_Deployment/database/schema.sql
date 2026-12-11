-- ==============================================================
-- College Alumni Networking System - MySQL Database Schema
-- Phase 3/4 Database Design
-- ==============================================================

CREATE DATABASE IF NOT EXISTS alumni_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE alumni_db;

-- 1. Credentials and Authentication Table
DROP TABLE IF EXISTS alumni_credentials;
CREATE TABLE alumni_credentials (
    username VARCHAR(50) PRIMARY KEY,
    password_hash VARCHAR(64) NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Alumni Profile Records Table
DROP TABLE IF EXISTS alumni_profiles;
CREATE TABLE alumni_profiles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    graduation_year INT NOT NULL,
    department VARCHAR(50) NOT NULL,
    occupation VARCHAR(100) NOT NULL,
    company VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_credentials FOREIGN KEY (username)
        REFERENCES alumni_credentials(username)
        ON DELETE CASCADE
);

-- 3. Announcements Table
DROP TABLE IF EXISTS announcements;
CREATE TABLE announcements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    post_date DATE NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Events Table
DROP TABLE IF EXISTS events;
CREATE TABLE events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    event_date DATE NOT NULL,
    location VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==============================================================
-- Initial Seed Data
-- ==============================================================

-- Administrator User
INSERT INTO alumni_credentials (username, password_hash, is_admin, is_verified) VALUES
('admin', 'e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7', TRUE, TRUE);

INSERT INTO alumni_profiles (username, full_name, email, graduation_year, department, occupation, company) VALUES
('admin', 'Placement Cell Officer', 'admin@college.edu', 2000, 'Administration', 'Head of Alumni Relations', 'College Administration');

-- Verified Alumni
INSERT INTO alumni_credentials (username, password_hash, is_admin, is_verified) VALUES
('ananya', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('rahul', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('divya', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('karthik', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('meera', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('sanjay', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('priya_s', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('arjun_v', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('sneha_k', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('rohit_sharma', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('tanvi_m', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('vikas_j', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, TRUE),
('fatima', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, FALSE),
('birla', '959ca57410fe40b6c8b717e142f72982cb4611f2ce2ccd9c72de343122b365c6', FALSE, FALSE),
('deepak_p', '2ac4757802ddfa9540f285b04d7ba282b55f206b9a4700c11010ebc410cdb4ab', FALSE, FALSE);

INSERT INTO alumni_profiles (username, full_name, email, graduation_year, department, occupation, company) VALUES
('ananya', 'Ananya Rao', 'ananya@mail.com', 2018, 'MCA', 'Senior Software Engineer', 'Infosys, Bengaluru'),
('rahul', 'Rahul Menon', 'rahul@mail.com', 2016, 'MCA', 'Engineering Manager', 'Flipkart, Bengaluru'),
('divya', 'Divya Shetty', 'divya@mail.com', 2020, 'MBA', 'Senior Product Analyst', 'Swiggy, Bengaluru'),
('karthik', 'Karthik Gowda', 'karthik@mail.com', 2015, 'MCA', 'Founder & CTO', 'Agrotech AI, Kolar'),
('meera', 'Meera Nair', 'meera@mail.com', 2019, 'BCA', 'Staff Data Scientist', 'Wipro, Chennai'),
('sanjay', 'Sanjay Kumar', 'sanjay@mail.com', 2021, 'MCA', 'Lead QA Automation Engineer', 'TCS, Mysuru'),
('priya_s', 'Priya Sundaram', 'priya.s@mail.com', 2018, 'MCA', 'Solutions Architect', 'AWS, Bengaluru'),
('arjun_v', 'Arjun Varma', 'arjun.v@mail.com', 2017, 'MBA', 'Investment Vice President', 'Goldman Sachs, Mumbai'),
('sneha_k', 'Sneha Kulkarni', 'sneha.k@mail.com', 2022, 'MCA', 'Full Stack Developer', 'Zerodha, Bengaluru'),
('rohit_sharma', 'Rohit Sharma', 'rohit.s@mail.com', 2019, 'BCA', 'Lead UX Designer', 'Adobe, Noida'),
('tanvi_m', 'Tanvi Mukhopadhyay', 'tanvi.m@mail.com', 2020, 'MCA', 'Cybersecurity Specialist', 'Cisco, Bengaluru'),
('vikas_j', 'Vikas Joshi', 'vikas.j@mail.com', 2015, 'MCA', 'Director of Engineering', 'PhonePe, Bengaluru'),
('fatima', 'Fatima Sheikh', 'fatima@mail.com', 2023, 'MCA', 'Cloud Engineer', 'Microsoft, Hyderabad'),
('birla', 'Aditya Birla', 'aditya.birla@mail.com', 2024, 'MCA', 'Technology Consultant', 'PwC, Bengaluru'),
('deepak_p', 'Deepak Patel', 'deepak.p@mail.com', 2023, 'BCA', 'AI Research Associate', 'IISc Hub, Bengaluru');

-- Campus Events
INSERT INTO events (title, event_date, location) VALUES
('Annual Alumni Homecoming & Gala Dinner 2026', '2026-12-20', 'Main Campus Amphitheatre'),
('Tech Panel: Generative AI & LLMs in Production', '2026-11-15', 'Virtual (Google Meet)'),
('Startup Pitch Sprint & Venture Mentorship', '2026-11-28', 'Campus Innovation Hub'),
('Global Alumni Mentorship Day & Mock Interviews', '2026-12-05', 'Online & Seminar Hall 2'),
('Women in Tech Leadership Roundtable', '2026-12-12', 'Online Webinar'),
('10-Year Milestone Reunion: Batch of 2016', '2026-12-27', 'College Heritage Banquet Hall');

-- College Announcements
INSERT INTO announcements (title, post_date, content) VALUES
('Annual Alumni Meet 2026 Registrations Open', '2026-10-15', 'Join us back on campus for grand batch reunions, department tours, and celebratory dinner.'),
('Final Year Student Mentorship Drive 2026', '2026-10-22', 'Alumni with 2+ years of industry experience are invited to mentor final year students for mock interviews and career planning.'),
('Campus Placement Alumni Referral Channel Launched', '2026-10-28', 'Alumni looking to hire talent from their alma mater can now post direct hiring referrals and opening links through the placement cell.'),
('Digital Library & IEEE Research Access for Alumni', '2026-11-01', 'All verified alumni now receive complimentary off-campus digital library access and international research journal subscriptions.');
