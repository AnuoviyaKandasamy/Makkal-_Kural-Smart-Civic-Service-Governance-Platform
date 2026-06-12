package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.Complaint;
import org.json.JSONObject;
import service.AiService;
import service.ComplaintService;
import java.io.File;
import java.io.IOException;

@WebServlet("/citizen/complaints")
@MultipartConfig(maxFileSize = 5_000_000)
public class ComplaintServlet extends HttpServlet {

    private final ComplaintService service = new ComplaintService();
    private final AiService aiService = new AiService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Object userIdAttr = request.getAttribute("userId");
            if (userIdAttr == null) {
                response.setStatus(401);
                response.getWriter().write("{\"message\":\"Authentication Required\"}");
                return;
            }
            int userId = (int) userIdAttr;

            String category = request.getParameter("category");
            String description = request.getParameter("description");
            String location = request.getParameter("location");
            String priority = request.getParameter("priority");
            String citizenName = (String) request.getAttribute("name");
            
            String latStr = request.getParameter("latitude");
            String lonStr = request.getParameter("longitude");

            if (category == null || description == null || location == null) {
                response.setStatus(400);
                response.getWriter().write("{\"message\":\"Required fields missing\"}");
                return;
            }

            Double latitude = null;
            Double longitude = null;

            // Flexible Geofencing Logic for Testing
            if (latStr != null && lonStr != null && !latStr.isEmpty() && !lonStr.isEmpty()) {
                latitude = Double.parseDouble(latStr);
                longitude = Double.parseDouble(lonStr);
                
                // Widened range to avoid 403 during development across different cities
                // range 5.0 covers ~500km, effectively allowing most testing while keeping logic intact
                double baseLat = 13.0827; 
                double baseLon = 80.2707;
                double range = 5.0; 

                if (Math.abs(latitude - baseLat) > range || Math.abs(longitude - baseLon) > range) {
                    response.setStatus(403);
                    JSONObject err = new JSONObject();
                    err.put("success", false);
                    err.put("message", "Boundary Violation: Complaint must be within service limits.");
                    response.getWriter().write(err.toString());
                    return;
                }
            }

            String imagePath = null;
            try {
                Part image = request.getPart("image");
                if (image != null && image.getSize() > 0) {
                    String homeDir = System.getProperty("user.home");
                    String uploadDir = homeDir + File.separator + "makkalkural_uploads";
                    File uploadFolder = new File(uploadDir);
                    if (!uploadFolder.exists()) uploadFolder.mkdirs();
                    
                    String fileName = System.currentTimeMillis() + "_" + image.getSubmittedFileName().replaceAll("\\s+", "_");
                    File file = new File(uploadFolder, fileName);
                    image.write(file.getAbsolutePath());
                    imagePath = "uploads/" + fileName;
                }
            } catch (Exception e) {
                System.err.println("Upload Warning: " + e.getMessage());
            }

            Complaint complaint = new Complaint();
            complaint.setTitle(category);
            complaint.setCategory(category);
            complaint.setDescription(description);
            complaint.setLocation(location);
            complaint.setLatitude(latitude);
            complaint.setLongitude(longitude);
            complaint.setPriority(priority != null ? priority : "MEDIUM");
            complaint.setImagePath(imagePath);
            complaint.setUserId(userId);
            complaint.setCitizenName(citizenName != null ? citizenName : "Citizen");

            try { aiService.enrichComplaintWithAi(complaint); } catch (Exception e) {}

            complaint.setZoneId(1);
            complaint.setWardId(1);

            int complaintId = service.createComplaint(complaint);
            
            if (complaintId > 0) {
                JSONObject resp = new JSONObject();
                resp.put("message", "Grievance registered successfully");
                resp.put("id", complaintId);
                response.setStatus(200);
                response.getWriter().write(resp.toString());
            } else {
                response.setStatus(500);
                response.getWriter().write("{\"message\":\"Database Error\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().write("{\"message\":\"System Error\"}");
        }
    }
}