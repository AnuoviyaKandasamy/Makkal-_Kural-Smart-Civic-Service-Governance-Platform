package controller;

import dao.UserDAO;
import daoimpl.UserDAOImpl;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import org.json.JSONObject;
import utils.JwtUtil;
import utils.PasswordUtil;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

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
                res.getWriter().write("{\"message\":\"Request body empty\"}");
                return;
            }

            JSONObject body = new JSONObject(sb.toString());
            String email = body.optString("email", "").trim().toLowerCase();
            String password = body.optString("password", "");

            if (email.isEmpty() || password.isEmpty()) {
                res.setStatus(400);
                res.getWriter().write("{\"message\":\"Email and password required\"}");
                return;
            }

            User user = userDAO.loginUser(email);

            if (user != null) {
                try {
                    if (PasswordUtil.checkPassWord(password, user.getPassword())) {
                        // FIX: Added name to token generation for better personalization
                        String token = JwtUtil.generateToken(user.getEmail(), user.getRole(), user.getId(), user.getName());

                        JSONObject resp = new JSONObject();
                        resp.put("message", "Authorized");
                        resp.put("token", token);
                        resp.put("role", user.getRole());
                        resp.put("name", user.getName());
                        resp.put("email", user.getEmail());
                        
                        res.setStatus(200);
                        res.getWriter().write(resp.toString());
                    } else {
                        res.setStatus(401);
                        res.getWriter().write("{\"message\":\"Invalid password\"}");
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Hash error for user " + email + ": " + e.getMessage());
                    res.setStatus(500);
                    res.getWriter().write("{\"message\":\"Account security mismatch. Please reset your password or register again.\"}");
                }
            } else {
                res.setStatus(401);
                res.getWriter().write("{\"message\":\"No account found with this email\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            res.getWriter().write("{\"message\":\"System error: " + e.getMessage() + "\"}");
        }
    }
}