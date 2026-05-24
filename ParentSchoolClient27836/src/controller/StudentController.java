package controller;

import model.Student;
import service.IStudentService;
import java.util.List;

public class StudentController {
    private IStudentService studentService;

    public StudentController() {
        this.studentService = RMIConnection.getService("student-service", IStudentService.class);
    }

    public List<Student> findAll() {
        try { return studentService.findAllStudents(); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public boolean add(Student student) {
        try { return studentService.addStudent(student); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean update(Student student) {
        try { return studentService.updateStudent(student); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try { return studentService.deleteStudent(id); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public Student findById(int id) {
        try { return studentService.findStudentById(id); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public List<Student> findByName(String name) {
        try { return studentService.findStudentsByName(name); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }
}
