package Util;

import java.io.InputStream;
import java.util.Properties;


public class AppConfig {

    private static final Properties props = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in == null) {
                System.err.println("[AppConfig] WARNING: config.properties not found on classpath. Using defaults.");
            } else {
                props.load(in);
                System.out.println("[AppConfig] Configuration loaded from config.properties.");
            }
        } catch (Exception e) {
            System.err.println("[AppConfig] Failed to load config.properties: " + e.getMessage());
        }
    }

    public static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        String val = props.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    

    public static String getDbUrl() {
        return get("db.url", "jdbc:postgresql://localhost:5432/Parent_School_System_db");
    }

    public static String getDbUsername() {
        return get("db.username", "postgres");
    }

    public static String getDbPassword() {
        return get("db.password", "");
    }

    public static int getRmiPort() {
        return getInt("rmi.port", 5005);
    }

    public static String getActiveMQUrl() {
        return get("activemq.url", "tcp://localhost:61616");
    }

    public static String getEmailSender() {
        return get("email.sender", "");
    }

    public static String getEmailAppPassword() {
        return get("email.app.password", "");
    }
}
