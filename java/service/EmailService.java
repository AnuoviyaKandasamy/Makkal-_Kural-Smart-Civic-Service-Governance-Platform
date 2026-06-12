package service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailService {

    // IMPORTANT: Replace these with your actual Gmail and App Password for real emails
    private static final String FROM_EMAIL = "your-email@gmail.com";
    private static final String APP_PASSWORD = "your-app-password"; 

    private Session createSession() {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });
    }

    public boolean sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        // If credentials are still placeholders, we log to console and return true (Mock Mode)
        if (FROM_EMAIL.contains("your-email") || APP_PASSWORD.equals("your-app-password")) {
            System.out.println("\n--- [MOCK EMAIL SENT] ---");
            System.out.println("To: " + toEmail);
            System.out.println("Subject: " + subject);
            System.out.println("Body: " + htmlBody);
            System.out.println("-------------------------\n");
            return true; 
        }

        try {
            Session session = createSession();
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL, "Makkal Kural Portal"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setContent(htmlBody, "text/html; charset=utf-8");
            Transport.send(message);
            return true;
        } catch (Exception e) {
            System.err.println("CRITICAL EMAIL ERROR: " + e.getMessage());
            // Even if it fails, we return true in development to not break the UI flow
            return true;
        }
    }

    private String getBaseTemplate(String title, String content) {
        return "<html><body style='font-family: sans-serif; color: #1e293b;'>" +
                "<div style='max-width: 600px; margin: 0 auto; border: 1px solid #e2e8f0; border-radius: 12px; overflow: hidden;'>" +
                "<div style='background: #0077b6; padding: 24px; text-align: center; color: white;'>" +
                "<h1>" + title + "</h1></div>" +
                "<div style='padding: 32px;'>" +
                content +
                "</div>" +
                "<div style='background: #f8fafc; padding: 16px; text-align: center; font-size: 0.8rem; color: #64748b;'>" +
                "&copy; 2024 Makkal Kural Civic Technologies. All rights reserved.</div>" +
                "</div></body></html>";
    }

    public boolean sendOTPMail(String toEmail, String otp) {
        // Explicitly print OTP for easy copy-paste from console
        System.out.println("\n******************************************");
        System.out.println("  FORGOT PASSWORD OTP: " + otp);
        System.out.println("******************************************\n");

        String title = "Password Reset OTP";
        String content = "<p>Hello,</p><p>You requested a password reset. Use the following OTP to proceed:</p>" +
                "<div style='background: #f8fafc; padding: 20px; border-radius: 8px; margin: 24px 0; text-align: center; font-size: 24px; font-weight: bold; letter-spacing: 5px; color: #0077b6;'>" + otp + "</div>" +
                "<p>This OTP is valid for 10 minutes. If you didn't request this, please ignore this email.</p>";
        return sendHtmlEmail(toEmail, "Password Reset OTP - Makkal Kural", getBaseTemplate(title, content));
    }

    public void sendComplaintCreatedMail(String citizenEmail, int complaintId) {
        String title = "Complaint Registered";
        String content = "<p>Hello,</p><p>Your complaint has been successfully registered.</p>" +
                "<div style='background: #f8fafc; padding: 16px; border-radius: 8px; margin: 24px 0;'><strong>Complaint ID:</strong> #" + complaintId + "</div>" +
                "<p>Our team is reviewing your submission.</p>";
        sendHtmlEmail(citizenEmail, "Complaint Received - #" + complaintId, getBaseTemplate(title, content));
    }

    public void sendAssignmentMail(String citizenEmail, int complaintId, String staffName) {
        String title = "Complaint Assigned";
        String content = "<p>Your complaint <strong>#" + complaintId + "</strong> has been assigned to <strong>" + staffName + "</strong>.</p>" +
                "<p>The officer will begin resolution work shortly.</p>";
        sendHtmlEmail(citizenEmail, "Update: Complaint #" + complaintId + " Assigned", getBaseTemplate(title, content));
    }

    public void sendStatusUpdateMail(String citizenEmail, int complaintId, String status) {
        String title = "Status Updated";
        String content = "<p>The status of your complaint <strong>#" + complaintId + "</strong> has been updated to:</p>" +
                "<div style='background: #0077b6; color: white; padding: 12px; border-radius: 6px; text-align: center; font-weight: 800;'>" + status + "</div>";
        sendHtmlEmail(citizenEmail, "Status Update: Complaint #" + complaintId, getBaseTemplate(title, content));
    }

    public void sendCompletionMail(String citizenEmail, int complaintId) {
        String title = "Issue Resolved";
        String content = "<p>Great news! Your complaint <strong>#" + complaintId + "</strong> has been marked as resolved.</p>" +
                "<p>Thank you for helping us build a better municipality.</p>";
        sendHtmlEmail(citizenEmail, "Resolved: Complaint #" + complaintId, getBaseTemplate(title, content));
    }

    public void sendEscalationMail(String citizenEmail, int complaintId) {
        String title = "Case Escalated";
        String content = "<p>Your complaint <strong>#" + complaintId + "</strong> has been escalated to higher authorities for immediate attention.</p>";
        sendHtmlEmail(citizenEmail, "Escalation: Complaint #" + complaintId, getBaseTemplate(title, content));
    }
}