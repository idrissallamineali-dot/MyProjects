package service;

import model.Student;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IStudentService extends Remote {
    List<Student> findAllStudents() throws RemoteException;
    boolean addStudent(Student student) throws RemoteException;
    boolean updateStudent(Student student) throws RemoteException;
    boolean deleteStudent(int id) throws RemoteException;
    Student findStudentById(int id) throws RemoteException;
    List<Student> findStudentsByName(String name) throws RemoteException;
}