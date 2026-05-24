package Util;

import org.hibernate.cfg.AnnotationConfiguration;
import org.hibernate.SessionFactory;


public class HibernateUtil {

    private static final SessionFactory sessionFactory;

    static {
        try {
            
            AnnotationConfiguration config = new AnnotationConfiguration().configure();
            config.setProperty("hibernate.connection.url",      AppConfig.getDbUrl());
            config.setProperty("hibernate.connection.username", AppConfig.getDbUsername());
            config.setProperty("hibernate.connection.password", AppConfig.getDbPassword());
            sessionFactory = config.buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
