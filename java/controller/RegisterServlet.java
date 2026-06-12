package controller;

import dao.UserDAO;
import daoimpl.UserDAOImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import org.json.JSONObject;
import utils.PasswordUtil;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAOImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        try {
            StringBuilder sb = new StringBuilder();
            String line;
            try (BufferedReader reader = req.getReader()) {
                while ((line = reader.readLine()) != null) sb.append(line);
            }

            if (sb.length() == 0) {
                res.setStatus(400);
                res.getWriter().write("{\"message\":\"Invalid registration data\"}");
                return;
            }

            JSONObject json = new JSONObject(sb.toString());
            String name = json.optString("name", "").trim();
            String email = json.optString("email", "").trim().toLowerCase();
            String rawPassword = json.optString("password", "");

            if (name.isEmpty() || email.isEmpty() || rawPassword.length() < 6) {
                res.setStatus(400);
                res.getWriter().write("{\"message\":\"Please fill all required fields correctly.\"}");
                return;
            }

            if (userDAO.isEmailExists(email)) {
                res.setStatus(409);
                res.getWriter().write("{\"message\":\"This email is already registered.\"}");
                return;
            }

            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setRole("CITIZEN");
            user.setPassword(PasswordUtil.hashPassWord(rawPassword));
            user.setPhone(json.optString("phone", null));
            user.setAddress(json.optString("address", null));
            user.setAvailable(true);
            
            user.setSecurityQ1(json.optString("securityQ1"));
            user.setSecurityA1(json.optString("securityA1"));
            user.setSecurityQ2(json.optString("securityQ2"));
            user.setSecurityA2(json.optString("securityA2"));
            user.setSecurityQ3(json.optString("securityQ3"));
            user.setSecurityA3(json.optString("securityA3"));
            
            // We leave zoneId and wardId as null for now to avoid Foreign Key errors
            // Users can update their profile with location details later
            user.setZoneId(null);
            user.setWardId(null);

            if (userDAO.registerUser(user)) {
                res.setStatus(201);
                res.getWriter().write("{\"message\":\"Account created successfully!\"}");
            } else {
                res.setStatus(500);
                res.getWriter().write("{\"message\":\"Registration failed. Please try a different email or contact support.\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            res.getWriter().write("{\"message\":\"System error: " + e.getMessage() + "\"}");
        }
    }
}