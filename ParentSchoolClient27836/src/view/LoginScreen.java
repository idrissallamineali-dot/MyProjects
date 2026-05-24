package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import model.User;
import controller.UserController;
import Util.ValidationUtil;
import Util.UIThemeManager;

public class LoginScreen extends JFrame {

    private JTextField     txtEmail;
    private JPasswordField txtPassword;
    private UserController userController;

    public LoginScreen() {
        userController = new UserController();

        setTitle("Aspiration Academy | Secure Login");
        setSize(900, 560);
        setMinimumSize(new Dimension(750, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        
        JPanel leftPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gp = new GradientPaint(
                    0, 0,            new Color(10, 49, 97),
                    0, getHeight(),  new Color(3, 22, 52));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                
                g2.setColor(new Color(255, 255, 255, 12));
                g2.setStroke(new BasicStroke(40));
                for (int x = -getHeight(); x < getWidth() + getHeight(); x += 60) {
                    g2.drawLine(x, 0, x + getHeight(), getHeight());
                }
            }
        };
        leftPanel.setPreferredSize(new Dimension(360, getHeight()));

        
        JPanel brandingContent = new JPanel();
        brandingContent.setLayout(new BoxLayout(brandingContent, BoxLayout.Y_AXIS));
        brandingContent.setOpaque(false);
        brandingContent.setBorder(new EmptyBorder(0, 40, 0, 40));

        
        JPanel goldBar = new JPanel();
        goldBar.setBackground(UIThemeManager.COLOR_GOLD);
        goldBar.setMaximumSize(new Dimension(60, 4));
        goldBar.setPreferredSize(new Dimension(60, 4));
        goldBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAcademy = new JLabel("ASPIRATION");
        lblAcademy.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblAcademy.setForeground(Color.WHITE);
        lblAcademy.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAcademy2 = new JLabel("ACADEMY");
        lblAcademy2.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblAcademy2.setForeground(UIThemeManager.COLOR_GOLD);
        lblAcademy2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTagline = new JLabel("<html><div style='width:240px;'>Parent-School<br>Communication &amp;<br>Monitoring System</div></html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTagline.setForeground(new Color(180, 200, 230));
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTagline.setBorder(new EmptyBorder(12, 0, 0, 0));

        
      

        brandingContent.add(goldBar);
        brandingContent.add(Box.createVerticalStrut(14));
        brandingContent.add(lblAcademy);
        brandingContent.add(lblAcademy2);
        brandingContent.add(lblTagline);
        brandingContent.add(Box.createVerticalStrut(32));
       
        leftPanel.add(brandingContent);

        
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(247, 249, 252));
        rightPanel.setBorder(new MatteBorder(0, 1, 0, 0, new Color(220, 225, 232)));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 232), 1, true),
            new EmptyBorder(36, 40, 36, 40)
        ));
        formCard.setPreferredSize(new Dimension(380, 420));

        GridBagConstraints fc = new GridBagConstraints();
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.insets = new Insets(0, 0, 0, 0);
        fc.weightx = 1.0;

        
        JLabel lblTitle = new JLabel("Sign In");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(25, 35, 55));
        fc.gridx = 0; fc.gridy = 0;
        fc.insets = new Insets(0, 0, 4, 0);
        formCard.add(lblTitle, fc);

        
        JLabel lblSub = new JLabel("Enter your credentials to continue");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(130, 140, 155));
        fc.gridy = 1;
        fc.insets = new Insets(0, 0, 28, 0);
        formCard.add(lblSub, fc);

        
        JLabel lblEmailLbl = new JLabel("Email Address");
        lblEmailLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblEmailLbl.setForeground(new Color(55, 65, 80));
        fc.gridy = 2;
        fc.insets = new Insets(0, 0, 5, 0);
        formCard.add(lblEmailLbl, fc);

        
        txtEmail = new JTextField();
        txtEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtEmail.setPreferredSize(new Dimension(300, 42));
        txtEmail.putClientProperty("JComponent.roundRect", true);
        fc.gridy = 3;
        fc.insets = new Insets(0, 0, 18, 0);
        formCard.add(txtEmail, fc);

        
        JLabel lblPassLbl = new JLabel("Password");
        lblPassLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPassLbl.setForeground(new Color(55, 65, 80));
        fc.gridy = 4;
        fc.insets = new Insets(0, 0, 5, 0);
        formCard.add(lblPassLbl, fc);

        
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setPreferredSize(new Dimension(300, 42));
        txtPassword.putClientProperty("JComponent.roundRect", true);
        txtPassword.addActionListener(this::executeLogin);
        fc.gridy = 5;
        fc.insets = new Insets(0, 0, 26, 0);
        formCard.add(txtPassword, fc);

        
        JButton btnLogin = new JButton("Sign In");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(UIThemeManager.COLOR_NAVY_BLUE);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(300, 44));
        btnLogin.putClientProperty("JButton.buttonType", "roundRect");
        btnLogin.putClientProperty("JButton.arc", 999);
        btnLogin.addActionListener(this::executeLogin);
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btnLogin.setBackground(new Color(5, 28, 60));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btnLogin.setBackground(UIThemeManager.COLOR_NAVY_BLUE);
            }
        });
        fc.gridy = 6;
        fc.insets = new Insets(0, 0, 0, 0);
        formCard.add(btnLogin, fc);

        rightPanel.add(formCard);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JLabel makeFeatureLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(160, 185, 220));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void executeLogin(ActionEvent e) {
        String email = txtEmail.getText().trim();
        String pass  = new String(txtPassword.getPassword());

        if (ValidationUtil.isNullOrEmpty(email) || ValidationUtil.isNullOrEmpty(pass)) {
            JOptionPane.showMessageDialog(this, "Please enter both Email and Password.", "Login Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User authenticatedUser = userController.login(email, pass);

            if (authenticatedUser != null) {
                String serverOtp = userController.generateOtp(authenticatedUser.getEmail());
                if (serverOtp == null) {
                    JOptionPane.showMessageDialog(this, "Failed to generate OTP. Check server connection.", "OTP Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String userInputOtp = JOptionPane.showInputDialog(
                    this,
                    "A 6-digit verification code has been sent to:\n" + authenticatedUser.getEmail()
                    + "\n\nPlease check your email and enter the code below:",
                    "Two-Factor Authentication",
                    JOptionPane.QUESTION_MESSAGE
                );

                if (userInputOtp == null) return;

                if (!ValidationUtil.isValidOtp(userInputOtp)) {
                    JOptionPane.showMessageDialog(this, "OTP must be a 6-digit number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (!userController.verifyOtp(authenticatedUser.getEmail(), userInputOtp)) {
                    JOptionPane.showMessageDialog(this, "Incorrect or expired OTP. Access Denied.", "Security Alert", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String role = authenticatedUser.getRole();
                if (role.equalsIgnoreCase("Admin")) {
                    new AdminDashboard1().setVisible(true);
                    this.dispose();
                } else if (role.equalsIgnoreCase("Teacher")) {
                    new TeacherDashboard(authenticatedUser).setVisible(true);
                    this.dispose();
                } else if (role.equalsIgnoreCase("Parent")) {
                    new ParentDashboard(authenticatedUser).setVisible(true);
                    this.dispose();
                }

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email or Password.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Network Connection Failed. Is the Server running?\n" + ex.getMessage(),
                "Server Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        UIThemeManager.setupInitialTheme();
        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            if (UIThemeManager.isFullscreen()) {
                UIThemeManager.applyFullscreenState(login, true);
            } else {
                login.setVisible(true);
            }
        });
    }
}