package com.horizon.sms.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.mindrot.jbcrypt.BCrypt;

public class DatabaseConnection {
    private static final String DB_URL_SERVER = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_NAME = "horizon_sms_db";
    private static final String DB_URL_FULL = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true";
    
    // User credentials as requested
    private static final String USER = "root";
    private static final String PASS = "1234";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL_FULL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add it to pom.xml", e);
        }
    }

    /**
     * Initializes the database, tables, and seeds default records if they do not exist.
     */
    public static void initializeDatabase() {
        System.out.println("Initializing Database Connection...");
        try (Connection serverConn = DriverManager.getConnection(DB_URL_SERVER, USER, PASS);
             Statement stmt = serverConn.createStatement()) {
            
            // 1. Create database if it doesn't exist
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            System.out.println("Database '" + DB_NAME + "' verified/created successfully.");
            
        } catch (SQLException e) {
            System.err.println("CRITICAL: Failed to connect to MySQL server. Please ensure MySQL is running.");
            e.printStackTrace();
            return;
        }

        // 2. Create tables inside the database
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create Degree Programs table
            String createDegreesTable = "CREATE TABLE IF NOT EXISTS degree_programs ("
                    + "program_code VARCHAR(50) PRIMARY KEY,"
                    + "program_name VARCHAR(100) UNIQUE NOT NULL,"
                    + "duration_years INT DEFAULT 3,"
                    + "faculty VARCHAR(100) NOT NULL"
                    + ")";
            stmt.executeUpdate(createDegreesTable);

            // Create Students table (with foreign key referencing degree_programs)
            String createStudentsTable = "CREATE TABLE IF NOT EXISTS students ("
                    + "student_id VARCHAR(50) PRIMARY KEY,"
                    + "full_name VARCHAR(100) NOT NULL,"
                    + "nic VARCHAR(50) UNIQUE,"
                    + "faculty VARCHAR(100) NOT NULL,"
                    + "course_program VARCHAR(100) NOT NULL,"
                    + "year_of_study VARCHAR(50) NOT NULL,"
                    + "contact_info VARCHAR(100) NOT NULL,"
                    + "date_of_admission DATE NOT NULL,"
                    + "FOREIGN KEY (course_program) REFERENCES degree_programs(program_name) ON UPDATE CASCADE"
                    + ")";
            stmt.executeUpdate(createStudentsTable);

            // Migration check: Add nic column to existing students table if it doesn't exist
            try {
                stmt.executeQuery("SELECT nic FROM students LIMIT 1");
            } catch (SQLException e) {
                System.out.println("Migration: Adding 'nic' column to students table...");
                stmt.executeUpdate("ALTER TABLE students ADD COLUMN nic VARCHAR(50) UNIQUE");
            }

            // Create Users table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) UNIQUE NOT NULL,"
                    + "password_hash VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(20) NOT NULL,"
                    + "associated_id VARCHAR(50),"
                    + "FOREIGN KEY (associated_id) REFERENCES students(student_id) ON DELETE CASCADE"
                    + ")";
            stmt.executeUpdate(createUsersTable);

            // Clean up old tables
            stmt.executeUpdate("DROP TABLE IF EXISTS course_enrollments;");

            // Create Modules table (with foreign key referencing degree_programs)
            String createModulesTable = "CREATE TABLE IF NOT EXISTS modules ("
                    + "module_code VARCHAR(50) PRIMARY KEY,"
                    + "module_name VARCHAR(100) NOT NULL,"
                    + "degree_program VARCHAR(100) NOT NULL,"
                    + "credits INT DEFAULT 3,"
                    + "FOREIGN KEY (degree_program) REFERENCES degree_programs(program_name) ON UPDATE CASCADE"
                    + ")";
            stmt.executeUpdate(createModulesTable);

            // Create Marks table
            String createMarksTable = "CREATE TABLE IF NOT EXISTS marks ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "student_id VARCHAR(50) NOT NULL,"
                    + "module_code VARCHAR(50) NOT NULL,"
                    + "marks_obtained INT DEFAULT 0,"
                    + "grade VARCHAR(5) DEFAULT 'N/A',"
                    + "attendance_percentage DOUBLE DEFAULT 100.0,"
                    + "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,"
                    + "FOREIGN KEY (module_code) REFERENCES modules(module_code) ON DELETE CASCADE,"
                    + "UNIQUE KEY unique_student_module (student_id, module_code)"
                    + ")";
            stmt.executeUpdate(createMarksTable);
            
            System.out.println("Tables verified/created successfully.");

            // 3. Seed default data if users table is empty
            seedDefaultData(conn);

        } catch (SQLException e) {
            System.err.println("CRITICAL: Database table creation or seeding failed.");
            e.printStackTrace();
        }
    }

    private static void seedDefaultData(Connection conn) throws SQLException {
        // Seed Degree Programs first
        String checkDegreesQuery = "SELECT COUNT(*) FROM degree_programs";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkDegreesQuery)) {
            if (!rs.next() || rs.getInt(1) == 0) {
                System.out.println("Seeding default degree programs...");
                String insertDegree = "INSERT INTO degree_programs (program_code, program_name, duration_years, faculty) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertDegree)) {
                    pstmt.setString(1, "SE");
                    pstmt.setString(2, "BSc (Hons) in Software Engineering");
                    pstmt.setInt(3, 4);
                    pstmt.setString(4, "Faculty of Computing");
                    pstmt.executeUpdate();

                    pstmt.setString(1, "IT");
                    pstmt.setString(2, "BSc (Hons) in Information Technology");
                    pstmt.setInt(3, 4);
                    pstmt.setString(4, "Faculty of Computing");
                    pstmt.executeUpdate();

                    pstmt.setString(1, "BU");
                    pstmt.setString(2, "BBA (Hons) in International Business");
                    pstmt.setInt(3, 3);
                    pstmt.setString(4, "Faculty of Business");
                    pstmt.executeUpdate();
                }
            }
        }

        // Check if any users exist
        String checkUsersQuery = "SELECT COUNT(*) FROM users";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkUsersQuery)) {
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Database already seeded. Ensuring admin password is updated to '1234'...");
                // Force update admin password to '1234' in case it was seeded differently
                String updateAdmin = "UPDATE users SET password_hash = ? WHERE username = 'admin'";
                try (PreparedStatement uPstmt = conn.prepareStatement(updateAdmin)) {
                    uPstmt.setString(1, BCrypt.hashpw("1234", BCrypt.gensalt(10)));
                    uPstmt.executeUpdate();
                }
                return; // Already seeded
            }
        }

        System.out.println("Seeding default data...");
        
        // Seed default students first (needed as foreign keys for student users)
        String insertStudent = "INSERT INTO students (student_id, full_name, nic, faculty, course_program, year_of_study, contact_info, date_of_admission) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertStudent)) {
            // Student 1
            pstmt.setString(1, "STU001");
            pstmt.setString(2, "Ashan Perera");
            pstmt.setString(3, "992134567V");
            pstmt.setString(4, "Faculty of Computing");
            pstmt.setString(5, "BSc (Hons) in Software Engineering");
            pstmt.setString(6, "Year 2");
            pstmt.setString(7, "+94 77 123 4567");
            pstmt.setDate(8, java.sql.Date.valueOf("2024-02-15"));
            pstmt.executeUpdate();

            // Student 2
            pstmt.setString(1, "STU002");
            pstmt.setString(2, "Dilini Jayasekara");
            pstmt.setString(3, "200055566777");
            pstmt.setString(4, "Faculty of Business");
            pstmt.setString(5, "BBA (Hons) in International Business");
            pstmt.setString(6, "Year 1");
            pstmt.setString(7, "+94 71 987 6543");
            pstmt.setDate(8, java.sql.Date.valueOf("2025-01-10"));
            pstmt.executeUpdate();
            
            // Student 3
            pstmt.setString(1, "STU003");
            pstmt.setString(2, "Kamal Silva");
            pstmt.setString(3, "981245634V");
            pstmt.setString(4, "Faculty of Computing");
            pstmt.setString(5, "BSc (Hons) in Information Technology");
            pstmt.setString(6, "Year 3");
            pstmt.setString(7, "+94 75 555 1234");
            pstmt.setDate(8, java.sql.Date.valueOf("2023-09-01"));
            pstmt.executeUpdate();
        }

        // Seed Users (Admin, Faculty, Students) with BCrypt
        String insertUser = "INSERT INTO users (username, password_hash, role, associated_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertUser)) {
            // Admin User (admin / 1234)
            pstmt.setString(1, "admin");
            pstmt.setString(2, BCrypt.hashpw("1234", BCrypt.gensalt(10)));
            pstmt.setString(3, "ADMIN");
            pstmt.setNull(4, java.sql.Types.VARCHAR);
            pstmt.executeUpdate();

            // Faculty User 1 (faculty1 / faculty123)
            pstmt.setString(1, "faculty1");
            pstmt.setString(2, BCrypt.hashpw("faculty123", BCrypt.gensalt(10)));
            pstmt.setString(3, "FACULTY");
            pstmt.setNull(4, java.sql.Types.VARCHAR);
            pstmt.executeUpdate();

            // Faculty User 2 (faculty2 / faculty123)
            pstmt.setString(1, "faculty2");
            pstmt.setString(2, BCrypt.hashpw("faculty123", BCrypt.gensalt(10)));
            pstmt.setString(3, "FACULTY");
            pstmt.setNull(4, java.sql.Types.VARCHAR);
            pstmt.executeUpdate();

            // Student User 1 (STU001 / student123)
            pstmt.setString(1, "STU001");
            pstmt.setString(2, BCrypt.hashpw("student123", BCrypt.gensalt(10)));
            pstmt.setString(3, "STUDENT");
            pstmt.setString(4, "STU001");
            pstmt.executeUpdate();

            // Student User 2 (STU002 / student123)
            pstmt.setString(1, "STU002");
            pstmt.setString(2, BCrypt.hashpw("student123", BCrypt.gensalt(10)));
            pstmt.setString(3, "STUDENT");
            pstmt.setString(4, "STU002");
            pstmt.executeUpdate();
            
            // Student User 3 (STU003 / student123)
            pstmt.setString(1, "STU003");
            pstmt.setString(2, BCrypt.hashpw("student123", BCrypt.gensalt(10)));
            pstmt.setString(3, "STUDENT");
            pstmt.setString(4, "STU003");
            pstmt.executeUpdate();
        }

        // Seed Modules
        String checkModulesQuery = "SELECT COUNT(*) FROM modules";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkModulesQuery)) {
            if (!rs.next() || rs.getInt(1) == 0) {
                System.out.println("Seeding default modules...");
                String insertModule = "INSERT INTO modules (module_code, module_name, degree_program, credits) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertModule)) {
                    // BSc (Hons) in Software Engineering
                    pstmt.setString(1, "CO101");
                    pstmt.setString(2, "Object Oriented Programming (Java)");
                    pstmt.setString(3, "BSc (Hons) in Software Engineering");
                    pstmt.setInt(4, 4);
                    pstmt.executeUpdate();

                    pstmt.setString(1, "CO102");
                    pstmt.setString(2, "Database Management Systems");
                    pstmt.setString(3, "BSc (Hons) in Software Engineering");
                    pstmt.setInt(4, 3);
                    pstmt.executeUpdate();

                    pstmt.setString(1, "CO103");
                    pstmt.setString(2, "Software Engineering Methodologies");
                    pstmt.setString(3, "BSc (Hons) in Software Engineering");
                    pstmt.setInt(4, 3);
                    pstmt.executeUpdate();

                    // BSc (Hons) in Information Technology
                    pstmt.setString(1, "IT101");
                    pstmt.setString(2, "Data Structures & Algorithms");
                    pstmt.setString(3, "BSc (Hons) in Information Technology");
                    pstmt.setInt(4, 4);
                    pstmt.executeUpdate();

                    pstmt.setString(1, "IT102");
                    pstmt.setString(2, "Network Security & Crypto");
                    pstmt.setString(3, "BSc (Hons) in Information Technology");
                    pstmt.setInt(4, 3);
                    pstmt.executeUpdate();

                    // BBA (Hons) in International Business
                    pstmt.setString(1, "BU101");
                    pstmt.setString(2, "Principles of Management");
                    pstmt.setString(3, "BBA (Hons) in International Business");
                    pstmt.setInt(4, 3);
                    pstmt.executeUpdate();

                    pstmt.setString(1, "BU102");
                    pstmt.setString(2, "International Business Administration");
                    pstmt.setString(3, "BBA (Hons) in International Business");
                    pstmt.setInt(4, 3);
                    pstmt.executeUpdate();
                }
            }
        }

        // Seed Marks
        String checkMarksQuery = "SELECT COUNT(*) FROM marks";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkMarksQuery)) {
            if (!rs.next() || rs.getInt(1) == 0) {
                System.out.println("Seeding default student marks...");
                String insertMark = "INSERT INTO marks (student_id, module_code, marks_obtained, grade, attendance_percentage) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertMark)) {
                    // Student 1 (Ashan Perera - BSc Software Eng) -> OOP=82 (A), DBMS=78 (A)
                    pstmt.setString(1, "STU001");
                    pstmt.setString(2, "CO101");
                    pstmt.setInt(3, 82);
                    pstmt.setString(4, "A");
                    pstmt.setDouble(5, 92.5);
                    pstmt.executeUpdate();

                    pstmt.setString(1, "STU001");
                    pstmt.setString(2, "CO102");
                    pstmt.setInt(3, 78);
                    pstmt.setString(4, "A");
                    pstmt.setDouble(5, 98.0);
                    pstmt.executeUpdate();

                    // Student 2 (Dilini Jayasekara - BBA International Business) -> Principles of Mgmt=68 (B)
                    pstmt.setString(1, "STU002");
                    pstmt.setString(2, "BU101");
                    pstmt.setInt(3, 68);
                    pstmt.setString(4, "B");
                    pstmt.setDouble(5, 88.0);
                    pstmt.executeUpdate();

                    // Student 3 (Kamal Silva - BSc Information Technology) -> DSA=35 (F - Low performer), NetSec=72 (B)
                    pstmt.setString(1, "STU003");
                    pstmt.setString(2, "IT101");
                    pstmt.setInt(3, 35);
                    pstmt.setString(4, "F");
                    pstmt.setDouble(5, 75.0);
                    pstmt.executeUpdate();

                    pstmt.setString(1, "STU003");
                    pstmt.setString(2, "IT102");
                    pstmt.setInt(3, 72);
                    pstmt.setString(4, "B");
                    pstmt.setDouble(5, 95.0);
                    pstmt.executeUpdate();
                }
            }
        }
        
        System.out.println("Database seeding completed successfully.");
    }
}
