package ui;

import dao.AttendanceDAO;
import dao.EmployeeDAO;
import dao.ProjectDAO;
import model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ManagerDashboard extends JFrame {

        private final Employee currentUser;
        private final EmployeeDAO employeeDAO = new EmployeeDAO();
        private final AttendanceDAO attendanceDAO = new AttendanceDAO();
        private final ProjectDAO projectDAO = new ProjectDAO();

        private JTable assignmentTable;
        private JComboBox<String> projectComboBox;
        private JLabel selectedEmployeeLabel;
        private final List<Integer> projectIds = new ArrayList<>();

        public ManagerDashboard(Employee currentUser) {

                this.currentUser = currentUser;

                setTitle("Manager Dashboard");
                setSize(940, 620);
                setMinimumSize(new Dimension(820, 560));
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                setLocationRelativeTo(null);
                setLayout(new BorderLayout(16, 16));

                add(buildHeader(), BorderLayout.NORTH);
                add(buildActionPanel(), BorderLayout.CENTER);

                setVisible(true);
        }

        private JPanel buildHeader() {

                JPanel header = new JPanel(new BorderLayout());
                header.setBackground(Color.WHITE);
                header.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

                JLabel title = new JLabel("Manager Workspace");
                title.setFont(new Font("Segoe UI", Font.BOLD, 24));
                title.setForeground(new Color(26, 35, 126));

                JLabel subtitle = new JLabel(
                                "Manager: " + currentUser.getName() + " | Employee ID: " + currentUser.getEmpId());
                subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                subtitle.setForeground(new Color(96, 125, 139));

                header.add(title, BorderLayout.WEST);
                header.add(subtitle, BorderLayout.SOUTH);

                return header;
        }

        private JPanel buildActionPanel() {

                JPanel panel = new JPanel(new GridLayout(1, 4, 18, 18));
                panel.setBackground(new Color(245, 247, 250));
                panel.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

                JButton teamButton = createActionButton("View Team");
                JButton attendanceButton = createActionButton("Attendance Status");
                JButton projectButton = createActionButton("Assign Project");
                JButton addProjectButton = createActionButton("Add Project");

                teamButton.addActionListener(e -> viewTeam());
                attendanceButton.addActionListener(e -> viewAttendanceStatus());
                projectButton.addActionListener(e -> openProjectAssignmentDialog());
                addProjectButton.addActionListener(e -> addProject());

                panel.add(wrapCard("Team", "Review your team members and contacts", teamButton));
                panel.add(wrapCard("Attendance", "See who is Present, Absent, or on Leave today", attendanceButton));
                panel.add(wrapCard("Projects", "Open the assignment board to assign employees to projects",
                                projectButton));
                panel.add(wrapCard("Add Project", "Create a new project and make it available for assignment",
                                addProjectButton));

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

        private void viewTeam() {

                List<Employee> employees = employeeDAO.getAllEmployees();
                DefaultTableModel model = new DefaultTableModel(
                                new String[] { "ID", "Name", "Role", "Email", "Salary" }, 0);

                for (Employee employee : employees) {
                        model.addRow(new Object[] {
                                        employee.getEmpId(),
                                        employee.getName(),
                                        employee.getRole(),
                                        employee.getEmail(),
                                        String.format("$%.2f", employee.getSalary())
                        });
                }

                JTable table = new JTable(model);
                table.setRowHeight(28);
                table.getTableHeader().setReorderingAllowed(false);

                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.setPreferredSize(new Dimension(720, 320));

                JOptionPane.showMessageDialog(this, scrollPane, "Team Overview", JOptionPane.INFORMATION_MESSAGE);
        }

        private void viewAttendanceStatus() {

                List<AttendanceDAO.AttendanceSummary> summaries = attendanceDAO.getAttendanceSummaryForToday();
                DefaultTableModel model = new DefaultTableModel(
                                new String[] { "Employee", "Status", "Check In", "Check Out" }, 0);

                for (AttendanceDAO.AttendanceSummary summary : summaries) {
                        model.addRow(new Object[] {
                                        summary.employeeName,
                                        summary.status,
                                        summary.checkIn == null ? "-" : summary.checkIn,
                                        summary.checkOut == null ? "-" : summary.checkOut
                        });
                }

                JTable table = new JTable(model);
                table.setRowHeight(28);
                table.getTableHeader().setReorderingAllowed(false);

                JScrollPane scrollPane = new JScrollPane(table);
                scrollPane.setPreferredSize(new Dimension(640, 320));

                JOptionPane.showMessageDialog(this, scrollPane, "Attendance Status", JOptionPane.INFORMATION_MESSAGE);
        }

        private void openProjectAssignmentDialog() {

                JDialog dialog = new JDialog(this, "Project Assignment Board", true);
                dialog.setSize(900, 520);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout(16, 16));

                JPanel topPanel = new JPanel(new BorderLayout());
                topPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
                topPanel.setBackground(Color.WHITE);

                JLabel infoLabel = new JLabel(
                                "Select an employee, choose a project, and assign it from the table below.");
                infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                infoLabel.setForeground(new Color(96, 125, 139));

                selectedEmployeeLabel = new JLabel("Selected employee: none");
                selectedEmployeeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                selectedEmployeeLabel.setForeground(new Color(26, 35, 126));

                topPanel.add(infoLabel, BorderLayout.NORTH);
                topPanel.add(selectedEmployeeLabel, BorderLayout.SOUTH);

                assignmentTable = new JTable(createAssignmentModel());
                assignmentTable.setRowHeight(28);
                assignmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                assignmentTable.getTableHeader().setReorderingAllowed(false);
                assignmentTable.getSelectionModel().addListSelectionListener(e -> {
                        if (!e.getValueIsAdjusting()) {
                                updateSelectedEmployeeLabel();
                        }
                });

                JScrollPane tableScroll = new JScrollPane(assignmentTable);
                tableScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 230, 237)));

                projectComboBox = new JComboBox<>();
                loadProjectOptions();
                projectComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                projectComboBox.setPreferredSize(new Dimension(260, 34));

                JButton assignButton = createActionButton("Assign Selected Employee");
                assignButton.addActionListener(e -> assignSelectedProject(dialog));

                JButton refreshButton = new JButton("Refresh List");
                refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
                refreshButton.setBackground(new Color(25, 118, 210));
                refreshButton.setForeground(Color.WHITE);
                refreshButton.setFocusPainted(false);
                refreshButton.setOpaque(true);
                refreshButton.setContentAreaFilled(true);
                refreshButton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
                refreshButton.addActionListener(e -> refreshAssignmentTable());

                JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
                bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
                bottomPanel.add(new JLabel("Project:"));
                bottomPanel.add(projectComboBox);
                bottomPanel.add(assignButton);
                bottomPanel.add(refreshButton);

                refreshAssignmentTable();
                dialog.add(topPanel, BorderLayout.NORTH);
                dialog.add(tableScroll, BorderLayout.CENTER);
                dialog.add(bottomPanel, BorderLayout.SOUTH);
                dialog.setVisible(true);
        }

        private DefaultTableModel createAssignmentModel() {
                return new DefaultTableModel(new String[] { "Employee ID", "Name", "Role", "Current Projects" }, 0);
        }

        private void refreshAssignmentTable() {
                if (assignmentTable == null) {
                        return;
                }

                DefaultTableModel model = (DefaultTableModel) assignmentTable.getModel();
                model.setRowCount(0);

                for (Employee employee : employeeDAO.getAllEmployees()) {
                        model.addRow(new Object[] {
                                        employee.getEmpId(),
                                        employee.getName(),
                                        employee.getRole(),
                                        getCurrentProjectsForEmployee(employee.getEmpId())
                        });
                }

                updateSelectedEmployeeLabel();
        }

        private void loadProjectOptions() {
                projectIds.clear();

                if (projectComboBox != null) {
                        projectComboBox.removeAllItems();
                        projectComboBox.addItem("Select a project");
                }

                try (ResultSet rs = projectDAO.getProjects()) {
                        while (rs.next()) {
                                projectIds.add(rs.getInt("project_id"));
                                if (projectComboBox != null) {
                                        projectComboBox.addItem(rs.getString("project_name"));
                                }
                        }
                } catch (SQLException e) {
                        throw new IllegalStateException("Unable to load projects.", e);
                }
        }

        private void updateSelectedEmployeeLabel() {
                if (selectedEmployeeLabel == null || assignmentTable == null) {
                        return;
                }

                int selectedRow = assignmentTable.getSelectedRow();
                if (selectedRow < 0) {
                        selectedEmployeeLabel.setText("Selected employee: none");
                        return;
                }

                int employeeId = (int) assignmentTable.getValueAt(selectedRow, 0);
                String employeeName = (String) assignmentTable.getValueAt(selectedRow, 1);
                selectedEmployeeLabel.setText("Selected employee: " + employeeName + " (ID: " + employeeId + ")");
        }

        private String getCurrentProjectsForEmployee(int empId) {
                StringBuilder currentProjects = new StringBuilder();

                try (ResultSet rs = projectDAO.getProjectsForEmployee(empId)) {
                        boolean hasRows = false;
                        while (rs.next()) {
                                if (hasRows) {
                                        currentProjects.append(", ");
                                }
                                currentProjects.append(rs.getString("project_name"));
                                hasRows = true;
                        }
                } catch (SQLException e) {
                        throw new IllegalStateException("Unable to fetch project assignments.", e);
                }

                return currentProjects.length() == 0 ? "None" : currentProjects.toString();
        }

        private boolean isProjectAlreadyAssigned(int empId, String projectName) {
                try (ResultSet rs = projectDAO.getProjectsForEmployee(empId)) {
                        while (rs.next()) {
                                if (projectName.equalsIgnoreCase(rs.getString("project_name"))) {
                                        return true;
                                }
                        }
                } catch (SQLException e) {
                        throw new IllegalStateException("Unable to verify current project assignments.", e);
                }

                return false;
        }

        private void assignSelectedProject(JDialog dialog) {
                if (assignmentTable == null || assignmentTable.getSelectedRow() < 0) {
                        JOptionPane.showMessageDialog(dialog, "Please select an employee from the table first.",
                                        "Assign Project", JOptionPane.WARNING_MESSAGE);
                        return;
                }

                int selectedProjectIndex = projectComboBox.getSelectedIndex();
                if (selectedProjectIndex <= 0) {
                        JOptionPane.showMessageDialog(dialog, "Please select a project to assign.",
                                        "Assign Project", JOptionPane.WARNING_MESSAGE);
                        return;
                }

                int empId = (int) assignmentTable.getValueAt(assignmentTable.getSelectedRow(), 0);
                String employeeName = (String) assignmentTable.getValueAt(assignmentTable.getSelectedRow(), 1);
                String projectName = (String) projectComboBox.getSelectedItem();

                if (isProjectAlreadyAssigned(empId, projectName)) {
                        JOptionPane.showMessageDialog(dialog,
                                        "This employee is already assigned to '" + projectName + "'.",
                                        "Assign Project", JOptionPane.INFORMATION_MESSAGE);
                        return;
                }

                int projectId = projectIds.get(selectedProjectIndex - 1);

                try {
                        projectDAO.assignProject(empId, projectId);
                        refreshAssignmentTable();
                        JOptionPane.showMessageDialog(dialog,
                                        "Project assigned successfully to " + employeeName
                                                        + ". The employee will see it on login.",
                                        "Assign Project", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog,
                                        "Unable to assign the project right now. " + ex.getMessage(),
                                        "Assign Project", JOptionPane.ERROR_MESSAGE);
                }
        }

        private void addProject() {
                String projectName = JOptionPane.showInputDialog(this,
                                "Enter project name:", "Add Project", JOptionPane.QUESTION_MESSAGE);

                if (projectName == null) {
                        return;
                }

                projectName = projectName.trim();
                if (projectName.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Project name cannot be empty.", "Add Project",
                                        JOptionPane.WARNING_MESSAGE);
                        return;
                }

                String description = JOptionPane.showInputDialog(this,
                                "Enter project description:", "Add Project", JOptionPane.QUESTION_MESSAGE);

                if (description == null) {
                        return;
                }

                description = description.trim();
                if (description.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Project description cannot be empty.", "Add Project",
                                        JOptionPane.WARNING_MESSAGE);
                        return;
                }

                try {
                        projectDAO.addProject(projectName, description, currentUser.getEmpId());
                        loadProjectOptions();
                        JOptionPane.showMessageDialog(this,
                                        "Project '" + projectName + "' added successfully.",
                                        "Add Project", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                        "Unable to add project right now.", "Add Project",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }
}