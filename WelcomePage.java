package visitormanagement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class WelcomePage extends JFrame {

    public WelcomePage() {
        setTitle("🏢 Visitor Management System");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // === Header ===
        JLabel title = new JLabel("Visitor Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(52, 73, 94));
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // === Buttons ===
        JButton btnAdminLogin = new JButton("🔐 Admin Login");
        JButton btnSignUp = new JButton("📝 Sign Up");
        JButton btnExit = new JButton("❌ Exit");

        btnAdminLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSignUp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnExit.setFont(new Font("Segoe UI", Font.BOLD, 16));

        styleButton(btnAdminLogin, new Color(52, 152, 219)); // Blue
        styleButton(btnSignUp, new Color(46, 204, 113));      // Green
        styleButton(btnExit, new Color(231, 76, 60));         // Red

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 1, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(40, 100, 100, 100));
        buttonPanel.add(btnAdminLogin);
        buttonPanel.add(btnSignUp);
        buttonPanel.add(btnExit);
        add(buttonPanel, BorderLayout.CENTER);

        // === Actions ===
        btnAdminLogin.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
            dispose(); // close WelcomePage
        });

        btnSignUp.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new SignupPage().setVisible(true));
            dispose(); // close WelcomePage
        });

        btnExit.addActionListener(e -> System.exit(0));
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 50));

        // Optional hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomePage().setVisible(true));
    }
}
