package lms.gui;

import lms.model.Person;
import lms.util.DataStore;
import lms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginFrame — entry point GUI for the LMS application.
 * Demonstrates GUI design using Java Swing.
 * SDG 4: Secure login ensures access to quality education resources.
 */
public class LoginFrame extends JFrame {

    private JTextField     emailField;
    private JPasswordField passwordField;
    private JLabel         statusLabel;

    public LoginFrame() {
        setTitle("EduTrack LMS — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        // Split layout: left branding, right form
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildBrandPanel());
        root.add(buildFormPanel());
        setContentPane(root);
    }

    /** Left panel — branding / SDG message */
    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.PRIMARY);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(8, 0, 8, 0);

        // App icon / logo placeholder
        JLabel icon = new JLabel("🎓");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(icon, gbc);

        JLabel appName = new JLabel("EduTrack LMS");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 30));
        appName.setForeground(Color.WHITE);
        panel.add(appName, gbc);

        JLabel tagline = new JLabel("<html><center>Empowering Quality Education<br>for Everyone — SDG 4</center></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagline.setForeground(new Color(0xBDD5EE));
        tagline.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(tagline, gbc);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x3A5F8F));
        sep.setPreferredSize(new Dimension(200, 1));
        panel.add(sep, gbc);

        // SDG badges
        String[] features = { "📚  Course Management", "🎯  Grade Tracking", "👩‍🏫  Lecturer Portal", "📊  Academic Reports" };
        for (String f : features) {
            JLabel fl = new JLabel(f);
            fl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            fl.setForeground(new Color(0xCCDDEE));
            panel.add(fl, gbc);
        }

        return panel;
    }

    /** Right panel — login form */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.weightx = 1.0;

        // Title
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(UITheme.PRIMARY);
        panel.add(title, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(sub, gbc);

        gbc.gridy++;
        panel.add(Box.createVerticalStrut(10), gbc);

        // Email
        gbc.gridy++;
        panel.add(UITheme.label("Email Address"), gbc);
        gbc.gridy++;
        emailField = UITheme.styledField(25);
        emailField.setPreferredSize(new Dimension(300, 40));
        panel.add(emailField, gbc);

        // Password
        gbc.gridy++;
        panel.add(UITheme.label("Password"), gbc);
        gbc.gridy++;
        passwordField = UITheme.styledPasswordField(25);
        passwordField.setPreferredSize(new Dimension(300, 40));
        panel.add(passwordField, gbc);

        gbc.gridy++;
        panel.add(Box.createVerticalStrut(6), gbc);

        // Login button
        gbc.gridy++;
        JButton loginBtn = UITheme.primaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(300, 42));
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(loginBtn, gbc);

        // Status label
        gbc.gridy++;
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(statusLabel, gbc);

        gbc.gridy++;
        JLabel hint = new JLabel("<html><center><small>Default Admin: admin@lms.edu / admin123</small></center></html>");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(hint, gbc);

        // Actions
        loginBtn.addActionListener(e -> handleLogin());
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin(); }
        });

        return panel;
    }

    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter email and password.");
            return;
        }

        // Runtime polymorphism — authenticate returns Person superclass reference
        Person user = DataStore.authenticate(email, password);

        if (user == null) {
            statusLabel.setText("Invalid email or password. Please try again.");
            passwordField.setText("");
            return;
        }

        // Open appropriate dashboard based on role (polymorphism in action)
        statusLabel.setText("Logging in...");
        SwingUtilities.invokeLater(() -> {
            dispose();
            switch (user.getRole()) {
                case "Admin":
                    new AdminDashboard(user);
                    break;
                case "Lecturer":
                    new LecturerDashboard(user);
                    break;
                case "Student":
                    new StudentDashboard(user);
                    break;
            }
        });
    }
}
