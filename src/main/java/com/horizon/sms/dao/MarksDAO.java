package com.horizon.sms.dao;

import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.model.Mark;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MarksDAO {

    public String calculateGrade(int marks) {
        if (marks >= 85) return "A+";
        if (marks >= 75) return "A";
        if (marks >= 65) return "B";
        if (marks >= 50) return "C";
        if (marks >= 40) return "D";
        return "F";
    }

    public boolean assignOrUpdateMarks(String studentId, String moduleCode, int marks, double attendance) {
        String grade = calculateGrade(marks);
        String sql = "INSERT INTO marks (student_id, module_code, marks_obtained, grade, attendance_percentage) "
                   + "VALUES (?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE marks_obtained = ?, grade = ?, attendance_percentage = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            pstmt.setString(2, moduleCode);
            pstmt.setInt(3, marks);
            pstmt.setString(4, grade);
            pstmt.setDouble(5, attendance);
            
            // Values for ON DUPLICATE KEY UPDATE
            pstmt.setInt(6, marks);
            pstmt.setString(7, grade);
            pstmt.setDouble(8, attendance);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMark(int id) {
        String sql = "DELETE FROM marks WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Mark> getAllMarks() {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.id, m.student_id, s.full_name, s.course_program, m.module_code, md.module_name, md.credits, m.marks_obtained, m.grade, m.attendance_percentage "
                   + "FROM marks m "
                   + "JOIN students s ON m.student_id = s.student_id "
                   + "JOIN modules md ON m.module_code = md.module_code "
                   + "ORDER BY m.id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Mark mark = new Mark();
                mark.setId(rs.getInt("id"));
                mark.setStudentId(rs.getString("student_id"));
                mark.setStudentName(rs.getString("full_name"));
                mark.setDegreeProgram(rs.getString("course_program"));
                mark.setModuleCode(rs.getString("module_code"));
                mark.setModuleName(rs.getString("module_name"));
                mark.setCredits(rs.getInt("credits"));
                mark.setMarksObtained(rs.getInt("marks_obtained"));
                mark.setGrade(rs.getString("grade"));
                mark.setAttendancePercentage(rs.getDouble("attendance_percentage"));
                list.add(mark);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Mark> getMarksForStudent(String studentId) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.id, m.student_id, s.full_name, s.course_program, m.module_code, md.module_name, md.credits, m.marks_obtained, m.grade, m.attendance_percentage "
                   + "FROM marks m "
                   + "JOIN students s ON m.student_id = s.student_id "
                   + "JOIN modules md ON m.module_code = md.module_code "
                   + "WHERE m.student_id = ? "
                   + "ORDER BY m.module_code ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Mark mark = new Mark();
                    mark.setId(rs.getInt("id"));
                    mark.setStudentId(rs.getString("student_id"));
                    mark.setStudentName(rs.getString("full_name"));
                    mark.setDegreeProgram(rs.getString("course_program"));
                    mark.setModuleCode(rs.getString("module_code"));
                    mark.setModuleName(rs.getString("module_name"));
                    mark.setCredits(rs.getInt("credits"));
                    mark.setMarksObtained(rs.getInt("marks_obtained"));
                    mark.setGrade(rs.getString("grade"));
                    mark.setAttendancePercentage(rs.getDouble("attendance_percentage"));
                    list.add(mark);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Mark> searchMarks(String query) {
        List<Mark> list = new ArrayList<>();
        String sql = "SELECT m.id, m.student_id, s.full_name, s.course_program, m.module_code, md.module_name, md.credits, m.marks_obtained, m.grade, m.attendance_percentage "
                   + "FROM marks m "
                   + "JOIN students s ON m.student_id = s.student_id "
                   + "JOIN modules md ON m.module_code = md.module_code "
                   + "WHERE m.student_id LIKE ? OR s.full_name LIKE ? OR s.nic LIKE ? OR s.course_program LIKE ? OR m.module_code LIKE ? OR md.module_name LIKE ? "
                   + "ORDER BY m.id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String wildcard = "%" + query + "%";
            for (int i = 1; i <= 6; i++) {
                pstmt.setString(i, wildcard);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Mark mark = new Mark();
                    mark.setId(rs.getInt("id"));
                    mark.setStudentId(rs.getString("student_id"));
                    mark.setStudentName(rs.getString("full_name"));
                    mark.setDegreeProgram(rs.getString("course_program"));
                    mark.setModuleCode(rs.getString("module_code"));
                    mark.setModuleName(rs.getString("module_name"));
                    mark.setCredits(rs.getInt("credits"));
                    mark.setMarksObtained(rs.getInt("marks_obtained"));
                    mark.setGrade(rs.getString("grade"));
                    mark.setAttendancePercentage(rs.getDouble("attendance_percentage"));
                    list.add(mark);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
