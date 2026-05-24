package controller;

import model.Course;
import service.ICourseService;
import java.util.List;

public class CourseController {
    private ICourseService courseService;

    public CourseController() {
        this.courseService = RMIConnection.getService("course-service", ICourseService.class);
    }

    public List<Course> findAll() {
        try { return courseService.findAllCourses(); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }

    public boolean add(Course course) {
        try { return courseService.addCourse(course); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean update(Course course) {
        try { return courseService.updateCourse(course); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try { return courseService.deleteCourse(id); }
        catch (Exception e) { e.printStackTrace(); return false; }
    }

    public Course findById(int id) {
        try { return courseService.findCourseById(id); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }
}
