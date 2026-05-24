package controller;

import java.io.InputStream;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Properties;


public class RMIConnection {

    private static final String HOST;
    private static final int    PORT;
    private static Registry registry;

    static {
        String host = "localhost";
        int    port = 5005;
        try (InputStream in = RMIConnection.class.getClassLoader()
                .getResourceAsStream("client-config.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                host = props.getProperty("rmi.host", "localhost");
                port = Integer.parseInt(props.getProperty("rmi.port", "5005").trim());
            } else {
                System.err.println("[RMIConnection] client-config.properties not found — using defaults.");
            }
        } catch (Exception e) {
            System.err.println("[RMIConnection] Failed to load client-config.properties: " + e.getMessage());
        }
        HOST = host;
        PORT = port;
    }

    public static synchronized Registry getRegistry() {
        if (registry == null) {
            try {
                registry = LocateRegistry.getRegistry(HOST, PORT);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return registry;
    }

    @SuppressWarnings("unchecked")
    public static <T> T getService(String serviceName, Class<T> serviceClass) {
        try {
            return (T) getRegistry().lookup(serviceName);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
