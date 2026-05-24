package model;

import java.io.Serializable;
import javax.persistence.*;


@Entity
@Table(name = "attendance_records")
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "student_id", nullable = false)
    private int studentId;

    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Column(name = "course_code", nullable = false)
    private String courseCode;

    @Column(name = "date_marked", nullable = false)
    private String date;

    
    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "description")
    private String description;

    public Attendance() {}

    public Attendance(int studentId, String studentName, String courseCode, String date, String status, String description) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseCode = courseCode;
        this.date = date;
        this.status = status;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return studentName + " - " + courseCode + " (" + date + "): " + status;
    }
}