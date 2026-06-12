package controller;

import com.google.gson.Gson;
import dao.ComplaintDAO;
import daoimpl.ComplaintDAOImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Complaint;

import java.io.IOException;
import java.util.List;

@WebServlet("/complaints/user")
public class UserComplaintsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = Integer.parseInt(req.getParameter("userId"));

        ComplaintDAO dao = new ComplaintDAOImpl();

        List<Complaint> complaints = dao.getComplaintsByUser(userId);

        Gson gson = new Gson();
        String json = gson.toJson(complaints);
        res.setContentType("application/json");
        res.getWriter().write(json);
    }

}
