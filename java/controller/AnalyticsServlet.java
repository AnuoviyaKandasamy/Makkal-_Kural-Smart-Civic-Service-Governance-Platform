package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;
import utils.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin/analytics/deep-dive")
public class AnalyticsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        JSONObject result = new JSONObject();

        try (Connection con = DBConnection.getConnection()) {
            
            // 1. High Level Metrics
            result.put("total", getCount(con, "SELECT COUNT(*) FROM complaints"));
            result.put("resolved", getCount(con, "SELECT COUNT(*) FROM complaints WHERE status IN ('RESOLVED','COMPLETED')"));
            result.put("escalated", getCount(con, "SELECT COUNT(*) FROM complaints WHERE status='ESCALATED'"));
            
            // 2. Department Efficiency (SaaS Insight)
            JSONArray deptEff = new JSONArray();
            String sql = "SELECT d.name, COUNT(c.id) as total, " +
                         "AVG(TIMESTAMPDIFF(HOUR, c.created_at, c.updated_at)) as avg_hours " +
                         "FROM departments d LEFT JOIN complaints c ON d.id = c.department_id " +
                         "GROUP BY d.id";
            try(PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    JSONObject obj = new JSONObject();
                    obj.put("name", rs.getString("name"));
                    obj.put("count", rs.getInt("total"));
                    obj.put("efficiency", rs.getDouble("avg_hours"));
                    deptEff.put(obj);
                }
            }
            result.put("departmentEfficiency", deptEff);

            // 3. AI Sentiment Distribution
            JSONArray sentiment = new JSONArray();
            String sSql = "SELECT ai_sentiment, COUNT(*) as count FROM complaints WHERE ai_sentiment IS NOT NULL GROUP BY ai_sentiment";
            try(PreparedStatement ps = con.prepareStatement(sSql); ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    JSONObject obj = new JSONObject();
                    obj.put("label", rs.getString("ai_sentiment"));
                    obj.put("value", rs.getInt("count"));
                    sentiment.put(obj);
                }
            }
            result.put("sentimentData", sentiment);

            // 4. Monthly Trend
            JSONArray trend = new JSONArray();
            String tSql = "SELECT DATE_FORMAT(created_at, '%b') as month, COUNT(*) as count FROM complaints GROUP BY MONTH(created_at) ORDER BY MONTH(created_at)";
            try(PreparedStatement ps = con.prepareStatement(tSql); ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    JSONObject obj = new JSONObject();
                    obj.put("month", rs.getString("month"));
                    obj.put("count", rs.getInt("count"));
                    trend.put(obj);
                }
            }
            result.put("monthlyTrend", trend);

            response.getWriter().print(result);

        } catch (Exception e) {
            response.setStatus(500);
            response.getWriter().print("{\"message\":\"Analytics Engine Error\"}");
        }
    }

    private int getCount(Connection con, String sql) {
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {}
        return 0;
    }
}
