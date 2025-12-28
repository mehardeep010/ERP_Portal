CREATE DATABASE IF NOT EXISTS auth_db;
USE auth_db;

CREATE TABLE users_auth (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    role ENUM('STUDENT', 'INSTRUCTOR', 'ADMIN') NOT NULL,
    password_hash VARCHAR(140) NOT NULL,
    status ENUM('ACTIVE', 'LOCKED', 'INACTIVE') DEFAULT 'ACTIVE' NOT NULL,
    last_login DATETIME,
    failed_attempts INT DEFAULT 0 NOT NULL
);

CREATE TABLE password_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    old_hash VARCHAR(140) NOT NULL,
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users_auth(user_id)
);

CREATE DATABASE IF NOT EXISTS erp_db;
USE erp_db;

CREATE TABLE students (
    roll_no VARCHAR(20) PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL, -- extra
    program ENUM('B.Tech','M.Tech','PHD') NOT NULL,
    branch VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES auth_db.users_auth(user_id) ON DELETE CASCADE
);

-- CREATE TABLE programs (
--     program_id INT AUTO_INCREMENT PRIMARY KEY,
--     program ENUM('B.Tech','M.Tech','PHD') NOT NULL,
--     branch VARCHAR(50) NOT NULL
-- )

CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    name VARCHAR(50) NOT NULL, -- extra
    department VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES auth_db.users_auth(user_id) ON DELETE CASCADE
);

CREATE TABLE courses (
    code VARCHAR(20) PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    credits INT NOT NULL,
    department VARCHAR(50) NOT NULL -- extra
);

-- Prerequisites (Optional but good for structure)
-- CREATE TABLE prerequisites (
--    course_id INT NOT NULL,
--    prereq_id INT NOT NULL,
--    PRIMARY KEY (course_id, prereq_id),
--    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
--    FOREIGN KEY (prereq_id) REFERENCES courses(course_id) ON DELETE CASCADE
-- );

CREATE TABLE sections (
    section_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL,
    section_title_ext VARCHAR(20) DEFAULT NULL, -- extra
    instructor_id INT DEFAULT NULL,
    room VARCHAR(50),
    capacity INT,
    enroll_count INT,
    semester ENUM('MONSOON', 'WINTER', 'SUMMER') NOT NULL,
    year INT NOT NULL,
    FOREIGN KEY (course_code) REFERENCES courses(code) ON DELETE CASCADE,
    FOREIGN KEY (instructor_id) REFERENCES instructors(user_id) ON DELETE SET NULL
);

CREATE TABLE schedule ( -- table extra
    section_id INT,
    day ENUM('MON','TUE','WED','THU','FRI','SAT','SUN'),
    start_time TIME,
    end_time TIME,
    PRIMARY KEY (section_id, day, start_time),
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE
);

CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_roll VARCHAR(20) NOT NULL,
    section_id INT NOT NULL,
    status ENUM('ENROLLED','DROPPED','COMPLETED') DEFAULT 'ENROLLED',
    final_marks DECIMAL(5,2) NULL,  -- extra
    grade VARCHAR(2) NULL,  -- extra
    UNIQUE (student_roll, section_id),
    FOREIGN KEY (student_roll) REFERENCES students(roll_no) ON DELETE CASCADE,
    FOREIGN KEY (section_id) REFERENCES sections(section_id) ON DELETE CASCADE
);

CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    component_name VARCHAR(50) NOT NULL, 
    score DECIMAL(5,2) NOT NULL,
    max_score DECIMAL(5,2) NOT NULL,
    weightage INT NOT NULL,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id) ON DELETE CASCADE
);

CREATE TABLE notifications ( -- table extra
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    all_students BOOLEAN DEFAULT FALSE, -- admin global broadcast
    all_instructors BOOLEAN DEFAULT FALSE,
    all_admins BOOLEAN DEFAULT FALSE,
    user_id INT NULL,   -- personal
    message TEXT NOT NULL,
    time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES auth_db.users_auth(user_id) ON DELETE CASCADE
);

CREATE TABLE settings (
    setting_key VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(50) NOT NULL
);

INSERT INTO settings VALUES ('maintenance_mode', 'false');

-- drop database erp_db;
-- drop database auth_db;