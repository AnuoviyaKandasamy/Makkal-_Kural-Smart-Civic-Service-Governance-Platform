package dao;

import model.Complaint;
import model.ComplaintStatusHistory;
import java.util.List;

public interface ComplaintDAO {
    int addComplaint(Complaint c);

    List<Complaint> getComplaintsByUser(int userId);

    boolean updateComplaintStatus(int complaintId, String newStatus, int updatedBy);

    String getStatusById(int id);

    void autoEscalateOldComplaints();

    Complaint getComplaintById(int id);
    
    List<Complaint> getComplaintsByStaff(int staffId);
    
    List<Complaint> getAllComplaints();
    
    boolean assignComplaint(int complaintId, int staffId);

    boolean updateDepartment(int complaintId, int departmentId);

    boolean addStatusHistory(int complaintId, String oldStatus, String newStatus, int updatedBy, String remarks);

    List<ComplaintStatusHistory> getStatusHistory(int complaintId);
    
    boolean deleteComplaint(int id);
    
    boolean updatePriority(int id, String priority);
}