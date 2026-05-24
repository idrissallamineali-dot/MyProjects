package Util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class EmailService {

    
    public static void sendEmail(String recipientEmail, String subject, String bodyText) {

        final String senderEmail   = AppConfig.getEmailSender();
        final String senderPassword = AppConfig.getEmailAppPassword();

        if (senderEmail.isEmpty() || senderPassword.isEmpty()) {
            System.err.println("[EmailService] Email credentials not configured in config.properties. Skipping send.");
            return;
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail, "Aspiration Academy System"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);
            message.setText(bodyText);

            Transport.send(message);
            System.out.println("✅ Email sent successfully to: " + recipientEmail);

        } catch (Exception e) {
            System.err.println("❌ Failed to send email to " + recipientEmail + ": " + e.getMessage());
        }
    }
}
