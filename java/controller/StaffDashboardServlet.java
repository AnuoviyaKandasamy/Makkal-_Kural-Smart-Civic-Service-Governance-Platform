package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import daoimpl.ComplaintDAOImpl;
import daoimpl.UserDAOImpl;
import model.Complaint;
import model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/staff/dashboard")
public class StaffDashboardServlet extends HttpServlet {

    private ComplaintDAOImpl complaintDAO = new ComplaintDAOImpl();
    private UserDAOImpl userDAO = new UserDAOImpl();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        
        // Retrieve userId from request attribute set by JwtFilter
        Integer userId = (Integer) req.getAttribute("userId");
        
        if (userId == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"message\":\"User context missing\"}");
            return;
        }

        List<Complaint> complaints = complaintDAO.getComplaintsByStaff(userId);
        
        long assigned = complaints.stream().filter(c -> "ASSIGNED".equals(c.getStatus())).count();
        long inProgress = complaints.stream().filter(c -> "IN_PROGRESS".equals(c.getStatus())).count();
        long completed = complaints.stream().filter(c -> "RESOLVED".equals(c.getStatus())).count();

        JsonObject root = new JsonObject();
        root.addProperty("assigned", assigned);
        root.addProperty("inProgress", inProgress);
        root.addProperty("completed", completed);
        root.add("complaints", gson.toJsonTree(complaints));
        
        resp.getWriter().write(gson.toJson(root));
    }
}
