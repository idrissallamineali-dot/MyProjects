package view;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import controller.StudentController;
import controller.AttendanceController;
import controller.TranscriptController;
import controller.ParentController;
import Util.ReportUtil;
import Util.ValidationUtil;
import Util.UIThemeManager;
import model.Student;
import model.Course;
import model.Attendance;
import model.Transcript;
import model.User;
import model.Parent;

public class ParentDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private User loggedInParent;

    
    private StudentController studentController = new StudentController();
    private AttendanceController attendanceController = new AttendanceController();
    private TranscriptController transcriptController = new TranscriptController();
    private ParentController parentController = new ParentController();

    private List<Student> parentChildren = new java.util.ArrayList<>();

    
    private JComboBox<Student> cmbChildrenAttendance;
    private JTable attendanceTable;
    private DefaultTableModel attendanceTableModel;

    
    private JComboBox<Student> cmbChildrenTranscript;
    private JLabel lblStudentName, lblStudentEmail;
    private JTable transcriptTable;
    private DefaultTableModel transcriptTableModel;

    public ParentDashboard(User parent) {
        this.loggedInParent = parent;
        
        try {
            Parent pProfile = parentController.findByEmail(parent.getEmail());
            if (pProfile != null && pProfile.getChildren() != null) {
                this.parentChildren.addAll(pProfile.getChildren());
            }
        } catch (Exception ex) {
            System.err.println("Could not load children: " + ex.getMessage());
        }
        
        setTitle("Aspiration Academy | Parent Portal");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JButton btnAttendance = UIThemeManager.createNavButton("Child Attendance");
        JButton btnTranscript = UIThemeManager.createNavButton("Academic Transcript");
        JButton btnLogout     = new JButton("Logout");

        JPanel sidebar = UIThemeManager.buildNavSidebar(
            "Parent", parent.getName(),
            new JButton[]{ btnAttendance, btnTranscript },
            btnLogout, this
        );

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        mainContentPanel.add(createHomeCard(), "HOME");
        mainContentPanel.add(createAttendanceCard(), "ATTENDANCE");
        mainContentPanel.add(createTranscriptCard(), "TRANSCRIPT");

        add(sidebar, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);

        btnAttendance.addActionListener(e -> cardLayout.show(mainContentPanel, "ATTENDANCE"));
        btnTranscript.addActionListener(e -> cardLayout.show(mainContentPanel, "TRANSCRIPT"));
        
        btnLogout.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            this.dispose();
        }); 
        
        if (!parentChildren.isEmpty()) {
            loadStudentAttendance();
            loadStudentTranscript();
        }
    }

    private JPanel createHomeCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        panel.add(createHeaderBar("Parent Control Center"), BorderLayout.NORTH);

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new LineBorder(new Color(225, 230, 235), 1, true));
        JLabel lblInstruction = new JLabel("Welcome! Use the sidebar to monitor your child's progress and attendance.");
        lblInstruction.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cardPanel.add(lblInstruction);

        JPanel paddingContainer = new JPanel(new BorderLayout());
        paddingContainer.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        paddingContainer.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        paddingContainer.add(cardPanel, BorderLayout.CENTER);
        
        panel.add(paddingContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAttendanceCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(createHeaderBar("Attendance History"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 235)));

        JLabel lblName = new JLabel("Select Child:");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        cmbChildrenAttendance = new JComboBox<>();
        cmbChildrenAttendance.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        for (Student s : parentChildren) {
            cmbChildrenAttendance.addItem(s);
        }
        cmbChildrenAttendance.addActionListener(e -> loadStudentAttendance());
        
        JButton btnFetch = new JButton("Refresh Records");
        Util.UIThemeManager.applySecondaryButtonStyle(btnFetch);
        btnFetch.addActionListener(e -> loadStudentAttendance());

        JButton btnCSV = new JButton("Export CSV");
        Util.UIThemeManager.applySecondaryButtonStyle(btnCSV);
        btnCSV.setBackground(new Color(63, 81, 181));
        btnCSV.addActionListener(e -> ReportUtil.exportToCSV(attendanceTable, this, "attendance_report"));

        JButton btnPDF = new JButton("Print/PDF");
        Util.UIThemeManager.applySecondaryButtonStyle(btnPDF);
        btnPDF.setBackground(new Color(245, 124, 0));
        btnPDF.addActionListener(e -> ReportUtil.exportToPDF(attendanceTable, this, "Attendance Report"));

        topBar.add(lblName);
        topBar.add(cmbChildrenAttendance);
        topBar.add(btnFetch);
        topBar.add(btnCSV);
        topBar.add(btnPDF);

        String[] columns = {"Date", "Course", "Status", "Teacher Remarks"};
        attendanceTableModel = new DefaultTableModel(columns, 0);
        attendanceTable = new JTable(attendanceTableModel);
        UIThemeManager.styleTable(attendanceTable);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        scrollPane.getViewport().setBackground(UIThemeManager.COLOR_CONTENT_BG);

        northWrapper.add(topBar, BorderLayout.CENTER);
        panel.add(northWrapper, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTranscriptCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);

        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(createHeaderBar("Academic Transcript"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 235)));

        JLabel lblName = new JLabel("Select Child:");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        cmbChildrenTranscript = new JComboBox<>();
        cmbChildrenTranscript.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        for (Student s : parentChildren) {
            cmbChildrenTranscript.addItem(s);
        }
        cmbChildrenTranscript.addActionListener(e -> loadStudentTranscript());
        
        JButton btnFetch = new JButton("Refresh Report");
        Util.UIThemeManager.applySecondaryButtonStyle(btnFetch);
        btnFetch.addActionListener(e -> loadStudentTranscript());

        topBar.add(lblName);
        topBar.add(cmbChildrenTranscript);
        topBar.add(btnFetch);

        northWrapper.add(topBar, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UIThemeManager.COLOR_CONTENT_BG);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        infoPanel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        
        lblStudentName = new JLabel("Student Name: N/A");
        lblStudentName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblStudentEmail = new JLabel("Email: N/A");
        lblStudentEmail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        infoPanel.add(lblStudentName);
        infoPanel.add(lblStudentEmail);

        String[] columns = {"Course Code", "Course Name", "Term", "Grade", "Teacher Comments"};
        transcriptTableModel = new DefaultTableModel(columns, 0);
        transcriptTable = new JTable(transcriptTableModel);
        UIThemeManager.styleTable(transcriptTable);

        JScrollPane scrollPane = new JScrollPane(transcriptTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        scrollPane.getViewport().setBackground(Color.WHITE);

        centerPanel.add(infoPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        bottomForm.setBackground(Color.WHITE);
        bottomForm.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 230, 235)));

        JButton btnExportCSV = new JButton("Export CSV");
        btnExportCSV.setPreferredSize(new Dimension(150, 45));
        btnExportCSV.setBackground(new Color(63, 81, 181));
        btnExportCSV.setForeground(Color.WHITE);
        btnExportCSV.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExportCSV.setFocusPainted(false);
        btnExportCSV.addActionListener(e -> ReportUtil.exportToCSV(transcriptTable, this, "transcript_report"));

        JButton btnExportPDF = new JButton("Print / Export PDF");
        btnExportPDF.setPreferredSize(new Dimension(200, 45));
        btnExportPDF.setBackground(new Color(245, 124, 0));
        btnExportPDF.setForeground(Color.WHITE);
        btnExportPDF.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExportPDF.setFocusPainted(false);
        btnExportPDF.addActionListener(e -> {
            Student selected = (Student) cmbChildrenTranscript.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a student first.", "No Student", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<model.Transcript> transcripts = transcriptController.getByStudentId(selected.getId());
            if (transcripts == null || transcripts.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transcript records found for this student.", "No Data", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Transcript PDF");
            chooser.setSelectedFile(new java.io.File(selected.getFirstName() + "_" + selected.getLastName() + "_transcript.pdf"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new java.io.File(file.getAbsolutePath() + ".pdf");
                }
                try {
                    Util.TranscriptPDFGenerator.generate(
                        selected.getFirstName() + " " + selected.getLastName(),
                        selected.getEmail(),
                        selected.getId(),
                        transcripts,
                        file
                    );
                    JOptionPane.showMessageDialog(this, "Transcript PDF exported!\n" + file.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    try { if (java.awt.Desktop.isDesktopSupported()) java.awt.Desktop.getDesktop().open(file); } catch (Exception ignore) {}
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error generating PDF: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        bottomForm.add(btnExportCSV);
        bottomForm.add(btnExportPDF);

        panel.add(northWrapper, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(bottomForm, BorderLayout.SOUTH);

        return panel;
    }

    
    
    
    private void loadStudentAttendance() {
        if (cmbChildrenAttendance == null) return;
        Student selected = (Student) cmbChildrenAttendance.getSelectedItem();
        attendanceTableModel.setRowCount(0);
        if (selected == null) {
            return;
        }

        List<Attendance> records = attendanceController.getByStudent(selected.getId());
        if (records != null && !records.isEmpty()) {
            for (Attendance r : records) {
                attendanceTableModel.addRow(new Object[]{ r.getDate(), r.getCourseCode(), r.getStatus(), r.getDescription() });
            }
        }
    }

    private void loadStudentTranscript() {
        if (cmbChildrenTranscript == null) return;
        Student selected = (Student) cmbChildrenTranscript.getSelectedItem();
        transcriptTableModel.setRowCount(0);
        if (selected == null) {
            lblStudentName.setText("Student Name: N/A");
            lblStudentEmail.setText("Email: N/A");
            return;
        }

        lblStudentName.setText("Student Name: " + selected.getFirstName() + " " + selected.getLastName());
        lblStudentEmail.setText("Email: " + selected.getEmail());

        List<Transcript> transcripts = transcriptController.getByStudentId(selected.getId());
        if (transcripts != null && !transcripts.isEmpty()) {
            for (Transcript t : transcripts) {
                transcriptTableModel.addRow(new Object[]{
                    t.getCourseCode(), t.getCourseName(), t.getTerm(), t.getGrade(), 
                    t.getTeacherComments() != null ? t.getTeacherComments() : ""
                });
            }
        } else {
            if (selected.getCourses() != null) {
                for (Course c : selected.getCourses()) {
                    transcriptTableModel.addRow(new Object[]{ c.getCourseCode(), c.getCourseName(), "Current", "Pending", "" });
                }
            }
        }
    }

    
    
    
    private JPanel createHeaderBar(String title) {
        return UIThemeManager.buildHeaderBar(title);
    }



    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ex) {}
        SwingUtilities.invokeLater(() -> {
            User dummyParent = new User();
            dummyParent.setName("Parent Doe"); 
            new ParentDashboard(dummyParent).setVisible(true);
        });
    }
}