package daoimpl;

import dao.UserDAO;
import model.User;
import utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    @Override
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (name, email, role, password, phone, address, department_id, zone_id, ward_id, is_available, security_q1, security_a1, security_q2, security_a2, security_q3, security_a3) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole() != null ? user.getRole() : "CITIZEN");
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getAddress());
            
            // Handle Department ID mapping
            if (user.getDepartmentId() != null) ps.setInt(7, user.getDepartmentId());
            else if ("SANITATION".equals(user.getDepartment())) ps.setInt(7, 1);
            else if ("WATER".equals(user.getDepartment())) ps.setInt(7, 2);
            else if ("ROAD".equals(user.getDepartment())) ps.setInt(7, 3);
            else if ("HEALTH".equals(user.getDepartment())) ps.setInt(7, 4);
            else if ("ELECTRICAL".equals(user.getDepartment())) ps.setInt(7, 5);
            else ps.setNull(7, Types.INTEGER);

            ps.setObject(8, user.getZoneId());
            ps.setObject(9, user.getWardId());
            ps.setBoolean(10, user.isAvailable());
            
            ps.setString(11, user.getSecurityQ1());
            ps.setString(12, user.getSecurityA1());
            ps.setString(13, user.getSecurityQ2());
            ps.setString(14, user.getSecurityA2());
            ps.setString(15, user.getSecurityQ3());
            ps.setString(16, user.getSecurityA3());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Registration DB Error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public User loginUser(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (Exception e) {
            System.err.println("Login Query Error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean isEmailExists(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public User getAvailableStaff(String wardNumber, String department) {
        return getAvailableStaffForDepartment(department);
    }

    @Override
    public User getAvailableStaffForDepartment(String department) {
        int deptId = 0;
        if ("SANITATION".equalsIgnoreCase(department)) deptId = 1;
        else if ("WATER".equalsIgnoreCase(department)) deptId = 2;
        else if ("ROAD".equalsIgnoreCase(department)) deptId = 3;
        else if ("HEALTH".equalsIgnoreCase(department)) deptId = 4;
        else if ("ELECTRICAL".equalsIgnoreCase(department)) deptId = 5;

        // TRUE LOAD BALANCING LOGIC:
        // Picks the staff member with the LEAST number of active complaints.
        // If counts are equal, it rotates based on ID.
        String sql = "SELECT u.id, u.name, COUNT(c.id) as workload " +
                     "FROM users u " +
                     "LEFT JOIN complaints c ON u.id = c.assigned_to AND c.status NOT IN ('RESOLVED', 'REJECTED') " +
                     "WHERE u.role='STAFF' AND u.is_available = 1 AND (u.department_id = ? OR ? = 0) " +
                     "GROUP BY u.id " +
                     "ORDER BY workload ASC, u.id ASC " +
                     "LIMIT 1";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            ps.setInt(2, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setName(rs.getString("name"));
                    return u;
                }
            }
        } catch (Exception e) {
            System.err.println("Load Balancing Error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean updateStaffAvailability(int staffId, boolean available) {
        String sql = "UPDATE users SET is_available=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, staffId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<User> getUsersByRole(String role) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapUser(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete Error: " + e.getMessage());
            if (e.getErrorCode() == 1451) {
                updateUserStatus(id, false);
                return false; 
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updateUserStatus(int id, boolean active) {
        String sql = "UPDATE users SET is_available=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name=?, email=?, phone=?, department_id=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            
            int deptId = 0;
            if ("SANITATION".equals(user.getDepartment())) deptId = 1;
            else if ("WATER".equals(user.getDepartment())) deptId = 2;
            else if ("ROAD".equals(user.getDepartment())) deptId = 3;
            else if ("HEALTH".equals(user.getDepartment())) deptId = 4;
            else if ("ELECTRICAL".equals(user.getDepartment())) deptId = 5;
            
            if (deptId > 0) ps.setInt(4, deptId);
            else ps.setNull(4, Types.INTEGER);
            
            ps.setInt(5, user.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updatePassword(String email, String hashedPassword) {
        String sql = "UPDATE users SET password = ? WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private User mapUser(ResultSet rs) {
        User user = new User();
        try {
            user.setId(rs.getInt("id"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));
            user.setRole(rs.getString("role"));
            user.setPhone(rs.getString("phone"));
            user.setAddress(rs.getString("address"));
            user.setAvailable(rs.getBoolean("is_available"));
            
            int deptId = rs.getInt("department_id");
            user.setDepartmentId(deptId > 0 ? deptId : null);
            if (deptId == 1) user.setDepartment("SANITATION");
            else if (deptId == 2) user.setDepartment("WATER");
            else if (deptId == 3) user.setDepartment("ROAD");
            else if (deptId == 4) user.setDepartment("HEALTH");
            else if (deptId == 5) user.setDepartment("ELECTRICAL");
            else user.setDepartment("GENERAL");
            
            user.setSecurityQ1(rs.getString("security_q1"));
            user.setSecurityA1(rs.getString("security_a1"));
            user.setSecurityQ2(rs.getString("security_q2"));
            user.setSecurityA2(rs.getString("security_a2"));
            user.setSecurityQ3(rs.getString("security_q3"));
            user.setSecurityA3(rs.getString("security_a3"));

        } catch (SQLException e) {
            System.err.println("Mapping Error: " + e.getMessage());
        }
        return user;
    }
}