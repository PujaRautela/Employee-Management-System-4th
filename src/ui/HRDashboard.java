package ui;

import dao.EmployeeDAO;
import model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HRDashboard extends JFrame {

        private final Employee currentUser;
        private final EmployeeDAO employeeDAO = new EmployeeDAO();

        public HRDashboard(Employee currentUser) {

                this.currentUser = currentUser;

                setTitle("HR Dashboard");
                setSize(940, 620);
                setMinimumSize(new Dimension(780, 520));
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

                JLabel title = new JLabel("HR Control Center");
                title.setFont(new Font("Segoe UI", Font.BOLD, 24));
                title.setForeground(new Color(26, 35, 126));

                JLabel subtitle = new JLabel(
                                "HR: " + currentUser.getName() + " | Employee ID: " + currentUser.getEmpId());
                subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                subtitle.setForeground(new Color(96, 125, 139));

                header.add(title, BorderLayout.WEST);
                header.add(subtitle, BorderLayout.SOUTH);

                return header;
        }

        private JPanel buildActionPanel() {

                JPanel panel = new JPanel(new GridLayout(2, 2, 18, 18));
                panel.setBackground(new Color(245, 247, 250));
                panel.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

                JButton addButton = createActionButton("Add Employee");
                JButton deleteButton = createActionButton("Delete Employee");
                JButton salaryButton = createActionButton("Update Salary");
                JButton directoryButton = createActionButton("Employee Directory");

                addButton.addActionListener(e -> addEmployee());
                deleteButton.addActionListener(e -> deleteEmployee());
                salaryButton.addActionListener(e -> updateSalary());
                directoryButton.addActionListener(e -> showEmployeeDirectory());

                panel.add(wrapCard("Add", "Create a new employee record", addButton));
                panel.add(wrapCard("Remove", "Delete an employee by ID", deleteButton));
                panel.add(wrapCard("Payroll", "Update monthly salary", salaryButton));
                panel.add(wrapCard("Directory", "Review employees grouped by department", directoryButton));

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

        private void addEmployee() {

                JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
                form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                JTextField nameField = addTextField(form, "Name");
                JTextField emailField = addTextField(form, "Email");
                JTextField roleField = addTextField(form, "Department / Role");
                JTextField usernameField = addTextField(form, "Username");
                JTextField passwordField = addTextField(form, "Password");
                JTextField salaryField = addTextField(form, "Salary");

                int result = JOptionPane.showConfirmDialog(this, form, "Add Employee", JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.PLAIN_MESSAGE);

                if (result != JOptionPane.OK_OPTION) {
                        return;
                }

                try {
                        String name = nameField.getText().trim();
                        String email = emailField.getText().trim();
                        String role = roleField.getText().trim();
                        String username = usernameField.getText().trim();
                        String password = passwordField.getText().trim();
                        double salary = Double.parseDouble(salaryField.getText().trim());

                        if (name.isEmpty() || email.isEmpty() || role.isEmpty() || username.isEmpty()
                                        || password.isEmpty()) {
                                JOptionPane.showMessageDialog(this, "All fields are required.", "Add Employee",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        if (!isValidName(name)) {
                                JOptionPane.showMessageDialog(this,
                                                "Name must contain letters only and can include spaces.",
                                                "Add Employee",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        if (!isValidGmail(email)) {
                                JOptionPane.showMessageDialog(this,
                                                "Email must be a valid Gmail address ending in @gmail.com.",
                                                "Add Employee",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }

                        employeeDAO.addEmployee(name, email, role, username, password, salary);
                        JOptionPane.showMessageDialog(this, "Employee added successfully.", "Add Employee",
                                        JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Enter a valid salary amount.", "Add Employee",
                                        JOptionPane.WARNING_MESSAGE);
                } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Unable to add the employee right now.", "Add Employee",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        private void deleteEmployee() {

                String empIdText = JOptionPane.showInputDialog(this, "Enter employee ID to delete:", "Delete Employee",
                                JOptionPane.QUESTION_MESSAGE);

                if (empIdText == null || empIdText.trim().isEmpty()) {
                        return;
                }

                try {
                        int empId = Integer.parseInt(empIdText.trim());
                        employeeDAO.deleteEmployee(empId);
                        JOptionPane.showMessageDialog(this, "Employee deleted successfully.", "Delete Employee",
                                        JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Please enter a valid employee ID.", "Delete Employee",
                                        JOptionPane.WARNING_MESSAGE);
                } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Unable to delete the employee right now.",
                                        "Delete Employee", JOptionPane.ERROR_MESSAGE);
                }
        }

        private void updateSalary() {

                JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
                form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                JTextField empIdField = addTextField(form, "Employee ID");
                JTextField salaryField = addTextField(form, "Salary");

                int result = JOptionPane.showConfirmDialog(this, form, "Update Salary", JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.PLAIN_MESSAGE);

                if (result != JOptionPane.OK_OPTION) {
                        return;
                }

                try {
                        int empId = Integer.parseInt(empIdField.getText().trim());
                        double salary = Double.parseDouble(salaryField.getText().trim());
                        employeeDAO.updateSalary(empId, salary);
                        JOptionPane.showMessageDialog(this, "Salary updated successfully.", "Update Salary",
                                        JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Update Salary",
                                        JOptionPane.WARNING_MESSAGE);
                } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Unable to update salary right now.", "Update Salary",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        private void showEmployeeDirectory() {

                List<Employee> employees = employeeDAO.getAllEmployees();
                Map<String, DefaultTableModel> groupedModels = new LinkedHashMap<>();

                for (Employee employee : employees) {
                        String department = employee.getRole() == null || employee.getRole().isBlank() ? "Unassigned"
                                        : employee.getRole();
                        groupedModels.computeIfAbsent(department,
                                        key -> new DefaultTableModel(new Object[] { "Employee ID", "Name", "Email",
                                                        "Username", "Salary" }, 0));

                        groupedModels.get(department).addRow(new Object[] {
                                        employee.getEmpId(),
                                        employee.getName(),
                                        employee.getEmail(),
                                        employee.getUsername(),
                                        String.format("$%.2f", employee.getSalary())
                        });
                }

                JDialog dialog = new JDialog(this, "Department-wise Employee Portal", true);
                dialog.setSize(900, 520);
                dialog.setLocationRelativeTo(this);
                dialog.setLayout(new BorderLayout(10, 10));

                JTabbedPane tabs = new JTabbedPane();

                if (groupedModels.isEmpty()) {
                        tabs.addTab("No Employees", new JLabel("No employees found."));
                } else {
                        for (Map.Entry<String, DefaultTableModel> entry : groupedModels.entrySet()) {
                                JTable table = new JTable(entry.getValue());
                                table.setRowHeight(28);
                                table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                                table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
                                table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                                JScrollPane scrollPane = new JScrollPane(table);
                                tabs.addTab(entry.getKey(), scrollPane);
                        }
                }

                dialog.add(tabs, BorderLayout.CENTER);
                dialog.setVisible(true);
        }

        private boolean isValidName(String name) {
                return name.matches("^[A-Za-z]+(?: [A-Za-z]+)*$");
        }

        private boolean isValidGmail(String email) {
                return email.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$");
        }

        private JTextField addTextField(JPanel form, String labelText) {

                form.add(new JLabel(labelText));
                JTextField field = new JTextField();
                field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                field.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(187, 199, 208)),
                                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
                form.add(field);
                return field;
        }
}