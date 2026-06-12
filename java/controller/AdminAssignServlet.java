package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import service.EmailService;
import utils.DBConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin/assign")
public class AdminAssignServlet extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JSONObject result = new JSONObject();

        try {
            // 1. Auth Check
            Object adminIdAttr = request.getAttribute("userId");
            if (adminIdAttr == null) {
                response.setStatus(401);
                return;
            }
            int adminId = (int) adminIdAttr;

            // 2. Parse JSON Body (Production Standard)
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            
            JSONObject body = new JSONObject(sb.toString());
            int complaintId = body.getInt("complaintId");
            int staffId = body.getInt("staffId");

            try (Connection con = DBConnection.getConnection()) {
                
                // 3. Verify Staff Exists and is STAFF role
                String staffName = "";
                try (PreparedStatement ps = con.prepareStatement("SELECT name FROM users WHERE id=? AND role='STAFF'")) {
                    ps.setInt(1, staffId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            response.setStatus(400);
                            result.put("message", "Invalid Staff ID provided");
                            response.getWriter().print(result);
                            return;
                        }
                        staffName = rs.getString("name");
                    }
                }

                // 4. Update Complaint (Atomic Transactional Update)
                String updateSql = "UPDATE complaints SET assigned_to=?, status='ASSIGNED', assigned_date=NOW() WHERE id=?";
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, staffId);
                    ps.setInt(2, complaintId);
                    
                    if (ps.executeUpdate() > 0) {
                        // 5. Log Administrative Action
                        logHistory(con, complaintId, adminId, staffName);
                        
                        // 6. Notify Citizen (Async/Email)
                        notifyCitizen(con, complaintId, staffName);

                        result.put("message", "Grievance successfully assigned to " + staffName);
                        response.setStatus(200);
                        response.getWriter().print(result);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            result.put("message", "Assignment Engine Error");
            response.getWriter().print(result);
        }
    }

    private void logHistory(Connection con, int cid, int aid, String sname) {
        String sql = "INSERT INTO complaint_history (complaint_id, changed_by, new_status, remarks) VALUES (?,?,'ASSIGNED',?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cid);
            ps.setInt(2, aid);
            ps.setString(3, "Admin assigned case to personnel: " + sname);
            ps.executeUpdate();
        } catch (Exception e) {}
    }

    private void notifyCitizen(Connection con, int cid, String sname) {
        try {
            String sql = "SELECT email FROM users WHERE id = (SELECT user_id FROM complaints WHERE id=?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, cid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        new EmailService().sendAssignmentMail(rs.getString("email"), cid, sname);
                    }
                }
            }
        } catch (Exception e) {}
    }
}