package daoimpl;

import dao.ComplaintDAO;
import model.Complaint;
import model.ComplaintStatusHistory;
import utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAOImpl implements ComplaintDAO {

    @Override
    public int addComplaint(Complaint c) {
        String sql = "INSERT INTO complaints (user_id, title, category, description, location, latitude, longitude, priority, status, image_path, department_id, zone_id, ward_id, ai_summary) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, c.getUserId());
            ps.setString(2, c.getTitle());
            ps.setString(3, c.getCategory());
            ps.setString(4, c.getDescription());
            ps.setString(5, c.getLocation());
            
            if (c.getLatitude() != null) ps.setDouble(6, c.getLatitude());
            else ps.setNull(6, Types.DECIMAL);
            
            if (c.getLongitude() != null) ps.setDouble(7, c.getLongitude());
            else ps.setNull(7, Types.DECIMAL);
            
            ps.setString(8, c.getPriority() != null ? c.getPriority() : "MEDIUM");
            ps.setString(9, "OPEN");
            ps.setString(10, c.getImagePath());
            
            if (c.getDepartmentId() != null && c.getDepartmentId() > 0) ps.setInt(11, c.getDepartmentId());
            else ps.setNull(11, Types.INTEGER);
            
            if (c.getZoneId() != null && c.getZoneId() > 0) ps.setInt(12, c.getZoneId());
            else ps.setNull(12, Types.INTEGER);
            
            if (c.getWardId() != null && c.getWardId() > 0) ps.setInt(13, c.getWardId());
            else ps.setNull(13, Types.INTEGER);
            
            ps.setString(14, c.getAiSummary());

            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("DB Error: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public List<Complaint> getComplaintsByUser(int userId) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT c.*, u.name as citizen_name, u.email as citizen_email, u.phone as citizen_phone, " +
                     "s.name as staff_name, s.phone as staff_phone FROM complaints c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "LEFT JOIN users s ON c.assigned_to = s.id " +
                     "WHERE c.user_id=? ORDER BY c.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapComplaint(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateComplaintStatus(int complaintId, String newStatus, int updatedBy) {
        String sql = "UPDATE complaints SET status=?, updated_at=NOW() WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, complaintId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public String getStatusById(int id) {
        String sql = "SELECT status FROM complaints WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("status");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void autoEscalateOldComplaints() {
        String sql = "UPDATE complaints SET status='ESCALATED', priority='URGENT' WHERE status IN ('OPEN', 'ASSIGNED') AND created_at < (NOW() - INTERVAL 3 DAY)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public Complaint getComplaintById(int id) {
        String sql = "SELECT c.*, u.name as citizen_name, u.email as citizen_email, u.phone as citizen_phone, " +
                     "s.name as staff_name, s.phone as staff_phone FROM complaints c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "LEFT JOIN users s ON c.assigned_to = s.id " +
                     "WHERE c.id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapComplaint(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Complaint> getComplaintsByStaff(int staffId) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT c.*, u.name as citizen_name, u.email as citizen_email, u.phone as citizen_phone, " +
                     "s.name as staff_name, s.phone as staff_phone FROM complaints c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "LEFT JOIN users s ON c.assigned_to = s.id " +
                     "WHERE c.assigned_to=? ORDER BY c.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapComplaint(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT c.*, u.name as citizen_name, u.email as citizen_email, u.phone as citizen_phone, " +
                     "s.name as staff_name, s.phone as staff_phone FROM complaints c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "LEFT JOIN users s ON c.assigned_to = s.id " +
                     "ORDER BY c.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapComplaint(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean assignComplaint(int complaintId, int staffId) {
        String sql = "UPDATE complaints SET assigned_to=?, status='ASSIGNED', assigned_date=NOW(), updated_at=NOW() WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            ps.setInt(2, complaintId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updateDepartment(int complaintId, int departmentId) {
        String sql = "UPDATE complaints SET department_id=?, updated_at=NOW() WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            ps.setInt(2, complaintId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean addStatusHistory(int complaintId, String oldStatus, String newStatus, int updatedBy, String remarks) {
        String sql = "INSERT INTO complaint_history (complaint_id, old_status, new_status, updated_by, remarks) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            ps.setString(2, oldStatus);
            ps.setString(3, newStatus);
            ps.setInt(4, updatedBy);
            ps.setString(5, remarks);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<ComplaintStatusHistory> getStatusHistory(int complaintId) {
        List<ComplaintStatusHistory> history = new ArrayList<>();
        String sql = "SELECT h.*, u.name as updater_name FROM complaint_history h " +
                     "LEFT JOIN users u ON h.updated_by = u.id " +
                     "WHERE h.complaint_id=? ORDER BY h.updated_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ComplaintStatusHistory h = new ComplaintStatusHistory();
                    h.setId(rs.getInt("id"));
                    h.setComplaintId(rs.getInt("complaint_id"));
                    h.setOldStatus(rs.getString("old_status"));
                    h.setNewStatus(rs.getString("new_status"));
                    h.setUpdatedBy(rs.getInt("updated_by"));
                    h.setUpdaterName(rs.getString("updater_name"));
                    h.setRemarks(rs.getString("remarks"));
                    h.setUpdatedAt(rs.getTimestamp("updated_at"));
                    history.add(h);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return history;
    }

    @Override
    public boolean deleteComplaint(int id) {
        String sql = "DELETE FROM complaints WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updatePriority(int id, String priority) {
        String sql = "UPDATE complaints SET priority=?, updated_at=NOW() WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, priority);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private Complaint mapComplaint(ResultSet rs) throws Exception {
        Complaint c = new Complaint();
        c.setId(rs.getInt("id"));
        c.setUserId(rs.getInt("user_id"));
        c.setTitle(rs.getString("title"));
        c.setCategory(rs.getString("category"));
        c.setDescription(rs.getString("description"));
        c.setLocation(rs.getString("location"));
        c.setLatitude(rs.getDouble("latitude"));
        c.setLongitude(rs.getDouble("longitude"));
        c.setPriority(rs.getString("priority"));
        c.setStatus(rs.getString("status"));
        c.setImagePath(rs.getString("image_path"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        c.setAssignedTo(rs.getInt("assigned_to"));
        c.setAssignedDate(rs.getTimestamp("assigned_date"));
        c.setCompletedDate(rs.getTimestamp("completed_date"));
        c.setAiSummary(rs.getString("ai_summary"));

        int deptId = rs.getInt("department_id");
        c.setDepartmentId(deptId);
        
        if (deptId == 1) c.setDepartment("SANITATION");
        else if (deptId == 2) c.setDepartment("WATER");
        else if (deptId == 3) c.setDepartment("ROAD");
        else if (deptId == 4) c.setDepartment("HEALTH");
        else if (deptId == 5) c.setDepartment("ELECTRICAL");
        else c.setDepartment("GENERAL");

        try { c.setZoneId(rs.getInt("zone_id")); } catch(Exception e) {}
        try { c.setWardId(rs.getInt("ward_id")); } catch(Exception e) {}
        
        c.setCitizenName(rs.getString("citizen_name"));
        c.setCitizenEmail(rs.getString("citizen_email"));
        c.setCitizenPhone(rs.getString("citizen_phone"));
        
        c.setStaffName(rs.getString("staff_name"));
        c.setStaffPhone(rs.getString("staff_phone"));
        
        return c;
    }
}