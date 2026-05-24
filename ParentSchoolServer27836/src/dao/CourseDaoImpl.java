package dao;

import model.Course;
import Util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class CourseDaoImpl implements ICourseDao {

    @Override
    public void save(Course course) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(course);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }

    @Override
    public Course findById(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (Course) session.get(Course.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    public Course findByCourseCode(String courseCode) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return (Course) session.createQuery("FROM Course WHERE courseCode = :code")
                .setParameter("code", courseCode)
                .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            session.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Course> findAll() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("FROM Course").list();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            session.close();
        }
    }

    @Override
    public void update(Course course) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.merge(course);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void delete(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            
            session.createSQLQuery("DELETE FROM student_courses WHERE course_id = :id")
                   .setParameter("id", id)
                   .executeUpdate();

            
            session.createSQLQuery("DELETE FROM course_teachers WHERE course_id = :id")
                   .setParameter("id", id)
                   .executeUpdate();

            
            Course course = (Course) session.get(Course.class, id);
            if (course != null) {
                session.delete(course);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }
}
