package Util;

import javax.jms.*;
import org.apache.activemq.ActiveMQConnectionFactory;


public class ActiveMQManager {

    private static final String BROKER_URL = AppConfig.getActiveMQUrl();
    private static final String QUEUE_NAME = "SCHOOL_NOTIFICATIONS";

    
    
    
    public static void sendMessage(String messageContent) {
        Connection connection = null;
        Session session = null;
        try {
            ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);
            connection = factory.createConnection();
            connection.start();

            session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Destination queue = session.createQueue(QUEUE_NAME);
            MessageProducer producer = session.createProducer(queue);
            producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);

            TextMessage message = session.createTextMessage(messageContent);
            producer.send(message);

            System.out.println("📤 Pushed to ActiveMQ: " + messageContent);

            session.close();
            connection.close();
        } catch (Exception e) {
            System.err.println("❌ ActiveMQ Producer Error: " + e.getMessage() + ". Bypassing queue and delivering directly.");
            fallbackDirectSend(messageContent);
        }
    }

    private static void fallbackDirectSend(String messageContent) {
        try {
            String[] parts = messageContent.split("\\|");
            if (parts.length == 0) return;
            String type = parts[0];
            switch (type) {
                case "ABSENCE":
                    handleAbsence(parts);
                    break;
                case "WELCOME":
                    handleWelcome(parts);
                    break;
                case "OTP":
                    handleOTP(parts);
                    break;
                default:
                    System.err.println("Unknown message type: " + type);
            }
        } catch (Exception ex) {
            System.err.println("❌ Fallback Direct Send failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    
    
    
    public static void startConsumer() {
        try {
            ConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);
            Connection connection = factory.createConnection();
            connection.start();

            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Destination queue = session.createQueue(QUEUE_NAME);
            MessageConsumer consumer = session.createConsumer(queue);

            consumer.setMessageListener(message -> {
                if (message instanceof TextMessage) {
                    try {
                        String text = ((TextMessage) message).getText();
                        System.out.println("📥 CONSUMER RECEIVED: " + text);

                        String[] parts = text.split("\\|");
                        if (parts.length == 0) return;

                        String type = parts[0];
                        switch (type) {
                            case "ABSENCE":
                                handleAbsence(parts);
                                break;
                            case "WELCOME":
                                handleWelcome(parts);
                                break;
                            case "OTP":
                                handleOTP(parts);
                                break;
                            default:
                                System.err.println("Unknown message type: " + type);
                        }
                    } catch (JMSException e) {
                        e.printStackTrace();
                    }
                }
            });

            System.out.println("✅ ActiveMQ Consumer started — listening on queue: " + QUEUE_NAME);

        } catch (Exception e) {
            System.err.println("❌ ActiveMQ Consumer Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    

    
    private static void handleAbsence(String[] parts) {
        try {
            if (parts.length < 5) return;
            String parentEmail = parts[1];
            String studentName = parts[2];
            String date = parts[3];
            String courseCode = parts[4];

            String subject = "🚨 Absence Alert — " + studentName;
            String body = "Dear Parent,\n\n"
                    + "This is to notify you that your child, " + studentName
                    + ", was marked ABSENT on " + date
                    + " for the course: " + courseCode + ".\n\n"
                    + "Please contact the school administration for more information.\n\n"
                    + "Regards,\nAspiration Academy System";

            EmailService.sendEmail(parentEmail, subject, body);
        } catch (Exception e) {
            System.err.println("Failed to process ABSENCE notification: " + e.getMessage());
        }
    }

    
    private static void handleWelcome(String[] parts) {
        try {
            if (parts.length < 4) return;
            String email    = parts[1];
            String username = parts[2];
            String password = parts[3];

            String subject = "Welcome to Aspiration Academy";
            String body = "Dear " + username + ",\n\n"
                    + "Your account on the Aspiration Academy Parent-School System has been created.\n\n"
                    + "  Login Email : " + email + "\n"
                    + "  Password    : " + password + "\n\n"
                    + "Please log in and change your password after your first login.\n\n"
                    + "Regards,\nAspiration Academy System";

            EmailService.sendEmail(email, subject, body);
        } catch (Exception e) {
            System.err.println("Failed to process WELCOME notification: " + e.getMessage());
        }
    }

    
    private static void handleOTP(String[] parts) {
        try {
            if (parts.length < 3) return;
            String email = parts[1];
            String otp = parts[2];

            String subject = "Your OTP Code";
            String body = "Dear User,\n\n"
                    + "Your OTP code is: " + otp + "\n\n"
                    + "This code will expire in 5 minutes.\n\n"
                    + "Regards,\nAspiration Academy System";

            EmailService.sendEmail(email, subject, body);
        } catch (Exception e) {
            System.err.println("Failed to process OTP notification: " + e.getMessage());
        }
    }
}
