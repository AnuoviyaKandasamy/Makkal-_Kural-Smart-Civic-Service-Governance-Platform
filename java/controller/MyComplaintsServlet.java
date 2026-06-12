package controller;

import dao.ComplaintDAO;
import daoimpl.ComplaintDAOImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Complaint;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.List;

@WebServlet("/citizen/complaints/my-complaints")
public class MyComplaintsServlet extends HttpServlet {

    private final ComplaintDAO complaintDAO = new ComplaintDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            int userId = (int) request.getAttribute("userId");
            List<Complaint> complaints = complaintDAO.getComplaintsByUser(userId);
            
            JSONArray array = new JSONArray();
            for (Complaint c : complaints) {
                JSONObject obj = new JSONObject();
                obj.put("id", c.getId());
                obj.put("title", c.getTitle());
                obj.put("category", c.getCategory());
                obj.put("description", c.getDescription());
                obj.put("status", c.getStatus());
                obj.put("priority", c.getPriority());
                obj.put("location", c.getLocation());
                obj.put("department", c.getDepartment());
                
                // Citizen Details
                obj.put("citizenName", c.getCitizenName());
                obj.put("citizenEmail", c.getCitizenEmail());
                obj.put("citizenPhone", c.getCitizenPhone());
                
                // Staff Details
                obj.put("staffName", c.getStaffName());
                obj.put("staffPhone", c.getStaffPhone());
                
                obj.put("createdAt", c.getCreatedAt() != null ? c.getCreatedAt().getTime() : 0);
                array.put(obj);
            }
            response.getWriter().write(array.toString());
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().write("{\"message\":\"Ledger Synchronization Error\"}");
        }
    }
}