package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import utils.DBConnection;

import java.io.BufferedReader;
import java.io.IOException;

import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/staff/availability")
public class StaffAvailabilityServlet extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {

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

        int staffId = (int) userIdAttr;

        try {

            StringBuilder sb = new StringBuilder();

            BufferedReader br = request.getReader();

            String line;

            while ((line = br.readLine()) != null) {

                sb.append(line);
            }

            JSONObject json = new JSONObject(sb.toString());

            boolean isAvailable = json.getBoolean("isAvailable");


            try (Connection con = DBConnection.getConnection()) {

                String sql = "UPDATE users " + "SET is_available=? " + "WHERE id=? " + "AND role='STAFF'";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setBoolean(1, isAvailable);

                    ps.setInt(2, staffId);

                    int updated = ps.executeUpdate();

                    if (updated > 0) {

                        result.put("message", "Availability updated successfully");

                        result.put("staffId", staffId);

                        result.put("isAvailable", isAvailable);

                    } else {

                        response.setStatus(404);

                        result.put("message", "Staff not found");
                    }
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