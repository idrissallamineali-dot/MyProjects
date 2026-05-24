package service;

import model.Attendance;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface IAttendanceService extends Remote {
    boolean saveAttendance(Attendance attendance) throws RemoteException;
    List<Attendance> getAttendanceByCourse(String courseCode) throws RemoteException;
    List<Attendance> getAttendanceByStudent(int studentId) throws RemoteException;
    List<Attendance> getAttendanceByStudentName(String studentName) throws RemoteException;
}