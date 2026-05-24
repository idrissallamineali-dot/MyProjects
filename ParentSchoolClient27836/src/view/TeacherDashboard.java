package view;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;

import controller.StudentController;
import controller.CourseController;
import controller.AttendanceController;
import controller.TranscriptController;
import Util.ReportUtil;
import Util.UIThemeManager;
import Util.ValidationUtil;
import model.Student;
import model.Course;
import model.Attendance;
import model.Transcript;
import model.User;

public class TeacherDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    private User loggedInTeacher;

    
    private StudentController studentController = new StudentController();
    private CourseController courseController = new CourseController();
    private AttendanceController attendanceController = new AttendanceController();
    private TranscriptController transcriptController = new TranscriptController();

    
    private JComboBox<String> cmbCourses;
    private JTable studentsTable;
    private DefaultTableModel studentTableModel;

    
    private JTable recordsTable;
    private DefaultTableModel recordsTableModel;
    private JComboBox<String> cmbViewCourses;

    
    private JComboBox<String> cmbTranscriptCourses;
    private JTable transcriptsTable;
    private DefaultTableModel transcriptsTableModel;
    private JTextField txtGradingStudentId;
    private JTextField txtGradingStudentName;
    private JTextField txtGradingYear;
    private JComboBox<String> cmbGradingTerm;
    private JTextField txtGradingGrade;
    private JTextArea txtGradingComments;
    private int currentEditingTranscriptId = -1;

    public TeacherDashboard(User teacher) {
        this.loggedInTeacher = teacher;
        
        setTitle("Parent-School Communication System | Teacher Portal");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JButton btnMarkAttendance    = UIThemeManager.createNavButton("Mark Attendance");
        JButton btnViewRecords        = UIThemeManager.createNavButton("View Class Records");
        JButton btnManageTranscripts  = UIThemeManager.createNavButton("Manage Transcripts");
        JButton btnLogout           = new JButton("Logout");

        JPanel sidebar = UIThemeManager.buildNavSidebar(
            "Teacher", teacher.getName(),
            new JButton[]{ btnMarkAttendance, btnViewRecords, btnManageTranscripts },
            btnLogout, this
        );

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        mainContentPanel.add(createHomeCard(), "HOME");
        mainContentPanel.add(createMarkAttendanceCard(), "MARK_ATTENDANCE");
        mainContentPanel.add(createViewRecordsCard(), "VIEW_RECORDS");
        mainContentPanel.add(createManageTranscriptsCard(), "MANAGE_TRANSCRIPTS");

        add(sidebar, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);

        btnMarkAttendance.addActionListener(e -> { 
            cardLayout.show(mainContentPanel, "MARK_ATTENDANCE"); 
            populateCourseDropdowns(); 
        });
        
        btnViewRecords.addActionListener(e -> { 
            cardLayout.show(mainContentPanel, "VIEW_RECORDS"); 
            populateCourseDropdowns(); 
        });

        btnManageTranscripts.addActionListener(e -> { 
            cardLayout.show(mainContentPanel, "MANAGE_TRANSCRIPTS"); 
            populateCourseDropdowns(); 
        });
        btnMarkAttendance.addActionListener(e -> { cardLayout.show(mainContentPanel, "MARK_ATTENDANCE"); populateCourseDropdowns(); });
        btnViewRecords.addActionListener(e    -> { cardLayout.show(mainContentPanel, "VIEW_RECORDS");    populateCourseDropdowns(); });
        btnManageTranscripts.addActionListener(e -> { cardLayout.show(mainContentPanel, "MANAGE_TRANSCRIPTS"); populateCourseDropdowns(); });
        btnLogout.addActionListener(e -> { new LoginScreen().setVisible(true); this.dispose(); });

        populateCourseDropdowns();
    }

    private JPanel createHomeCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        panel.add(createHeaderBar("Teacher Control Center"), BorderLayout.NORTH);

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createLineBorder(UIThemeManager.COLOR_BORDER, 1, true));
        JLabel lblInstruction = new JLabel("Welcome back! You are viewing courses assigned exclusively to you.");
        lblInstruction.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblInstruction.setForeground(UIThemeManager.COLOR_TEXT_MUTED);
        cardPanel.add(lblInstruction);

        JPanel paddingContainer = new JPanel(new BorderLayout());
        paddingContainer.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        paddingContainer.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        paddingContainer.add(cardPanel, BorderLayout.CENTER);

        panel.add(paddingContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMarkAttendanceCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(createHeaderBar("Daily Class Attendance"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 235)));

        JLabel lblCourse = new JLabel("Your Assigned Courses:");
        lblCourse.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cmbCourses = new JComboBox<>();
        cmbCourses.setPreferredSize(new Dimension(250, 35));
        
        JButton btnLoadClass = new JButton("Load Students");
        Util.UIThemeManager.applySecondaryButtonStyle(btnLoadClass);
        btnLoadClass.addActionListener(e -> loadStudentsForCourse());

        topBar.add(lblCourse);
        topBar.add(cmbCourses);
        topBar.add(btnLoadClass);

        String[] columns = {"ID", "First Name", "Last Name", "Present", "Remarks"};
        
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return Boolean.class; 
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 || column == 4; 
            }
        };

        studentsTable = new JTable(studentTableModel);
        UIThemeManager.styleTable(studentsTable);
        studentsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        studentsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        studentsTable.getColumnModel().getColumn(4).setPreferredWidth(250);

        String[] predefinedRemarks = {
            "", 
            "Regular Attendance", 
            "Sick / Medical Leave", 
            "Late Arrival", 
            "Excused Absence", 
            "Unexcused Absence", 
            "Family Emergency",
            "School Activity"
        };
        JComboBox<String> cmbRemarks = new JComboBox<>(predefinedRemarks);
        cmbRemarks.setEditable(true); 
        cmbRemarks.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        studentsTable.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(cmbRemarks));

        
        
        
        studentTableModel.addTableModelListener(e -> {
            if (e.getColumn() == 4) { 
                int row = e.getFirstRow();
                if (row < 0 || row >= studentTableModel.getRowCount()) return;
                Object remarkObj = studentTableModel.getValueAt(row, 4);
                String remark = (remarkObj != null) ? remarkObj.toString().trim() : "";
                
                
                boolean isPresent = remark.isEmpty() || remark.equalsIgnoreCase("Regular Attendance");
                
                Boolean currentPresent = (Boolean) studentTableModel.getValueAt(row, 3);
                if (currentPresent == null || currentPresent != isPresent) {
                    studentTableModel.setValueAt(isPresent, row, 3);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        scrollPane.getViewport().setBackground(UIThemeManager.COLOR_CONTENT_BG);

        JPanel bottomForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        bottomForm.setBackground(Color.WHITE);
        bottomForm.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 230, 235)));

        JButton btnSubmit = new JButton("Save Attendance For Entire Class");
        btnSubmit.setPreferredSize(new Dimension(280, 45));
        Util.UIThemeManager.applyPrimaryButtonStyle(btnSubmit);
        btnSubmit.addActionListener(e -> executeSaveMassAttendance());

        bottomForm.add(btnSubmit);

        northWrapper.add(topBar, BorderLayout.CENTER);
        panel.add(northWrapper, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomForm, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createViewRecordsCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(createHeaderBar("Class Attendance History"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 235)));

        JLabel lblCourse = new JLabel("Your Assigned Courses:");
        lblCourse.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cmbViewCourses = new JComboBox<>();
        cmbViewCourses.setPreferredSize(new Dimension(250, 35));
        
        JButton btnFetch = new JButton("Fetch History");
        btnFetch.setBackground(new Color(0, 121, 107));
        btnFetch.setForeground(Color.WHITE);
        btnFetch.setFocusPainted(false);
        btnFetch.addActionListener(e -> loadAttendanceHistory());

        JButton btnCSV = new JButton("Export CSV");
        btnCSV.setBackground(new Color(63, 81, 181));
        btnCSV.setForeground(Color.WHITE);
        btnCSV.setFocusPainted(false);
        btnCSV.addActionListener(e -> ReportUtil.exportToCSV(recordsTable, this, "attendance_history"));

        JButton btnPDF = new JButton("Print/PDF");
        btnPDF.setBackground(new Color(245, 124, 0));
        btnPDF.setForeground(Color.WHITE);
        btnPDF.setFocusPainted(false);
        btnPDF.addActionListener(e -> ReportUtil.exportToPDF(recordsTable, this, "Attendance History Report"));

        topBar.add(lblCourse);
        topBar.add(cmbViewCourses);
        topBar.add(btnFetch);
        topBar.add(btnCSV);
        topBar.add(btnPDF);

        String[] columns = {"Date", "Course", "Student Name", "Status", "Remarks"};
        recordsTableModel = new DefaultTableModel(columns, 0);
        recordsTable = new JTable(recordsTableModel);
        UIThemeManager.styleTable(recordsTable);

        JScrollPane scrollPane = new JScrollPane(recordsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        scrollPane.getViewport().setBackground(UIThemeManager.COLOR_CONTENT_BG);

        northWrapper.add(topBar, BorderLayout.CENTER);
        panel.add(northWrapper, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void populateCourseDropdowns() {
        try {
            List<Course> courses = courseController.findAll();
            
            cmbCourses.removeAllItems();
            cmbViewCourses.removeAllItems();
            if (cmbTranscriptCourses != null) {
                cmbTranscriptCourses.removeAllItems();
            }
            
            if (courses != null) {
                for (Course c : courses) {
                    
                    if (c.getTeachers() != null) {
                        for (User teacher : c.getTeachers()) {
                            if (teacher.getName().equals(loggedInTeacher.getName())) {
                                String val = c.getCourseCode() + " - " + c.getCourseName();
                                cmbCourses.addItem(val);
                                cmbViewCourses.addItem(val);
                                if (cmbTranscriptCourses != null) {
                                    cmbTranscriptCourses.addItem(val);
                                }
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("Could not load courses: " + ex.getMessage());
        }
    }

    private void loadStudentsForCourse() {
        if (cmbCourses.getSelectedItem() == null) return;
        
        String selectedStr = cmbCourses.getSelectedItem().toString();
        String selectedCode = selectedStr.split(" - ")[0].trim();
        
        studentTableModel.setRowCount(0);

        try {
            List<Student> students = studentController.findAll();
            
            if (students != null) {
                for (Student s : students) {
                    
                    if (s.getCourses() != null) {
                        for (Course c : s.getCourses()) {
                            if (c.getCourseCode().equals(selectedCode)) {
                                studentTableModel.addRow(new Object[]{s.getId(), s.getFirstName(), s.getLastName(), Boolean.TRUE, ""});
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load class list: " + ex.getMessage());
        }
    }

    private void executeSaveMassAttendance() {
        if (studentsTable.isEditing()) {
            studentsTable.getCellEditor().stopCellEditing();
        }

        int rowCount = studentTableModel.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this, "No students loaded in the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        
        for (int i = 0; i < rowCount; i++) {
            Object remarksObj = studentTableModel.getValueAt(i, 4);
            String remarks = (remarksObj != null) ? remarksObj.toString().trim() : "";

            if (remarks.isEmpty()) {
                String fName = studentTableModel.getValueAt(i, 1).toString();
                String lName = studentTableModel.getValueAt(i, 2).toString();
                studentsTable.setRowSelectionInterval(i, i);
                JOptionPane.showMessageDialog(this, 
                    "Validation Error: The 'Remarks' field is mandatory.\n\nPlease select or type a description for: " + fName + " " + lName + ".", 
                    "Missing Data", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        String selectedStr = cmbCourses.getSelectedItem().toString();
        String courseCode = selectedStr.split(" - ")[0].trim();
        String date = LocalDate.now().toString();

        int successCount = 0;

        for (int i = 0; i < rowCount; i++) {
            int studentId = Integer.parseInt(studentTableModel.getValueAt(i, 0).toString());
            String fName = studentTableModel.getValueAt(i, 1).toString();
            String lName = studentTableModel.getValueAt(i, 2).toString();
            
            boolean isPresent = (Boolean) studentTableModel.getValueAt(i, 3);
            Object remarksObj = studentTableModel.getValueAt(i, 4);
            String remarks = (remarksObj != null) ? remarksObj.toString().trim() : "";

            
            
            if (!remarks.isEmpty() && !remarks.equalsIgnoreCase("Regular Attendance")) {
                isPresent = false;
            }

            Attendance record = new Attendance();
            record.setStudentId(studentId);
            record.setStudentName(fName + " " + lName);
            record.setCourseCode(courseCode);
            record.setDate(date);
            record.setStatus(isPresent ? "Present" : "Absent");
            record.setDescription(remarks);

            if (attendanceController.save(record)) {
                successCount++;
            }
        }

        JOptionPane.showMessageDialog(this, "Successfully saved attendance for " + successCount + " students!");
        studentTableModel.setRowCount(0);
    }

    private void loadAttendanceHistory() {
        if (cmbViewCourses.getSelectedItem() == null) return;
        
        String selectedStr = cmbViewCourses.getSelectedItem().toString();
        String courseCode = selectedStr.split(" - ")[0].trim();
        
        recordsTableModel.setRowCount(0);

        List<Attendance> records = attendanceController.getByCourse(courseCode);
        if (records != null) {
            for (Attendance r : records) {
                recordsTableModel.addRow(new Object[]{
                    r.getDate(), r.getCourseCode(), r.getStudentName(), r.getStatus(), r.getDescription()
                });
            }
        }
    }

    private JPanel createHeaderBar(String title) {
        return UIThemeManager.buildHeaderBar(title);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ex) {}
        SwingUtilities.invokeLater(() -> {
            User dummyTeacher = new User();
            dummyTeacher.setName("Laurent"); 
            new TeacherDashboard(dummyTeacher).setVisible(true);
        });
    }

    private JPanel createManageTranscriptsCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.add(createHeaderBar("Manage Student Transcripts & Grades"), BorderLayout.NORTH);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 230, 235)));

        JLabel lblCourse = new JLabel("Your Assigned Courses:");
        lblCourse.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cmbTranscriptCourses = new JComboBox<>();
        cmbTranscriptCourses.setPreferredSize(new Dimension(250, 35));

        JButton btnLoadClass = new JButton("Load Students");
        btnLoadClass.setBackground(new Color(0, 121, 107));
        btnLoadClass.setForeground(Color.WHITE);
        btnLoadClass.setFocusPainted(false);
        btnLoadClass.addActionListener(e -> loadStudentsAndGradesForCourse());

        topBar.add(lblCourse);
        topBar.add(cmbTranscriptCourses);
        topBar.add(btnLoadClass);

        northWrapper.add(topBar, BorderLayout.CENTER);
        panel.add(northWrapper, BorderLayout.NORTH);

        JPanel splitPanel = new JPanel(new GridBagLayout());
        splitPanel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        GridBagConstraints gbc = new GridBagConstraints();

        
        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new LineBorder(new Color(225, 230, 235), 1, true));
        formPanel.setPreferredSize(new Dimension(340, 500));

        JLabel lblFormTitle = new JLabel("Grading Details");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblFormTitle.setBounds(20, 15, 200, 25);
        formPanel.add(lblFormTitle);

        JLabel lblStudentId = new JLabel("Student ID:");
        lblStudentId.setBounds(20, 50, 100, 20);
        formPanel.add(lblStudentId);
        txtGradingStudentId = new JTextField();
        txtGradingStudentId.setEditable(false);
        txtGradingStudentId.setBounds(20, 70, 300, 32);
        formPanel.add(txtGradingStudentId);

        JLabel lblStudentName = new JLabel("Student Name:");
        lblStudentName.setBounds(20, 110, 150, 20);
        formPanel.add(lblStudentName);
        txtGradingStudentName = new JTextField();
        txtGradingStudentName.setEditable(false);
        txtGradingStudentName.setBounds(20, 130, 300, 32);
        formPanel.add(txtGradingStudentName);

        JLabel lblYear = new JLabel("Academic Year (e.g. 2025-2026):");
        lblYear.setBounds(20, 170, 250, 20);
        formPanel.add(lblYear);
        txtGradingYear = new JTextField("2025-2026");
        txtGradingYear.setBounds(20, 190, 300, 32);
        formPanel.add(txtGradingYear);

        JLabel lblTerm = new JLabel("Term:");
        lblTerm.setBounds(20, 230, 100, 20);
        formPanel.add(lblTerm);
        cmbGradingTerm = new JComboBox<>(new String[]{"Term 1", "Term 2", "Term 3"});
        cmbGradingTerm.setBounds(20, 250, 140, 32);
        formPanel.add(cmbGradingTerm);

        JLabel lblGrade = new JLabel("Grade:");
        lblGrade.setBounds(180, 230, 100, 20);
        formPanel.add(lblGrade);
        txtGradingGrade = new JTextField();
        txtGradingGrade.setBounds(180, 250, 140, 32);
        formPanel.add(txtGradingGrade);

        JLabel lblComments = new JLabel("Teacher Comments:");
        lblComments.setBounds(20, 290, 200, 20);
        formPanel.add(lblComments);
        txtGradingComments = new JTextArea();
        txtGradingComments.setLineWrap(true);
        txtGradingComments.setWrapStyleWord(true);
        JScrollPane scrollComments = new JScrollPane(txtGradingComments);
        scrollComments.setBounds(20, 310, 300, 60);
        formPanel.add(scrollComments);

        JButton btnSaveGrade = new JButton("Save / Update Grade");
        btnSaveGrade.setBounds(20, 385, 300, 35);
        btnSaveGrade.setBackground(new Color(0, 121, 107));
        btnSaveGrade.setForeground(Color.WHITE);
        btnSaveGrade.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSaveGrade.setFocusPainted(false);
        btnSaveGrade.addActionListener(e -> executeSaveTranscript());
        formPanel.add(btnSaveGrade);

        JButton btnDeleteGrade = new JButton("Delete Grade Record");
        btnDeleteGrade.setBounds(20, 430, 140, 35);
        btnDeleteGrade.setBackground(new Color(198, 40, 40));
        btnDeleteGrade.setForeground(Color.WHITE);
        btnDeleteGrade.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDeleteGrade.setFocusPainted(false);
        btnDeleteGrade.addActionListener(e -> executeDeleteTranscript());
        formPanel.add(btnDeleteGrade);

        JButton btnClearForm = new JButton("Clear / Cancel");
        btnClearForm.setBounds(180, 430, 140, 35);
        btnClearForm.setBackground(new Color(224, 224, 224));
        btnClearForm.setForeground(Color.BLACK);
        btnClearForm.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClearForm.setFocusPainted(false);
        btnClearForm.addActionListener(e -> clearGradingForm());
        formPanel.add(btnClearForm);

        
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(new LineBorder(new Color(225, 230, 235), 1, true));

        String[] columns = {"ID", "First Name", "Last Name", "Grade", "Term", "Year", "TranscriptID"};
        transcriptsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        transcriptsTable = new JTable(transcriptsTableModel);
        UIThemeManager.styleTable(transcriptsTable);

        transcriptsTable.getColumnModel().getColumn(6).setMinWidth(0);
        transcriptsTable.getColumnModel().getColumn(6).setMaxWidth(0);
        transcriptsTable.getColumnModel().getColumn(6).setWidth(0);

        transcriptsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = transcriptsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    txtGradingStudentId.setText(transcriptsTableModel.getValueAt(selectedRow, 0).toString());
                    txtGradingStudentName.setText(transcriptsTableModel.getValueAt(selectedRow, 1).toString() + " " + transcriptsTableModel.getValueAt(selectedRow, 2).toString());
                    
                    Object tIdVal = transcriptsTableModel.getValueAt(selectedRow, 6);
                    if (tIdVal != null && !tIdVal.toString().isEmpty()) {
                        currentEditingTranscriptId = Integer.parseInt(tIdVal.toString());
                        txtGradingGrade.setText(transcriptsTableModel.getValueAt(selectedRow, 3).toString());
                        cmbGradingTerm.setSelectedItem(transcriptsTableModel.getValueAt(selectedRow, 4).toString());
                        txtGradingYear.setText(transcriptsTableModel.getValueAt(selectedRow, 5).toString());
                        
                        try {
                            List<Transcript> transcripts = transcriptController.getByStudentId(Integer.parseInt(txtGradingStudentId.getText()));
                            if (transcripts != null) {
                                for (Transcript t : transcripts) {
                                    if (t.getId() == currentEditingTranscriptId) {
                                        txtGradingComments.setText(t.getTeacherComments() != null ? t.getTeacherComments() : "");
                                        break;
                                    }
                                }
                            }
                        } catch (Exception ex) {
                            txtGradingComments.setText("");
                        }
                    } else {
                        currentEditingTranscriptId = -1;
                        txtGradingGrade.setText("");
                        cmbGradingTerm.setSelectedIndex(0);
                        txtGradingYear.setText("2025-2026");
                        txtGradingComments.setText("");
                    }
                }
            }
        });

        JScrollPane scrollTable = new JScrollPane(transcriptsTable);
        scrollTable.getViewport().setBackground(Color.WHITE);
        scrollTable.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tableContainer.add(scrollTable, BorderLayout.CENTER);

        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0; gbc.weightx = 0.6;
        gbc.insets = new Insets(15, 20, 15, 10);
        splitPanel.add(tableContainer, gbc);

        gbc.gridx = 1; gbc.weightx = 0.4;
        gbc.insets = new Insets(15, 10, 15, 20);
        splitPanel.add(formPanel, gbc);

        panel.add(splitPanel, BorderLayout.CENTER);
        return panel;
    }

    private void loadStudentsAndGradesForCourse() {
        if (cmbTranscriptCourses.getSelectedItem() == null) return;
        
        String selectedStr = cmbTranscriptCourses.getSelectedItem().toString();
        String selectedCode = selectedStr.split(" - ")[0].trim();
        
        transcriptsTableModel.setRowCount(0);
        clearGradingForm();

        try {
            List<Student> students = studentController.findAll();
            if (students != null) {
                for (Student s : students) {
                    boolean enrolled = false;
                    if (s.getCourses() != null) {
                        for (Course c : s.getCourses()) {
                            if (c.getCourseCode().equals(selectedCode)) {
                                enrolled = true;
                                break;
                            }
                        }
                    }
                    
                    if (enrolled) {
                        List<Transcript> transcripts = transcriptController.getByStudentId(s.getId());
                        Transcript match = null;
                        if (transcripts != null) {
                            for (Transcript t : transcripts) {
                                if (selectedCode.equalsIgnoreCase(t.getCourseCode())) {
                                    match = t;
                                    break;
                                }
                            }
                        }
                        
                        if (match != null) {
                            transcriptsTableModel.addRow(new Object[]{
                                s.getId(), s.getFirstName(), s.getLastName(), 
                                match.getGrade(), match.getTerm(), match.getYear(), match.getId()
                            });
                        } else {
                            transcriptsTableModel.addRow(new Object[]{
                                s.getId(), s.getFirstName(), s.getLastName(), 
                                "", "", "", ""
                            });
                        }
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load class list: " + ex.getMessage());
        }
    }

    private void executeSaveTranscript() {
        String studentIdStr = txtGradingStudentId.getText();
        if (studentIdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String grade = txtGradingGrade.getText().trim();
        String year = txtGradingYear.getText().trim();
        String term = cmbGradingTerm.getSelectedItem().toString();
        String comments = txtGradingComments.getText().trim();
        
        if (grade.isEmpty() || year.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill out the Grade and Year fields.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!Util.ValidationUtil.isNumeric(grade)) {
            JOptionPane.showMessageDialog(this, "Business Validation Error: Grade must be a numeric value.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        double gradeVal = Double.parseDouble(grade);
        if (!Util.ValidationUtil.isValidGrade(gradeVal)) {
            JOptionPane.showMessageDialog(this, "Business Validation Error: Grade must be between 0 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!Util.ValidationUtil.isValidAcademicYear(year)) {
            JOptionPane.showMessageDialog(this, "Business Validation Error: Academic Year must be in format YYYY-YYYY (e.g. 2025-2026) and cover exactly one year.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int studentId = Integer.parseInt(studentIdStr);
            Student student = studentController.findById(studentId);
            if (student == null) {
                JOptionPane.showMessageDialog(this, "Student not found in database.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String selectedStr = cmbTranscriptCourses.getSelectedItem().toString();
            String courseCode = selectedStr.split(" - ")[0].trim();
            String courseName = selectedStr.substring(selectedStr.indexOf(" - ") + 3).trim();

            Transcript t = new Transcript();
            t.setStudent(student);
            t.setStudentId(studentId);
            t.setStudentName(student.getFirstName() + " " + student.getLastName());
            t.setCourseCode(courseCode);
            t.setCourseName(courseName);
            t.setTerm(term);
            t.setGrade(grade);
            t.setYear(year);
            t.setTeacherComments(comments);

            boolean success;
            if (currentEditingTranscriptId != -1) {
                t.setId(currentEditingTranscriptId);
                success = transcriptController.update(t);
            } else {
                success = transcriptController.save(t);
            }

            if (success) {
                JOptionPane.showMessageDialog(this, "Transcript saved successfully!");
                loadStudentsAndGradesForCourse();
            } else {
                JOptionPane.showMessageDialog(this, "Error saving transcript to the database.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void executeDeleteTranscript() {
        if (currentEditingTranscriptId == -1) {
            JOptionPane.showMessageDialog(this, "Select a student with an existing grade to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this grade record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (transcriptController.delete(currentEditingTranscriptId)) {
                JOptionPane.showMessageDialog(this, "Grade record deleted!");
                loadStudentsAndGradesForCourse();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete grade record.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearGradingForm() {
        txtGradingStudentId.setText("");
        txtGradingStudentName.setText("");
        txtGradingGrade.setText("");
        cmbGradingTerm.setSelectedIndex(0);
        txtGradingYear.setText("2025-2026");
        txtGradingComments.setText("");
        currentEditingTranscriptId = -1;
        if (transcriptsTable != null) transcriptsTable.clearSelection();
    }
}