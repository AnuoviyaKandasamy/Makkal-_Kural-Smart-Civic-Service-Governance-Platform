package controller;

import com.google.gson.Gson;
import dao.AnalyticsDAO;
import daoimpl.AnalyticsDAOImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DashboardStats;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {

        AnalyticsDAO dao = new AnalyticsDAOImpl();

        DashboardStats stats = dao.getDashboardStats();

        Gson gson = new Gson();

        String json = gson.toJson(stats);

        res.setContentType("application/json");

        res.getWriter().write(json);
    }
}
