package view;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import controller.UserController;
import controller.StudentController;
import controller.CourseController;
import controller.ParentController;
import Util.ValidationUtil;
import Util.ReportUtil;
import Util.UIThemeManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import model.User;
import model.Student;
import model.Course;
import model.Parent;

public class AdminDashboard1 extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    
    
    private UserController userController = new UserController();
    private StudentController studentController = new StudentController();
    private CourseController courseController = new CourseController();
    private ParentController parentController = new ParentController();

    
    private JTable usersTable;
    private DefaultTableModel userTableModel;
    private JComboBox<String> cmbFilterRole;
    private List<User> rawUserCache = new ArrayList<>();

    private JLabel lblUserFormTitle;
    private JTextField txtFormName, txtFormEmail, txtFormPhone;
    private JPasswordField txtFormPassword;
    private JComboBox<String> cmbFormRole;
    private int currentEditingUserId = -1; 

    
    private JTable studentsTable;
    private DefaultTableModel studentTableModel;
    private JTextField txtStudentFirstName, txtStudentLastName, txtStudentEmail, txtStudentPhone;
    private JComboBox<String> cmbStudentParent;
    private List<Parent> parentCache = new ArrayList<>();
    private JList<String> lstEnrolledCourses;
    private DefaultListModel<String> studentCourseListModel;
    
    private List<Course> courseCache = new ArrayList<>();

    
    private JTable coursesTable;
    private DefaultTableModel courseTableModel;
    private JTextField txtCourseCode, txtCourseName;
    private JList<String> lstAssignedTeachers;
    private DefaultListModel<String> teacherListModel;
    
    private List<User> teacherCache = new ArrayList<>();

    
    private JLabel lblStatStudents, lblStatCourses, lblStatTeachers, lblStatParents;

    public AdminDashboard1() {
        setTitle("Parent-School Communication System | Admin Panel");
        setSize(1200, 750); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        
        JButton btnUsers    = UIThemeManager.createNavButton("User Management");
        JButton btnStudents = UIThemeManager.createNavButton("Student Enrollment");
        JButton btnCourses  = UIThemeManager.createNavButton("Course Management");
        JButton btnReport   = UIThemeManager.createNavButton("System Analytics");
        JButton btnLogout   = new JButton("Logout");

        JPanel sidebar = UIThemeManager.buildNavSidebar(
            "Admin", "Administrator",
            new JButton[]{ btnUsers, btnStudents, btnCourses, btnReport },
            btnLogout, this
        );

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        mainContentPanel.add(createHomeCard(), "HOME");
        mainContentPanel.add(createUsersListCard(), "USERS_LIST");
        mainContentPanel.add(createUserFormCard(), "USER_FORM");
        mainContentPanel.add(createStudentsCard(), "STUDENTS");
        mainContentPanel.add(createAddStudentCard(), "ADD_STUDENT");
        mainContentPanel.add(createCoursesCard(), "COURSES");
        mainContentPanel.add(createAddCourseCard(), "ADD_COURSE");
        mainContentPanel.add(createReportsCard(), "REPORTS");

        add(sidebar, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);

        btnUsers.addActionListener(e    -> { cardLayout.show(mainContentPanel, "USERS_LIST"); loadDatabaseUsers(); });
        btnStudents.addActionListener(e -> { cardLayout.show(mainContentPanel, "STUDENTS"); populateStudentCourseList(); populateStudentParentList(); loadDatabaseStudents(); });
        btnCourses.addActionListener(e  -> { cardLayout.show(mainContentPanel, "COURSES"); populateTeacherList(); loadDatabaseCourses(); });
        btnReport.addActionListener(e   -> { cardLayout.show(mainContentPanel, "REPORTS"); refreshAnalyticsData(); });
        btnLogout.addActionListener(e   -> {
            this.dispose();
            SwingUtilities.invokeLater(() -> {
                try { new LoginScreen().setVisible(true); }
                catch (Exception ex) { JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage()); }
            });
        });
    }

    private JPanel createHomeCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        panel.add(createHeaderBar("Administrator Control Center"), BorderLayout.NORTH);

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createLineBorder(UIThemeManager.COLOR_BORDER, 1, true));

        JLabel lblInstruction = new JLabel("Select an option from the sidebar to begin managing the system.");
        lblInstruction.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblInstruction.setForeground(UIThemeManager.COLOR_TEXT_MUTED);
        cardPanel.add(lblInstruction);

        JPanel paddingContainer = new JPanel(new BorderLayout());
        paddingContainer.setBackground(UIThemeManager.COLOR_CONTENT_BG);
        paddingContainer.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        paddingContainer.add(cardPanel, BorderLayout.CENTER);

        panel.add(paddingContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUsersListCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.add(createHeaderBar("User Accounts Management"), BorderLayout.NORTH);

        JPanel contentContainer = new JPanel(new BorderLayout());
        contentContainer.setBackground(new Color(248, 249, 250));
        contentContainer.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createMatteBorder(1, 1, 0, 1, new Color(225, 230, 235)));
        
        JLabel lblFilter = new JLabel("Filter Roles:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        cmbFilterRole = new JComboBox<>(new String[]{"All Users", "Admin", "Teacher", "Parent"});
        cmbFilterRole.addActionListener(e -> applyRoleFilterSorting());

        JButton btnLoad = new JButton("Refresh Data");
        btnLoad.setBackground(Color.DARK_GRAY);
        btnLoad.setForeground(Color.WHITE);
        btnLoad.setFocusPainted(false);
        btnLoad.addActionListener(e -> loadDatabaseUsers());

        JButton btnExportCSV = new JButton("Export CSV");
        btnExportCSV.setBackground(new Color(63, 81, 181));
        btnExportCSV.setForeground(Color.WHITE);
        btnExportCSV.setFocusPainted(false);
        btnExportCSV.addActionListener(e -> ReportUtil.exportToCSV(usersTable, this, "users_report"));

        JButton btnExportPDF = new JButton("Print/PDF");
        btnExportPDF.setBackground(new Color(245, 124, 0));
        btnExportPDF.setForeground(Color.WHITE);
        btnExportPDF.setFocusPainted(false);
        btnExportPDF.addActionListener(e -> ReportUtil.exportToPDF(usersTable, this, "User Accounts Report"));

        filterBar.add(lblFilter);
        filterBar.add(cmbFilterRole);
        filterBar.add(Box.createHorizontalStrut(30));
        filterBar.add(btnLoad);
        filterBar.add(btnExportCSV);
        filterBar.add(btnExportPDF);

        String[] columns = {"ID", "Profile Name", "Email String", "Phone", "System Role"};
        userTableModel = new DefaultTableModel(columns, 0);
        usersTable = new JTable(userTableModel);
        UIThemeManager.styleTable(usersTable);

        JScrollPane scrollPane = new JScrollPane(usersTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIThemeManager.COLOR_BORDER, 1, false));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionBar.setBackground(new Color(248, 249, 250));
        actionBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnAdd = new JButton("+ Register New User");
        Util.UIThemeManager.applyPrimaryButtonStyle(btnAdd);
        btnAdd.addActionListener(e -> openUserFormForAdd()); 

        JButton btnEdit = new JButton("Edit Selected");
        Util.UIThemeManager.applyPrimaryButtonStyle(btnEdit);
        btnEdit.setBackground(new Color(63, 81, 181)); 
        btnEdit.addActionListener(e -> openUserFormForEdit()); 

        JButton btnDelete = new JButton("Delete Selected");
        Util.UIThemeManager.applyDangerButtonStyle(btnDelete);
        btnDelete.addActionListener(e -> executeUserDeletion());

        actionBar.add(btnAdd);
        actionBar.add(btnEdit);
        actionBar.add(btnDelete);

        contentContainer.add(filterBar, BorderLayout.NORTH);
        contentContainer.add(scrollPane, BorderLayout.CENTER);
        contentContainer.add(actionBar, BorderLayout.SOUTH);

        panel.add(contentContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUserFormCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        lblUserFormTitle = new JLabel("Register New User");
        lblUserFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 20));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 235, 240)));
        headerPanel.add(lblUserFormTitle);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(new Color(248, 249, 250));

        JPanel formBox = new JPanel(new GridBagLayout()); 
        Util.UIThemeManager.applyCardStyle(formBox);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; 
        JLabel l1 = new JLabel("Full Name:");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setForeground(new Color(100, 110, 120));
        formBox.add(l1, gbc);
        
        gbc.gridx = 1; 
        if (txtFormName == null) txtFormName = new JTextField();
        txtFormName.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtFormName);
        formBox.add(txtFormName, gbc);

        gbc.gridx = 0; gbc.gridy = 1; 
        JLabel l2 = new JLabel("Email Address:");
        l2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l2.setForeground(new Color(100, 110, 120));
        formBox.add(l2, gbc);

        gbc.gridx = 1; 
        if (txtFormEmail == null) txtFormEmail = new JTextField();
        txtFormEmail.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtFormEmail);
        formBox.add(txtFormEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2; 
        JLabel l3 = new JLabel("Phone Number:");
        l3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l3.setForeground(new Color(100, 110, 120));
        formBox.add(l3, gbc);

        gbc.gridx = 1; 
        if (txtFormPhone == null) txtFormPhone = new JTextField();
        txtFormPhone.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtFormPhone);
        formBox.add(txtFormPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 3; 
        JLabel l4 = new JLabel("Password:");
        l4.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l4.setForeground(new Color(100, 110, 120));
        formBox.add(l4, gbc);

        gbc.gridx = 1; 
        if (txtFormPassword == null) txtFormPassword = new JPasswordField();
        txtFormPassword.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtFormPassword);
        formBox.add(txtFormPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 4; 
        JLabel l5 = new JLabel("System Role:");
        l5.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l5.setForeground(new Color(100, 110, 120));
        formBox.add(l5, gbc);

        gbc.gridx = 1; 
        if (cmbFormRole == null) cmbFormRole = new JComboBox<>(new String[]{"Admin", "Teacher", "Parent"});
        cmbFormRole.setPreferredSize(new Dimension(300, 38));
        formBox.add(cmbFormRole, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        
        JButton btnSave = new JButton("Save Profile");
        btnSave.setPreferredSize(new Dimension(140, 40));
        Util.UIThemeManager.applyPrimaryButtonStyle(btnSave);
        btnSave.addActionListener(e -> executeUserSave());

        JButton btnCancel = new JButton("Cancel / Back");
        btnCancel.setPreferredSize(new Dimension(140, 40));
        Util.UIThemeManager.applySecondaryButtonStyle(btnCancel);
        btnCancel.addActionListener(e -> cardLayout.show(mainContentPanel, "USERS_LIST"));
        
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        formBox.add(btnPanel, gbc);

        centerWrapper.add(formBox);
        panel.add(centerWrapper, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStudentsCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.add(createHeaderBar("Student Enrollment Management"), BorderLayout.NORTH);

        JPanel contentContainer = new JPanel(new BorderLayout());
        contentContainer.setBackground(new Color(248, 249, 250));
        contentContainer.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(1, 1, 0, 1, new Color(225, 230, 235)));

        JLabel lblSearch = new JLabel("Search ID:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JTextField txtSearchId = new JTextField(8);
        txtSearchId.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton btnSearch = new JButton("Search");
        Util.UIThemeManager.applySecondaryButtonStyle(btnSearch);
        btnSearch.setBackground(new Color(63, 81, 181));
        btnSearch.addActionListener(e -> executeStudentSearch(txtSearchId.getText()));

        JButton btnAdd = new JButton("+ Add New Student");
        Util.UIThemeManager.applyPrimaryButtonStyle(btnAdd);
        btnAdd.addActionListener(e -> {
            txtStudentFirstName.setText("");
            txtStudentLastName.setText("");
            txtStudentEmail.setText("");
            txtStudentPhone.setText("");
            if (cmbStudentParent.getItemCount() > 0) cmbStudentParent.setSelectedIndex(0);
            lstEnrolledCourses.clearSelection();
            cardLayout.show(mainContentPanel, "ADD_STUDENT");
        });

        JButton btnLoad = new JButton("Fetch All Students");
        Util.UIThemeManager.applySecondaryButtonStyle(btnLoad);
        btnLoad.addActionListener(e -> {
            txtSearchId.setText("");
            loadDatabaseStudents();
        });

        JButton btnCSV = new JButton("Export CSV");
        Util.UIThemeManager.applySecondaryButtonStyle(btnCSV);
        btnCSV.setBackground(new Color(63, 81, 181));
        btnCSV.addActionListener(e -> ReportUtil.exportToCSV(studentsTable, this, "students_report"));

        topBar.add(lblSearch);
        topBar.add(txtSearchId);
        topBar.add(btnSearch);
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(btnAdd);
        topBar.add(btnLoad);
        topBar.add(btnCSV);

        String[] columns = {"ID", "First Name", "Last Name", "Email", "Phone", "Associated Parent", "Enrolled Courses"};
        studentTableModel = new DefaultTableModel(columns, 0);
        studentsTable = new JTable(studentTableModel);
        studentsTable.setRowHeight(32);
        studentsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        studentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        studentsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = studentsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    txtStudentFirstName.setText(studentTableModel.getValueAt(selectedRow, 1).toString());
                    txtStudentLastName.setText(studentTableModel.getValueAt(selectedRow, 2).toString());
                    txtStudentEmail.setText(studentTableModel.getValueAt(selectedRow, 3).toString());
                    txtStudentPhone.setText(studentTableModel.getValueAt(selectedRow, 4).toString());
                    
                    int targetId = Integer.parseInt(studentTableModel.getValueAt(selectedRow, 0).toString());
                    try {
                        Student s = studentController.findById(targetId);
                        if (s != null && s.getParent() != null) {
                            int parentId = s.getParent().getId();
                            int selectIdx = 0;
                            for (int i = 0; i < parentCache.size(); i++) {
                                if (parentCache.get(i).getId() == parentId) {
                                    selectIdx = i + 1;
                                    break;
                                }
                            }
                            cmbStudentParent.setSelectedIndex(selectIdx);
                        } else {
                            cmbStudentParent.setSelectedIndex(0);
                        }
                    } catch (Exception ex) {
                        cmbStudentParent.setSelectedIndex(0);
                    }

                    lstEnrolledCourses.clearSelection();
                    String coursesString = studentTableModel.getValueAt(selectedRow, 6).toString();
                    if (!coursesString.equals("Not Enrolled")) {
                        String[] courses = coursesString.split(", ");
                        for (String c : courses) {
                            for (int i = 0; i < studentCourseListModel.size(); i++) {
                                if (studentCourseListModel.get(i).contains(c.split(" - ")[0])) {
                                    lstEnrolledCourses.addSelectionInterval(i, i);
                                }
                            }
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new LineBorder(new Color(225, 230, 235), 1, false));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionBar.setBackground(new Color(248, 249, 250));
        actionBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnEdit = new JButton("Edit Selected");
        Util.UIThemeManager.applyPrimaryButtonStyle(btnEdit);
        btnEdit.setBackground(new Color(63, 81, 181));
        btnEdit.addActionListener(e -> {
            if(studentsTable.getSelectedRow() >= 0) {
                cardLayout.show(mainContentPanel, "ADD_STUDENT");
            } else {
                JOptionPane.showMessageDialog(this, "Please select a student to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton btnDelete = new JButton("Delete Selected");
        Util.UIThemeManager.applyDangerButtonStyle(btnDelete);
        btnDelete.addActionListener(e -> executeStudentDeletion());

        actionBar.add(btnEdit);
        actionBar.add(btnDelete);

        contentContainer.add(topBar, BorderLayout.NORTH);
        contentContainer.add(scrollPane, BorderLayout.CENTER);
        contentContainer.add(actionBar, BorderLayout.SOUTH);

        panel.add(contentContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAddStudentCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        JLabel lblFormTitle = new JLabel("Student Registration Form");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 20));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 235, 240)));
        headerPanel.add(lblFormTitle);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(new Color(248, 249, 250));

        JPanel formBox = new JPanel(new GridBagLayout()); 
        Util.UIThemeManager.applyCardStyle(formBox);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblFormName = new JLabel("First Name:");
        lblFormName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFormName.setForeground(new Color(100, 110, 120));
        formBox.add(lblFormName, gbc);
        
        gbc.gridx = 1;
        if (txtStudentFirstName == null) txtStudentFirstName = new JTextField();
        txtStudentFirstName.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtStudentFirstName);
        formBox.add(txtStudentFirstName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblLName = new JLabel("Last Name:");
        lblLName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblLName.setForeground(new Color(100, 110, 120));
        formBox.add(lblLName, gbc);
        
        gbc.gridx = 1;
        if (txtStudentLastName == null) txtStudentLastName = new JTextField();
        txtStudentLastName.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtStudentLastName);
        formBox.add(txtStudentLastName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblEmail = new JLabel("Email Address:");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEmail.setForeground(new Color(100, 110, 120));
        formBox.add(lblEmail, gbc);
        
        gbc.gridx = 1;
        if (txtStudentEmail == null) txtStudentEmail = new JTextField();
        txtStudentEmail.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtStudentEmail);
        formBox.add(txtStudentEmail, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblPhone = new JLabel("Phone Number:");
        lblPhone.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPhone.setForeground(new Color(100, 110, 120));
        formBox.add(lblPhone, gbc);
        
        gbc.gridx = 1;
        if (txtStudentPhone == null) txtStudentPhone = new JTextField();
        txtStudentPhone.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtStudentPhone);
        formBox.add(txtStudentPhone, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblParent = new JLabel("Associated Parent:");
        lblParent.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblParent.setForeground(new Color(100, 110, 120));
        formBox.add(lblParent, gbc);
        
        gbc.gridx = 1;
        if (cmbStudentParent == null) cmbStudentParent = new JComboBox<>();
        cmbStudentParent.setPreferredSize(new Dimension(300, 38));
        formBox.add(cmbStudentParent, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblCourses = new JLabel("Enroll in Courses:");
        lblCourses.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCourses.setForeground(new Color(100, 110, 120));
        formBox.add(lblCourses, gbc);
        
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        if (studentCourseListModel == null) studentCourseListModel = new DefaultListModel<>();
        if (lstEnrolledCourses == null) {
            lstEnrolledCourses = new JList<>(studentCourseListModel);
            lstEnrolledCourses.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            lstEnrolledCourses.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }
        
        JScrollPane scrollCourses = new JScrollPane(lstEnrolledCourses);
        scrollCourses.setPreferredSize(new Dimension(300, 100)); 
        scrollCourses.setBorder(new LineBorder(new Color(200, 205, 210), 1, true));
        formBox.add(scrollCourses, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton btnRegister = new JButton("Save Student Profile");
        btnRegister.setPreferredSize(new Dimension(200, 40));
        Util.UIThemeManager.applyPrimaryButtonStyle(btnRegister);
        btnRegister.addActionListener(e -> executeStudentRegistration());

        JButton btnCancel = new JButton("Cancel / Back");
        btnCancel.setPreferredSize(new Dimension(140, 40));
        Util.UIThemeManager.applySecondaryButtonStyle(btnCancel);
        btnCancel.addActionListener(e -> cardLayout.show(mainContentPanel, "STUDENTS"));

        btnPanel.add(btnCancel);
        btnPanel.add(btnRegister);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        formBox.add(btnPanel, gbc);

        centerWrapper.add(formBox);
        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCoursesCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.add(createHeaderBar("Academic Course Management"), BorderLayout.NORTH);

        JPanel contentContainer = new JPanel(new BorderLayout());
        contentContainer.setBackground(new Color(248, 249, 250));
        contentContainer.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(1, 1, 0, 1, new Color(225, 230, 235)));

        JButton btnAdd = new JButton("+ Add New Course");
        Util.UIThemeManager.applyPrimaryButtonStyle(btnAdd);
        btnAdd.addActionListener(e -> {
            txtCourseCode.setText("");
            txtCourseName.setText("");
            lstAssignedTeachers.clearSelection();
            cardLayout.show(mainContentPanel, "ADD_COURSE");
        });

        JButton btnLoad = new JButton("Fetch Database");
        Util.UIThemeManager.applySecondaryButtonStyle(btnLoad);
        btnLoad.addActionListener(e -> loadDatabaseCourses());

        JButton btnCSV = new JButton("Export CSV");
        Util.UIThemeManager.applySecondaryButtonStyle(btnCSV);
        btnCSV.setBackground(new Color(63, 81, 181));
        btnCSV.addActionListener(e -> ReportUtil.exportToCSV(coursesTable, this, "courses_report"));

        topBar.add(btnAdd);
        topBar.add(btnLoad);
        topBar.add(btnCSV);

        String[] columns = {"ID", "Course Code", "Course Name", "Assigned Teacher(s)"};
        courseTableModel = new DefaultTableModel(columns, 0);
        coursesTable = new JTable(courseTableModel);
        coursesTable.setRowHeight(32);
        coursesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        coursesTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        coursesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = coursesTable.getSelectedRow();
                if (selectedRow >= 0) {
                    txtCourseCode.setText(courseTableModel.getValueAt(selectedRow, 1).toString());
                    txtCourseName.setText(courseTableModel.getValueAt(selectedRow, 2).toString());
                    
                    lstAssignedTeachers.clearSelection();
                    String teachersString = courseTableModel.getValueAt(selectedRow, 3).toString();
                    if (!teachersString.equals("No Teachers Assigned")) {
                        String[] teachers = teachersString.split(", ");
                        for (String t : teachers) {
                            int idx = teacherListModel.indexOf(t);
                            if (idx >= 0) {
                                lstAssignedTeachers.addSelectionInterval(idx, idx);
                            }
                        }
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(coursesTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new LineBorder(new Color(225, 230, 235), 1, false));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionBar.setBackground(new Color(248, 249, 250));
        actionBar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnEdit = new JButton("Edit Selected");
        Util.UIThemeManager.applyPrimaryButtonStyle(btnEdit);
        btnEdit.setBackground(new Color(63, 81, 181)); 
        btnEdit.addActionListener(e -> {
            if(coursesTable.getSelectedRow() >= 0) {
                cardLayout.show(mainContentPanel, "ADD_COURSE");
            } else {
                JOptionPane.showMessageDialog(this, "Please select a course to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        }); 

        JButton btnDelete = new JButton("Delete Selected");
        Util.UIThemeManager.applyDangerButtonStyle(btnDelete);
        btnDelete.addActionListener(e -> executeCourseDeletion());

        actionBar.add(btnEdit);
        actionBar.add(btnDelete);

        contentContainer.add(topBar, BorderLayout.NORTH);
        contentContainer.add(scrollPane, BorderLayout.CENTER);
        contentContainer.add(actionBar, BorderLayout.SOUTH);

        panel.add(contentContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAddCourseCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        JLabel lblFormTitle = new JLabel("Course Registration Form");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 20));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 235, 240)));
        headerPanel.add(lblFormTitle);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(new Color(248, 249, 250));

        JPanel formBox = new JPanel(new GridBagLayout()); 
        Util.UIThemeManager.applyCardStyle(formBox);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; 
        JLabel l1 = new JLabel("Course Code (e.g. MAT101):");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setForeground(new Color(100, 110, 120));
        formBox.add(l1, gbc);
        
        gbc.gridx = 1; 
        if (txtCourseCode == null) txtCourseCode = new JTextField();
        txtCourseCode.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtCourseCode);
        formBox.add(txtCourseCode, gbc);

        gbc.gridx = 0; gbc.gridy = 1; 
        JLabel l2 = new JLabel("Course Name:");
        l2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l2.setForeground(new Color(100, 110, 120));
        formBox.add(l2, gbc);

        gbc.gridx = 1; 
        if (txtCourseName == null) txtCourseName = new JTextField();
        txtCourseName.setPreferredSize(new Dimension(300, 38));
        Util.UIThemeManager.applyTextFieldStyle(txtCourseName);
        formBox.add(txtCourseName, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel l3 = new JLabel("Assign Teacher(s):");
        l3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l3.setForeground(new Color(100, 110, 120));
        formBox.add(l3, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        if (teacherListModel == null) teacherListModel = new DefaultListModel<>();
        if (lstAssignedTeachers == null) {
            lstAssignedTeachers = new JList<>(teacherListModel);
            lstAssignedTeachers.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            lstAssignedTeachers.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }
        
        JScrollPane scrollTeachers = new JScrollPane(lstAssignedTeachers);
        scrollTeachers.setPreferredSize(new Dimension(300, 120)); 
        scrollTeachers.setBorder(new LineBorder(new Color(200, 205, 210), 1, true));
        formBox.add(scrollTeachers, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        
        JButton btnSave = new JButton("Save Course");
        btnSave.setPreferredSize(new Dimension(140, 40));
        Util.UIThemeManager.applyPrimaryButtonStyle(btnSave);
        btnSave.addActionListener(e -> executeCourseSave());

        JButton btnCancel = new JButton("Cancel / Back");
        btnCancel.setPreferredSize(new Dimension(140, 40));
        Util.UIThemeManager.applySecondaryButtonStyle(btnCancel);
        btnCancel.addActionListener(e -> cardLayout.show(mainContentPanel, "COURSES"));
        
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        formBox.add(btnPanel, gbc);

        centerWrapper.add(formBox);
        panel.add(centerWrapper, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportsCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        panel.add(createHeaderBar("System Analytics & Overview"), BorderLayout.NORTH);

        JPanel metricsContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 40));
        metricsContainer.setBackground(new Color(248, 249, 250));

        lblStatStudents = new JLabel("0");
        lblStatCourses = new JLabel("0");
        lblStatTeachers = new JLabel("0");
        lblStatParents = new JLabel("0");

        JPanel pnlStudents = createStatCard("Total Enrolled Students", lblStatStudents, new Color(63, 81, 181));
        JPanel pnlCourses = createStatCard("Active Courses", lblStatCourses, new Color(0, 121, 107));
        JPanel pnlTeachers = createStatCard("Registered Teachers", lblStatTeachers, new Color(245, 124, 0));
        JPanel pnlParents = createStatCard("Registered Parents", lblStatParents, new Color(198, 40, 40));

        metricsContainer.add(pnlStudents);
        metricsContainer.add(pnlCourses);
        metricsContainer.add(pnlTeachers);
        metricsContainer.add(pnlParents);

        JPanel paddingPanel = new JPanel(new BorderLayout());
        paddingPanel.setBackground(new Color(248, 249, 250));
        paddingPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        paddingPanel.add(metricsContainer, BorderLayout.NORTH);

        JButton btnRefresh = new JButton("Refresh Analytics");
        btnRefresh.setPreferredSize(new Dimension(200, 45));
        btnRefresh.setBackground(Color.DARK_GRAY);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> refreshAnalyticsData());
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(248, 249, 250));
        bottomPanel.add(btnRefresh);
        paddingPanel.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(paddingPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, JLabel lblValue, Color topColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(220, 150));
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(new Color(225, 230, 235), 1, true));

        JPanel colorBand = new JPanel();
        colorBand.setBackground(topColor);
        colorBand.setPreferredSize(new Dimension(220, 8));
        card.add(colorBand, BorderLayout.NORTH);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(new Color(100, 110, 120));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblValue.setForeground(new Color(38, 50, 56));
        lblValue.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel centerPnl = new JPanel(new GridLayout(2, 1));
        centerPnl.setBackground(Color.WHITE);
        centerPnl.add(lblTitle);
        centerPnl.add(lblValue);

        card.add(centerPnl, BorderLayout.CENTER);
        return card;
    }

    

    private void refreshAnalyticsData() {
        try {
            List<Student> students = studentController.findAll();
            lblStatStudents.setText(String.valueOf(students != null ? students.size() : 0));

            List<Course> courses = courseController.findAll();
            lblStatCourses.setText(String.valueOf(courses != null ? courses.size() : 0));

            List<User> users = userController.findAllUsers();
            int teacherCount = 0, parentCount = 0;
            if (users != null) {
                for (User u : users) {
                    if ("Teacher".equalsIgnoreCase(u.getRole())) teacherCount++;
                    if ("Parent".equalsIgnoreCase(u.getRole())) parentCount++;
                }
            }
            lblStatTeachers.setText(String.valueOf(teacherCount));
            lblStatParents.setText(String.valueOf(parentCount));
        } catch (Exception ex) {
            System.err.println("Could not load analytics: " + ex.getMessage());
        }
    }

    private void openUserFormForAdd() {
        currentEditingUserId = -1; 
        lblUserFormTitle.setText("Register New User Account");
        txtFormName.setText(""); txtFormEmail.setText(""); txtFormPhone.setText(""); txtFormPassword.setText("");
        cmbFormRole.setSelectedIndex(0);
        cardLayout.show(mainContentPanel, "USER_FORM"); 
    }

    private void openUserFormForEdit() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) { JOptionPane.showMessageDialog(this, "Please click on a user in the table to edit them."); return; }

        int targetId = Integer.parseInt(userTableModel.getValueAt(selectedRow, 0).toString());

        User user = userController.findUserById(targetId);
        if (user != null) {
            currentEditingUserId = user.getId();
            lblUserFormTitle.setText("Edit User Profile (ID: " + user.getId() + ")");
            txtFormName.setText(user.getName()); txtFormEmail.setText(user.getEmail());
            txtFormPhone.setText(user.getPhoneNumber() != null ? user.getPhoneNumber() : "");
            txtFormPassword.setText(""); 
            cmbFormRole.setSelectedItem(user.getRole());
            cardLayout.show(mainContentPanel, "USER_FORM"); 
        } else {
            JOptionPane.showMessageDialog(this, "Failed to fetch user data.");
        }
    }

    private void executeUserSave() {
        String name = txtFormName.getText().trim(); String email = txtFormEmail.getText().trim();
        String phone = txtFormPhone.getText().trim(); String pass = new String(txtFormPassword.getPassword());
        String role = cmbFormRole.getSelectedItem().toString();

        
        if (ValidationUtil.isNullOrEmpty(name) || ValidationUtil.isNullOrEmpty(email) || ValidationUtil.isNullOrEmpty(phone)) {
            JOptionPane.showMessageDialog(this, "Please fill out Name, Email, and Phone fields."); return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address."); return;
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number (10-15 digits)."); return;
        }

        User targetUser = new User();
        targetUser.setName(name); targetUser.setEmail(email); targetUser.setPhoneNumber(phone);
        targetUser.setPassword(pass); targetUser.setRole(role);

        if (currentEditingUserId != -1) {
            
            targetUser.setId(currentEditingUserId);
            if (ValidationUtil.isNullOrEmpty(pass)) {
                User existing = userController.findUserById(currentEditingUserId);
                if (existing != null) targetUser.setPassword(existing.getPassword());
            }
            try {
                boolean success = userController.updateUser(targetUser);
                if (success) {
                    JOptionPane.showMessageDialog(this, "User updated successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the user update!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ex) {
                String msg = ex.getMessage() != null && ex.getMessage().contains("DUPLICATE_PHONE")
                    ? "That phone number is already registered to another user. Please use a different one."
                    : "Error updating user: " + ex.getMessage();
                JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            if (!ValidationUtil.isValidPassword(pass)) {
                JOptionPane.showMessageDialog(this, "Password must be at least 4 characters for new users."); return;
            }
            try {
                boolean success = userController.addUser(targetUser);
                if (success) {
                    JOptionPane.showMessageDialog(this, "New user registered successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the registration! Check if the email already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (Exception ex) {
                String msg = ex.getMessage() != null && ex.getMessage().contains("DUPLICATE_PHONE")
                    ? "That phone number is already registered to another user. Please use a different one."
                    : "Error registering user: " + ex.getMessage();
                JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        cardLayout.show(mainContentPanel, "USERS_LIST");
        loadDatabaseUsers();
    }

    private void executeUserDeletion() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow < 0) { JOptionPane.showMessageDialog(this, "Please select a row from the table first."); return; }

        int targetId = Integer.parseInt(userTableModel.getValueAt(selectedRow, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = userController.deleteUser(targetId);
            if (success) {
                JOptionPane.showMessageDialog(this, "User deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the user deletion!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            loadDatabaseUsers();
        }
    }

    private void loadDatabaseUsers() {
        try {
            rawUserCache = userController.findAllUsers();
            if (rawUserCache == null) rawUserCache = new ArrayList<>();
            applyRoleFilterSorting();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Database Connection Failed: Run Server First!"); }
    }

    private void applyRoleFilterSorting() {
        if (userTableModel == null) return;
        userTableModel.setRowCount(0); 
        String selectedFilterRule = cmbFilterRole.getSelectedItem().toString();

        for (User u : rawUserCache) {
            if (selectedFilterRule.equals("All Users") || u.getRole().equalsIgnoreCase(selectedFilterRule)) {
                userTableModel.addRow(new Object[]{u.getId(), u.getName(), u.getEmail(), 
                    u.getPhoneNumber() != null ? u.getPhoneNumber() : "", u.getRole()});
            }
        }
    }

    private void populateStudentCourseList() {
        if (studentCourseListModel == null) return;
        studentCourseListModel.clear();
        courseCache.clear();
        try {
            List<Course> allCourses = courseController.findAll();
            if (allCourses != null) {
                courseCache.addAll(allCourses);
                for (Course c : allCourses) {
                    studentCourseListModel.addElement(c.getCourseCode() + " - " + c.getCourseName());
                }
            }
        } catch (Exception ex) { System.err.println("Could not load courses for list: " + ex.getMessage()); }
    }

    private void populateStudentParentList() {
        if (cmbStudentParent == null) return;
        cmbStudentParent.removeAllItems();
        cmbStudentParent.addItem("No Parent Assigned");
        parentCache.clear();
        try {
            List<Parent> parents = parentController.findAll();
            if (parents != null) {
                parentCache.addAll(parents);
                for (Parent p : parents) {
                    cmbStudentParent.addItem(p.getFirstName() + " " + p.getLastName() + " (" + p.getEmail() + ")");
                }
            }
        } catch (Exception ex) { System.err.println("Could not load parents for list: " + ex.getMessage()); }
    }

    private void loadDatabaseStudents() {
        if (studentTableModel == null) return;
        studentTableModel.setRowCount(0); 
        try {
            List<Student> studentList = studentController.findAll();
            if (studentList != null) {
                for (Student s : studentList) {
                    
                    String coursesStr;
                    if (s.getCourses() == null || s.getCourses().isEmpty()) {
                        coursesStr = "Not Enrolled";
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < s.getCourses().size(); i++) {
                            Course c = s.getCourses().get(i);
                            if (i > 0) sb.append(", ");
                            sb.append(c.getCourseCode()).append(" - ").append(c.getCourseName());
                        }
                        coursesStr = sb.toString();
                    }
                    String parentName = s.getParent() != null ? (s.getParent().getFirstName() + " " + s.getParent().getLastName()) : "None";
                    studentTableModel.addRow(new Object[]{s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(), s.getPhoneNumber(), parentName, coursesStr});
                }
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Failed to load students: " + ex.getMessage()); }
    }

    private void executeStudentSearch(String searchId) {
        if (searchId.trim().isEmpty()) {
            loadDatabaseStudents();
            return;
        }
        if (!ValidationUtil.isNumeric(searchId)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = Integer.parseInt(searchId.trim());
            Student s = studentController.findById(id);

            studentTableModel.setRowCount(0); 
            if (s != null) {
                String coursesStr;
                if (s.getCourses() == null || s.getCourses().isEmpty()) {
                    coursesStr = "Not Enrolled";
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < s.getCourses().size(); i++) {
                        Course c = s.getCourses().get(i);
                        if (i > 0) sb.append(", ");
                        sb.append(c.getCourseCode()).append(" - ").append(c.getCourseName());
                    }
                    coursesStr = sb.toString();
                }
                String parentName = s.getParent() != null ? (s.getParent().getFirstName() + " " + s.getParent().getLastName()) : "None";
                studentTableModel.addRow(new Object[]{s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(), s.getPhoneNumber(), parentName, coursesStr});
            } else {
                JOptionPane.showMessageDialog(this, "No student found with ID: " + id, "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Search Failure: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void executeStudentRegistration() {
        String fName = txtStudentFirstName.getText().trim(); String lName = txtStudentLastName.getText().trim();
        String email = txtStudentEmail.getText().trim(); String phone = txtStudentPhone.getText().trim();

        
        if (ValidationUtil.isNullOrEmpty(fName) || ValidationUtil.isNullOrEmpty(lName) || ValidationUtil.isNullOrEmpty(email) || ValidationUtil.isNullOrEmpty(phone)) {
            JOptionPane.showMessageDialog(this, "Please fill out all student fields."); return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address."); return;
        }

        Student targetStudent = new Student();
        targetStudent.setFirstName(fName); targetStudent.setLastName(lName);
        targetStudent.setEmail(email); targetStudent.setPhoneNumber(phone);

        
        int parentIdx = cmbStudentParent.getSelectedIndex();
        if (parentIdx > 0) {
            Parent p = parentCache.get(parentIdx - 1);
            if (!ValidationUtil.isValidStudentParentRelation(email, p.getEmail())) {
                JOptionPane.showMessageDialog(this, "Business Validation Error: A student cannot be assigned to themselves as their own parent.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            targetStudent.setParent(p);
        } else {
            targetStudent.setParent(null);
        }

        
        List<String> selectedCourseNames = lstEnrolledCourses.getSelectedValuesList();
        List<Course> selectedCourses = new ArrayList<>();
        for (String displayStr : selectedCourseNames) {
            String code = displayStr.split(" - ")[0].trim();
            for (Course c : courseCache) {
                if (c.getCourseCode().equals(code)) {
                    selectedCourses.add(c);
                    break;
                }
            }
        }
        targetStudent.setCourses(selectedCourses);
        
        int selectedRow = studentsTable.getSelectedRow();

        if (selectedRow >= 0) {
            int targetId = Integer.parseInt(studentTableModel.getValueAt(selectedRow, 0).toString());
            targetStudent.setId(targetId);
            boolean success = studentController.update(targetStudent);
            if (success) {
                JOptionPane.showMessageDialog(this, "Student profile updated!");
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the student update!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            boolean success = studentController.add(targetStudent);
            if (success) {
                JOptionPane.showMessageDialog(this, "Student enrolled successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the enrollment!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        txtStudentFirstName.setText(""); txtStudentLastName.setText(""); txtStudentEmail.setText(""); txtStudentPhone.setText("");
        cmbStudentParent.setSelectedIndex(0);
        lstEnrolledCourses.clearSelection();
        studentsTable.clearSelection();
        loadDatabaseStudents();
    }

    private void executeStudentDeletion() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow < 0) { JOptionPane.showMessageDialog(this, "Please select a student from the table first."); return; }

        int targetId = Integer.parseInt(studentTableModel.getValueAt(selectedRow, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this student?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = studentController.delete(targetId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully.");
                txtStudentFirstName.setText(""); txtStudentLastName.setText(""); txtStudentEmail.setText(""); txtStudentPhone.setText("");
                studentsTable.clearSelection();
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the student deletion!", "Error", JOptionPane.ERROR_MESSAGE);
            }
            loadDatabaseStudents();
        }
    }
    
    private void populateTeacherList() {
        if (teacherListModel == null) return;
        teacherListModel.clear();
        teacherCache.clear();
        try {
            List<User> allUsers = userController.findAllUsers();
            if (allUsers != null) {
                for (User u : allUsers) {
                    if ("Teacher".equalsIgnoreCase(u.getRole())) {
                        teacherCache.add(u);
                        teacherListModel.addElement(u.getName());
                    }
                }
            }
        } catch (Exception ex) { System.err.println("Could not load teachers for list: " + ex.getMessage()); }
    }

    private void loadDatabaseCourses() {
        if (courseTableModel == null) return;
        courseTableModel.setRowCount(0); 
        try {
            List<Course> courseList = courseController.findAll();
            if (courseList != null) {
                for (Course c : courseList) {
                    
                    String teachersStr;
                    if (c.getTeachers() == null || c.getTeachers().isEmpty()) {
                        teachersStr = "No Teachers Assigned";
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < c.getTeachers().size(); i++) {
                            if (i > 0) sb.append(", ");
                            sb.append(c.getTeachers().get(i).getName());
                        }
                        teachersStr = sb.toString();
                    }
                    courseTableModel.addRow(new Object[]{c.getId(), c.getCourseCode(), c.getCourseName(), teachersStr});
                }
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Failed to load courses: " + ex.getMessage()); }
    }

    private void executeCourseSave() {
        String code = txtCourseCode.getText().trim();
        String name = txtCourseName.getText().trim();

        
        if (ValidationUtil.isNullOrEmpty(code) || ValidationUtil.isNullOrEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Please fill out the course code and name."); return;
        }
        if (!ValidationUtil.isValidCourseCode(code)) {
            JOptionPane.showMessageDialog(this, "Business Validation Error: Course Code must be in the format of 3 uppercase letters followed by 3 digits (e.g., MAT101).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        
        List<String> selectedTeacherNames = lstAssignedTeachers.getSelectedValuesList();
        List<User> selectedTeachers = new ArrayList<>();
        for (String tName : selectedTeacherNames) {
            for (User u : teacherCache) {
                if (u.getName().equals(tName)) {
                    selectedTeachers.add(u);
                    break;
                }
            }
        }

        Course targetCourse = new Course();
        targetCourse.setCourseCode(code); targetCourse.setCourseName(name);
        targetCourse.setTeachers(selectedTeachers);
        
        int selectedRow = coursesTable.getSelectedRow();

        if (selectedRow >= 0) {
            int targetId = Integer.parseInt(courseTableModel.getValueAt(selectedRow, 0).toString());
            targetCourse.setId(targetId);
            boolean success = courseController.update(targetCourse);
            if (success) {
                JOptionPane.showMessageDialog(this, "Course updated!");
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the course update!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            boolean success = courseController.add(targetCourse);
            if (success) {
                JOptionPane.showMessageDialog(this, "Course created successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: The Server rejected the save! Check if the Course Code already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        txtCourseCode.setText(""); txtCourseName.setText(""); lstAssignedTeachers.clearSelection();
        coursesTable.clearSelection();
        loadDatabaseCourses();
    }

    private void executeCourseDeletion() {
        int selectedRow = coursesTable.getSelectedRow();
        if (selectedRow < 0) { JOptionPane.showMessageDialog(this, "Please select a course from the table first."); return; }

        int targetId = Integer.parseInt(courseTableModel.getValueAt(selectedRow, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this course?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            courseController.delete(targetId);
            txtCourseCode.setText(""); txtCourseName.setText(""); lstAssignedTeachers.clearSelection();
            coursesTable.clearSelection();
            loadDatabaseCourses();
        }
    }

    private JPanel createHeaderBar(String title) {
        return UIThemeManager.buildHeaderBar(title);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ex) {}
        SwingUtilities.invokeLater(() -> new AdminDashboard1().setVisible(true));
    }
}