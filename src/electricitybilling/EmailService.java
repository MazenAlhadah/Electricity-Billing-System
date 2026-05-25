package electricitybilling;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailService {
    
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String USERNAME = "electricitybilling@gmail.com";
    private static final String PASSWORD = "electricitybilling";
    
    public static void sendEmail(String toEmail, String subject, String body) {
        if (toEmail == null || toEmail.trim().isEmpty() || !toEmail.contains("@")) {
            System.err.println("❌  email address: " + toEmail);
            return;
        }
        
        if (USERNAME.equals("electricitybilling@gmail.com") || 
            PASSWORD.equals("electricitybilling") ||
            USERNAME.contains("@gmail.com")) {
            
//            System.err.println("⚠️ EMAIL CREDENTIALS NOT CONFIGURED!");
//            System.err.println("=====================================");
//            System.err.println("To configure email service:");
//            System.err.println("1. Go to: https://myaccount.google.com/security");
//            System.err.println("2. Enable '2-Step Verification'");
//            System.err.println("3. Generate 'App Password'");
//            System.err.println("4. Update USERNAME and PASSWORD in EmailService.java");
//            System.err.println("=====================================");
            
            simulateEmail(toEmail, subject, body);
            logEmail(toEmail,subject,body);
            return;
        }
    }
    
    private static void simulateEmail(String toEmail, String subject, String body) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("=".repeat(70));
        System.out.println("To: " + toEmail);
        System.out.println("Subject: " + subject);
        System.out.println("-".repeat(70));
        System.out.println("Body:");
        System.out.println(body);
        System.out.println("-".repeat(70));

    }
    
    private static void logEmail(String toEmail, String subject, String body) {
        try {
            java.io.FileWriter writer = new java.io.FileWriter("email_log.txt", true);
            writer.write("\n" + "=".repeat(50) + "\n");
            writer.write("Timestamp: " + java.time.LocalDateTime.now() + "\n");
            //writer.write("Status: " + status + "\n");
            writer.write("To: " + toEmail + "\n");
            writer.write("Subject: " + subject + "\n");
            writer.write("Body Preview: " + 
                body.substring(0, Math.min(body.length(), 100)) + 
                (body.length() > 100 ? "..." : "") + "\n");
            writer.write("=".repeat(50) + "\n");
            writer.close();
        } catch (Exception e) {
        }
    }
    
//    public static void testService() {
//        System.out.println("\n🔍 Email Service Test");
//        System.out.println("====================");
//        System.out.println("SMTP Server: " + SMTP_HOST + ":" + SMTP_PORT);
//        System.out.println("Username: " + USERNAME);
//        System.out.println("Password configured: " + 
//            (!PASSWORD.equals("your-app-password") ? "✅ YES" : "❌ NO"));
//        System.out.println("Library available: " + checkLibrary());
//        
//        System.out.println("\n📨 Sending test email...");
//        sendEmail("test@example.com", 
//                 "Test from Electricity Billing System", 
//                 "This email confirms that the email service is working correctly.\n" +
//                 "Timestamp: " + java.time.LocalDateTime.now());
//    }
    
    private static boolean checkLibrary() {
        try {
            Class.forName("javax.mail.Session");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}