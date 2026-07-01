package com.horizon.sms.dao;

import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    /**
     * Adds a new student record to the database.
     * @return true if successful, false otherwise.
     */
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, full_name, nic, faculty, course_program, year_of_study, contact_info, date_of_admission) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getFullName());
            pstmt.setString(3, student.getNic());
            pstmt.setString(4, student.getFaculty());
            pstmt.setString(5, student.getCourseProgram());
            pstmt.setString(6, student.getYearOfStudy());
            pstmt.setString(7, student.getContactInfo());
            pstmt.setDate(8, student.getDateOfAdmission());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates an existing student record in the database.
     * @return true if successful, false otherwise.
     */
    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET full_name = ?, nic = ?, faculty = ?, course_program = ?, year_of_study = ?, contact_info = ?, date_of_admission = ? WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getFullName());
            pstmt.setString(2, student.getNic());
            pstmt.setString(3, student.getFaculty());
            pstmt.setString(4, student.getCourseProgram());
            pstmt.setString(5, student.getYearOfStudy());
            pstmt.setString(6, student.getContactInfo());
            pstmt.setDate(7, student.getDateOfAdmission());
            pstmt.setString(8, student.getStudentId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a student record and their associated user account & enrollments.
     * @return true if successful, false otherwise.
     */
    public boolean deleteStudent(String studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, studentId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves a student by their ID.
     */
    public Student getStudentById(String studentId) {
        String sql = "SELECT student_id, full_name, nic, faculty, course_program, year_of_study, contact_info, date_of_admission FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractStudentFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving student by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all student records from the database.
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT student_id, full_name, nic, faculty, course_program, year_of_study, contact_info, date_of_admission FROM students ORDER BY student_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all students: " + e.getMessage());
            e.printStackTrace();
        }
        return students;
    }

    /**
     * Searches students by ID, Name, Faculty, or Course.
     */
    public List<Student> searchStudents(String query) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT student_id, full_name, nic, faculty, course_program, year_of_study, contact_info, date_of_admission FROM students "
                + "WHERE student_id LIKE ? OR full_name LIKE ? OR faculty LIKE ? OR course_program LIKE ? OR nic LIKE ? OR year_of_study LIKE ? ORDER BY student_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String wildcardQuery = "%" + query + "%";
            pstmt.setString(1, wildcardQuery);
            pstmt.setString(2, wildcardQuery);
            pstmt.setString(3, wildcardQuery);
            pstmt.setString(4, wildcardQuery);
            pstmt.setString(5, wildcardQuery);
            pstmt.setString(6, wildcardQuery);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(extractStudentFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
            e.printStackTrace();
        }
        return students;
    }

    private Student extractStudentFromResultSet(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getString("student_id"));
        student.setFullName(rs.getString("full_name"));
        student.setNic(rs.getString("nic"));
        student.setFaculty(rs.getString("faculty"));
        student.setCourseProgram(rs.getString("course_program"));
        student.setYearOfStudy(rs.getString("year_of_study"));
        student.setContactInfo(rs.getString("contact_info"));
        student.setDateOfAdmission(rs.getDate("date_of_admission"));
        return student;
    }

    /**
     * Automatically generates the next sequential Student ID.
     * Looks at the highest numeric suffix in the database and increments it.
     */
    public String getNextStudentId() {
        String sql = "SELECT student_id FROM students WHERE student_id LIKE 'STU%' ORDER BY CAST(SUBSTRING(student_id, 4) AS UNSIGNED) DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                String lastId = rs.getString("student_id");
                if (lastId != null && lastId.length() > 3) {
                    try {
                        String numberPart = lastId.substring(3);
                        int num = Integer.parseInt(numberPart);
                        return String.format("STU%03d", num + 1);
                    } catch (NumberFormatException e) {
                        // Suffix is not numeric, fallback
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error generating next student ID: " + e.getMessage());
        }
        return "STU001"; // Default start
    }

    /**
     * Retrieves student records filtered by cumulative academic performance.
     * @param filterType "All", "High Performers (>= 75%)", or "Low Performers (< 40%)"
     */
    public List<Student> getStudentsFiltered(String filterType) {
        List<Student> list = new ArrayList<>();
        String sql;
        if ("High Performers (>= 75%)".equalsIgnoreCase(filterType)) {
            sql = "SELECT s.* FROM students s "
                + "JOIN marks m ON s.student_id = m.student_id "
                + "GROUP BY s.student_id "
                + "HAVING AVG(m.marks_obtained) >= 75 "
                + "ORDER BY s.student_id ASC";
        } else if ("Low Performers (< 40%)".equalsIgnoreCase(filterType)) {
            sql = "SELECT s.* FROM students s "
                + "JOIN marks m ON s.student_id = m.student_id "
                + "GROUP BY s.student_id "
                + "HAVING AVG(m.marks_obtained) < 40 "
                + "ORDER BY s.student_id ASC";
        } else {
            return getAllStudents();
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(extractStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error filtering students: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}
