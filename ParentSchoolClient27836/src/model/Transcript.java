package model;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "transcripts")
public class Transcript implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "studentid", nullable = false)
    private int studentId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "year", nullable = false)
    private String year;

    @Column(name = "studentname")
    private String studentName;

    @Column(name = "coursecode")
    private String courseCode;

    @Column(name = "coursename", nullable = false)
    private String courseName;

    @Column(name = "term", nullable = false)
    private String term;

    @Column(name = "grade", nullable = false)
    private String grade;

    @Column(name = "teachercomments")
    private String teacherComments;

    public Transcript() {}

    public Transcript(Student student, int studentId, String studentName, String courseCode, String courseName, String term, String grade, String teacherComments, String year) {
        this.student = student;
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.term = term;
        this.grade = grade;
        this.teacherComments = teacherComments;
        this.year = year;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getTeacherComments() { return teacherComments; }
    public void setTeacherComments(String teacherComments) { this.teacherComments = teacherComments; }

    @Override
    public String toString() {
        return (studentName != null ? studentName : "") + " - " + (courseName != null ? courseName : "") + ": " + grade + " (" + term + ")";
    }
}