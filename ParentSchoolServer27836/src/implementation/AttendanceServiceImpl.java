package implementation;

import dao.IAttendanceDao;
import dao.AttendanceDaoImpl;
import dao.IStudentDao;
import dao.StudentDaoImpl;
import model.Attendance;
import model.Student;
import service.IAttendanceService;
import Util.ActiveMQManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class AttendanceServiceImpl extends UnicastRemoteObject implements IAttendanceService {

    private IAttendanceDao attendanceDao;
    private IStudentDao studentDao;

    public AttendanceServiceImpl() throws RemoteException {
        super();
        this.attendanceDao = new AttendanceDaoImpl();
        this.studentDao = new StudentDaoImpl();
    }

    @Override
    public boolean saveAttendance(Attendance attendance) throws RemoteException {
        try {
            attendanceDao.save(attendance);

            
            if ("Absent".equalsIgnoreCase(attendance.getStatus()) || "Late".equalsIgnoreCase(attendance.getStatus())) {
                try {
                    
                    Student student = studentDao.findById(attendance.getStudentId());
                    if (student != null && student.getParent() != null && student.getParent().getEmail() != null) {
                        String parentEmail = student.getParent().getEmail();
                        ActiveMQManager.sendMessage("ABSENCE|" + parentEmail + "|" 
                            + attendance.getStudentName() + "|" 
                            + attendance.getDate() + "|" 
                            + attendance.getCourseCode());
                        System.out.println("Absence notification sent for: " + attendance.getStudentName());
                    }
                } catch (Exception ex) {
                    System.out.println("Warning: Could not send absence notification - " + ex.getMessage());
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Attendance> getAttendanceByCourse(String courseCode) throws RemoteException {
        try {
            return attendanceDao.findByCourse(courseCode);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Attendance> getAttendanceByStudent(int studentId) throws RemoteException {
        try {
            return attendanceDao.findByStudentId(studentId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Attendance> getAttendanceByStudentName(String studentName) throws RemoteException {
        try {
            return attendanceDao.findByStudentName(studentName);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}