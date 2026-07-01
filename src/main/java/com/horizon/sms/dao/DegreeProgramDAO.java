package com.horizon.sms.dao;

import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.model.DegreeProgram;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DegreeProgramDAO {

    public boolean addDegreeProgram(DegreeProgram dp) {
        String sql = "INSERT INTO degree_programs (program_code, program_name, duration_years, faculty) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dp.getProgramCode());
            pstmt.setString(2, dp.getProgramName());
            pstmt.setInt(3, dp.getDurationYears());
            pstmt.setString(4, dp.getFaculty());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateDegreeProgram(DegreeProgram dp) {
        String sql = "UPDATE degree_programs SET program_name = ?, duration_years = ?, faculty = ? WHERE program_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dp.getProgramName());
            pstmt.setInt(2, dp.getDurationYears());
            pstmt.setString(3, dp.getFaculty());
            pstmt.setString(4, dp.getProgramCode());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDegreeProgram(String programCode) {
        String sql = "DELETE FROM degree_programs WHERE program_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, programCode);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DegreeProgram> getAllDegreePrograms() {
        List<DegreeProgram> list = new ArrayList<>();
        String sql = "SELECT program_code, program_name, duration_years, faculty FROM degree_programs ORDER BY program_code ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new DegreeProgram(
                    rs.getString("program_code"),
                    rs.getString("program_name"),
                    rs.getInt("duration_years"),
                    rs.getString("faculty")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
