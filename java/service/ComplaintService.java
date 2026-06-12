package service;

import dao.ComplaintDAO;
import daoimpl.ComplaintDAOImpl;
import daoimpl.UserDAOImpl;
import model.Complaint;
import model.User;
import observer.ComplaintSubject;
import observer.CitizenObserver;
import java.util.List;

public class ComplaintService {

    private ComplaintDAO dao = new ComplaintDAOImpl();
    private UserDAOImpl userDAO = new UserDAOImpl();
    private AiService aiService = new AiService();
    private NotificationService notificationService = new NotificationService();

    public boolean updateStatus(int complaintId, String newStatus, int updatedBy, String remarks) {
        String oldStatus = dao.getStatusById(complaintId);
        boolean success = dao.updateComplaintStatus(complaintId, newStatus, updatedBy);

        if (success) {
            // Log history
            dao.addStatusHistory(complaintId, oldStatus, newStatus, updatedBy, remarks);

            Complaint c = dao.getComplaintById(complaintId);
            if (c != null) {
                // Feature 6: Notify via Email/SMS
                notificationService.notifyStatusChange(c, oldStatus, newStatus);
                
                // WebSocket/Observer Notification
                ComplaintSubject subject = ComplaintSubject.getInstance();
                subject.removeAllObservers();
                subject.addObserver(new CitizenObserver(c.getCitizenName()));
                subject.notifyObservers("Complaint #" + complaintId + " updated to " + newStatus);
            }
        }

        return success;
    }

    public Complaint getComplaintById(int id) {
        return dao.getComplaintById(id);
    }

    public int createComplaint(Complaint complaint) {
        // 1. Enrich with AI (Feature 1)
        aiService.enrichComplaintWithAi(complaint);
        
        // 2. Map department
        mapDepartment(complaint);
        
        // 3. Save complaint
        int id = dao.addComplaint(complaint);
        
        if (id > 0) {
            complaint.setId(id);
            // 4. Auto Assign to Staff
            autoAssign(complaint);
        }
        
        return id;
    }

    private void mapDepartment(Complaint complaint) {
        String category = (complaint.getAiCategory() != null) ? complaint.getAiCategory() : (complaint.getCategory() != null ? complaint.getCategory() : "");
        category = category.toUpperCase();
        
        String desc = complaint.getDescription() != null ? complaint.getDescription().toUpperCase() : "";
        String combined = category + " " + desc;
        
        if (combined.contains("WATER") || combined.contains("DRAIN") || combined.contains("LEAKAGE") || combined.contains("PIPE") || combined.contains("SEWAGE")) {
            complaint.setDepartment("WATER");
            complaint.setDepartmentId(2);
        } else if (combined.contains("GARBAGE") || combined.contains("WASTE") || combined.contains("CLEAN") || combined.contains("SANITATION") || combined.contains("MOSQUITO") || combined.contains("BIN")) {
            complaint.setDepartment("SANITATION");
            complaint.setDepartmentId(1);
        } else if (combined.contains("ROAD") || combined.contains("STREET") || combined.contains("BRIDGE") || combined.contains("POTHOLE") || combined.contains("PATHWAY")) {
            complaint.setDepartment("PUBLIC WORKS");
            complaint.setDepartmentId(3);
        } else if (combined.contains("LIGHT") || combined.contains("ELECTRIC") || combined.contains("POWER") || combined.contains("CURRENT") || combined.contains("WIRE")) {
            complaint.setDepartment("ELECTRICAL");
            complaint.setDepartmentId(4);
        } else {
            complaint.setDepartment("GENERAL");
            complaint.setDepartmentId(5);
        }
    }

    private void autoAssign(Complaint complaint) {
        User staff = userDAO.getAvailableStaffForDepartment(complaint.getDepartment());
        
        if (staff != null) {
            boolean assigned = dao.assignComplaint(complaint.getId(), staff.getId());
            if (assigned) {
                dao.addStatusHistory(complaint.getId(), "OPEN", "ASSIGNED", 0, "System: Automatically assigned to " + staff.getName() + " from " + complaint.getDepartment() + " department.");
                // Feature 6: Notify Assignment
                notificationService.notifyAssignment(complaint, staff);
            }
        } else {
            dao.addStatusHistory(complaint.getId(), "OPEN", "PENDING_ASSIGNMENT", 0, "System: No staff available in " + complaint.getDepartment() + ". AI Summary: " + complaint.getAiSummary());
        }
    }

    public List<Complaint> getComplaintsByStaff(int staffId) {
        return dao.getComplaintsByStaff(staffId);
    }

    public List<Complaint> getAllComplaints() {
        return dao.getAllComplaints();
    }
}