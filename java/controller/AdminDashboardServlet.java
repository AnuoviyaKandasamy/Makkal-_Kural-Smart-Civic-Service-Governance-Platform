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
import java.util.stream.Collectors;

@WebServlet("/admin/stats")
public class AdminDashboardServlet extends HttpServlet {

    private ComplaintDAOImpl complaintDAO = new ComplaintDAOImpl();
    private UserDAOImpl userDAO = new UserDAOImpl();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        
        List<Complaint> all = complaintDAO.getAllComplaints();
        List<User> citizens = userDAO.getUsersByRole("CITIZEN");
        List<User> staff = userDAO.getUsersByRole("STAFF");
        
        long total = all.size();
        long open = all.stream().filter(c -> "OPEN".equals(c.getStatus()) || "ASSIGNED".equals(c.getStatus())).count();
        long inProgress = all.stream().filter(c -> "IN_PROGRESS".equals(c.getStatus())).count();
        long resolved = all.stream().filter(c -> "RESOLVED".equals(c.getStatus())).count();
        long rejected = all.stream().filter(c -> "REJECTED".equals(c.getStatus())).count();
        long escalated = all.stream().filter(c -> "ESCALATED".equals(c.getStatus()) || "URGENT".equals(c.getPriority())).count();
        
        // Count unique departments
        long totalDepartments = all.stream().map(Complaint::getDepartment).filter(d -> d != null && !d.isEmpty()).distinct().count();
        // Fallback or additional department count from staff
        long staffDepartments = staff.stream().map(User::getDepartment).filter(d -> d != null && !d.isEmpty()).distinct().count();
        totalDepartments = Math.max(totalDepartments, staffDepartments);

        JsonObject root = new JsonObject();
        root.addProperty("total", total);
        root.addProperty("open", open);
        root.addProperty("inProgress", inProgress);
        root.addProperty("resolved", resolved);
        root.addProperty("rejected", rejected);
        root.addProperty("escalated", escalated);
        root.addProperty("totalCitizens", citizens.size());
        root.addProperty("totalStaff", staff.size());
        root.addProperty("totalDepartments", totalDepartments);
        
        root.add("recent", gson.toJsonTree(all.stream().limit(10).collect(Collectors.toList())));
        
        resp.getWriter().write(gson.toJson(root));
    }
}
