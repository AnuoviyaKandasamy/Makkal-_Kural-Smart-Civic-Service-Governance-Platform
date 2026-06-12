package controller;

import com.google.gson.Gson;
import daoimpl.UserDAOImpl;
import model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/citizens")
public class GetCitizensServlet extends HttpServlet {

    private UserDAOImpl userDAO = new UserDAOImpl();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        List<User> citizens = userDAO.getUsersByRole("CITIZEN");
        resp.getWriter().write(gson.toJson(citizens));
    }
}
