import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.IAttendanceService;
import model.Attendance;

public class MarkAbsentTest {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 5005);
            IAttendanceService attendanceService = (IAttendanceService) registry.lookup("attendance-service");

            Attendance attendance = new Attendance();
            attendance.setStudentId(2);
            attendance.setStudentName("qwerty qwert");
            attendance.setCourseCode("MAT101");
            attendance.setDate(java.time.LocalDate.now().toString());
            attendance.setStatus("Absent");
            attendance.setDescription("Unexcused Absence (RMI Test)");

            System.out.println("Saving attendance record (Absent)...");
            boolean success = attendanceService.saveAttendance(attendance);
            System.out.println("Save status: " + success);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
