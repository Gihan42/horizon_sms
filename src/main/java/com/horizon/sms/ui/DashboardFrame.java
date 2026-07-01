package com.horizon.sms.ui;

import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.dao.StudentDAO;
import com.horizon.sms.dao.UserDAO;
import com.horizon.sms.dao.ModuleDAO;
import com.horizon.sms.dao.MarksDAO;
import com.horizon.sms.dao.DegreeProgramDAO;
import com.horizon.sms.model.Student;
import com.horizon.sms.model.User;
import com.horizon.sms.model.Module;
import com.horizon.sms.model.Mark;
import com.horizon.sms.model.DegreeProgram;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final User currentUser;
    private final StudentDAO studentDAO = new StudentDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ModuleDAO moduleDAO = new ModuleDAO();
    private final MarksDAO marksDAO = new MarksDAO();
    private final DegreeProgramDAO degreeDAO = new DegreeProgramDAO();

    // Layout
    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    // Sub-screens/Cards
    private JPanel overviewPanel;
    private JPanel studentManagementPanel;
    private JPanel viewStudentsPanel;
    private JPanel userManagementPanel;
    private JPanel moduleManagementPanel;
    private JPanel marksManagementPanel;
    private JPanel degreeManagementPanel;
    private JPanel performanceAnalysisPanel;

    // Overview Stats
    private JLabel lblCountStudents;
    private JLabel lblCountDegrees;
    private JLabel lblCountModules;
    private JLabel lblAvgMarks;
    private GradeChartPanel gradeChart;

    // Student Form Inputs
    private JTextField txtStuId;
    private JTextField txtStuName;
    private JTextField txtStuNic;
    private JComboBox<String> cmbStuFaculty;
    private JComboBox<String> cmbStuCourse;
    private JComboBox<String> cmbStuYear;
    private JTextField txtStuContact;
    private JTextField txtStuAdmissionDate;
    private JTable tblStuManagement;
    private DefaultTableModel modelStuManagement;
    private JButton btnStuAdd, btnStuUpdate, btnStuDelete, btnStuClear;

    // View Students Components (with performance filtering & search)
    private JTable tblStuViewOnly;
    private DefaultTableModel modelStuViewOnly;
    private JComboBox<String> cmbPerformanceFilter;
    private JTextField txtStuSearch;

    // User Form Inputs
    private JTextField txtUsrUsername;
    private JPasswordField txtUsrPassword;
    private JComboBox<String> cmbUsrRole;
    private JTable tblUsrManagement;
    private DefaultTableModel modelUsrManagement;
    private JButton btnUsrAdd, btnUsrUpdate, btnUsrDelete, btnUsrClear;
    private int selectedUserId = -1;

    // Module Form Inputs
    private JTextField txtModCode;
    private JTextField txtModName;
    private JComboBox<String> cmbModDegree;
    private JSpinner spinModCredits;
    private JTable tblModManagement;
    private DefaultTableModel modelModManagement;
    private JButton btnModAdd, btnModUpdate, btnModDelete, btnModClear;

    // Marks Form Inputs
    private JComboBox<String> cmbMarksStudent;
    private JComboBox<String> cmbMarksModule;
    private JSpinner spinMarksObtained;
    private JSpinner spinMarksAttendance;
    private JTable tblMarksManagement;
    private DefaultTableModel modelMarksManagement;
    private JButton btnMarksSave, btnMarksDelete, btnMarksClear;
    private int selectedMarkId = -1;

    // Degree Form Inputs
    private JTextField txtDegCode;
    private JTextField txtDegName;
    private JSpinner spinDegDuration;
    private JComboBox<String> cmbDegFaculty;
    private JTable tblDegManagement;
    private DefaultTableModel modelDegManagement;
    private JButton btnDegAdd, btnDegUpdate, btnDegDelete, btnDegClear;

    // Performance Analysis Tab Components
    private JComboBox<String> cmbPerfStudent;
    private JComboBox<String> cmbPerfMode;
    private JPanel pnlPerfDisplay;
    private CardLayout perfCardLayout;
    private JTable tblPerfModules;
    private DefaultTableModel modelPerfModules;
    
    // Degree performance dashboard cards
    private JLabel lblPerfDegreeName;
    private JLabel lblPerfCreditsReg;
    private JLabel lblPerfCreditsEarned;
    private JLabel lblPerfAvgMark;
    private JLabel lblPerfAvgAttendance;
    private JLabel lblPerfStanding;

    // New Search / Filter Inputs
    private JTextField txtStuManageSearch;
    private JTextField txtMarksSearch;
    private JTextField txtMarksStudentFilter;
    private JTextField txtPerfStudentFilter;
    private List<Student> cachedStudentsList = new ArrayList<>();

    public DashboardFrame(User user) {
        this.currentUser = user;
        initComponents();
        loadAllData();
    }

    private void initComponents() {
        setTitle("Student Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create Navigation Sidebar
        createSidebarPanel();
        add(sidebarPanel, BorderLayout.WEST);

        // CardLayout Panel setup for main content
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(new Color(25, 25, 30));
        mainContentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Create cards
        createOverviewPanel();
        createStudentManagementPanel();
        createViewStudentsPanel();
        createUserManagementPanel();
        createModuleManagementPanel();
        createMarksManagementPanel();
        createDegreeManagementPanel();
        createPerformanceAnalysisPanel();

        mainContentPanel.add(overviewPanel, "Overview");
        mainContentPanel.add(studentManagementPanel, "ManageStudents");
        mainContentPanel.add(viewStudentsPanel, "ViewStudents");
        mainContentPanel.add(userManagementPanel, "ManageUsers");
        mainContentPanel.add(moduleManagementPanel, "ManageModules");
        mainContentPanel.add(marksManagementPanel, "ManageMarks");
        mainContentPanel.add(degreeManagementPanel, "ManageDegrees");
        mainContentPanel.add(performanceAnalysisPanel, "Performance");

        add(mainContentPanel, BorderLayout.CENTER);

        // Initial View
        cardLayout.show(mainContentPanel, "Overview");
    }

    private String getFormattedRole(String role) {
        if ("ADMIN".equalsIgnoreCase(role)) return "Admin";
        if ("FACULTY".equalsIgnoreCase(role)) return "Faculty";
        if ("STUDENT".equalsIgnoreCase(role)) return "Student";
        return role;
    }

    // Left Sidebar Navigation Panel
    private void createSidebarPanel() {
        sidebarPanel = new JPanel();
        sidebarPanel.setPreferredSize(new Dimension(250, getHeight()));
        sidebarPanel.setBackground(new Color(18, 18, 22));
        sidebarPanel.setLayout(new BorderLayout());
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(45, 45, 50)));

        // Brand panel
        JPanel brandPanel = new JPanel(new GridLayout(2, 1));
        brandPanel.setBackground(sidebarPanel.getBackground());
        brandPanel.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel lblBrand = new JLabel("HORIZON CAMPUS");
        lblBrand.setFont(new Font("Segoe UI Black", Font.BOLD, 18));
        lblBrand.setForeground(new Color(52, 152, 219));

        JLabel lblSub = new JLabel("Academic Portal (" + getFormattedRole(currentUser.getRole()) + ")");
        lblSub.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 11));
        lblSub.setForeground(Color.LIGHT_GRAY);

        brandPanel.add(lblBrand);
        brandPanel.add(lblSub);
        sidebarPanel.add(brandPanel, BorderLayout.NORTH);

        // Navigation button grid
        JPanel navGrid = new JPanel(new GridLayout(9, 1, 0, 8));
        navGrid.setOpaque(false);
        navGrid.setBorder(new EmptyBorder(10, 15, 10, 15));

        JButton btnOverview = new JButton("Dashboard Overview");
        JButton btnStudents = new JButton(currentUser.getRole().equalsIgnoreCase("STUDENT") ? "My Profile" : "Manage Students");
        JButton btnView = new JButton("View Students");
        JButton btnDegrees = new JButton("Manage Degrees");
        JButton btnModules = new JButton("Manage Modules");
        JButton btnMarks = new JButton("Manage Evaluations");
        JButton btnPerformance = new JButton("Academic Performance");
        JButton btnUsers = new JButton("Manage Users");

        JButton[] btns = {btnOverview, btnStudents, btnView, btnDegrees, btnModules, btnMarks, btnPerformance, btnUsers};
        for (JButton b : btns) {
            b.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
            b.setForeground(Color.LIGHT_GRAY);
            b.setBackground(new Color(30, 30, 36));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 45, 50), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
            ));
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.putClientProperty("JButton.buttonType", "roundRect");
            navGrid.add(b);
        }

        // Highlight Active Screen
        btnOverview.setForeground(Color.WHITE);
        btnOverview.setBackground(new Color(52, 152, 219));

        // Role Constraints: Hide modules based on permissions
        if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            btnDegrees.setVisible(false);
            btnModules.setVisible(false);
            btnUsers.setVisible(false);
            btnMarks.setVisible(false); // Hide grading panel completely for students
        } else if ("FACULTY".equalsIgnoreCase(currentUser.getRole())) {
            btnDegrees.setVisible(false);
            btnModules.setVisible(false);
            btnUsers.setVisible(false);
        }

        // Switch panel listeners
        btnOverview.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnOverview, new Color(52, 152, 219));
            cardLayout.show(mainContentPanel, "Overview");
            loadOverviewData();
        });
        btnStudents.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnStudents, new Color(30, 100, 180));
            cardLayout.show(mainContentPanel, "ManageStudents");
            loadStudentsData();
            if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
                loadStudentOwnProfile();
            }
        });
        btnView.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnView, new Color(45, 150, 90));
            cardLayout.show(mainContentPanel, "ViewStudents");
            loadStudentsData();
        });
        btnDegrees.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnDegrees, new Color(190, 80, 120));
            cardLayout.show(mainContentPanel, "ManageDegrees");
            loadDegreesData();
        });
        btnModules.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnModules, new Color(210, 140, 50));
            cardLayout.show(mainContentPanel, "ManageModules");
            loadModulesData();
        });
        btnMarks.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnMarks, new Color(65, 160, 160));
            cardLayout.show(mainContentPanel, "ManageMarks");
            loadMarksData();
        });
        btnPerformance.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnPerformance, new Color(30, 130, 130));
            cardLayout.show(mainContentPanel, "Performance");
            loadPerformanceData();
        });
        btnUsers.addActionListener(e -> {
            resetSidebarButtons(btns);
            highlightSidebarButton(btnUsers, new Color(130, 45, 175));
            cardLayout.show(mainContentPanel, "ManageUsers");
            loadUsersData();
        });

        sidebarPanel.add(navGrid, BorderLayout.CENTER);

        // Bottom profile/logout card
        JPanel logoutPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        logoutPanel.setOpaque(false);
        logoutPanel.setBorder(new EmptyBorder(15, 15, 20, 15));

        JLabel lblLoggedAs = new JLabel("User: " + currentUser.getUsername());
        lblLoggedAs.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        lblLoggedAs.setForeground(Color.GRAY);
        lblLoggedAs.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(180, 50, 50));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty("JButton.buttonType", "roundRect");
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        logoutPanel.add(lblLoggedAs);
        logoutPanel.add(btnLogout);
        sidebarPanel.add(logoutPanel, BorderLayout.SOUTH);
    }

    private void resetSidebarButtons(JButton[] btns) {
        for (JButton b : btns) {
            b.setForeground(Color.LIGHT_GRAY);
            b.setBackground(new Color(30, 30, 36));
        }
    }

    private void highlightSidebarButton(JButton btn, Color c) {
        btn.setForeground(Color.WHITE);
        btn.setBackground(c);
    }

    // 2. Dashboard Overview Card (Stats + Custom Chart)
    private void createOverviewPanel() {
        overviewPanel = new JPanel(new BorderLayout(15, 15));
        overviewPanel.setOpaque(false);

        // Top Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);
        JLabel lblTitle = new JLabel("Academic Performance Dashboard");
        lblTitle.setFont(new Font("Segoe UI Black", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.WEST);
        overviewPanel.add(pnlHeader, BorderLayout.NORTH);

        // Middle Stats Cards Row
        JPanel pnlStats = new JPanel(new GridLayout(1, 4, 15, 0));
        pnlStats.setOpaque(false);
        pnlStats.setPreferredSize(new Dimension(getWidth(), 95));

        JPanel cardStudents = createStatCard("Total Students", "0", new Color(41, 128, 185), new Color(52, 152, 219));
        JPanel cardDegrees = createStatCard("Degree Programs", "0", new Color(155, 89, 182), new Color(190, 80, 120));
        JPanel cardModules = createStatCard("Active Modules", "0", new Color(230, 126, 34), new Color(241, 196, 15));
        JPanel cardPassing = createStatCard("Average Score", "0.0%", new Color(26, 188, 156), new Color(46, 204, 113));

        lblCountStudents = (JLabel) cardStudents.getComponent(1);
        lblCountDegrees = (JLabel) cardDegrees.getComponent(1);
        lblCountModules = (JLabel) cardModules.getComponent(1);
        lblAvgMarks = (JLabel) cardPassing.getComponent(1);

        pnlStats.add(cardStudents);
        pnlStats.add(cardDegrees);
        pnlStats.add(cardModules);
        pnlStats.add(cardPassing);

        overviewPanel.add(pnlStats, BorderLayout.CENTER);

        // Bottom Chart Section
        gradeChart = new GradeChartPanel();
        gradeChart.setPreferredSize(new Dimension(getWidth(), 380));
        overviewPanel.add(gradeChart, BorderLayout.SOUTH);
    }

    private JPanel createStatCard(String title, String defaultValue, Color startColor, Color endColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
        };
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(15, 20, 15, 20));
        card.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(255, 255, 255, 200));

        JLabel lblVal = new JLabel(defaultValue);
        lblVal.setFont(new Font("Segoe UI Black", Font.BOLD, 28));
        lblVal.setForeground(Color.WHITE);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.SOUTH);
        return card;
    }

    // Grade bar chart custom component
    private class GradeChartPanel extends JPanel {
        private int[] counts = new int[6]; // A+, A, B, C, D, F
        private final String[] labels = {"A+", "A", "B", "C", "D", "F"};
        private final Color[] colors = {
            new Color(46, 204, 113),  // A+ (Green)
            new Color(39, 174, 96),   // A (Darker Green)
            new Color(52, 152, 219),  // B (Blue)
            new Color(241, 196, 15),  // C (Yellow)
            new Color(230, 126, 34),  // D (Orange)
            new Color(231, 76, 60)    // F (Red)
        };

        public void setCounts(int[] counts) {
            this.counts = counts;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padding = 45;
            int chartWidth = width - 2 * padding;
            int chartHeight = height - 2 * padding - 20;

            // Paint dark rounded card background
            g2.setColor(new Color(32, 32, 38));
            g2.fillRoundRect(5, 5, width - 10, height - 10, 16, 16);

            // Scale calculations
            int maxCount = 2;
            for (int count : counts) {
                if (count > maxCount) maxCount = count;
            }

            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(Color.WHITE);
            g2.drawString("Evaluations Grade Distribution (Marks Matrix)", padding, padding - 15);

            // Horizontal grid lines
            g2.setColor(new Color(55, 55, 65));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                int y = padding + chartHeight - (i * chartHeight / 4);
                g2.drawLine(padding, y, padding + chartWidth, y);
                g2.drawString(String.valueOf(i * maxCount / 4), padding - 24, y + 4);
            }

            // Draw bars
            int barGap = 35;
            int totalGapsWidth = barGap * (labels.length - 1);
            int barWidth = (chartWidth - totalGapsWidth) / labels.length;

            for (int i = 0; i < labels.length; i++) {
                int barHeight = counts[i] * chartHeight / maxCount;
                int x = padding + i * (barWidth + barGap);
                int y = padding + chartHeight - barHeight;

                // Gradient bar filling
                GradientPaint gp = new GradientPaint(
                    x, y, colors[i],
                    x, y + barHeight, colors[i].darker()
                );
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);

                // Count label on top of bar
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
                String countText = String.valueOf(counts[i]);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(countText, x + (barWidth - fm.stringWidth(countText)) / 2, y - 6);

                // Label below bar
                g2.setColor(Color.LIGHT_GRAY);
                g2.setFont(new Font("Segoe UI Black", Font.BOLD, 13));
                g2.drawString(labels[i], x + (barWidth - fm.stringWidth(labels[i])) / 2, padding + chartHeight + 20);
            }
        }
    }

    // 3. Student Management Screen (CRUD)
    private void createStudentManagementPanel() {
        studentManagementPanel = new JPanel(new BorderLayout(15, 15));
        studentManagementPanel.setOpaque(false);

        // Center split pane: Form inputs on left, table on right
        JPanel formContainer = new JPanel();
        formContainer.setLayout(null);
        formContainer.setPreferredSize(new Dimension(340, getHeight()));
        formContainer.setBackground(new Color(32, 32, 38));

        int lblX = 20, fieldX = 20, width = 300, height = 30;

        JLabel lblId = new JLabel("Student ID:");
        lblId.setBounds(lblX, 15, width, 20);
        txtStuId = new JTextField();
        txtStuId.setBounds(fieldX, 35, width, height);
        txtStuId.setEditable(false);
        txtStuId.setEnabled(false);
        formContainer.add(lblId); formContainer.add(txtStuId);

        JLabel lblName = new JLabel("Full Name:");
        lblName.setBounds(lblX, 70, width, 20);
        txtStuName = new JTextField();
        txtStuName.setBounds(fieldX, 90, width, height);
        formContainer.add(lblName); formContainer.add(txtStuName);

        JLabel lblNic = new JLabel("NIC Number:");
        lblNic.setBounds(lblX, 125, width, 20);
        txtStuNic = new JTextField();
        txtStuNic.setBounds(fieldX, 145, width, height);
        formContainer.add(lblNic); formContainer.add(txtStuNic);

        JLabel lblFaculty = new JLabel("Faculty:");
        lblFaculty.setBounds(lblX, 180, width, 20);
        String[] faculties = {"Faculty of Computing", "Faculty of Business", "Faculty of Engineering", "Faculty of Humanities"};
        cmbStuFaculty = new JComboBox<>(faculties);
        cmbStuFaculty.setBounds(fieldX, 200, width, height);
        formContainer.add(lblFaculty); formContainer.add(cmbStuFaculty);

        JLabel lblCourse = new JLabel("Course / Degree Program:");
        lblCourse.setBounds(lblX, 235, width, 20);
        cmbStuCourse = new JComboBox<>();
        cmbStuCourse.setBounds(fieldX, 255, width, height);
        formContainer.add(lblCourse); formContainer.add(cmbStuCourse);

        JLabel lblYear = new JLabel("Year:");
        lblYear.setBounds(lblX, 290, width, 20);
        String[] years = {"Year 1", "Year 2", "Year 3", "Year 4"};
        cmbStuYear = new JComboBox<>(years);
        cmbStuYear.setBounds(fieldX, 310, width, height);
        formContainer.add(lblYear); formContainer.add(cmbStuYear);

        JLabel lblContact = new JLabel("Contact:");
        lblContact.setBounds(lblX, 345, width, 20);
        txtStuContact = new JTextField();
        txtStuContact.setBounds(fieldX, 365, width, height);
        formContainer.add(lblContact); formContainer.add(txtStuContact);

        JLabel lblDate = new JLabel("Admission Date (YYYY-MM-DD):");
        lblDate.setBounds(lblX, 400, width, 20);
        txtStuAdmissionDate = new JTextField();
        txtStuAdmissionDate.setBounds(fieldX, 420, width, height);
        formContainer.add(lblDate); formContainer.add(txtStuAdmissionDate);

        // Buttons
        btnStuAdd = new JButton("Add Student");
        btnStuUpdate = new JButton("Update Record");
        btnStuDelete = new JButton("Delete Record");
        btnStuClear = new JButton("Clear");

        btnStuAdd.setBounds(20, 465, 140, 34);
        btnStuUpdate.setBounds(180, 465, 140, 34);
        btnStuDelete.setBounds(20, 510, 140, 34);
        btnStuClear.setBounds(180, 510, 140, 34);

        JButton[] actionButtons = {btnStuAdd, btnStuUpdate, btnStuDelete, btnStuClear};
        Color[] actionColors = {new Color(45, 150, 90), new Color(30, 100, 180), new Color(180, 50, 50), new Color(90, 90, 100)};
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setBackground(actionColors[i]);
            actionButtons[i].setForeground(Color.WHITE);
            actionButtons[i].setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
            actionButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            actionButtons[i].putClientProperty("JButton.buttonType", "roundRect");
            formContainer.add(actionButtons[i]);
        }

        // Role Constraints: Faculty cannot add/delete, Student restricted to own profile
        if ("FACULTY".equalsIgnoreCase(currentUser.getRole())) {
            btnStuAdd.setEnabled(false);
            btnStuDelete.setEnabled(false);
        } else if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            btnStuAdd.setEnabled(false);
            btnStuDelete.setEnabled(false);
            
            txtStuId.setEditable(false);
            txtStuNic.setEditable(false);
            cmbStuFaculty.setEnabled(false);
            cmbStuCourse.setEnabled(false);
            cmbStuYear.setEnabled(false);
            txtStuAdmissionDate.setEditable(false);
        }

        studentManagementPanel.add(formContainer, BorderLayout.WEST);

        // Table Panel (with Search Bar at NORTH)
        JPanel tableContainer = new JPanel(new BorderLayout(5, 5));
        tableContainer.setOpaque(false);

        JPanel searchHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        searchHeader.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Student (ID/Name/NIC/Batch):");
        lblSearch.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        lblSearch.setForeground(Color.LIGHT_GRAY);
        searchHeader.add(lblSearch);

        txtStuManageSearch = new JTextField();
        txtStuManageSearch.setPreferredSize(new Dimension(220, 30));
        txtStuManageSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadStudentsData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadStudentsData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadStudentsData(); }
        });
        searchHeader.add(txtStuManageSearch);
        tableContainer.add(searchHeader, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Full Name", "NIC", "Faculty", "Course", "Year", "Contact", "Admission Date"};
        modelStuManagement = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblStuManagement = new JTable(modelStuManagement);
        styleTable(tblStuManagement);

        JScrollPane scrollPane = new JScrollPane(tblStuManagement);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        studentManagementPanel.add(tableContainer, BorderLayout.CENTER);

        // Mouse click listener
        tblStuManagement.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) return;
                int row = tblStuManagement.getSelectedRow();
                if (row != -1) {
                    txtStuId.setText((String) tblStuManagement.getValueAt(row, 0));
                    txtStuId.setEditable(false);
                    txtStuName.setText((String) tblStuManagement.getValueAt(row, 1));
                    txtStuNic.setText((String) tblStuManagement.getValueAt(row, 2));
                    cmbStuFaculty.setSelectedItem((String) tblStuManagement.getValueAt(row, 3));
                    cmbStuCourse.setSelectedItem((String) tblStuManagement.getValueAt(row, 4));
                    cmbStuYear.setSelectedItem((String) tblStuManagement.getValueAt(row, 5));
                    txtStuContact.setText((String) tblStuManagement.getValueAt(row, 6));
                    txtStuAdmissionDate.setText((String) tblStuManagement.getValueAt(row, 7));
                }
            }
        });

        btnStuClear.addActionListener(e -> clearStudentFields());
        btnStuAdd.addActionListener(e -> handleAddStudent());
        btnStuUpdate.addActionListener(e -> handleUpdateStudent());
        btnStuDelete.addActionListener(e -> handleDeleteStudent());
    }

    private void loadStudentOwnProfile() {
        Student s = studentDAO.getStudentById(currentUser.getAssociatedId());
        if (s != null) {
            txtStuId.setText(s.getStudentId());
            txtStuId.setEditable(false);
            txtStuName.setText(s.getFullName());
            txtStuNic.setText(s.getNic());
            cmbStuFaculty.setSelectedItem(s.getFaculty());
            cmbStuCourse.setSelectedItem(s.getCourseProgram());
            cmbStuYear.setSelectedItem(s.getYearOfStudy());
            txtStuContact.setText(s.getContactInfo());
            txtStuAdmissionDate.setText(s.getDateOfAdmission().toString());
        }
    }

    private void clearStudentFields() {
        if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            loadStudentOwnProfile();
            return;
        }
        
        // Prefill next auto ID
        String nextId = studentDAO.getNextStudentId();
        txtStuId.setText(nextId);
        txtStuId.setEditable(false);
        
        txtStuName.setText("");
        txtStuNic.setText("");
        cmbStuFaculty.setSelectedIndex(0);
        if (cmbStuCourse.getItemCount() > 0) cmbStuCourse.setSelectedIndex(0);
        cmbStuYear.setSelectedIndex(0);
        txtStuContact.setText("");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        txtStuAdmissionDate.setText(sdf.format(new java.util.Date()));
    }

    private void handleAddStudent() {
        String id = txtStuId.getText().trim();
        String name = txtStuName.getText().trim();
        String nic = txtStuNic.getText().trim();
        String faculty = (String) cmbStuFaculty.getSelectedItem();
        String course = (String) cmbStuCourse.getSelectedItem();
        String year = (String) cmbStuYear.getSelectedItem();
        String contact = txtStuContact.getText().trim();
        String dateStr = txtStuAdmissionDate.getText().trim();

        if (id.isEmpty() || name.isEmpty() || nic.isEmpty() || course == null || contact.isEmpty() || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (studentDAO.getStudentById(id) != null) {
            JOptionPane.showMessageDialog(this, "Student ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Date admissionDate;
        try {
            admissionDate = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student s = new Student(id, name, nic, faculty, course, year, contact, admissionDate);
        if (studentDAO.addStudent(s)) {
            userDAO.createUser(id, "student123", "STUDENT", id);
            JOptionPane.showMessageDialog(this, "Student registered and login account created (password: student123).");
            clearStudentFields();
            loadStudentsData();
            loadMarksData(); // Refresh dropdowns
        } else {
            JOptionPane.showMessageDialog(this, "Failed to register student. NIC may already be registered.");
        }
    }

    private void handleUpdateStudent() {
        String id = txtStuId.getText().trim();
        String name = txtStuName.getText().trim();
        String nic = txtStuNic.getText().trim();
        String faculty = (String) cmbStuFaculty.getSelectedItem();
        String course = (String) cmbStuCourse.getSelectedItem();
        String year = (String) cmbStuYear.getSelectedItem();
        String contact = txtStuContact.getText().trim();
        String dateStr = txtStuAdmissionDate.getText().trim();

        if (id.isEmpty() || name.isEmpty() || nic.isEmpty() || course == null || contact.isEmpty() || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Date admissionDate;
        try {
            admissionDate = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student s = new Student(id, name, nic, faculty, course, year, contact, admissionDate);
        if (studentDAO.updateStudent(s)) {
            JOptionPane.showMessageDialog(this, "Profile updated successfully.");
            if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
                loadStudentOwnProfile();
            } else {
                clearStudentFields();
            }
            loadStudentsData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile. NIC may belong to another student.");
        }
    }

    private void handleDeleteStudent() {
        String id = txtStuId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a student to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete student " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (studentDAO.deleteStudent(id)) {
                JOptionPane.showMessageDialog(this, "Student record deleted.");
                clearStudentFields();
                loadStudentsData();
                loadMarksData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student.");
            }
        }
    }

    // 4. View Students Screen (With Performance Filter & NIC search)
    private void createViewStudentsPanel() {
        viewStudentsPanel = new JPanel(new BorderLayout(15, 15));
        viewStudentsPanel.setOpaque(false);

        // Top Filter Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel lblTitle = new JLabel("All Enrolled Student Directory");
        lblTitle.setFont(new Font("Segoe UI Semibold", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        topBar.add(lblTitle, BorderLayout.WEST);

        // Performance Filtering and Search Box
        JPanel filterContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        filterContainer.setOpaque(false);
        
        JLabel lblSearch = new JLabel("Search (ID/Name/NIC/Batch):");
        lblSearch.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        lblSearch.setForeground(Color.LIGHT_GRAY);
        filterContainer.add(lblSearch);

        txtStuSearch = new JTextField();
        txtStuSearch.setPreferredSize(new Dimension(160, 32));
        txtStuSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadStudentsData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadStudentsData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadStudentsData(); }
        });
        filterContainer.add(txtStuSearch);

        JLabel lblFilter = new JLabel("Performance Filter:");
        lblFilter.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        lblFilter.setForeground(Color.LIGHT_GRAY);
        filterContainer.add(lblFilter);

        String[] performanceFilters = {"All Students", "High Performers (>= 75%)", "Low Performers (< 40%)"};
        cmbPerformanceFilter = new JComboBox<>(performanceFilters);
        cmbPerformanceFilter.setPreferredSize(new Dimension(200, 32));
        cmbPerformanceFilter.addActionListener(e -> loadStudentsData());
        filterContainer.add(cmbPerformanceFilter);

        topBar.add(filterContainer, BorderLayout.EAST);
        viewStudentsPanel.add(topBar, BorderLayout.NORTH);

        // View Table
        String[] columns = {"Student ID", "Full Name", "NIC", "Faculty", "Course", "Year", "Contact", "Admission Date"};
        modelStuViewOnly = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblStuViewOnly = new JTable(modelStuViewOnly);
        styleTable(tblStuViewOnly);

        JScrollPane scrollPane = new JScrollPane(tblStuViewOnly);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        viewStudentsPanel.add(scrollPane, BorderLayout.CENTER);
    }

    // 5. User Management Screen (Admin Only)
    private void createUserManagementPanel() {
        userManagementPanel = new JPanel(new BorderLayout(15, 15));
        userManagementPanel.setOpaque(false);

        // Left split form panel
        JPanel formContainer = new JPanel();
        formContainer.setLayout(null);
        formContainer.setPreferredSize(new Dimension(340, getHeight()));
        formContainer.setBackground(new Color(32, 32, 38));

        int lblX = 20, fieldX = 20, width = 300, height = 35;

        JLabel lblUsr = new JLabel("Username:");
        lblUsr.setBounds(lblX, 20, width, 20);
        txtUsrUsername = new JTextField();
        txtUsrUsername.setBounds(fieldX, 40, width, height);
        formContainer.add(lblUsr); formContainer.add(txtUsrUsername);

        JLabel lblPw = new JLabel("Password (blank to keep existing):");
        lblPw.setBounds(lblX, 90, width, 20);
        txtUsrPassword = new JPasswordField();
        txtUsrPassword.setBounds(fieldX, 110, width, height);
        formContainer.add(lblPw); formContainer.add(txtUsrPassword);

        JLabel lblRole = new JLabel("Role:");
        lblRole.setBounds(lblX, 160, width, 20);
        String[] roles = {"ADMIN", "FACULTY", "STUDENT"};
        cmbUsrRole = new JComboBox<>(roles);
        cmbUsrRole.setBounds(fieldX, 180, width, height);
        formContainer.add(lblRole); formContainer.add(cmbUsrRole);

        // Buttons
        btnUsrAdd = new JButton("Add User");
        btnUsrUpdate = new JButton("Update User");
        btnUsrDelete = new JButton("Delete User");
        btnUsrClear = new JButton("Clear");

        btnUsrAdd.setBounds(20, 260, 140, 38);
        btnUsrUpdate.setBounds(180, 260, 140, 38);
        btnUsrDelete.setBounds(20, 315, 140, 38);
        btnUsrClear.setBounds(180, 315, 140, 38);

        JButton[] actionButtons = {btnUsrAdd, btnUsrUpdate, btnUsrDelete, btnUsrClear};
        Color[] actionColors = {new Color(130, 45, 175), new Color(30, 100, 180), new Color(180, 50, 50), new Color(90, 90, 100)};
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setBackground(actionColors[i]);
            actionButtons[i].setForeground(Color.WHITE);
            actionButtons[i].setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
            actionButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            actionButtons[i].putClientProperty("JButton.buttonType", "roundRect");
            formContainer.add(actionButtons[i]);
        }

        userManagementPanel.add(formContainer, BorderLayout.WEST);

        // Table
        String[] columns = {"User ID", "Username", "Role", "Linked Student ID"};
        modelUsrManagement = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblUsrManagement = new JTable(modelUsrManagement);
        styleTable(tblUsrManagement);

        JScrollPane scrollPane = new JScrollPane(tblUsrManagement);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        userManagementPanel.add(scrollPane, BorderLayout.CENTER);

        tblUsrManagement.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblUsrManagement.getSelectedRow();
                if (row != -1) {
                    selectedUserId = (int) tblUsrManagement.getValueAt(row, 0);
                    txtUsrUsername.setText((String) tblUsrManagement.getValueAt(row, 1));
                    cmbUsrRole.setSelectedItem((String) tblUsrManagement.getValueAt(row, 2));
                    txtUsrPassword.setText("");
                }
            }
        });

        btnUsrClear.addActionListener(e -> clearUserFields());
        btnUsrAdd.addActionListener(e -> handleAddUser());
        btnUsrUpdate.addActionListener(e -> handleUpdateUser());
        btnUsrDelete.addActionListener(e -> handleDeleteUser());
    }

    private void clearUserFields() {
        txtUsrUsername.setText("");
        txtUsrPassword.setText("");
        cmbUsrRole.setSelectedIndex(0);
        selectedUserId = -1;
    }

    private void handleAddUser() {
        String username = txtUsrUsername.getText().trim();
        String pw = new String(txtUsrPassword.getPassword()).trim();
        String role = (String) cmbUsrRole.getSelectedItem();

        if (username.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String linkStuId = null;
        if ("STUDENT".equalsIgnoreCase(role)) {
            if (studentDAO.getStudentById(username) == null) {
                JOptionPane.showMessageDialog(this, "For Student users, the username must match an existing Student ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            linkStuId = username;
        }

        if (userDAO.createUser(username, pw, role, linkStuId)) {
            JOptionPane.showMessageDialog(this, "User added successfully.");
            clearUserFields();
            loadUsersData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to create user. Username may already exist.");
        }
    }

    private void handleUpdateUser() {
        if (selectedUserId == -1) {
            JOptionPane.showMessageDialog(this, "Select a user from the table to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String username = txtUsrUsername.getText().trim();
        String pw = new String(txtUsrPassword.getPassword()).trim();
        String role = (String) cmbUsrRole.getSelectedItem();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String linkStuId = null;
        if ("STUDENT".equalsIgnoreCase(role)) {
            if (studentDAO.getStudentById(username) == null) {
                JOptionPane.showMessageDialog(this, "For Student users, the username must match an existing Student ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            linkStuId = username;
        }

        User u = new User(selectedUserId, username, "", role, linkStuId);
        if (userDAO.updateUser(u, pw)) {
            JOptionPane.showMessageDialog(this, "User updated successfully.");
            clearUserFields();
            loadUsersData();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating user.");
        }
    }

    private void handleDeleteUser() {
        if (selectedUserId == -1) {
            JOptionPane.showMessageDialog(this, "Select a user to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected user account?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.deleteUser(selectedUserId)) {
                JOptionPane.showMessageDialog(this, "User deleted successfully.");
                clearUserFields();
                loadUsersData();
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting user.");
            }
        }
    }

    // 6. Module Management Screen (CRUD)
    private void createModuleManagementPanel() {
        moduleManagementPanel = new JPanel(new BorderLayout(15, 15));
        moduleManagementPanel.setOpaque(false);

        // Left split form panel
        JPanel formContainer = new JPanel();
        formContainer.setLayout(null);
        formContainer.setPreferredSize(new Dimension(340, getHeight()));
        formContainer.setBackground(new Color(32, 32, 38));

        int lblX = 20, fieldX = 20, width = 300, height = 32;

        JLabel lblCode = new JLabel("Module Code (e.g. CO101):");
        lblCode.setBounds(lblX, 15, width, 20);
        txtModCode = new JTextField();
        txtModCode.setBounds(fieldX, 35, width, height);
        formContainer.add(lblCode); formContainer.add(txtModCode);

        JLabel lblName = new JLabel("Module Name:");
        lblName.setBounds(lblX, 75, width, 20);
        txtModName = new JTextField();
        txtModName.setBounds(fieldX, 95, width, height);
        formContainer.add(lblName); formContainer.add(txtModName);

        JLabel lblDegree = new JLabel("Degree Program (Parent Program):");
        lblDegree.setBounds(lblX, 135, width, 20);
        cmbModDegree = new JComboBox<>();
        cmbModDegree.setBounds(fieldX, 155, width, height);
        formContainer.add(lblDegree); formContainer.add(cmbModDegree);

        JLabel lblCredits = new JLabel("Credits (1-4):");
        lblCredits.setBounds(lblX, 195, width, 20);
        spinModCredits = new JSpinner(new SpinnerNumberModel(3, 1, 4, 1));
        spinModCredits.setBounds(fieldX, 215, width, height);
        formContainer.add(lblCredits); formContainer.add(spinModCredits);

        // Buttons
        btnModAdd = new JButton("Add Module");
        btnModUpdate = new JButton("Update Module");
        btnModDelete = new JButton("Delete Module");
        btnModClear = new JButton("Clear");

        btnModAdd.setBounds(20, 280, 140, 36);
        btnModUpdate.setBounds(180, 280, 140, 36);
        btnModDelete.setBounds(20, 330, 140, 36);
        btnModClear.setBounds(180, 330, 140, 36);

        JButton[] actionButtons = {btnModAdd, btnModUpdate, btnModDelete, btnModClear};
        Color[] actionColors = {new Color(210, 140, 50), new Color(30, 100, 180), new Color(180, 50, 50), new Color(90, 90, 100)};
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setBackground(actionColors[i]);
            actionButtons[i].setForeground(Color.WHITE);
            actionButtons[i].setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
            actionButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            actionButtons[i].putClientProperty("JButton.buttonType", "roundRect");
            formContainer.add(actionButtons[i]);
        }

        moduleManagementPanel.add(formContainer, BorderLayout.WEST);

        // Table
        String[] columns = {"Module Code", "Module Name", "Degree Program", "Credits"};
        modelModManagement = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblModManagement = new JTable(modelModManagement);
        styleTable(tblModManagement);

        JScrollPane scrollPane = new JScrollPane(tblModManagement);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        moduleManagementPanel.add(scrollPane, BorderLayout.CENTER);

        tblModManagement.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblModManagement.getSelectedRow();
                if (row != -1) {
                    txtModCode.setText((String) tblModManagement.getValueAt(row, 0));
                    txtModCode.setEditable(false);
                    txtModName.setText((String) tblModManagement.getValueAt(row, 1));
                    cmbModDegree.setSelectedItem((String) tblModManagement.getValueAt(row, 2));
                    spinModCredits.setValue((int) tblModManagement.getValueAt(row, 3));
                }
            }
        });

        btnModClear.addActionListener(e -> clearModuleFields());
        btnModAdd.addActionListener(e -> handleAddModule());
        btnModUpdate.addActionListener(e -> handleUpdateModule());
        btnModDelete.addActionListener(e -> handleDeleteModule());
    }

    private void clearModuleFields() {
        txtModCode.setText("");
        txtModCode.setEditable(true);
        txtModName.setText("");
        if (cmbModDegree.getItemCount() > 0) cmbModDegree.setSelectedIndex(0);
        spinModCredits.setValue(3);
    }

    private void handleAddModule() {
        String code = txtModCode.getText().trim().toUpperCase();
        String name = txtModName.getText().trim();
        String degree = (String) cmbModDegree.getSelectedItem();
        int credits = (int) spinModCredits.getValue();

        if (code.isEmpty() || name.isEmpty() || degree == null) {
            JOptionPane.showMessageDialog(this, "Code, Name, and Degree Program are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Module m = new Module(code, name, degree, credits);
        if (moduleDAO.addModule(m)) {
            JOptionPane.showMessageDialog(this, "Module created successfully.");
            clearModuleFields();
            loadModulesData();
            loadMarksData(); // Refresh dropdown list mappings
        } else {
            JOptionPane.showMessageDialog(this, "Error adding module. Code may already exist.");
        }
    }

    private void handleUpdateModule() {
        String code = txtModCode.getText().trim().toUpperCase();
        String name = txtModName.getText().trim();
        String degree = (String) cmbModDegree.getSelectedItem();
        int credits = (int) spinModCredits.getValue();

        if (code.isEmpty() || name.isEmpty() || degree == null) {
            JOptionPane.showMessageDialog(this, "Code, Name, and Degree Program are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Module m = new Module(code, name, degree, credits);
        if (moduleDAO.updateModule(m)) {
            JOptionPane.showMessageDialog(this, "Module updated successfully.");
            clearModuleFields();
            loadModulesData();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating module.");
        }
    }

    private void handleDeleteModule() {
        String code = txtModCode.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a module to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete module " + code + "? Associated marks will cascade delete.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (moduleDAO.deleteModule(code)) {
                JOptionPane.showMessageDialog(this, "Module deleted.");
                clearModuleFields();
                loadModulesData();
                loadMarksData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete module.");
            }
        }
    }

    // 7. Marks & Grades (Evaluations) Management Screen
    private void createMarksManagementPanel() {
        marksManagementPanel = new JPanel(new BorderLayout(15, 15));
        marksManagementPanel.setOpaque(false);

        // Left split form panel
        JPanel formContainer = new JPanel();
        formContainer.setLayout(null);
        formContainer.setPreferredSize(new Dimension(340, getHeight()));
        formContainer.setBackground(new Color(32, 32, 38));

        int lblX = 20, fieldX = 20, width = 300, height = 32;

        // Student Filter Text Field (Real-time student search in form)
        JLabel lblStudentFilter = new JLabel("Filter Student Dropdown (ID/Name/NIC/Batch):");
        lblStudentFilter.setBounds(lblX, 10, width, 20);
        txtMarksStudentFilter = new JTextField();
        txtMarksStudentFilter.setBounds(fieldX, 30, width, height);
        txtMarksStudentFilter.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterStudentCombo(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterStudentCombo(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterStudentCombo(); }
        });
        formContainer.add(lblStudentFilter); formContainer.add(txtMarksStudentFilter);

        // Student Selection Dropdown
        JLabel lblStudent = new JLabel("Select Student:");
        lblStudent.setBounds(lblX, 70, width, 20);
        cmbMarksStudent = new JComboBox<>();
        cmbMarksStudent.setBounds(fieldX, 90, width, height);
        formContainer.add(lblStudent); formContainer.add(cmbMarksStudent);

        // Module Selection Dropdown (Gets dynamically populated based on student's degree!)
        JLabel lblModule = new JLabel("Module (Based on Degree Program):");
        lblModule.setBounds(lblX, 130, width, 20);
        cmbMarksModule = new JComboBox<>();
        cmbMarksModule.setBounds(fieldX, 150, width, height);
        formContainer.add(lblModule); formContainer.add(cmbMarksModule);

        // Marks (0-100)
        JLabel lblMarks = new JLabel("Marks Obtained (0-100):");
        lblMarks.setBounds(lblX, 190, width, 20);
        spinMarksObtained = new JSpinner(new SpinnerNumberModel(75, 0, 100, 1));
        spinMarksObtained.setBounds(fieldX, 210, width, height);
        formContainer.add(lblMarks); formContainer.add(spinMarksObtained);

        // Attendance (0.0-100.0)
        JLabel lblAttendance = new JLabel("Attendance % (0-100):");
        lblAttendance.setBounds(lblX, 250, width, 20);
        spinMarksAttendance = new JSpinner(new SpinnerNumberModel(95.0, 0.0, 100.0, 1.0));
        spinMarksAttendance.setBounds(fieldX, 270, width, height);
        formContainer.add(lblAttendance); formContainer.add(spinMarksAttendance);

        // Buttons
        btnMarksSave = new JButton("Save evaluation");
        btnMarksDelete = new JButton("Delete Record");
        btnMarksClear = new JButton("Clear");

        btnMarksSave.setBounds(20, 325, 298, 36);
        btnMarksDelete.setBounds(20, 375, 140, 36);
        btnMarksClear.setBounds(180, 375, 140, 36);

        JButton[] actionButtons = {btnMarksSave, btnMarksDelete, btnMarksClear};
        Color[] actionColors = {new Color(65, 160, 160), new Color(180, 50, 50), new Color(90, 90, 100)};
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setBackground(actionColors[i]);
            actionButtons[i].setForeground(Color.WHITE);
            actionButtons[i].setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
            actionButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            actionButtons[i].putClientProperty("JButton.buttonType", "roundRect");
            formContainer.add(actionButtons[i]);
        }

        // Student Role View-Only Restriction (Hides form container)
        if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            lblStudentFilter.setVisible(false);
            txtMarksStudentFilter.setVisible(false);
            lblStudent.setVisible(false);
            cmbMarksStudent.setVisible(false);
            lblModule.setVisible(false);
            cmbMarksModule.setVisible(false);
            lblMarks.setVisible(false);
            spinMarksObtained.setVisible(false);
            lblAttendance.setVisible(false);
            spinMarksAttendance.setVisible(false);
            btnMarksSave.setVisible(false);
            btnMarksDelete.setVisible(false);
            btnMarksClear.setVisible(false);
            formContainer.setPreferredSize(new Dimension(0, 0));
            marksManagementPanel.add(formContainer, BorderLayout.WEST);
            formContainer.setVisible(false);
        } else {
            marksManagementPanel.add(formContainer, BorderLayout.WEST);
        }

        // Table Panel (with Search Bar at NORTH)
        JPanel tableContainer = new JPanel(new BorderLayout(5, 5));
        tableContainer.setOpaque(false);

        JPanel searchHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        searchHeader.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Evaluations (ID/Name/NIC/Module/Batch):");
        lblSearch.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        lblSearch.setForeground(Color.LIGHT_GRAY);
        searchHeader.add(lblSearch);

        txtMarksSearch = new JTextField();
        txtMarksSearch.setPreferredSize(new Dimension(220, 30));
        txtMarksSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadMarksData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadMarksData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadMarksData(); }
        });
        searchHeader.add(txtMarksSearch);
        tableContainer.add(searchHeader, BorderLayout.NORTH);

        String[] columns = {"ID", "Student ID", "Student Name", "Module Code", "Module Name", "Marks", "Grade", "Attendance %"};
        modelMarksManagement = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblMarksManagement = new JTable(modelMarksManagement);
        styleTable(tblMarksManagement);

        JScrollPane scrollPane = new JScrollPane(tblMarksManagement);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        marksManagementPanel.add(tableContainer, BorderLayout.CENTER);

        // Click row mapping
        tblMarksManagement.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) return;
                int row = tblMarksManagement.getSelectedRow();
                if (row != -1) {
                    selectedMarkId = (int) tblMarksManagement.getValueAt(row, 0);
                    String studentId = (String) tblMarksManagement.getValueAt(row, 1);
                    String moduleCode = (String) tblMarksManagement.getValueAt(row, 3);
                    int marks = (int) tblMarksManagement.getValueAt(row, 5);
                    double attendance = (double) tblMarksManagement.getValueAt(row, 7);

                    // Find student index in ComboBox
                    for (int i = 0; i < cmbMarksStudent.getItemCount(); i++) {
                        String item = cmbMarksStudent.getItemAt(i);
                        if (item.contains("(" + studentId + ")")) {
                            cmbMarksStudent.setSelectedIndex(i);
                            break;
                        }
                    }

                    cmbMarksModule.setSelectedItem(moduleCode);
                    spinMarksObtained.setValue(marks);
                    spinMarksAttendance.setValue(attendance);
                }
            }
        });

        // Dynamic Module dropdown filtering when student selection changes
        cmbMarksStudent.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                updateMarksModuleDropdown();
            }
        });

        btnMarksClear.addActionListener(e -> clearMarksFields());
        btnMarksSave.addActionListener(e -> handleSaveMarks());
        btnMarksDelete.addActionListener(e -> handleDeleteMarks());
    }

    private void filterStudentCombo() {
        if (txtMarksStudentFilter != null && cmbMarksStudent != null) {
            filterStudentComboBox(txtMarksStudentFilter.getText(), cmbMarksStudent, cachedStudentsList);
        }
    }

    private void filterStudentComboBox(String query, JComboBox<String> comboBox, List<Student> fullList) {
        comboBox.removeAllItems();
        String lowerQuery = query.toLowerCase().trim();
        for (Student s : fullList) {
            String itemText = s.getFullName() + " (" + s.getStudentId() + ") [NIC: " + (s.getNic() == null ? "N/A" : s.getNic()) + "]";
            String searchHaystack = (s.getFullName() + " " + s.getStudentId() + " " + (s.getNic() == null ? "" : s.getNic()) + " " + s.getCourseProgram() + " " + s.getYearOfStudy()).toLowerCase();
            if (lowerQuery.isEmpty() || searchHaystack.contains(lowerQuery)) {
                comboBox.addItem(itemText);
            }
        }
        if (comboBox.getItemCount() == 0) {
            comboBox.addItem("No students match search");
        }
    }

    private void updateMarksModuleDropdown() {
        String studentItem = (String) cmbMarksStudent.getSelectedItem();
        if (studentItem == null || studentItem.equals("No students match search")) return;
        
        int openBracket = studentItem.lastIndexOf('(');
        int closeBracket = studentItem.lastIndexOf(')');
        if (openBracket != -1 && closeBracket != -1) {
            String studentId = studentItem.substring(openBracket + 1, closeBracket);
            Student student = studentDAO.getStudentById(studentId);
            if (student != null) {
                String degree = student.getCourseProgram();
                List<Module> modules = moduleDAO.getModulesByDegree(degree);
                
                cmbMarksModule.removeAllItems();
                for (Module m : modules) {
                    cmbMarksModule.addItem(m.getModuleCode());
                }
                
                if (modules.isEmpty()) {
                    cmbMarksModule.addItem("No Modules Found for program");
                }
            }
        }
    }

    private void clearMarksFields() {
        if (txtMarksStudentFilter != null) txtMarksStudentFilter.setText("");
        if (cmbMarksStudent.getItemCount() > 0) cmbMarksStudent.setSelectedIndex(0);
        updateMarksModuleDropdown();
        spinMarksObtained.setValue(75);
        spinMarksAttendance.setValue(95.0);
        selectedMarkId = -1;
    }

    private void handleSaveMarks() {
        String studentItem = (String) cmbMarksStudent.getSelectedItem();
        String moduleCode = (String) cmbMarksModule.getSelectedItem();
        int marks = (int) spinMarksObtained.getValue();
        double attendance = (double) spinMarksAttendance.getValue();

        if (studentItem == null || studentItem.equals("No students match search") || moduleCode == null || moduleCode.equals("No Modules Found for program")) {
            JOptionPane.showMessageDialog(this, "Select a valid student and module.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int openBracket = studentItem.lastIndexOf('(');
        int closeBracket = studentItem.lastIndexOf(')');
        if (openBracket == -1 || closeBracket == -1) return;
        String studentId = studentItem.substring(openBracket + 1, closeBracket);

        if (marksDAO.assignOrUpdateMarks(studentId, moduleCode, marks, attendance)) {
            JOptionPane.showMessageDialog(this, "Evaluation saved successfully.");
            clearMarksFields();
            loadMarksData();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving evaluation.");
        }
    }

    private void handleDeleteMarks() {
        if (selectedMarkId == -1) {
            JOptionPane.showMessageDialog(this, "Select an evaluation record from the table to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Remove this evaluation record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (marksDAO.deleteMark(selectedMarkId)) {
                JOptionPane.showMessageDialog(this, "Record deleted.");
                clearMarksFields();
                loadMarksData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete record.");
            }
        }
    }

    // 8. Degree Programs Management Screen (CRUD)
    private void createDegreeManagementPanel() {
        degreeManagementPanel = new JPanel(new BorderLayout(15, 15));
        degreeManagementPanel.setOpaque(false);

        // Left split form panel
        JPanel formContainer = new JPanel();
        formContainer.setLayout(null);
        formContainer.setPreferredSize(new Dimension(340, getHeight()));
        formContainer.setBackground(new Color(32, 32, 38));

        int lblX = 20, fieldX = 20, width = 300, height = 32;

        JLabel lblCode = new JLabel("Degree Code (e.g. SE):");
        lblCode.setBounds(lblX, 15, width, 20);
        txtDegCode = new JTextField();
        txtDegCode.setBounds(fieldX, 35, width, height);
        formContainer.add(lblCode); formContainer.add(txtDegCode);

        JLabel lblName = new JLabel("Degree Program Name:");
        lblName.setBounds(lblX, 75, width, 20);
        txtDegName = new JTextField();
        txtDegName.setBounds(fieldX, 95, width, height);
        formContainer.add(lblName); formContainer.add(txtDegName);

        JLabel lblDuration = new JLabel("Duration (Years 1-5):");
        lblDuration.setBounds(lblX, 135, width, 20);
        spinDegDuration = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        spinDegDuration.setBounds(fieldX, 155, width, height);
        formContainer.add(lblDuration); formContainer.add(spinDegDuration);

        JLabel lblFaculty = new JLabel("Faculty:");
        lblFaculty.setBounds(lblX, 195, width, 20);
        String[] faculties = {"Faculty of Computing", "Faculty of Business", "Faculty of Engineering", "Faculty of Humanities"};
        cmbDegFaculty = new JComboBox<>(faculties);
        cmbDegFaculty.setBounds(fieldX, 215, width, height);
        formContainer.add(lblFaculty); formContainer.add(cmbDegFaculty);

        // Buttons
        btnDegAdd = new JButton("Add Program");
        btnDegUpdate = new JButton("Update Program");
        btnDegDelete = new JButton("Delete Program");
        btnDegClear = new JButton("Clear");

        btnDegAdd.setBounds(20, 280, 140, 36);
        btnDegUpdate.setBounds(180, 280, 140, 36);
        btnDegDelete.setBounds(20, 330, 140, 36);
        btnDegClear.setBounds(180, 330, 140, 36);

        JButton[] actionButtons = {btnDegAdd, btnDegUpdate, btnDegDelete, btnDegClear};
        Color[] actionColors = {new Color(190, 80, 120), new Color(30, 100, 180), new Color(180, 50, 50), new Color(90, 90, 100)};
        for (int i = 0; i < actionButtons.length; i++) {
            actionButtons[i].setBackground(actionColors[i]);
            actionButtons[i].setForeground(Color.WHITE);
            actionButtons[i].setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
            actionButtons[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            actionButtons[i].putClientProperty("JButton.buttonType", "roundRect");
            formContainer.add(actionButtons[i]);
        }

        degreeManagementPanel.add(formContainer, BorderLayout.WEST);

        // Table
        String[] columns = {"Program Code", "Program Name", "Duration (Years)", "Faculty"};
        modelDegManagement = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDegManagement = new JTable(modelDegManagement);
        styleTable(tblDegManagement);

        JScrollPane scrollPane = new JScrollPane(tblDegManagement);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        degreeManagementPanel.add(scrollPane, BorderLayout.CENTER);

        tblDegManagement.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblDegManagement.getSelectedRow();
                if (row != -1) {
                    txtDegCode.setText((String) tblDegManagement.getValueAt(row, 0));
                    txtDegCode.setEditable(false);
                    txtDegName.setText((String) tblDegManagement.getValueAt(row, 1));
                    spinDegDuration.setValue((int) tblDegManagement.getValueAt(row, 2));
                    cmbDegFaculty.setSelectedItem((String) tblDegManagement.getValueAt(row, 3));
                }
            }
        });

        btnDegClear.addActionListener(e -> clearDegreeFields());
        btnDegAdd.addActionListener(e -> handleAddDegree());
        btnDegUpdate.addActionListener(e -> handleUpdateDegree());
        btnDegDelete.addActionListener(e -> handleDeleteDegree());
    }

    private void clearDegreeFields() {
        txtDegCode.setText("");
        txtDegCode.setEditable(true);
        txtDegName.setText("");
        spinDegDuration.setValue(3);
        cmbDegFaculty.setSelectedIndex(0);
    }

    private void handleAddDegree() {
        String code = txtDegCode.getText().trim().toUpperCase();
        String name = txtDegName.getText().trim();
        int duration = (int) spinDegDuration.getValue();
        String faculty = (String) cmbDegFaculty.getSelectedItem();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Program Code and Name are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DegreeProgram dp = new DegreeProgram(code, name, duration, faculty);
        if (degreeDAO.addDegreeProgram(dp)) {
            JOptionPane.showMessageDialog(this, "Degree Program created successfully.");
            clearDegreeFields();
            loadDegreesData();
        } else {
            JOptionPane.showMessageDialog(this, "Error adding program. Code or Name may already exist.");
        }
    }

    private void handleUpdateDegree() {
        String code = txtDegCode.getText().trim().toUpperCase();
        String name = txtDegName.getText().trim();
        int duration = (int) spinDegDuration.getValue();
        String faculty = (String) cmbDegFaculty.getSelectedItem();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Program Code and Name are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DegreeProgram dp = new DegreeProgram(code, name, duration, faculty);
        if (degreeDAO.updateDegreeProgram(dp)) {
            JOptionPane.showMessageDialog(this, "Degree Program updated successfully.");
            clearDegreeFields();
            loadDegreesData();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating program.");
        }
    }

    private void handleDeleteDegree() {
        String code = txtDegCode.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a program to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete degree program " + code + "? Warning: Modules and student records linked to this degree program will cascade delete.", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (degreeDAO.deleteDegreeProgram(code)) {
                JOptionPane.showMessageDialog(this, "Degree program deleted.");
                clearDegreeFields();
                loadDegreesData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete degree program.");
            }
        }
    }

    // 9. Academic Performance Analysis Screen (View module-wise or degree-wise)
    private void createPerformanceAnalysisPanel() {
        performanceAnalysisPanel = new JPanel(new BorderLayout(15, 15));
        performanceAnalysisPanel.setOpaque(false);

        // Top selection bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        topBar.setOpaque(false);

        JLabel lblSelect = new JLabel("Analyze Student:");
        lblSelect.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        lblSelect.setForeground(Color.WHITE);
        topBar.add(lblSelect);

        cmbPerfStudent = new JComboBox<>();
        cmbPerfStudent.setPreferredSize(new Dimension(260, 32));
        topBar.add(cmbPerfStudent);

        JLabel lblFilter = new JLabel("Filter:");
        lblFilter.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        lblFilter.setForeground(Color.WHITE);
        topBar.add(lblFilter);

        txtPerfStudentFilter = new JTextField();
        txtPerfStudentFilter.setPreferredSize(new Dimension(140, 32));
        txtPerfStudentFilter.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterPerfCombo(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterPerfCombo(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterPerfCombo(); }
        });
        topBar.add(txtPerfStudentFilter);

        JLabel lblMode = new JLabel("Analysis View:");
        lblMode.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        lblMode.setForeground(Color.WHITE);
        topBar.add(lblMode);

        String[] modes = {"Module-wise View", "Degree-wise View"};
        cmbPerfMode = new JComboBox<>(modes);
        cmbPerfMode.setPreferredSize(new Dimension(180, 32));
        topBar.add(cmbPerfMode);

        performanceAnalysisPanel.add(topBar, BorderLayout.NORTH);

        // Center Display Area
        perfCardLayout = new CardLayout();
        pnlPerfDisplay = new JPanel(perfCardLayout);
        pnlPerfDisplay.setOpaque(false);

        // View 1: Module-wise (JTable)
        JPanel pnlPerfModules = new JPanel(new BorderLayout());
        pnlPerfModules.setOpaque(false);
        
        String[] columns = {"Module Code", "Module Name", "Credits", "Marks Obtained", "Grade Letter", "Attendance %", "Evaluation Status"};
        modelPerfModules = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblPerfModules = new JTable(modelPerfModules);
        styleTable(tblPerfModules);
        
        JScrollPane scrollPane = new JScrollPane(tblPerfModules);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(45, 45, 50)));
        scrollPane.getViewport().setBackground(new Color(25, 25, 30));
        pnlPerfModules.add(scrollPane, BorderLayout.CENTER);

        // View 2: Degree-wise (Summary Report Cards)
        JPanel pnlPerfDegree = new JPanel(new GridLayout(2, 3, 20, 20));
        pnlPerfDegree.setOpaque(false);
        pnlPerfDegree.setBorder(new EmptyBorder(10, 0, 10, 0));

        JPanel cardDegreeName = createStatCard("Registered Degree Program", "N/A", new Color(41, 128, 185), new Color(44, 62, 80));
        JPanel cardCreditsReg = createStatCard("Credits Registered", "0 Credits", new Color(142, 68, 173), new Color(52, 73, 94));
        JPanel cardCreditsEarned = createStatCard("Credits Earned (Passed)", "0 Credits", new Color(39, 174, 96), new Color(44, 62, 80));
        JPanel cardAvgMark = createStatCard("Cumulative Average Mark", "0.0% (N/A)", new Color(211, 84, 0), new Color(52, 73, 94));
        JPanel cardAvgAttendance = createStatCard("Average Class Attendance", "0.0%", new Color(26, 188, 156), new Color(44, 62, 80));
        JPanel cardStanding = createStatCard("Overall Academic Standing", "Good", new Color(192, 57, 43), new Color(52, 73, 94));

        lblPerfDegreeName = (JLabel) cardDegreeName.getComponent(1);
        lblPerfDegreeName.setFont(new Font("Segoe UI", Font.BOLD, 15)); // Smaller font for long degree names
        lblPerfCreditsReg = (JLabel) cardCreditsReg.getComponent(1);
        lblPerfCreditsEarned = (JLabel) cardCreditsEarned.getComponent(1);
        lblPerfAvgMark = (JLabel) cardAvgMark.getComponent(1);
        lblPerfAvgAttendance = (JLabel) cardAvgAttendance.getComponent(1);
        lblPerfStanding = (JLabel) cardStanding.getComponent(1);
        lblPerfStanding.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));

        pnlPerfDegree.add(cardDegreeName);
        pnlPerfDegree.add(cardCreditsReg);
        pnlPerfDegree.add(cardCreditsEarned);
        pnlPerfDegree.add(cardAvgMark);
        pnlPerfDegree.add(cardAvgAttendance);
        pnlPerfDegree.add(cardStanding);

        pnlPerfDisplay.add(pnlPerfModules, "ModulesView");
        pnlPerfDisplay.add(pnlPerfDegree, "DegreeView");

        performanceAnalysisPanel.add(pnlPerfDisplay, BorderLayout.CENTER);

        // Listeners
        cmbPerfStudent.addActionListener(e -> loadPerformanceData());
        cmbPerfMode.addActionListener(e -> {
            String selected = (String) cmbPerfMode.getSelectedItem();
            if ("Module-wise View".equals(selected)) {
                perfCardLayout.show(pnlPerfDisplay, "ModulesView");
            } else {
                perfCardLayout.show(pnlPerfDisplay, "DegreeView");
            }
            loadPerformanceData();
        });

        // Restricted student view
        if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            lblSelect.setVisible(false);
            cmbPerfStudent.setVisible(false);
            lblFilter.setVisible(false);
            txtPerfStudentFilter.setVisible(false);
        }
    }

    private void filterPerfCombo() {
        if (txtPerfStudentFilter != null && cmbPerfStudent != null) {
            filterStudentComboBox(txtPerfStudentFilter.getText(), cmbPerfStudent, cachedStudentsList);
        }
    }

    private void loadPerformanceData() {
        String studentId;
        if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
            studentId = currentUser.getAssociatedId();
        } else {
            String studentItem = (String) cmbPerfStudent.getSelectedItem();
            if (studentItem == null || studentItem.equals("No students match search")) return;
            int openBracket = studentItem.lastIndexOf('(');
            int closeBracket = studentItem.lastIndexOf(')');
            if (openBracket == -1 || closeBracket == -1) return;
            studentId = studentItem.substring(openBracket + 1, closeBracket);
        }

        SwingWorker<List<Mark>, Void> worker = new SwingWorker<List<Mark>, Void>() {
            private Student selectedStudent;

            @Override
            protected List<Mark> doInBackground() {
                selectedStudent = studentDAO.getStudentById(studentId);
                return marksDAO.getMarksForStudent(studentId);
            }

            @Override
            protected void done() {
                try {
                    List<Mark> marksList = get();
                    if (selectedStudent == null) return;

                    // 1. Update Module-wise View Table
                    modelPerfModules.setRowCount(0);
                    int totalCredits = 0;
                    int passedCredits = 0;
                    double totalMarksScore = 0.0;
                    double totalAttendanceScore = 0.0;
                    int itemsCount = marksList.size();

                    for (Mark m : marksList) {
                        int credit = m.getCredits();
                        totalCredits += credit;
                        
                        boolean isPass = m.getMarksObtained() >= 40;
                        if (isPass) {
                            passedCredits += credit;
                        }
                        
                        totalMarksScore += m.getMarksObtained();
                        totalAttendanceScore += m.getAttendancePercentage();

                        modelPerfModules.addRow(new Object[]{
                            m.getModuleCode(),
                            m.getModuleName(),
                            credit,
                            m.getMarksObtained(),
                            m.getGrade(),
                            String.format("%.1f%%", m.getAttendancePercentage()),
                            isPass ? "PASS" : "FAIL"
                        });
                    }

                    // 2. Update Degree-wise View Card values
                    lblPerfDegreeName.setText("<html>" + selectedStudent.getCourseProgram() + "</html>");
                    lblPerfCreditsReg.setText(totalCredits + " Credits");
                    lblPerfCreditsEarned.setText(passedCredits + " Credits");
                    
                    double avgMark = itemsCount > 0 ? (totalMarksScore / itemsCount) : 0.0;
                    double avgAttendance = itemsCount > 0 ? (totalAttendanceScore / itemsCount) : 100.0;
                    
                    String letterGrade = marksDAO.calculateGrade((int) Math.round(avgMark));
                    lblPerfAvgMark.setText(String.format("%.1f%% (%s)", avgMark, letterGrade));
                    lblPerfAvgAttendance.setText(String.format("%.1f%%", avgAttendance));

                    // Standing classification
                    String standing;
                    if (itemsCount == 0) {
                        standing = "No Enrollments Yet";
                    } else if (avgMark >= 75.0) {
                        standing = "First Class / Excellent";
                    } else if (avgMark >= 60.0) {
                        standing = "Second Class / Good";
                    } else if (avgMark >= 40.0) {
                        standing = "Satisfactory / Pass";
                    } else {
                        standing = "Academic Warning";
                    }
                    lblPerfStanding.setText(standing);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    // --- TABLE STYLING ---
    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setGridColor(new Color(45, 45, 50));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setBackground(new Color(25, 25, 30));
        table.setForeground(new Color(220, 220, 225));
        table.setSelectionBackground(new Color(45, 110, 180, 80));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBackground(new Color(18, 18, 22));
        header.setForeground(new Color(200, 200, 210));
        header.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(45, 45, 50)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
    }

    // --- DATA ACTIONS ---
    private void loadAllData() {
        loadOverviewData();
        loadDegreesData(); 
        loadStudentsData();
        loadUsersData();
        loadModulesData();
        loadMarksData();
        loadPerformanceData();
        clearStudentFields();
    }

    private void loadOverviewData() {
        SwingWorker<Object[], Void> worker = new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                int totalStudents = 0;
                int totalDegrees = 0;
                int totalModules = 0;
                double avgMarks = 0.0;
                int[] gradeCounts = new int[6]; // A+, A, B, C, D, F

                try (Connection conn = DatabaseConnection.getConnection()) {
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
                        if (rs.next()) totalStudents = rs.getInt(1);
                    }
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM degree_programs")) {
                        if (rs.next()) totalDegrees = rs.getInt(1);
                    }
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM modules")) {
                        if (rs.next()) totalModules = rs.getInt(1);
                    }
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT AVG(marks_obtained) FROM marks")) {
                        if (rs.next()) avgMarks = rs.getDouble(1);
                    }
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT grade, COUNT(*) FROM marks GROUP BY grade")) {
                        while (rs.next()) {
                            String g = rs.getString(1);
                            int qty = rs.getInt(2);
                            if ("A+".equals(g)) gradeCounts[0] = qty;
                            else if ("A".equals(g)) gradeCounts[1] = qty;
                            else if ("B".equals(g)) gradeCounts[2] = qty;
                            else if ("C".equals(g)) gradeCounts[3] = qty;
                            else if ("D".equals(g)) gradeCounts[4] = qty;
                            else if ("F".equals(g)) gradeCounts[5] = qty;
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return new Object[]{totalStudents, totalDegrees, totalModules, avgMarks, gradeCounts};
            }

            @Override
            protected void done() {
                try {
                    Object[] results = get();
                    int totalStudents = (int) results[0];
                    int totalDegrees = (int) results[1];
                    int totalModules = (int) results[2];
                    double avgMarks = (double) results[3];
                    int[] gradeCounts = (int[]) results[4];

                    lblCountStudents.setText(String.valueOf(totalStudents));
                    lblCountDegrees.setText(String.valueOf(totalDegrees));
                    lblCountModules.setText(String.valueOf(totalModules));
                    lblAvgMarks.setText(String.format("%.1f%%", avgMarks));

                    gradeChart.setCounts(gradeCounts);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadDegreesData() {
        SwingWorker<List<DegreeProgram>, Void> worker = new SwingWorker<List<DegreeProgram>, Void>() {
            @Override
            protected List<DegreeProgram> doInBackground() {
                return degreeDAO.getAllDegreePrograms();
            }

            @Override
            protected void done() {
                try {
                    List<DegreeProgram> list = get();
                    modelDegManagement.setRowCount(0);
                    
                    cmbStuCourse.removeAllItems();
                    cmbModDegree.removeAllItems();

                    for (DegreeProgram dp : list) {
                        modelDegManagement.addRow(new Object[]{
                            dp.getProgramCode(), dp.getProgramName(), dp.getDurationYears(), dp.getFaculty()
                        });
                        cmbStuCourse.addItem(dp.getProgramName());
                        cmbModDegree.addItem(dp.getProgramName());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadStudentsData() {
        SwingWorker<List<Student>, Void> worker = new SwingWorker<List<Student>, Void>() {
            private String selectedFilter = "All Students";
            private String searchVal = "";

            @Override
            protected List<Student> doInBackground() {
                if (cmbPerformanceFilter != null) {
                    selectedFilter = (String) cmbPerformanceFilter.getSelectedItem();
                }
                if (txtStuSearch != null && txtStuSearch.isShowing()) {
                    searchVal = txtStuSearch.getText().trim();
                } else if (txtStuManageSearch != null && txtStuManageSearch.isShowing()) {
                    searchVal = txtStuManageSearch.getText().trim();
                }
                
                if (!searchVal.isEmpty()) {
                    return studentDAO.searchStudents(searchVal);
                }
                return studentDAO.getStudentsFiltered(selectedFilter);
            }

            @Override
            protected void done() {
                try {
                    List<Student> list = get();
                    
                    modelStuManagement.setRowCount(0);
                    if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
                        for (Student s : list) {
                            if (s.getStudentId().equals(currentUser.getAssociatedId())) {
                                modelStuManagement.addRow(new Object[]{
                                    s.getStudentId(), s.getFullName(), s.getNic(), s.getFaculty(),
                                    s.getCourseProgram(), s.getYearOfStudy(), s.getContactInfo(),
                                    s.getDateOfAdmission().toString()
                                });
                            }
                        }
                    } else {
                        for (Student s : list) {
                            modelStuManagement.addRow(new Object[]{
                                s.getStudentId(), s.getFullName(), s.getNic(), s.getFaculty(),
                                s.getCourseProgram(), s.getYearOfStudy(), s.getContactInfo(),
                                s.getDateOfAdmission().toString()
                            });
                        }
                    }

                    modelStuViewOnly.setRowCount(0);
                    if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
                        for (Student s : list) {
                            if (s.getStudentId().equals(currentUser.getAssociatedId())) {
                                modelStuViewOnly.addRow(new Object[]{
                                    s.getStudentId(), s.getFullName(), s.getNic(), s.getFaculty(),
                                    s.getCourseProgram(), s.getYearOfStudy(), s.getContactInfo(),
                                    s.getDateOfAdmission().toString()
                                });
                            }
                        }
                    } else {
                        for (Student s : list) {
                            modelStuViewOnly.addRow(new Object[]{
                                s.getStudentId(), s.getFullName(), s.getNic(), s.getFaculty(),
                                s.getCourseProgram(), s.getYearOfStudy(), s.getContactInfo(),
                                s.getDateOfAdmission().toString()
                            });
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadUsersData() {
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole())) return;

        SwingWorker<List<User>, Void> worker = new SwingWorker<List<User>, Void>() {
            @Override
            protected List<User> doInBackground() {
                return userDAO.getAllUsers();
            }

            @Override
            protected void done() {
                try {
                    List<User> list = get();
                    modelUsrManagement.setRowCount(0);
                    for (User u : list) {
                        modelUsrManagement.addRow(new Object[]{
                            u.getId(), u.getUsername(), u.getRole(),
                            u.getAssociatedId() == null ? "None" : u.getAssociatedId()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadModulesData() {
        SwingWorker<List<Module>, Void> worker = new SwingWorker<List<Module>, Void>() {
            @Override
            protected List<Module> doInBackground() {
                return moduleDAO.getAllModules();
            }

            @Override
            protected void done() {
                try {
                    List<Module> list = get();
                    modelModManagement.setRowCount(0);
                    for (Module m : list) {
                        modelModManagement.addRow(new Object[]{
                            m.getModuleCode(), m.getModuleName(), m.getDegreeProgram(), m.getCredits()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadMarksData() {
        SwingWorker<List<Mark>, Void> worker = new SwingWorker<List<Mark>, Void>() {
            private List<Student> studentsList;
            private String searchVal = "";

            @Override
            protected List<Mark> doInBackground() {
                studentsList = studentDAO.getAllStudents();
                if (txtMarksSearch != null) {
                    searchVal = txtMarksSearch.getText().trim();
                }
                if (!searchVal.isEmpty()) {
                    return marksDAO.searchMarks(searchVal);
                }
                return marksDAO.getAllMarks();
            }

            @Override
            protected void done() {
                try {
                    List<Mark> list = get();
                    modelMarksManagement.setRowCount(0);
                    cachedStudentsList = studentsList;
                    
                    if ("STUDENT".equalsIgnoreCase(currentUser.getRole())) {
                        for (Mark m : list) {
                            if (m.getStudentId().equals(currentUser.getAssociatedId())) {
                                modelMarksManagement.addRow(new Object[]{
                                    m.getId(), m.getStudentId(), m.getStudentName(), m.getModuleCode(),
                                    m.getModuleName(), m.getMarksObtained(), m.getGrade(), m.getAttendancePercentage()
                                });
                            }
                        }
                    } else {
                        for (Mark m : list) {
                            modelMarksManagement.addRow(new Object[]{
                                m.getId(), m.getStudentId(), m.getStudentName(), m.getModuleCode(),
                                m.getModuleName(), m.getMarksObtained(), m.getGrade(), m.getAttendancePercentage()
                            });
                        }

                        // Prevent clobbering dropdown selections if user is typing a filter query
                        String currentFilter = txtMarksStudentFilter != null ? txtMarksStudentFilter.getText().trim() : "";
                        String currentPerfFilter = txtPerfStudentFilter != null ? txtPerfStudentFilter.getText().trim() : "";

                        filterStudentComboBox(currentFilter, cmbMarksStudent, cachedStudentsList);
                        filterStudentComboBox(currentPerfFilter, cmbPerfStudent, cachedStudentsList);

                        updateMarksModuleDropdown();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
