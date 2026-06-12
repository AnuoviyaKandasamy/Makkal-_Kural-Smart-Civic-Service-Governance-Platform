package scheduler;

import dao.ComplaintDAO;
import daoimpl.ComplaintDAOImpl;

public class EscalationTask implements Runnable {

    private final ComplaintDAO complaintDAO = new ComplaintDAOImpl();

    @Override
    public void run() {
        try {
            System.out.println("Running Auto-Escalation Task...");
            complaintDAO.autoEscalateOldComplaints();
        } catch (Exception e) {
            System.err.println("Error in EscalationTask: " + e.getMessage());
            e.printStackTrace();
        }
    }
}