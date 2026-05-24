package controller;

import implementation.UserServiceImpl;
import implementation.StudentServiceImpl;
import implementation.CourseServiceImpl;
import implementation.AttendanceServiceImpl;
import implementation.TranscriptServiceImpl;
import implementation.ParentServiceImpl;
import implementation.ParentContactServiceImpl;
import Util.HibernateUtil;
import Util.ActiveMQManager;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import Util.AppConfig;

public class Server {

    public static void main(String[] args) {
        try {
            
            try {
                System.out.println("Starting embedded ActiveMQ broker...");
                org.apache.activemq.broker.BrokerService broker = new org.apache.activemq.broker.BrokerService();
                broker.addConnector("tcp://localhost:61616");
                broker.setPersistent(false);
                broker.setUseJmx(false);
                broker.start();
                
            } catch (Exception e) {
                System.out.println("ActiveMQ broker already running or could not be started: " + e.getMessage());
            }

            
            System.out.println("Testing database connection...");
            HibernateUtil.getSessionFactory().openSession().close();
            System.out.println("Database connection successful!");

            
            syncParentsTable();

            
            int rmiPort = AppConfig.getRmiPort();
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(rmiPort);
                System.out.println("RMI Registry created on port " + rmiPort);
            } catch (Exception e) {
                registry = LocateRegistry.getRegistry(rmiPort);
                System.out.println("RMI Registry already running on port " + rmiPort);
            }

            
            registry.rebind("user-service", new UserServiceImpl());

            registry.rebind("student-service", new StudentServiceImpl());

            registry.rebind("course-service", new CourseServiceImpl());
            

            registry.rebind("attendance-service", new AttendanceServiceImpl());
            

            registry.rebind("transcript-service", new TranscriptServiceImpl());
            

            registry.rebind("parent-service", new ParentServiceImpl());
            

            registry.rebind("parent-contact-service", new ParentContactServiceImpl());
            

            
            Thread mqThread = new Thread(() -> {
                try {
                    System.out.println("Starting ActiveMQ consumer...");
                    ActiveMQManager.startConsumer();
                } catch (Exception e) {
                    System.out.println("ActiveMQ consumer error: " + e.getMessage());
                }
            });
            mqThread.setDaemon(true);
            mqThread.start();

            
            System.out.println("  Parent-School Server is RUNNING on port 5005");

        } catch (Exception e) {
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void syncParentsTable() {
        try {
            dao.IUserDao userDao = new dao.UserDaoImpl();
            dao.IParentDao parentDao = new dao.ParentDaoImpl();
            java.util.List<model.User> users = userDao.findAll();
            int syncCount = 0;
            if (users != null) {
                for (model.User u : users) {
                    if ("Parent".equalsIgnoreCase(u.getRole())) {
                        model.Parent existingParent = parentDao.findByEmail(u.getEmail());
                        if (existingParent == null) {
                            model.Parent p = new model.Parent();
                            String name = u.getName();
                            String firstName = name;
                            String lastName = "";
                            int spaceIdx = name.indexOf(" ");
                            if (spaceIdx > 0) {
                                firstName = name.substring(0, spaceIdx);
                                lastName = name.substring(spaceIdx + 1);
                            }
                            p.setFirstName(firstName);
                            p.setLastName(lastName);
                            p.setEmail(u.getEmail());
                            p.setPhoneNumber(u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
                            parentDao.save(p);
                            syncCount++;
                        }
                    }
                }
            }
            System.out.println("Sync complete. Added " + syncCount + " missing parents.");
        } catch (Exception ex) {
            System.out.println("Warning: Parent sync failed - " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}