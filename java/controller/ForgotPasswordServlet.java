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

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAOImpl();

    // Standard Common Questions
    private static final String Q1 = "What was your favorite childhood cartoon?";
    private static final String Q2 = "What is your favorite food?";
    private static final String Q3 = "What is your funniest nickname?";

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

            JSONObject body = new JSONObject(sb.toString());
            String action = body.optString("action");
            String email = body.optString("email", "").trim().toLowerCase();

            if (email.isEmpty()) {
                res.setStatus(400);
                res.getWriter().write("{\"message\":\"Email is required\"}");
                return;
            }

            if ("get-questions".equals(action)) {
                User user = userDAO.loginUser(email);
                if (user != null) {
                    JSONObject responseJson = new JSONObject();
                    // Use stored questions or default to common ones
                    responseJson.put("q1", (user.getSecurityQ1() != null && !user.getSecurityQ1().isEmpty()) ? user.getSecurityQ1() : Q1);
                    responseJson.put("q2", (user.getSecurityQ2() != null && !user.getSecurityQ2().isEmpty()) ? user.getSecurityQ2() : Q2);
                    responseJson.put("q3", (user.getSecurityQ3() != null && !user.getSecurityQ3().isEmpty()) ? user.getSecurityQ3() : Q3);
                    res.setStatus(200);
                    res.getWriter().write(responseJson.toString());
                } else {
                    res.setStatus(404);
                    res.getWriter().write("{\"message\":\"Email not registered\"}");
                }
            } else if ("verify-answers".equals(action)) {
                User user = userDAO.loginUser(email);
                if (user != null) {
                    String a1 = body.optString("a1", "").trim();
                    String a2 = body.optString("a2", "").trim();
                    String a3 = body.optString("a3", "").trim();

                    // If user has no answers (old account), they cannot reset this way
                    if (user.getSecurityA1() == null || user.getSecurityA1().isEmpty()) {
                        res.setStatus(400);
                        res.getWriter().write("{\"message\":\"Security questions not set for this account. Contact admin.\"}");
                        return;
                    }

                    if (a1.equalsIgnoreCase(user.getSecurityA1()) &&
                        a2.equalsIgnoreCase(user.getSecurityA2()) &&
                        a3.equalsIgnoreCase(user.getSecurityA3())) {
                        res.setStatus(200);
                        res.getWriter().write("{\"message\":\"Answers verified\"}");
                    } else {
                        res.setStatus(400);
                        res.getWriter().write("{\"message\":\"Incorrect security answers\"}");
                    }
                } else {
                    res.setStatus(404);
                    res.getWriter().write("{\"message\":\"User not found\"}");
                }
            } else if ("reset-password".equals(action)) {
                String a1 = body.optString("a1", "").trim();
                String a2 = body.optString("a2", "").trim();
                String a3 = body.optString("a3", "").trim();
                String newPassword = body.optString("password");

                User user = userDAO.loginUser(email);
                if (user != null && user.getSecurityA1() != null &&
                    a1.equalsIgnoreCase(user.getSecurityA1()) &&
                    a2.equalsIgnoreCase(user.getSecurityA2()) &&
                    a3.equalsIgnoreCase(user.getSecurityA3())) {
                    
                    String hashed = PasswordUtil.hashPassWord(newPassword);
                    if (userDAO.updatePassword(email, hashed)) {
                        res.setStatus(200);
                        res.getWriter().write("{\"message\":\"Password updated successfully\"}");
                    } else {
                        res.setStatus(500);
                        res.getWriter().write("{\"message\":\"Database error updating password\"}");
                    }
                } else {
                    res.setStatus(400);
                    res.getWriter().write("{\"message\":\"Verification failed\"}");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            res.getWriter().write("{\"message\":\"Error: " + e.getMessage() + "\"}");
        }
    }
}