

package controller;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import utils.DBConnection;

import websocket.NotificationSocket;

import java.io.BufferedReader;
import java.io.IOException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/admin/reassign")

public class AdminReassignServlet extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");

        response.setCharacterEncoding("UTF-8");

        JSONObject result = new JSONObject();

        Object userIdAttr = request.getAttribute("userId");

        if (userIdAttr == null) {

            response.setStatus(401);

            result.put("message", "Unauthorized");

            response.getWriter().print(result.toString());

            return;
        }

        int adminId = (int) userIdAttr;

        try {

            StringBuilder sb = new StringBuilder();

            BufferedReader br = request.getReader();

            String line;

            while ((line = br.readLine()) != null) {

                sb.append(line);
            }

            JSONObject json = new JSONObject(sb.toString());

            int complaintId = json.getInt("complaintId");

            int staffId = json.getInt("staffId");

            Connection con = null;

            PreparedStatement ps = null;

            try {

                con = DBConnection.getConnection();

                String staffName = "";

                String staffSql = "SELECT name " + "FROM users " + "WHERE id=? " + "AND role='STAFF'";

                try (

                        PreparedStatement staffPs = con.prepareStatement(staffSql)

                ) {

                    staffPs.setInt(1, staffId);

                    ResultSet rs = staffPs.executeQuery();

                    if (rs.next()) {

                        staffName = rs.getString("name");
                    }
                }


                String updateSql = "UPDATE complaints " + "SET assigned_to=?, " + "status='ASSIGNED', " + "updated_at=NOW() " + "WHERE id=?";

                ps = con.prepareStatement(updateSql);

                ps.setInt(1, staffId);

                ps.setInt(2, complaintId);

                int updated = ps.executeUpdate();

                if (updated <= 0) {

                    response.setStatus(500);

                    result.put("message", "Reassign Failed");

                    response.getWriter().print(result.toString());

                    return;
                }


                String assignSql = "INSERT INTO complaint_assignments " + "(" + "complaint_id, " + "assigned_to, " + "assigned_by, " + "status" + ") " + "VALUES (?,?,?,?)";

                try (

                        PreparedStatement assignPs = con.prepareStatement(assignSql)

                ) {

                    assignPs.setInt(1, complaintId);

                    assignPs.setInt(2, staffId);

                    assignPs.setInt(3, adminId);

                    assignPs.setString(4, "REASSIGNED");

                    assignPs.executeUpdate();
                }


                String historySql = "INSERT INTO complaint_history " + "(" + "complaint_id, " + "old_status, " + "new_status, " + "updated_by, " + "remarks" + ") " + "VALUES (?,?,?,?,?)";

                try (

                        PreparedStatement historyPs = con.prepareStatement(historySql)

                ) {

                    historyPs.setInt(1, complaintId);

                    historyPs.setString(2, "ASSIGNED");

                    historyPs.setString(3, "ASSIGNED");

                    historyPs.setInt(4, adminId);

                    historyPs.setString(5, "Complaint reassigned to " + staffName);

                    historyPs.executeUpdate();
                }


                NotificationSocket.broadcast("Complaint #" + complaintId + " reassigned to " + staffName);


                result.put("message", "Complaint Reassigned Successfully");

                result.put("complaintId", complaintId);

                result.put("staffName", staffName);

                response.getWriter().print(result.toString());

            } finally {

                try {

                    if (ps != null) {

                        ps.close();
                    }

                } catch (Exception e) {

                    e.printStackTrace();
                }

                try {

                    if (con != null) {

                        con.close();
                    }

                } catch (Exception e) {

                    e.printStackTrace();
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(500);

            result.put("message", "Internal Server Error");

            result.put("error", e.getMessage());

            response.getWriter().print(result.toString());
        }
    }
}