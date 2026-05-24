package implementation;

import dao.IStudentDao;
import dao.StudentDaoImpl;
import model.Student;
import model.Parent;
import service.IStudentService;
import org.hibernate.Session;
import org.hibernate.Transaction;
import Util.HibernateUtil;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class StudentServiceImpl extends UnicastRemoteObject implements IStudentService {

    private IStudentDao studentDao;

    public StudentServiceImpl() throws RemoteException {
        super();
        this.studentDao = new StudentDaoImpl();
    }

    @Override
    public List<Student> findAllStudents() throws RemoteException {
        try {
            return Util.HibernateDetacher.detachStudentList(studentDao.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean addStudent(Student student) throws RemoteException {
        try {
            studentDao.save(student);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateStudent(Student student) throws RemoteException {
        try {
            studentDao.update(student);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteStudent(int id) throws RemoteException {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            
            
            session.createQuery("DELETE FROM Transcript WHERE student.id = :sid OR studentId = :sid")
                .setParameter("sid", id)
                .executeUpdate();

            
            session.createQuery("DELETE FROM Attendance WHERE studentId = :sid")
                .setParameter("sid", id)
                .executeUpdate();

            
            session.createQuery("DELETE FROM ParentContact WHERE student.id = :sid")
                .setParameter("sid", id)
                .executeUpdate();

            
            session.createSQLQuery("DELETE FROM student_courses WHERE student_id = :sid")
                .setParameter("sid", id)
                .executeUpdate();

            
            session.doWork(new org.hibernate.jdbc.Work() {
                @Override
                public void execute(java.sql.Connection conn) throws java.sql.SQLException {
                    java.sql.DatabaseMetaData dbmd = conn.getMetaData();
                    try (java.sql.ResultSet rs = dbmd.getTables(null, "public", "student_enrolled_courses", new String[]{"TABLE"})) {
                        if (rs.next()) {
                            try (java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM student_enrolled_courses WHERE student_id = ?")) {
                                ps.setInt(1, id);
                                ps.executeUpdate();
                            }
                        }
                    }
                    try (java.sql.ResultSet rs = dbmd.getTables(null, "public", "attendance", new String[]{"TABLE"})) {
                        if (rs.next()) {
                            try (java.sql.PreparedStatement ps = conn.prepareStatement("DELETE FROM attendance WHERE student_id = ?")) {
                                ps.setInt(1, id);
                                ps.executeUpdate();
                            }
                        }
                    }
                }
            });

            
            Student student = (Student) session.get(Student.class, id);
            if (student != null) {
                if (student.getParent() != null) {
                    Parent parent = student.getParent();
                    parent.getChildren().remove(student);
                    student.setParent(null);
                    session.update(parent);
                }
                if (student.getCourses() != null) {
                    student.getCourses().clear();
                }
                session.delete(student);
            }
            
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public Student findStudentById(int id) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachStudent(studentDao.findById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Student> findStudentsByName(String name) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachStudentList(studentDao.findByName(name));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}