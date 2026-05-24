package Util;

import model.Student;
import model.Course;
import model.Parent;
import model.Transcript;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class HibernateDetacher {

    public static Student detachStudent(Student s) {
        if (s == null) return null;
        Student detached = new Student();
        detached.setId(s.getId());
        detached.setFirstName(s.getFirstName());
        detached.setLastName(s.getLastName());
        detached.setEmail(s.getEmail());
        detached.setPhoneNumber(s.getPhoneNumber());

        if (s.getCourses() != null) {
            List<Course> detachedCourses = new ArrayList<>();
            for (Course c : s.getCourses()) {
                detachedCourses.add(detachCourseShallow(c));
            }
            detached.setCourses(detachedCourses);
        } else {
            detached.setCourses(new ArrayList<>());
        }

        if (s.getParent() != null) {
            detached.setParent(detachParentShallow(s.getParent()));
        }

        return detached;
    }

    public static List<Student> detachStudentList(List<Student> list) {
        if (list == null) return null;
        List<Student> result = new ArrayList<>();
        for (Student s : list) {
            result.add(detachStudent(s));
        }
        return result;
    }

    public static Course detachCourse(Course c) {
        if (c == null) return null;
        Course detached = new Course();
        detached.setId(c.getId());
        detached.setCourseCode(c.getCourseCode());
        detached.setCourseName(c.getCourseName());

        if (c.getTeachers() != null) {
            detached.setTeachers(new ArrayList<>(c.getTeachers()));
        } else {
            detached.setTeachers(new ArrayList<>());
        }

        return detached;
    }

    public static List<Course> detachCourseList(List<Course> list) {
        if (list == null) return null;
        List<Course> result = new ArrayList<>();
        for (Course c : list) {
            result.add(detachCourse(c));
        }
        return result;
    }

    public static Parent detachParent(Parent p) {
        if (p == null) return null;
        Parent detached = new Parent();
        detached.setId(p.getId());
        detached.setFirstName(p.getFirstName());
        detached.setLastName(p.getLastName());
        detached.setEmail(p.getEmail());
        detached.setPhoneNumber(p.getPhoneNumber());

        if (p.getChildren() != null) {
            List<Student> detachedChildren = new ArrayList<>();
            for (Student s : p.getChildren()) {
                Student ds = new Student();
                ds.setId(s.getId());
                ds.setFirstName(s.getFirstName());
                ds.setLastName(s.getLastName());
                ds.setEmail(s.getEmail());
                ds.setPhoneNumber(s.getPhoneNumber());
                if (s.getCourses() != null) {
                    List<Course> detachedCourses = new ArrayList<>();
                    for (Course c : s.getCourses()) {
                        detachedCourses.add(detachCourseShallow(c));
                    }
                    ds.setCourses(detachedCourses);
                } else {
                    ds.setCourses(new ArrayList<>());
                }
                ds.setParent(detached); 
                detachedChildren.add(ds);
            }
            detached.setChildren(detachedChildren);
        } else {
            detached.setChildren(new ArrayList<>());
        }

        return detached;
    }

    public static List<Parent> detachParentList(List<Parent> list) {
        if (list == null) return null;
        List<Parent> result = new ArrayList<>();
        for (Parent p : list) {
            result.add(detachParent(p));
        }
        return result;
    }

    public static Transcript detachTranscript(Transcript t) {
        if (t == null) return null;
        Transcript detached = new Transcript();
        detached.setId(t.getId());
        detached.setStudentId(t.getStudentId());
        detached.setStudentName(t.getStudentName());
        detached.setCourseCode(t.getCourseCode());
        detached.setCourseName(t.getCourseName());
        detached.setTerm(t.getTerm());
        detached.setGrade(t.getGrade());
        detached.setTeacherComments(t.getTeacherComments());
        detached.setYear(t.getYear());

        if (t.getStudent() != null) {
            detached.setStudent(detachStudent(t.getStudent()));
        }

        return detached;
    }

    public static List<Transcript> detachTranscriptList(List<Transcript> list) {
        if (list == null) return null;
        List<Transcript> result = new ArrayList<>();
        for (Transcript t : list) {
            result.add(detachTranscript(t));
        }
        return result;
    }

    

    private static Course detachCourseShallow(Course c) {
        if (c == null) return null;
        Course detached = new Course();
        detached.setId(c.getId());
        detached.setCourseCode(c.getCourseCode());
        detached.setCourseName(c.getCourseName());
        detached.setTeachers(new ArrayList<>()); 
        return detached;
    }

    private static Parent detachParentShallow(Parent p) {
        if (p == null) return null;
        Parent detached = new Parent();
        detached.setId(p.getId());
        detached.setFirstName(p.getFirstName());
        detached.setLastName(p.getLastName());
        detached.setEmail(p.getEmail());
        detached.setPhoneNumber(p.getPhoneNumber());
        detached.setChildren(new ArrayList<>()); 
        return detached;
    }
}
