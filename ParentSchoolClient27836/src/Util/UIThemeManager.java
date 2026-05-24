package Util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.util.prefs.Preferences;

public class UIThemeManager {

    private static final String PREF_DARK_MODE = "isDarkMode";
    private static final String PREF_FULLSCREEN = "isFullscreen";
    private static Preferences prefs = Preferences.userNodeForPackage(UIThemeManager.class);

    
    public static final Color COLOR_NAVY_BLUE    = new Color(10,  49,  97);
    public static final Color COLOR_NAVY_DEEP    = new Color(3,   22,  52);
    public static final Color COLOR_GOLD         = new Color(255, 199, 44);
    public static final Color COLOR_CONTENT_BG   = new Color(247, 249, 252);
    public static final Color COLOR_BORDER       = new Color(220, 225, 232);
    public static final Color COLOR_TEXT_DARK    = new Color(37,  47,  65);
    public static final Color COLOR_TEXT_MUTED   = new Color(130, 140, 155);
    public static final Color COLOR_SIDEBAR_HOVER= new Color(255, 255, 255, 22);
    public static final Color COLOR_NAV_TEXT     = new Color(200, 215, 235);

    
    public static void setupInitialTheme() { applyTheme(prefs.getBoolean(PREF_DARK_MODE, false)); }
    public static boolean isDarkMode()     { return prefs.getBoolean(PREF_DARK_MODE, false); }

    public static void toggleTheme(JFrame f) {
        boolean d = !isDarkMode();
        prefs.putBoolean(PREF_DARK_MODE, d);
        applyTheme(d);
        if (f != null) SwingUtilities.updateComponentTreeUI(f);
    }

    private static void applyTheme(boolean dark) {
        try { UIManager.setLookAndFeel(dark ? new FlatDarkLaf() : new FlatLightLaf()); }
        catch (Exception e) { System.err.println("LaF error: " + e.getMessage()); }
    }

    
    public static boolean isFullscreen() { return prefs.getBoolean(PREF_FULLSCREEN, false); }

    public static void toggleFullscreen(JFrame frame) {
        boolean fs = !isFullscreen();
        prefs.putBoolean(PREF_FULLSCREEN, fs);
        applyFullscreenState(frame, fs);
    }

    public static void applyFullscreenState(JFrame frame, boolean fullscreen) {
        frame.dispose();
        frame.setUndecorated(fullscreen);
        if (fullscreen) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().setFullScreenWindow(frame);
        } else {
            GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().setFullScreenWindow(null);
            frame.setExtendedState(JFrame.NORMAL);
            frame.setSize(1200, 750);
            frame.setLocationRelativeTo(null);
        }
        frame.setVisible(true);
    }

    
    
    public static JPanel buildNavSidebar(String roleBadge, String userName,
                                          JButton[] navButtons, JButton logoutBtn,
                                          JFrame frame) {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, COLOR_NAVY_BLUE, 0, getHeight(), COLOR_NAVY_DEEP));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 10));
                g2.setStroke(new BasicStroke(35));
                for (int x = -getHeight(); x < getWidth() + getHeight(); x += 50)
                    g2.drawLine(x, 0, x + getHeight(), getHeight());
            }
        };
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));

        
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(28, 22, 20, 22));

        JPanel goldBar = new JPanel();
        goldBar.setBackground(COLOR_GOLD);
        goldBar.setMaximumSize(new Dimension(48, 3));
        goldBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l1 = label("ASPIRATION", 17, Font.BOLD, Color.WHITE);
        JLabel l2 = label("ACADEMY",    17, Font.BOLD, COLOR_GOLD);
        l2.setBorder(new EmptyBorder(0, 0, 14, 0));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 40));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lRole = label(roleBadge.toUpperCase() + " PORTAL", 9, Font.BOLD, COLOR_GOLD);
        lRole.setBorder(new EmptyBorder(12, 0, 2, 0));
        JLabel lUser = label(userName, 14, Font.BOLD, Color.WHITE);

        top.add(goldBar);
        top.add(Box.createVerticalStrut(8));
        top.add(l1); top.add(l2);
        top.add(sep);
        top.add(lRole); top.add(lUser);

        
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(new EmptyBorder(16, 0, 16, 0));
        for (JButton b : navButtons) { nav.add(b); nav.add(Box.createVerticalStrut(3)); }

        
        JPanel bot = new JPanel();
        bot.setLayout(new BoxLayout(bot, BoxLayout.Y_AXIS));
        bot.setOpaque(false);
        bot.setBorder(new EmptyBorder(0, 16, 20, 16));

        
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutBtn.setBackground(new Color(180, 30, 30));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.putClientProperty("JButton.buttonType", "roundRect");
        logoutBtn.putClientProperty("JButton.arc", 999);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        bot.add(logoutBtn);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(nav, BorderLayout.CENTER);
        sidebar.add(bot, BorderLayout.SOUTH);
        return sidebar;
    }

    
    public static JButton createNavButton(String label) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(COLOR_SIDEBAR_HOVER);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    
                    g2.setColor(COLOR_GOLD);
                    g2.fillRoundRect(0, 4, 4, getHeight() - 8, 4, 4);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(COLOR_NAV_TEXT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(220, 42));
        btn.setBorder(new EmptyBorder(0, 18, 0, 12));
        return btn;
    }

    
    public static JPanel buildHeaderBar(String title) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, COLOR_BORDER),
            new EmptyBorder(15, 0, 15, 24)
        ));
        JPanel accent = new JPanel();
        accent.setBackground(COLOR_GOLD);
        accent.setPreferredSize(new Dimension(4, 0));
        header.add(accent, BorderLayout.WEST);
        JLabel lbl = new JLabel("  " + title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(COLOR_TEXT_DARK);
        header.add(lbl, BorderLayout.CENTER);
        return header;
    }

    
    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(COLOR_BORDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(10, 49, 97, 30));
        table.setSelectionForeground(COLOR_TEXT_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hdr.setBackground(COLOR_NAVY_BLUE);
        hdr.setForeground(Color.WHITE);
        hdr.setPreferredSize(new Dimension(0, 38));
        hdr.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : COLOR_CONTENT_BG);
                    setForeground(COLOR_TEXT_DARK);
                }
                return this;
            }
        });
    }

    
    private static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    private static JButton iconBtn(String icon) {
        JButton b = new JButton(icon);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setFocusPainted(false); b.setOpaque(false);
        b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setForeground(COLOR_NAV_TEXT);
        return b;
    }

    
    public static void applyCardStyle(JPanel panel) {
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)));
    }
    public static void applyPrimaryButtonStyle(JButton btn) {
        btn.setBackground(COLOR_NAVY_BLUE); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.putClientProperty("JButton.arc", 999);
    }
    public static void applyDangerButtonStyle(JButton btn) {
        btn.setBackground(new Color(200, 35, 51)); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.putClientProperty("JButton.arc", 999);
    }
    public static void applySecondaryButtonStyle(JButton btn) {
        btn.setBackground(new Color(100, 110, 125)); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.putClientProperty("JButton.arc", 999);
    }

    
    public static void styleActionButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.putClientProperty("JButton.arc", 999);
    }
    public static void applyTextFieldStyle(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.putClientProperty("JComponent.roundRect", true);
        field.putClientProperty("JTextField.padding", new Insets(5, 10, 5, 10));
    }
}
