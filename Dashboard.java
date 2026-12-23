package visitormanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.knowm.xchart.*;
import org.knowm.xchart.style.CategoryStyler;
import org.knowm.xchart.style.PieStyler;

public class Dashboard extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final JLabel lblClock;
    private final String currentUser;
    private JPanel analyticsPanel; // To refresh charts when opening analytics

    public Dashboard(String username) {
        this.currentUser = username;

        setTitle("Visitor Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setPreferredSize(new Dimension(220, getHeight()));
        sidePanel.setBackground(new Color(20, 40, 80));

        addSideButton(sidePanel, "Dashboard");
        addSideButton(sidePanel, "Visitors");
        addSideButton(sidePanel, "Analytics");
        addSideButton(sidePanel, "Settings");
        addSideButton(sidePanel, "Logout");

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        cardPanel.add(createDashboardPanel(), "Dashboard");
        cardPanel.add(createVisitorsPanel(), "Visitors");

        analyticsPanel = createAnalyticsPanel();
        cardPanel.add(analyticsPanel, "Analytics");
        cardPanel.add(createSettingsPanel(), "Settings");

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(10, 30, 70));
        JLabel lblTitle = new JLabel("Visitor Management System", SwingConstants.LEFT);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblClock = new JLabel();
        lblClock.setForeground(Color.WHITE);
        lblClock.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblClock, BorderLayout.EAST);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        new javax.swing.Timer(1000, e ->
                lblClock.setText(new SimpleDateFormat("EEE, hh:mm:ss a").format(new java.util.Date()))
        ).start();

        add(sidePanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // Sidebar button
    private void addSideButton(JPanel sidePanel, String name) {
        JButton btn = new JButton(name);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btn.setBackground(new Color(25, 60, 120));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            if (name.equals("Logout")) {
                dispose();
                new LoginPage();
            } else if (name.equals("Analytics")) {
                // Refresh analytics only when clicked
                analyticsPanel = createAnalyticsPanel();
                cardPanel.add(analyticsPanel, "Analytics");
                cardLayout.show(cardPanel, "Analytics");
            } else {
                cardLayout.show(cardPanel, name);
            }
        });

        sidePanel.add(Box.createVerticalStrut(10));
        sidePanel.add(btn);
    }

    // Dashboard stats
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBackground(new Color(10, 30, 70));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.add(createStatCard("Today's Visitors", countTodayVisitors()));
        panel.add(createStatCard("Active Visitors", countActiveVisitors()));
        panel.add(createStatCard("Total Visitors", countAllVisitors()));
        panel.add(createStatCard("Most Active Day", getMostActiveDay()));
        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(30, 60, 120, 160));
        card.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        JLabel lbl1 = new JLabel(title, SwingConstants.CENTER);
        lbl1.setForeground(Color.WHITE);
        JLabel lbl2 = new JLabel(value, SwingConstants.CENTER);
        lbl2.setForeground(Color.CYAN);
        lbl2.setFont(new Font("Segoe UI", Font.BOLD, 28));
        card.add(lbl1, BorderLayout.NORTH);
        card.add(lbl2, BorderLayout.CENTER);
        return card;
    }

    // Stats from DB
    private String countTodayVisitors() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM visitors WHERE DATE(checkin_time)=CURDATE()");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) { return "0"; }
    }

    private String countActiveVisitors() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM visitors WHERE checkout_time IS NULL");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) { return "0"; }
    }

    private String countAllVisitors() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM visitors");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) { return "0"; }
    }

    private String getMostActiveDay() {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT DAYNAME(checkin_time) AS day, COUNT(*) AS total FROM visitors GROUP BY day ORDER BY total DESC LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString("day") : "N/A";
        } catch (Exception e) { return "N/A"; }
    }

    // Visitors Panel
    private JPanel createVisitorsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 50, 100));

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Contact", "Purpose", "Check-In", "Check-Out"}, 0);
        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        JButton add = new JButton("Add Visitor");
        JButton out = new JButton("Check Out");
        JButton del = new JButton("Delete");
        JButton ref = new JButton("Refresh");

        JPanel btnPanel = new JPanel();
        btnPanel.add(add); btnPanel.add(out); btnPanel.add(del); btnPanel.add(ref);
        panel.add(btnPanel, BorderLayout.SOUTH);

        ref.addActionListener(e -> loadVisitors(model));
        add.addActionListener(e -> addVisitor(model));
        del.addActionListener(e -> deleteVisitor(model, table));
        out.addActionListener(e -> checkoutVisitor(model, table));

        loadVisitors(model);
        return panel;
    }

    private void loadVisitors(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM visitors ORDER BY checkin_time DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("name"), rs.getString("contact"),
                        rs.getString("purpose"), rs.getString("checkin_time"),
                        rs.getString("checkout_time") == null ? "Not Checked Out" : rs.getString("checkout_time")
                });
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }

    private void addVisitor(DefaultTableModel model) {
        JTextField n = new JTextField(), c = new JTextField(), p = new JTextField();
        Object[] fields = {"Name:", n, "Contact:", c, "Purpose:", p};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Visitor", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO visitors (name, contact, purpose, checkin_time) VALUES (?, ?, ?, NOW())")) {
                ps.setString(1, n.getText());
                ps.setString(2, c.getText());
                ps.setString(3, p.getText());
                ps.executeUpdate();
                loadVisitors(model);
            } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
        }
    }

    private void deleteVisitor(DefaultTableModel model, JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM visitors WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadVisitors(model);
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }

    private void checkoutVisitor(DefaultTableModel model, JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE visitors SET checkout_time=NOW() WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadVisitors(model);
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }

    // Analytics (only refreshed on click)
    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBackground(new Color(230, 235, 250));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Visitors per Day ---
        Map<String, Integer> visitorCount = new LinkedHashMap<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (String d : days) visitorCount.put(d, 0);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT DAYNAME(checkin_time) AS day, COUNT(*) AS cnt FROM visitors GROUP BY DAYNAME(checkin_time)")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String day = rs.getString("day");
                if (day != null && visitorCount.containsKey(day.substring(0, 3))) {
                    visitorCount.put(day.substring(0, 3), rs.getInt("cnt"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading analytics: " + e.getMessage());
        }

        CategoryChart barChart = new CategoryChartBuilder()
                .width(600)
                .height(400)
                .title("Visitors per Day")
                .xAxisTitle("Day")
                .yAxisTitle("Count")
                .build();
        barChart.getStyler().setLegendVisible(false);
        barChart.addSeries("Visitors", new ArrayList<>(visitorCount.keySet()), new ArrayList<>(visitorCount.values()));

        // --- Check-in vs Check-out ---
        int checkedIn = 0, checkedOut = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT checkout_time FROM visitors")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                if (rs.getTimestamp("checkout_time") == null) checkedIn++; else checkedOut++;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error loading pie chart: " + e.getMessage());
        }

        PieChart pieChart = new PieChartBuilder().width(400).height(400).title("Check-in vs Check-out").build();
        pieChart.addSeries("Checked In", checkedIn);
        pieChart.addSeries("Checked Out", checkedOut);
        pieChart.getStyler().setLegendVisible(true);

        panel.add(new XChartPanel<>(barChart));
        panel.add(new XChartPanel<>(pieChart));
        return panel;
    }

    // Settings
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        JButton changePass = new JButton("Change Password");
        panel.add(changePass, gbc);
        changePass.addActionListener(e -> changePassword());
        return panel;
    }

    private void changePassword() {
        JPasswordField oldPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();
        Object[] fields = {"Old Password:", oldPass, "New Password:", newPass};
        if (JOptionPane.showConfirmDialog(this, fields, "Change Password", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            try (Connection c = DBConnection.getConnection()) {
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE users SET password=? WHERE username=? AND password=?");
                ps.setString(1, new String(newPass.getPassword()));
                ps.setString(2, currentUser);
                ps.setString(3, new String(oldPass.getPassword()));
                int rows = ps.executeUpdate();
                if (rows > 0)
                    JOptionPane.showMessageDialog(this, "Password changed!");
                else
                    JOptionPane.showMessageDialog(this, "Incorrect old password!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }
}
