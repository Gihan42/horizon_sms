package com.horizon.sms.dao;

import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.model.Module;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleDAO {

    public boolean addModule(Module m) {
        String sql = "INSERT INTO modules (module_code, module_name, degree_program, credits) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getModuleCode());
            pstmt.setString(2, m.getModuleName());
            pstmt.setString(3, m.getDegreeProgram());
            pstmt.setInt(4, m.getCredits());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateModule(Module m) {
        String sql = "UPDATE modules SET module_name = ?, degree_program = ?, credits = ? WHERE module_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getModuleName());
            pstmt.setString(2, m.getDegreeProgram());
            pstmt.setInt(3, m.getCredits());
            pstmt.setString(4, m.getModuleCode());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteModule(String moduleCode) {
        String sql = "DELETE FROM modules WHERE module_code = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, moduleCode);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Module> getAllModules() {
        List<Module> list = new ArrayList<>();
        String sql = "SELECT module_code, module_name, degree_program, credits FROM modules ORDER BY module_code ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Module(
                    rs.getString("module_code"),
                    rs.getString("module_name"),
                    rs.getString("degree_program"),
                    rs.getInt("credits")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Module> getModulesByDegree(String degree) {
        List<Module> list = new ArrayList<>();
        String sql = "SELECT module_code, module_name, degree_program, credits FROM modules WHERE degree_program = ? ORDER BY module_code ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, degree);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Module(
                        rs.getString("module_code"),
                        rs.getString("module_name"),
                        rs.getString("degree_program"),
                        rs.getInt("credits")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
