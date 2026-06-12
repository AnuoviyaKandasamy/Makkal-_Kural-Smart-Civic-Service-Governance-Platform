package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import scheduler.EscalationTask;
import utils.DBConnection;
import utils.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebServlet(value = "/start", loadOnStartup = 1)
public class StartupServlet extends HttpServlet {

    private ScheduledExecutorService scheduler;

    @Override
    public void init() {
        System.out.println("Makkal Kural Enterprise OS: Initializing...");
        initializeDatabase();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(new EscalationTask(), 0, 24, TimeUnit.HOURS);
    }

    private void initializeDatabase() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // 1. Ensure Departments exist
            stmt.execute("CREATE TABLE IF NOT EXISTS departments (id INT PRIMARY KEY, name VARCHAR(100))");
            
            String[] depts = {"SANITATION", "WATER", "PUBLIC WORKS", "ELECTRICAL", "GENERAL"};
            for (int i = 0; i < depts.length; i++) {
                String checkSql = "INSERT IGNORE INTO departments (id, name) VALUES (" + (i+1) + ", '" + depts[i] + "')";
                stmt.execute(checkSql);
            }

            // 2. Seed Admin
            // Delete old admin to ensure password/schema sync
            stmt.execute("DELETE FROM users WHERE email = 'admin@makkalkural.gov.in'");

            String hashed = PasswordUtil.hashPassWord("Admin@123");
            String adminSql = "INSERT INTO users (name, email, role, password, is_available) VALUES (?, ?, ?, ?, ?)";
            
            try (PreparedStatement ps = conn.prepareStatement(adminSql)) {
                ps.setString(1, "System Administrator");
                ps.setString(2, "admin@makkalkural.gov.in");
                ps.setString(3, "ADMIN");
                ps.setString(4, hashed);
                ps.setBoolean(5, true);
                ps.executeUpdate();
            }
            
            // 3. Data Cleanup/Fix: Assign department_id to complaints that don't have it
            stmt.execute("UPDATE complaints SET department_id = 1 WHERE department_id IS NULL AND (category LIKE '%Garbage%' OR category LIKE '%Waste%')");
            stmt.execute("UPDATE complaints SET department_id = 2 WHERE department_id IS NULL AND (category LIKE '%Water%' OR category LIKE '%Drain%')");
            stmt.execute("UPDATE complaints SET department_id = 3 WHERE department_id IS NULL AND (category LIKE '%Road%' OR category LIKE '%Street%')");
            stmt.execute("UPDATE complaints SET department_id = 4 WHERE department_id IS NULL AND (category LIKE '%Light%' OR category LIKE '%Electric%')");
            stmt.execute("UPDATE complaints SET department_id = 5 WHERE department_id IS NULL");

            System.out.println("Database Initialized: Departments seeded and Complaints mapped.");
        } catch (Exception e) {
            System.err.println("DB Init Warning: " + e.getMessage());
        }
    }

    @Override
    public void destroy() {
        if (scheduler != null) scheduler.shutdown();
    }
}