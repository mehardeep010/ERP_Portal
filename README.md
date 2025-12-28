# University ERP System

Desktop ERP for university course management with role-based access and grading workflows

<img width="747" height="396" alt="Screenshot 2025-12-29 015322" src="https://github.com/user-attachments/assets/2d8caebf-3928-4d0a-b2f2-08c47bb604c0" />
<img width="744" height="391" alt="Screenshot 2025-12-29 015408" src="https://github.com/user-attachments/assets/b508a371-6e37-4582-86f1-45a2438c4a12" />
<img width="750" height="390" alt="Screenshot 2025-12-29 015354" src="https://github.com/user-attachments/assets/516a7038-7b98-4049-9187-660fc431e652" />
<img width="752" height="391" alt="Screenshot 2025-12-29 015338" src="https://github.com/user-attachments/assets/850a3997-f0ea-43e7-96cd-2470c598c7dd" />




## What It Does

Three dashboards: Admin (manage everything), Instructor (grade students), Student (register for courses, view grades).

Split database: `auth_db` for login credentials, `erp_db` for courses/enrollments/grades. Passwords stored as bcrypt hashes only.

## Quick Start

```bash
mysql -u root -p < src/main/resources/erp_ddl.sql
mysql -u root -p < src/main/resources/erp_dml.sql

mvn clean install
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main"
```

## Database

**auth_db:** `users_auth` (user_id, username, role, password_hash, failed_attempts)

**erp_db:**
- `students` (roll_no, user_id, name, program, branch, year)
- `instructors` (user_id, name, department)
- `courses` (code, title, credits, department)
- `sections` (section_id, course_code, instructor_id, room, capacity, semester, year)
- `schedule` (section_id, day, start_time, end_time)
- `enrollments` (enrollment_id, student_roll, section_id, status, final_marks, grade)
- `grades` (grade_id, enrollment_id, component_name, score, max_score, weightage)
- `settings` (maintenance_mode, add_start_date, drop_deadline)

Foreign keys: sections→courses, enrollments→sections, grades→enrollments. User IDs link both databases.

## UI Structure

```
ui/
├── auth/LoginFrame.java              # Login screen with role selector
├── student/StudentDashboard.java     # Sidebar: Catalog, Registrations, Timetable, Grades
│   ├── CourseCatalogPanel.java       # Table of sections, Register button
│   ├── MyRegistrationsPanel.java     # Current enrollments list
│   ├── AddDropCoursesPanel.java      # Drop course with deadline check
│   ├── TimetablePanel.java           # Weekly grid (Mon-Fri, 9am-5pm slots)
│   └── GradesPanel.java              # Semester selector, component scores table
├── instructor/InstructorDashboard.java
│   ├── MySections.java               # Sections taught by this instructor
│   ├── GradeStudents.java            # Setup components, enter scores, compute finals
│   └── GradeStats.java               # Class averages/max/min
└── admin/AdminDashboard.java
    ├── ManageStudentsPanel.java      # Table with unlock/delete buttons
    ├── ManageInstructorPanel.java
    ├── ManageCoursesPanel.java       # Add course form
    ├── ManageSectionsPanel.java      # Create section with day/time
    ├── AddNewUser.java               # Register student/instructor/admin
    └── AddDropDates.java             # Set deadline dates
```

All panels use `JTable` for lists, `CardLayout` for navigation, `JMenuBar` for menus.

## Tech

Java Swing, MySQL, HikariCP pooling, BCrypt hashing, SLF4J logging. No frameworks—plain JDBC with manual SQL.

## Features

- Role-based access (checked before every write)
- Maintenance mode (yellow banner, blocks student/instructor edits)
- Capacity enforcement (prevents registration if section full)
- Duplicate prevention (unique constraint + UI check)
- Account lockout (5 failed attempts)
- Add/drop deadline checking
- Weighted grade calculation (instructor defines components)
- Transcript download (text file)

## Grading Flow

Instructor → Setup Components (Quiz 10%, Midterm 30%, Final 60%) → Enter Scores → Compute Finals → System calculates: `(score/max)*weightage` for each component, sums to final, assigns letter grade (A≥90, B≥80, etc.)

## Add Ons

- No section cascade delete
- Large rosters (500+) slow
- Backup only for ERP DB
- English only

## Team
Mehardeep Singh Bhalla, Kushagra Agrawal
IIIT Delhi | CSE201 | Winter 2025
