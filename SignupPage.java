package visitormanagement;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Simple signup page for new admin users.
 * Adds user into `users` table.
 */
public class SignupPage extends JFrame {

    private JTextField tfUsername;
    private JPasswordField pfPassword;
    private JButton btnSignup, btnBack;
    private Connection conn;

    public SignupPage() {
        setTitle("Admin Signup - Visitor Management");
        setSize(420, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 250));

        // ✅ Handle possible SQL exception properly
        try {
            conn = DBConnection.getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        // 🏷️ Title Label
        JLabel lblTitle = new JLabel("Create Admin Account", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        lblTitle.setForeground(new Color(33, 70, 120));
        add(lblTitle, BorderLayout.NORTH);

        // 🧾 Form Panel
        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        tfUsername = new JTextField();
        tfUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        pfPassword = new JPasswordField();
        pfPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnSignup = new JButton("Sign Up");
        btnSignup.setBackground(new Color(46, 134, 222));
        btnSignup.setForeground(Color.WHITE);
        btnSignup.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSignup.setFocusPainted(false);

        btnBack = new JButton("Back to Login");
        btnBack.setBackground(Color.WHITE);
        btnBack.setForeground(new Color(46, 134, 222));
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBack.setBorderPainted(false);
        btnBack.setFocusPainted(false);

        formPanel.add(new JLabel("Username:"));
        formPanel.add(tfUsername);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(pfPassword);
        formPanel.add(btnSignup);
        add(formPanel, BorderLayout.CENTER);
        add(btnBack, BorderLayout.SOUTH);

        // 🔘 Button Actions
        btnSignup.addActionListener(e -> signupUser());
        btnBack.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
    }

    /**
     * Inserts a new user into the database
     */
    private void signupUser() {
        String username = tfUsername.getText().trim();
        String password = String.valueOf(pfPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String sql = "INSERT INTO users(username, password) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Admin account created successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            new LoginPage().setVisible(true);

        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this,
                    "Username already exists. Please choose another.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SignupPage().setVisible(true));
    }
}
