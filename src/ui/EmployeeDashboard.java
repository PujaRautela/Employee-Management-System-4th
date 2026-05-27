package ui;

import dao.AttendanceDAO;
import dao.ProjectDAO;
import model.Employee;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDashboard extends JFrame {

    private final Employee currentUser;
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();

    public EmployeeDashboard(Employee currentUser) {

        this.currentUser = currentUser;

        setTitle("Employee Dashboard");
        setSize(760, 520);
        setMinimumSize(new Dimension(680, 460));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildActionPanel(), BorderLayout.CENTER);
        showProjectNotification();

        setVisible(true);
    }

    private JPanel buildHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Welcome, " + currentUser.getName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(26, 35, 126));

        JLabel subtitle = new JLabel("Role: " + currentUser.getRole() + " | Employee ID: " + currentUser.getEmpId());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(96, 125, 139));

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.SOUTH);

        return header;
    }

    private JPanel buildActionPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 18, 18));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        JButton attendanceButton = createActionButton("Mark Attendance");
        JButton salaryButton = createActionButton("View Salary");
        JButton projectsButton = createActionButton("View Projects");

        attendanceButton.addActionListener(e -> markAttendance());
        salaryButton.addActionListener(e -> showSalary());
        projectsButton.addActionListener(e -> showProjects());

        panel.add(wrapCard("Attendance", "Mark your daily check-in", attendanceButton));
        panel.add(wrapCard("Payroll", "Review your salary details", salaryButton));
        panel.add(wrapCard("Projects", "See current assignments", projectsButton));

        return panel;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        UIUtils.stylePrimaryButton(button);
        return button;
    }

    private JPanel wrapCard(String title, String description, JButton button) {

        JPanel card = new JPanel(new BorderLayout(12, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 237)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(26, 35, 126));

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(new Color(96, 125, 139));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        textPanel.setBackground(Color.WHITE);
        textPanel.add(titleLabel);
        textPanel.add(descLabel);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(button, BorderLayout.SOUTH);
        return card;
    }

    private void showProjectNotification() {

        StringBuilder content = new StringBuilder("Project Notification\n\n");

        try (ResultSet rs = projectDAO.getProjectsForEmployee(currentUser.getEmpId())) {
            boolean hasRows = false;

            while (rs.next()) {
                hasRows = true;
                content.append("• ").append(rs.getString("project_name"))
                        .append(" (ID: ").append(rs.getInt("project_id")).append(")\n")
                        .append("  Assigned on: ").append(rs.getDate("assigned_date")).append("\n")
                        .append("  Description: ").append(rs.getString("description")).append("\n\n");
            }

            if (!hasRows) {
                return;
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Unable to load your project notifications.", "Project Notification",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, content.toString(), "Project Notification",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void markAttendance() {

        try {
            attendanceDAO.markAttendance(currentUser.getEmpId());
            JOptionPane.showMessageDialog(this, "Attendance has been recorded successfully.", "Attendance",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to mark attendance right now.", "Attendance",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSalary() {

        JOptionPane.showMessageDialog(this,
                "Salary details\n\nEmployee: " + currentUser.getName() + "\nCurrent salary: "
                        + String.format("$%.2f", currentUser.getSalary()),
                "Salary Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showProjects() {

        StringBuilder content = new StringBuilder("Assigned Projects\n\n");

        try (ResultSet rs = projectDAO.getProjectsForEmployee(currentUser.getEmpId())) {
            boolean hasRows = false;

            while (rs.next()) {
                hasRows = true;
                content.append("• ").append(rs.getString("project_name"))
                        .append(" (ID: ").append(rs.getInt("project_id")).append(")\n")
                        .append("  Assigned on: ").append(rs.getDate("assigned_date")).append("\n")
                        .append("  Description: ").append(rs.getString("description")).append("\n\n");
            }

            if (!hasRows) {
                content.append("No projects assigned yet.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Unable to fetch your projects.", "Projects",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, content.toString(), "Projects", JOptionPane.INFORMATION_MESSAGE);
    }
}