package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import service.ComplaintService;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/admin/update-status")
public class AdminUpdateStatusServlet extends HttpServlet {

    private final ComplaintService service = new ComplaintService();

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JSONObject result = new JSONObject();

        try {
            // Get Admin ID from request attribute (set by JwtFilter)
            Integer adminId = (Integer) request.getAttribute("userId");
            if (adminId == null) {
                response.setStatus(401);
                result.put("message", "Unauthorized: Admin session missing");
                response.getWriter().print(result);
                return;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }

            JSONObject json = new JSONObject(sb.toString());
            int complaintId = json.getInt("complaintId");
            String newStatus = json.getString("status");

            // Use ComplaintService to handle the business logic consistently
            boolean success = service.updateStatus(complaintId, newStatus, adminId, "Administrative Status Sync");

            if (success) {
                result.put("success", true);
                result.put("message", "Status updated successfully");
                response.setStatus(200);
            } else {
                result.put("success", false);
                result.put("message", "Failed to update status in database");
                response.setStatus(400);
            }
            response.getWriter().print(result);

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            result.put("success", false);
            result.put("message", "Server Error: " + e.getMessage());
            response.getWriter().print(result);
        }
    }
}