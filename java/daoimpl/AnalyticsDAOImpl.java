package daoimpl;

import dao.AnalyticsDAO;
import model.DashboardStats;
import model.Complaint;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsDAOImpl implements AnalyticsDAO {

    @Override
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM complaints"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.setTotalComplaints(rs.getInt(1));
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM complaints WHERE status='OPEN'"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.setOpenComplaints(rs.getInt(1));
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM complaints WHERE status='RESOLVED'"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.setResolvedComplaints(rs.getInt(1));
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM complaints WHERE status='ESCALATED'"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.setEscalatedComplaints(rs.getInt(1));
            }
            
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role='CITIZEN'"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.setTotalCitizens(rs.getInt(1));
            }
            
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role='STAFF'"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) stats.setTotalStaff(rs.getInt(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

    @Override
    public Map<String, Integer> getStatusAnalytics() {
        Map<String, Integer> map = new HashMap<>();
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT status, COUNT(*) AS count FROM complaints GROUP BY status"); 
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    @Override
    public Map<String, Integer> getPriorityAnalytics() {
        Map<String, Integer> map = new HashMap<>();
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT priority, COUNT(*) AS count FROM complaints GROUP BY priority"); 
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("priority"), rs.getInt("count"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    @Override
    public Map<Integer, Integer> getDepartmentAnalytics() {
        Map<Integer, Integer> map = new HashMap<>();
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT department_id, COUNT(*) AS count FROM complaints GROUP BY department_id"); 
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("department_id"), rs.getInt("count"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    @Override
    public List<Complaint> getGeoAnalytics() {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT id, latitude, longitude, status, title FROM complaints WHERE latitude IS NOT NULL AND longitude IS NOT NULL";
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Complaint c = new Complaint();
                c.setId(rs.getInt("id"));
                c.setLatitude(rs.getDouble("latitude"));
                c.setLongitude(rs.getDouble("longitude"));
                c.setStatus(rs.getString("status"));
                c.setTitle(rs.getString("title"));
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}