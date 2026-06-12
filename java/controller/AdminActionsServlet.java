package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import daoimpl.ComplaintDAOImpl;
import daoimpl.UserDAOImpl;
import model.User;
import utils.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/action")
public class AdminActionsServlet extends HttpServlet {

    private ComplaintDAOImpl complaintDAO = new ComplaintDAOImpl();
    private UserDAOImpl userDAO = new UserDAOImpl();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        try {
            JsonObject data = gson.fromJson(req.getReader(), JsonObject.class);
            String action = data.get("action").getAsString();
            
            boolean success = false;
            
            switch (action) {
                case "REASSIGN":
                    int cid = data.get("complaintId").getAsInt();
                    int sid = data.get("staffId").getAsInt();
                    
                    // Update Department Mapping
                    if (data.has("department")) {
                        String dept = data.get("department").getAsString().toUpperCase();
                        int deptId = 6; // Default General
                        if (dept.contains("SANITATION")) deptId = 1;
                        else if (dept.contains("WATER")) deptId = 2;
                        else if (dept.contains("ROAD")) deptId = 3;
                        else if (dept.contains("HEALTH")) deptId = 4;
                        else if (dept.contains("ELECTRICAL")) deptId = 5;
                        
                        complaintDAO.updateDepartment(cid, deptId);
                    }
                    
                    success = complaintDAO.assignComplaint(cid, sid);
                    if(success) complaintDAO.addStatusHistory(cid, "REASSIGNED", "ASSIGNED", 0, "Manually reassigned and routed by Admin");
                    break;
                    
                case "DELETE_COMPLAINT":
                    success = complaintDAO.deleteComplaint(data.get("id").getAsInt());
                    break;
                    
                case "UPDATE_PRIORITY":
                    success = complaintDAO.updatePriority(data.get("id").getAsInt(), data.get("priority").getAsString());
                    break;
                    
                case "ADD_STAFF":
                    User newStaff = new User();
                    newStaff.setName(data.get("name").getAsString());
                    newStaff.setEmail(data.get("email").getAsString());
                    newStaff.setPhone(data.get("phone").getAsString());
                    newStaff.setDepartment(data.get("department").getAsString());
                    newStaff.setPassword(PasswordUtil.hashPassWord(data.get("password").getAsString()));
                    newStaff.setRole("STAFF");
                    newStaff.setAvailable(true);
                    success = userDAO.registerUser(newStaff);
                    break;

                case "EDIT_USER":
                    int editId = data.get("id").getAsInt();
                    User u = userDAO.getUserById(editId);
                    if (u != null) {
                        u.setName(data.get("name").getAsString());
                        u.setEmail(data.get("email").getAsString());
                        u.setPhone(data.get("phone").getAsString());
                        if (data.has("department")) u.setDepartment(data.get("department").getAsString());
                        success = userDAO.updateUser(u);
                    }
                    break;
                    
                case "TOGGLE_USER_STATUS":
                    int uid = data.get("id").getAsInt();
                    boolean currentStatus = data.get("active").getAsBoolean();
                    success = userDAO.updateUserStatus(uid, !currentStatus);
                    break;
                    
                case "DELETE_USER":
                    success = userDAO.deleteUser(data.get("id").getAsInt());
                    break;
            }

            JsonObject response = new JsonObject();
            response.addProperty("success", success);
            resp.getWriter().write(gson.toJson(response));
            
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            JsonObject err = new JsonObject();
            err.addProperty("success", false);
            err.addProperty("message", e.getMessage());
            resp.getWriter().write(gson.toJson(err));
        }
    }
}