package dao;

import model.Student;
import java.util.List;

public interface IStudentDao {
    void save(Student student);
    Student findById(int id);
    List<Student> findAll();
    List<Student> findByName(String name);
    void update(Student student);
    void delete(int id);
}
