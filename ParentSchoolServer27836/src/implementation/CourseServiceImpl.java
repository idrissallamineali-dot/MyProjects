package implementation;

import dao.ICourseDao;
import dao.CourseDaoImpl;
import model.Course;
import service.ICourseService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class CourseServiceImpl extends UnicastRemoteObject implements ICourseService {

    private ICourseDao courseDao;

    public CourseServiceImpl() throws RemoteException {
        super();
        this.courseDao = new CourseDaoImpl();
    }

    @Override
    public List<Course> findAllCourses() throws RemoteException {
        try {
            return Util.HibernateDetacher.detachCourseList(courseDao.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean addCourse(Course course) throws RemoteException {
        try {
            courseDao.save(course);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCourse(Course course) throws RemoteException {
        try {
            courseDao.update(course);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteCourse(int id) throws RemoteException {
        try {
            courseDao.delete(id);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Course findCourseById(int id) throws RemoteException {
        try {
            return Util.HibernateDetacher.detachCourse(courseDao.findById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}