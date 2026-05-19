package com.billing.ui;

import com.billing.util.UIUtils;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dashboard - Main navigation hub with CardLayout panel switching.
 */
public class Dashboard extends JFrame {

    private final String adminName;
    private final String role;
    private JPanel mainPanel;
    private JToggleButton themeToggle;
    private boolean isDarkMode = false;
    private CreateBillPanel createBillPanel;
    private ViewBillsPanel viewBillsPanel;
    private AnalyticsPanel analyticsPanel;

    public Dashboard(String adminName, String role) {
        this.adminName = adminName;
        this.role = role;
        setTitle("BillPro  ·  " + adminName + "  [" + role + "]");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        mainPanel = new JPanel(new CardLayout());
        createBillPanel = new CreateBillPanel();
        viewBillsPanel  = new ViewBillsPanel();
        analyticsPanel  = new AnalyticsPanel();
        mainPanel.add(createBillPanel,  "CREATE_BILL");
        mainPanel.add(viewBillsPanel,   "VIEW_BILLS");
        mainPanel.add(analyticsPanel,   "ANALYTICS");
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(22, 33, 48));
        sidebar.setPreferredSize(new Dimension(215, 0));

        JLabel lblLogo = new JLabel("  \uD83E\uDDFE BillPro");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(new Color(41, 182, 246));
        lblLogo.setBorder(new EmptyBorder(20, 0, 6, 0));
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblLogo);

        JLabel lblAdmin = new JLabel("  \uD83D\uDC64 " + adminName + " (" + role + ")");
        lblAdmin.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAdmin.setForeground(new Color(130, 150, 170));
        lblAdmin.setBorder(new EmptyBorder(0, 0, 10, 0));
        lblAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblAdmin);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(215, 1));
        sep.setForeground(new Color(50, 65, 85));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(14));

        sidebar.add(navBtn("+ Create Bill",   "CREATE_BILL"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navBtn("= View Bills",    "VIEW_BILLS"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(navBtn("# Analytics",     "ANALYTICS"));

        sidebar.add(Box.createVerticalGlue());

        themeToggle = new JToggleButton("Dark Mode");
        styleSideBtn(themeToggle);
        themeToggle.addActionListener(e -> toggleTheme());
        sidebar.add(themeToggle);
        sidebar.add(Box.createVerticalStrut(6));

        JButton btnLogout = new JButton("Logout");
        styleSideBtn(btnLogout);
        btnLogout.setForeground(new Color(255, 90, 90));
        btnLogout.addActionListener(e -> logout());
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(16));

        return sidebar;
    }

    private JButton navBtn(String label, String panel) {
        JButton btn = new JButton(label);
        styleSideBtn(btn);
        btn.addActionListener(e -> showPanel(panel));
        return btn;
    }

    private void styleSideBtn(AbstractButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setBackground(new Color(30, 45, 65));
        btn.setForeground(new Color(200, 215, 230));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(215, 42));
        btn.setPreferredSize(new Dimension(215, 42));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void showPanel(String name) {
        ((CardLayout) mainPanel.getLayout()).show(mainPanel, name);
        if ("VIEW_BILLS".equals(name)) viewBillsPanel.loadData("");
        if ("ANALYTICS".equals(name))  analyticsPanel.refreshData();
    }

    private void toggleTheme() {
        isDarkMode = themeToggle.isSelected();
        try {
            UIManager.setLookAndFeel(isDarkMode ? new FlatDarkLaf() : new FlatLightLaf());
            themeToggle.setText(isDarkMode ? "Light Mode" : "Dark Mode");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (UnsupportedLookAndFeelException ex) { ex.printStackTrace(); }
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            new LoginPage().setVisible(true);
            dispose();
        }
    }
}
