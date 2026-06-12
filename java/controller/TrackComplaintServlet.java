package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.json.JSONArray;
import org.json.JSONObject;
import utils.DBConnection;
import java.io.IOException;
import java.sql.*;

@WebServlet("/complaint/track")
public class TrackComplaintServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.setStatus(400);
            response.getWriter().write("{\"message\":\"ID is required\"}");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            int complaintId = Integer.parseInt(idParam.trim());
            JSONObject result = new JSONObject();
            
            // 1. Fetch Complaint Details safely
            String sql1 = "SELECT * FROM complaints WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql1)) {
                ps.setInt(1, complaintId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        result.put("id", rs.getInt("id"));
                        result.put("category", val(rs.getString("category"), "General"));
                        result.put("description", val(rs.getString("description"), "No description provided."));
                        result.put("status", val(rs.getString("status"), "OPEN"));
                        result.put("location", val(rs.getString("location"), "N/A"));
                        result.put("priority", val(rs.getString("priority"), "MEDIUM"));
                        result.put("imagePath", val(rs.getString("image_path"), ""));
                        result.put("aiSummary", val(rs.getString("ai_summary"), ""));
                        
                        Timestamp ts = rs.getTimestamp("created_at");
                        result.put("createdAt", ts != null ? ts.getTime() : System.currentTimeMillis());
                    } else {
                        response.setStatus(404);
                        response.getWriter().write("{\"message\":\"Complaint not found\"}");
                        return;
                    }
                }
            }

            // 2. Fetch History safely
            JSONArray history = new JSONArray();
            String sql2 = "SELECT h.*, u.name as staff_name FROM complaint_history h " +
                         "LEFT JOIN users u ON h.updated_by = u.id " +
                         "WHERE h.complaint_id = ? ORDER BY h.updated_at ASC";
            
            try (PreparedStatement ps = con.prepareStatement(sql2)) {
                ps.setInt(1, complaintId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        JSONObject h = new JSONObject();
                        h.put("oldStatus", val(rs.getString("old_status"), "INITIAL"));
                        h.put("newStatus", val(rs.getString("new_status"), "UPDATED"));
                        h.put("remarks", val(rs.getString("remarks"), "Action taken."));
                        h.put("staff", val(rs.getString("staff_name"), "Official"));
                        
                        Timestamp hTs = rs.getTimestamp("updated_at");
                        h.put("time", hTs != null ? hTs.getTime() : System.currentTimeMillis());
                        history.put(h);
                    }
                }
            } catch (Exception e) {
                System.err.println("Note: History fetch failed: " + e.getMessage());
            }
            
            result.put("history", history);
            response.getWriter().write(result.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().write("{\"message\":\"Internal Server Error: " + e.getMessage() + "\"}");
        }
    }

    private String val(String input, String def) {
        return (input != null && !input.trim().isEmpty()) ? input : def;
    }
}