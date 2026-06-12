package service;

import model.Complaint;
import model.User;

/**
 * Notification Service for Makkal Kural.
 * Handles Email, SMS (Mock), and System Alerts.
 */
public class NotificationService {

    private EmailService emailService = new EmailService();

    public void notifyStatusChange(Complaint complaint, String oldStatus, String newStatus) {
        // 1. Send Rich HTML Email
        if (complaint.getCitizenEmail() != null) {
            emailService.sendStatusUpdateMail(complaint.getCitizenEmail(), complaint.getId(), newStatus);
        }

        // 2. Mock SMS/WhatsApp Notification
        if (complaint.getCitizenPhone() != null) {
            String message = String.format("Dear %s, your complaint #%d status has been updated from %s to %s.", 
                                            complaint.getCitizenName(), complaint.getId(), oldStatus, newStatus);
            sendMockSms(complaint.getCitizenPhone(), message);
        }
        
        System.out.println("[Notification] Sent status update to " + complaint.getCitizenName());
    }

    public void notifyAssignment(Complaint complaint, User staff) {
        // 1. Notify Citizen
        if (complaint.getCitizenEmail() != null) {
            emailService.sendAssignmentMail(complaint.getCitizenEmail(), complaint.getId(), staff.getName());
        }
        
        // 2. Notify Staff (Rich Email)
        if (staff.getEmail() != null) {
            String subject = "New Complaint Assigned - #" + complaint.getId();
            String message = String.format("Complaint #%d has been assigned to you. Priority: %s.", 
                                            complaint.getId(), complaint.getPriority());
            emailService.sendHtmlEmail(staff.getEmail(), subject, message);
        }

        // 3. Mock SMS for Citizen
        if (complaint.getCitizenPhone() != null) {
            String citizenMsg = String.format("Dear %s, your complaint #%d has been assigned to officer %s.", 
                                               complaint.getCitizenName(), complaint.getId(), staff.getName());
            sendMockSms(complaint.getCitizenPhone(), citizenMsg);
        }
    }

    private void sendMockSms(String phone, String message) {
        System.out.println("--------------------------------------------------");
        System.out.println("SENDING SMS TO: " + phone);
        System.out.println("MESSAGE: " + message);
        System.out.println("--------------------------------------------------");
    }
}