package controller;

import model.Attendance;
import service.IAttendanceService;
import java.util.List;

public class AttendanceController {
    private IAttendanceService attendanceService;

    public AttendanceController() {
        this.attendanceService = RMIConnection.getService("attendance-service", IAttendanceService.class);
    }

    public boolean save(Attendance attendance) {
        try { return attendanceService.saveAttendance(attendance); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public List<Attendance> getByCourse(String courseCode) {
        try { return attendanceService.getAttendanceByCourse(courseCode); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public List<Attendance> getByStudent(int studentId) {
        try { return attendanceService.getAttendanceByStudent(studentId); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public List<Attendance> getByStudentName(String name) {
        try { return attendanceService.getAttendanceByStudentName(name); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }
}
