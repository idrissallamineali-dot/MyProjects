import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.IStudentService;
import service.IParentService;
import model.Student;
import model.Parent;
import java.util.List;

public class StudentParentLinkTest {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 5005);
            IStudentService studentService = (IStudentService) registry.lookup("student-service");
            IParentService parentService = (IParentService) registry.lookup("parent-service");

            System.out.println("Fetching parent with ID 3...");
            List<Parent> parents = parentService.findAllParents();
            Parent targetParent = null;
            for (Parent p : parents) {
                if (p.getId() == 3) {
                    targetParent = p;
                    break;
                }
            }
            if (targetParent == null) {
                System.out.println("Parent ID 3 not found!");
                return;
            }
            System.out.println("Selected parent: " + targetParent.getFirstName() + " " + targetParent.getLastName() + " (ID: " + targetParent.getId() + ")");

            System.out.println("Fetching student with ID 1...");
            Student student = studentService.findStudentById(1);
            if (student == null) {
                System.out.println("Student ID 1 not found!");
                return;
            }
            System.out.println("Selected student: " + student.getFirstName() + " " + student.getLastName() + " (ID: " + student.getId() + ")");

            System.out.println("Linking student to parent...");
            student.setParent(targetParent);

            boolean success = studentService.updateStudent(student);
            System.out.println("Update Student Link Status: " + success);

            if (success) {
                System.out.println("Fetching student again to verify...");
                Student verified = studentService.findStudentById(student.getId());
                if (verified != null && verified.getParent() != null) {
                    System.out.println("Verification SUCCESS: Parent ID is " + verified.getParent().getId() + " (" + verified.getParent().getEmail() + ")");
                } else {
                    System.out.println("Verification FAILED: Parent is null on re-fetch!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
