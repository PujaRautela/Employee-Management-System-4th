package ui;

import dao.EmployeeDAO;
import model.Employee;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = new JButton("Secure Login");

    public LoginFrame() {

        setTitle("Employee Management System");
        setSize(960, 560);
        setMinimumSize(new Dimension(860, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeroPanel(), BorderLayout.WEST);
        add(buildLoginPanel(), BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        setVisible(true);
    }

    private JPanel buildHeroPanel() {

        JPanel panel = new JPanel();
        panel.setBackground(new Color(26, 35, 126));
        panel.setPreferredSize(new Dimension(420, 0));
        panel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 36, 18, 36);

        JLabel title = new JLabel("Employee Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Role-based dashboards for HR, managers, and employees.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(224, 224, 255));

        JLabel bullets = new JLabel(
                "<html>• Secure access for all teams<br>• Attendance tracking<br>• Project assignment and payroll updates</html>");
        bullets.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        bullets.setForeground(Color.WHITE);

        gbc.gridy = 0;
        panel.add(title, gbc);
        gbc.gridy = 1;
        panel.add(subtitle, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(24, 36, 0, 36);
        panel.add(bullets, gbc);

        return panel;
    }

    private JPanel buildLoginPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 247, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 36, 12, 36);

        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(26, 35, 126));

        JLabel subtitle = new JLabel("Use your username and password to continue.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(96, 125, 139));

        styleField(usernameField);
        styleField(passwordField);

        usernameField.setToolTipText("Enter your username");
        passwordField.setToolTipText("Enter your password");

        UIUtils.stylePrimaryButton(loginButton);
        System.out.println("[DEBUG] Login button background: " + loginButton.getBackground());
        // slightly smaller padding for the login button
        loginButton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        loginButton.addActionListener(e -> login());

        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(title, gbc);
        gbc.gridy = 1;
        panel.add(subtitle, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(30, 36, 8, 36);
        panel.add(new JLabel("Username"), gbc);
        gbc.gridy = 3;
        panel.add(usernameField, gbc);
        gbc.gridy = 4;
        panel.add(new JLabel("Password"), gbc);
        gbc.gridy = 5;
        panel.add(passwordField, gbc);
        gbc.gridy = 6;
        gbc.insets = new Insets(28, 36, 0, 36);
        panel.add(loginButton, gbc);

        return panel;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(187, 199, 208)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        field.setPreferredSize(new Dimension(320, 44));
    }

    public void login() {

        String username = usernameField.getText().trim();
        String password = String.valueOf(passwordField.getPassword()).trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your username.", "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your password.", "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EmployeeDAO dao = new EmployeeDAO();
        Employee employee = dao.login(username, password);

        if (employee == null) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();

        if ("HR".equalsIgnoreCase(employee.getRole())) {
            new HRDashboard(employee);
        } else if ("Manager".equalsIgnoreCase(employee.getRole())) {
            new ManagerDashboard(employee);
        } else {
            new EmployeeDashboard(employee);
        }
    }
}