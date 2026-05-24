import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.IStudentService;
import service.ITranscriptService;
import model.Student;
import model.Transcript;

public class SeedGradesTest {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 5005);
            IStudentService studentService = (IStudentService) registry.lookup("student-service");
            ITranscriptService transcriptService = (ITranscriptService) registry.lookup("transcript-service");

            Student student = studentService.findStudentById(1);
            if (student == null) {
                System.out.println("Student ID 1 not found!");
                return;
            }
            System.out.println("Found student: " + student.getFirstName() + " " + student.getLastName());

            // 1. Math Grade
            Transcript t1 = new Transcript();
            t1.setStudent(student);
            t1.setStudentId(student.getId());
            t1.setStudentName(student.getFirstName() + " " + student.getLastName());
            t1.setCourseCode("Math101");
            t1.setCourseName("math");
            t1.setTerm("Term 1");
            t1.setGrade("95");
            t1.setYear("2025-2026");
            t1.setTeacherComments("Excellent performance in algebra!");

            boolean s1 = transcriptService.saveTranscript(t1);
            System.out.println("Saved Math101 Transcript: " + s1);

            // 2. English Grade
            Transcript t2 = new Transcript();
            t2.setStudent(student);
            t2.setStudentId(student.getId());
            t2.setStudentName(student.getFirstName() + " " + student.getLastName());
            t2.setCourseCode("english001");
            t2.setCourseName("english");
            t2.setTerm("Term 1");
            t2.setGrade("88");
            t2.setYear("2025-2026");
            t2.setTeacherComments("Very active in class discussions.");

            boolean s2 = transcriptService.saveTranscript(t2);
            System.out.println("Saved english001 Transcript: " + s2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
