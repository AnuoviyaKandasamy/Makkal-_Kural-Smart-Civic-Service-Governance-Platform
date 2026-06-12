package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import utils.DBConnection;
import utils.PasswordUtil;

import java.io.IOException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin/create-staff")
public class AdminCreateStaffServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JSONObject result = new JSONObject();


        Object userIdAttr = request.getAttribute("userId");
        if (userIdAttr == null) {
            response.setStatus(401);
            result.put("message", "Unauthorized");
            response.getWriter().print(result.toString());
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String zoneName = request.getParameter("zoneName");
        String wardNumber = request.getParameter("wardNumber");
        String department = request.getParameter("department");

        if (name == null || name.isBlank() || email == null || email.isBlank() || password == null || password.isBlank()) {
            response.setStatus(400);
            result.put("message", "Required fields missing");
            response.getWriter().print(result.toString());
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement checkPs = con.prepareStatement("SELECT id FROM users WHERE email = ?")) {
                checkPs.setString(1, email.trim().toLowerCase());
                ResultSet rs = checkPs.executeQuery();
                if (rs.next()) {
                    response.setStatus(409);
                    result.put("message", "Email already registered");
                    response.getWriter().print(result.toString());
                    return;
                }
            }

            
            String hashedPassword = PasswordUtil.hashPassWord(password);

            String sql = "INSERT INTO users " + "(name, email, password, role, zone_name, ward_number, department, is_available) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name.trim());
                ps.setString(2, email.trim().toLowerCase());
                ps.setString(3, hashedPassword);
                ps.setString(4, "STAFF");
                ps.setString(5, zoneName);
                ps.setString(6, wardNumber);
                ps.setString(7, department);
                ps.setBoolean(8, true);

                int inserted = ps.executeUpdate();
                if (inserted > 0) {
                    result.put("message", "Staff created successfully");
                } else {
                    response.setStatus(500);
                    result.put("message", "Failed to create staff");
                }
            }

            response.getWriter().print(result.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            result.put("message", "Internal server error");
            result.put("error", e.getMessage());
            response.getWriter().print(result.toString());
        }
    }
}
