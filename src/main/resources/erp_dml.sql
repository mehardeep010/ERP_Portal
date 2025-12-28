-- ==========================================
-- 1. SETUP AUTH DATABASE
-- ==========================================
USE auth_db;

-- Clean up old data to avoid duplicates
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE users_auth;
SET FOREIGN_KEY_CHECKS = 1;

-- Reset Auto Increment so IDs start at 1
ALTER TABLE users_auth AUTO_INCREMENT = 1;

-- Insert Users
-- NOTE: The password for ALL users is: "pass123"
-- Hash used: $2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96pXa/0X7J6.p3gJ.K/P9.q

INSERT INTO users_auth (user_id, username, role, password_hash, status) VALUES 
(1, 'admin', 'ADMIN', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96pXa/0X7J6.p3gJ.K/P9.q', 'ACTIVE'),
(2, 'sambuddho', 'INSTRUCTOR', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96pXa/0X7J6.p3gJ.K/P9.q', 'ACTIVE'),
(3, 'anubha', 'INSTRUCTOR', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96pXa/0X7J6.p3gJ.K/P9.q', 'ACTIVE'),
(4, 'kushagra', 'STUDENT', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96pXa/0X7J6.p3gJ.K/P9.q', 'ACTIVE'),
(5, 'mehardeep', 'STUDENT', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96pXa/0X7J6.p3gJ.K/P9.q', 'ACTIVE');

-- ==========================================
-- 2. SETUP ERP DATABASE
-- ==========================================
USE erp_db;

-- Clean up old data
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE grades;
TRUNCATE TABLE enrollments;
TRUNCATE TABLE schedule;
TRUNCATE TABLE sections;
TRUNCATE TABLE courses;
TRUNCATE TABLE instructors;
TRUNCATE TABLE students;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------
-- A. Insert Profiles (Linked to Auth IDs)
-- ------------------------------------------

-- Instructors (Linking to IDs 2 and 3)
INSERT INTO instructors (user_id, name, department) VALUES 
(2, 'Sambuddho Chakravarty', 'CSE'),
(3, 'Anubha Gupta', 'ECE');

-- Students (Linking to IDs 4 and 5)
INSERT INTO students (roll_no, user_id, name, program, branch, year) VALUES 
('2023001', 4, 'Kushagra Agrawal', 'B.Tech', 'CSE', 2023),
('2023002', 5, 'Mehardeep Singh', 'B.Tech', 'ECE', 2023);

-- ------------------------------------------
-- B. Insert Courses
-- ------------------------------------------
INSERT INTO courses (code, title, credits, department) VALUES 
('CSE101', 'Introduction to Java Programming', 4, 'CSE'),
('CSE202', 'Data Structures & Algorithms', 4, 'CSE'),
('ECE201', 'Digital Circuits', 4, 'ECE'),
('DES101', 'Design Thinking', 2, 'DES');

-- ------------------------------------------
-- C. Insert Sections & Schedules
-- ------------------------------------------

-- Section 1: Java (taught by Sambuddho)
INSERT INTO sections (section_id, course_code, section_title_ext, instructor_id, room, capacity, enroll_count, semester, year) VALUES 
(1, 'CSE101', 'A', 2, 'C-01', 60, 0, 'MONSOON', 2025);

INSERT INTO schedule (section_id, day, start_time, end_time) VALUES 
(1, 'MON', '09:00:00', '10:30:00'),
(1, 'WED', '09:00:00', '10:30:00');

-- Section 2: DSA (taught by Sambuddho)
INSERT INTO sections (section_id, course_code, section_title_ext, instructor_id, room, capacity, enroll_count, semester, year) VALUES 
(2, 'CSE202', 'B', 2, 'C-02', 50, 0, 'MONSOON', 2025);

INSERT INTO schedule (section_id, day, start_time, end_time) VALUES 
(2, 'TUE', '11:00:00', '12:30:00'),
(2, 'THU', '11:00:00', '12:30:00');

-- Section 3: Digital Circuits (taught by Anubha)
INSERT INTO sections (section_id, course_code, section_title_ext, instructor_id, room, capacity, enroll_count, semester, year) VALUES 
(3, 'ECE201', 'A', 3, 'C-21', 40, 0, 'MONSOON', 2025);

INSERT INTO schedule (section_id, day, start_time, end_time) VALUES 
(3, 'MON', '14:00:00', '15:30:00');

-- ------------------------------------------
-- D. Insert Enrollments (Register Students)
-- ------------------------------------------

-- Kushagra registers for Java (Sec 1) and Circuits (Sec 3)
INSERT INTO enrollments (student_roll, section_id, status) VALUES 
('2023001', 1, 'ENROLLED'),
('2023001', 3, 'ENROLLED');

-- Mehardeep registers for Java (Sec 1)
INSERT INTO enrollments (student_roll, section_id, status) VALUES 
('2023002', 1, 'ENROLLED');

-- Update Section Counts manually for this seed
UPDATE sections SET enroll_count = 2 WHERE section_id = 1; -- Java
UPDATE sections SET enroll_count = 1 WHERE section_id = 3; -- Circuits

-- ------------------------------------------
-- E. Insert Grades (Optional, for grading test)
-- ------------------------------------------

-- Give Kushagra some marks in Java
-- First get Enrollment ID for Kushagra in Sec 1 (it will be 1 due to auto increment order above)
INSERT INTO grades (enrollment_id, component_name, score, max_score, weightage) VALUES 
(1, 'Midterm', 25.5, 30.0, 30),
(1, 'Quiz 1', 9.0, 10.0, 10);

-- Give Mehardeep some marks in Java (Enrollment ID 3)
INSERT INTO grades (enrollment_id, component_name, score, max_score, weightage) VALUES 
(3, 'Midterm', 28.0, 30.0, 30);