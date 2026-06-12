package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import utils.DBConnection;
import utils.PasswordUtil;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin/add-staff")
public class AddStaffServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        StringBuilder sb = new StringBuilder();
        String line;
        try (BufferedReader reader = req.getReader()) {
            while ((line = reader.readLine()) != null) sb.append(line);
        }

        try {
            JSONObject json = new JSONObject(sb.toString());
            String name = json.getString("name");
            String email = json.getString("email");
            String password = PasswordUtil.hashPassWord(json.getString("password"));
            String departmentName = json.getString("department");
            String wardNumber = json.getString("wardNumber");

            try (Connection conn = DBConnection.getConnection()) {
                
                // 1. Resolve Department ID
                int deptId = 1;
                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM departments WHERE name = ?")) {
                    ps.setString(1, departmentName);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) deptId = rs.getInt("id");
                    }
                }

                // 2. Resolve Ward ID
                int wardId = 1;
                try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM wards WHERE ward_number = ?")) {
                    ps.setString(1, wardNumber);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) wardId = rs.getInt("id");
                    }
                }

                // 3. Resilient Insert (Matches Enterprise Schema)
                String sql = "INSERT INTO users (name, email, password, role, department_id, ward_id, is_available, status) " +
                             "VALUES (?, ?, ?, 'STAFF', ?, ?, ?, 'ACTIVE')";
                
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, password);
                    ps.setInt(4, deptId);
                    ps.setInt(5, wardId);
                    ps.setBoolean(6, true);
                    ps.executeUpdate();
                    
                    res.getWriter().write("{\"message\":\"Staff personnel onboarded successfully\"}");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            res.getWriter().write("{\"message\":\"Onboarding Engine Failure: Ensure Ward 'W-001' and Department exist.\"}");
        }
    }
}
