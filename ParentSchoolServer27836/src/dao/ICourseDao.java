package dao;

import model.Course;
import java.util.List;

public interface ICourseDao {
    void save(Course course);
    Course findById(int id);
    List<Course> findAll();
    Course findByCourseCode(String code);
    void update(Course course);
    void delete(int id);
}
