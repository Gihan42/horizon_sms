package com.horizon.sms.ui;

import com.horizon.sms.dao.UserDAO;
import com.horizon.sms.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblStatus;
    
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Use a customized undecorated frame with custom title bar or a clean standard frame.
        // To make it look extremely modern, let's use a nice layout.
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(new Color(30, 30, 35));
        
        // --- LEFT PANEL: Branding & Visuals ---
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw a beautiful dark blue/cyan gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(18, 48, 91), getWidth(), getHeight(), new Color(30, 100, 160));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw some abstract decorative circles/lines for high-end look
                g2d.setColor(new Color(255, 255, 255, 20));
                g2d.fillOval(-100, -100, 350, 350);
                g2d.fillOval(getWidth() - 150, getHeight() - 150, 300, 300);
                
                // Draw a stylized academic crest / logo
                g2d.setColor(new Color(255, 255, 255, 220));
                // Outer ring
                g2d.setStroke(new BasicStroke(4.0f));
                g2d.drawOval(getWidth() / 2 - 50, 120, 100, 100);
                // Inner academic book / graduation cap shape representation
                g2d.fill(new RoundRectangle2D.Double(getWidth() / 2 - 30, 150, 60, 10, 5, 5));
                int[] capX = {getWidth() / 2, getWidth() / 2 - 40, getWidth() / 2, getWidth() / 2 + 40};
                int[] capY = {140, 160, 180, 160};
                g2d.fillPolygon(capX, capY, 4);
                // Tassel
                g2d.setStroke(new BasicStroke(2.0f));
                g2d.drawLine(getWidth() / 2, 160, getWidth() / 2 + 45, 175);
                g2d.fillOval(getWidth() / 2 + 43, 173, 6, 6);
            }
        };
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(220, 20, 20, 20));
        
        JLabel lblBrandTitle = new JLabel("HORIZON CAMPUS");
        lblBrandTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblBrandTitle.setForeground(Color.WHITE);
        lblBrandTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblBrandSub = new JLabel("Malabe, Sri Lanka");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblBrandSub.setForeground(new Color(220, 220, 230));
        lblBrandSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblSystemTitle = new JLabel("Student Management System");
        lblSystemTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 16));
        lblSystemTitle.setForeground(new Color(180, 210, 255));
        lblSystemTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSystemTitle.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        leftPanel.add(lblBrandTitle);
        leftPanel.add(lblBrandSub);
        leftPanel.add(lblSystemTitle);
        
        // --- RIGHT PANEL: Credentials Input ---
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(null);
        rightPanel.setBackground(new Color(25, 25, 30));
        
        JLabel lblLoginTitle = new JLabel("Secure Portal Login");
        lblLoginTitle.setFont(new Font("Segoe UI Semibold", Font.BOLD, 22));
        lblLoginTitle.setForeground(new Color(240, 240, 240));
        lblLoginTitle.setBounds(50, 60, 280, 30);
        rightPanel.add(lblLoginTitle);
        
        JLabel lblLoginSub = new JLabel("Enter your academic credentials below.");
        lblLoginSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLoginSub.setForeground(new Color(140, 140, 150));
        lblLoginSub.setBounds(50, 95, 280, 20);
        rightPanel.add(lblLoginSub);
        
        // Username Input
        JLabel lblUsername = new JLabel("Username / ID");
        lblUsername.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        lblUsername.setForeground(new Color(200, 200, 200));
        lblUsername.setBounds(50, 140, 280, 20);
        rightPanel.add(lblUsername);
        
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBounds(50, 165, 290, 40);
        txtUsername.putClientProperty("JTextField.placeholderText", "Enter username or Student ID");
        txtUsername.putClientProperty("JTextField.showClearButton", true);
        rightPanel.add(txtUsername);
        
        // Password Input
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        lblPassword.setForeground(new Color(200, 200, 200));
        lblPassword.setBounds(50, 220, 280, 20);
        rightPanel.add(lblPassword);
        
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBounds(50, 245, 290, 40);
        txtPassword.putClientProperty("JTextField.placeholderText", "Enter password");
        txtPassword.putClientProperty("JTextField.showRevealButton", true);
        rightPanel.add(txtPassword);
        
        // Status Label
        lblStatus = new JLabel("");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(new Color(255, 100, 100));
        lblStatus.setBounds(50, 295, 290, 20);
        rightPanel.add(lblStatus);
        
        // Login and Exit Buttons
        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        btnLogin.setBackground(new Color(30, 100, 180));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBounds(50, 325, 135, 42);
        btnLogin.putClientProperty("JButton.buttonType", "roundRect");
        rightPanel.add(btnLogin);

        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("Segoe UI Semibold", Font.BOLD, 14));
        btnExit.setBackground(new Color(60, 60, 65));
        btnExit.setForeground(new Color(230, 230, 230));
        btnExit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExit.setBounds(205, 325, 135, 42);
        btnExit.putClientProperty("JButton.buttonType", "roundRect");
        rightPanel.add(btnExit);
        
        // Footer Label
        JLabel lblFooter = new JLabel("© 2026 Horizon Campus Malabe. All Rights Reserved.");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblFooter.setForeground(new Color(100, 100, 110));
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        lblFooter.setBounds(50, 400, 290, 20);
        rightPanel.add(lblFooter);
        
        // Action Listener for Login and Exit
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        btnExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Allow Enter key to trigger login
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        
        setContentPane(mainPanel);
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Username and password fields cannot be empty.");
            return;
        }
        
        btnLogin.setEnabled(false);
        lblStatus.setForeground(new Color(100, 200, 255));
        lblStatus.setText("Authenticating credentials...");
        
        // Perform authentication in a background worker thread to prevent UI freezing
        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.authenticate(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        lblStatus.setForeground(new Color(100, 255, 100));
                        lblStatus.setText("Authentication successful! Loading dashboard...");
                        
                        // Open main dashboard after a tiny delay for visual confirmation
                        Timer timer = new Timer(500, e -> {
                            dispose();
                            DashboardFrame dashboard = new DashboardFrame(user);
                            dashboard.setVisible(true);
                        });
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        btnLogin.setEnabled(true);
                        lblStatus.setForeground(new Color(255, 100, 100));
                        lblStatus.setText("Invalid username or password.");
                    }
                } catch (Exception ex) {
                    btnLogin.setEnabled(true);
                    lblStatus.setForeground(new Color(255, 100, 100));
                    lblStatus.setText("Database connection error. Try again.");
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }
}
