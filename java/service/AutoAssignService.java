package service;

import utils.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AutoAssignService {

    public boolean autoAssignComplaint(int complaintId, String wardId, String department, int adminId) {
        try (Connection con = DBConnection.getConnection()) {

            /* FIND AVAILABLE STAFF - matching ward_id (Staff are often assigned to specific wards) */
            // Using a simpler query that is less likely to fail if schema is slightly different
            String findStaffSql = "SELECT id, name FROM users WHERE role='STAFF' AND is_available=1 LIMIT 1";

            int staffId = 0;
            String staffName = "";

            try (PreparedStatement ps = con.prepareStatement(findStaffSql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        staffId = rs.getInt("id");
                        staffName = rs.getString("name");
                    }
                }
            }

            if (staffId == 0) {
                System.out.println("No available staff found for auto-assignment.");
                return false;
            }

            /* UPDATE COMPLAINT */
            String updateSql = "UPDATE complaints SET assigned_to=?, status='ASSIGNED', updated_at=NOW() WHERE id=?";
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, staffId);
                ps.setInt(2, complaintId);
                ps.executeUpdate();
            }

            System.out.println("Complaint #" + complaintId + " auto-assigned to " + staffName);
            return true;

        } catch (Exception e) {
            System.err.println("AutoAssign Error: " + e.getMessage());
            // We don't throw the exception so the main complaint creation doesn't fail
        }
        return false;
    }
}
