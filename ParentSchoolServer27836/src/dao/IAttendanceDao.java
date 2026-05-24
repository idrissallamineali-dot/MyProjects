package dao;

import model.Attendance;
import java.util.List;

public interface IAttendanceDao {
    void save(Attendance attendance);
    Attendance findById(int id);
    List<Attendance> findAll();
    List<Attendance> findByCourse(String courseCode);
    List<Attendance> findByStudentId(int studentId);
    List<Attendance> findByStudentName(String name);
    void update(Attendance attendance);
    void delete(int id);
}
