package service;

import model.Course;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ICourseService extends Remote {
    List<Course> findAllCourses() throws RemoteException;
    boolean addCourse(Course course) throws RemoteException;
    boolean updateCourse(Course course) throws RemoteException;
    boolean deleteCourse(int id) throws RemoteException;
    Course findCourseById(int id) throws RemoteException;
}