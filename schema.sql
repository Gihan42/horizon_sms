-- Student Management System (SMS) Database Schema
-- Horizon Campus, Malabe
-- Targets MySQL 8.0+

CREATE DATABASE IF NOT EXISTS horizon_sms_db;
USE horizon_sms_db;

-- 1. Students Table
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    faculty VARCHAR(100) NOT NULL,
    course_program VARCHAR(100) NOT NULL,
    year_of_study VARCHAR(50) NOT NULL,
    contact_info VARCHAR(100) NOT NULL,
    date_of_admission DATE NOT NULL
);

-- 2. Users Table for Role-Based Access Control
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- 'ADMIN', 'FACULTY', 'STUDENT'
    associated_id VARCHAR(50), -- Links to student_id for Student role, or Faculty identifier
    FOREIGN KEY (associated_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- 3. Course Enrollments, Grades, and Attendance Table
CREATE TABLE IF NOT EXISTS course_enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(50) NOT NULL,
    course_name VARCHAR(100) NOT NULL,
    grade VARCHAR(5) DEFAULT 'N/A',
    attendance_percentage DOUBLE DEFAULT 100.0,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_course (student_id, course_name)
);

-- Default Seeding (Handled dynamically in Java, but represented here for reference)
-- Admin: username 'admin', password 'admin123'
-- Faculty: username 'faculty1', password 'faculty123'
-- Student: username 'STU001', password 'student123'
