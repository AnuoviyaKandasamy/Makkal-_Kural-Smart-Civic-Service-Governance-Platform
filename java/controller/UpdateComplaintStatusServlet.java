package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import model.User;
import service.ComplaintService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/staff/update-status")
public class UpdateComplaintStatusServlet extends HttpServlet {

    private ComplaintService service = new ComplaintService();
    private Gson gson = new Gson();

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        
        Integer userId = (Integer) req.getAttribute("userId");
        if (userId == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"message\":\"User context missing\"}");
            return;
        }

        JsonObject data = gson.fromJson(req.getReader(), JsonObject.class);
        
        int complaintId = data.get("id").getAsInt();
        String status = data.get("status").getAsString();
        String remarks = data.has("remarks") ? data.get("remarks").getAsString() : "Updated by staff";

        boolean success = service.updateStatus(complaintId, status, userId, remarks);

        JsonObject response = new JsonObject();
        response.addProperty("success", success);
        resp.getWriter().write(gson.toJson(response));
    }
}
