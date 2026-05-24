import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import service.ITranscriptService;
import model.Transcript;
import Util.MiniPDFGenerator;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.util.List;

public class ExportTranscriptPDF {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 5005);
            ITranscriptService transcriptService = (ITranscriptService) registry.lookup("transcript-service");

            List<Transcript> list = transcriptService.getTranscriptsByStudentId(1);
            if (list == null || list.isEmpty()) {
                System.out.println("No transcripts found for Student ID 1!");
                return;
            }

            System.out.println("Fetched " + list.size() + " transcripts. Building JTable...");
            String[] columns = {"Course Code", "Course Name", "Term", "Year", "Grade", "Comments"};
            DefaultTableModel model = new DefaultTableModel(columns, 0);
            for (Transcript t : list) {
                model.addRow(new Object[]{
                    t.getCourseCode(),
                    t.getCourseName(),
                    t.getTerm(),
                    t.getYear(),
                    t.getGrade(),
                    t.getTeacherComments()
                });
            }
            JTable table = new JTable(model);

            File file = new File("D:/Final/student_1_transcript.pdf");
            MiniPDFGenerator.generatePDF(table, file, "Academic Transcript - idriss ali");
            System.out.println("PDF generation SUCCESS: " + file.getAbsolutePath());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
