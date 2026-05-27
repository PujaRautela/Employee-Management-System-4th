import model.Employee;
import ui.ManagerDashboard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Dialog;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public class tmp_ui_assign {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                Employee manager = new Employee();
                manager.setEmpId(2);
                manager.setName("Test Manager");
                manager.setRole("Manager");
                manager.setUsername("manager");
                manager.setPassword("pw");
                manager.setEmail("m@test.com");
                manager.setSalary(5000);

                ManagerDashboard dash = new ManagerDashboard(manager);

                Field projectIdsField = ManagerDashboard.class.getDeclaredField("projectIds");
                projectIdsField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<Integer> projectIds = (List<Integer>) projectIdsField.get(dash);
                projectIds.clear();
                projectIds.add(3);

                Field projectComboBoxField = ManagerDashboard.class.getDeclaredField("projectComboBox");
                projectComboBoxField.setAccessible(true);
                JComboBox<String> combo = new JComboBox<>(new String[] { "Select a project", "healthcare" });
                projectComboBoxField.set(dash, combo);

                Field assignmentTableField = ManagerDashboard.class.getDeclaredField("assignmentTable");
                assignmentTableField.setAccessible(true);
                DefaultTableModel model = new DefaultTableModel(
                        new String[] { "Employee ID", "Name", "Role", "Current Projects" }, 0);
                model.addRow(new Object[] { 7, "Test Employee", "Employee", "None" });
                JTable table = new JTable(model);
                table.setRowSelectionInterval(0, 0);
                assignmentTableField.set(dash, table);

                Field selectedEmployeeLabelField = ManagerDashboard.class.getDeclaredField("selectedEmployeeLabel");
                selectedEmployeeLabelField.setAccessible(true);
                selectedEmployeeLabelField.set(dash, new JLabel("Selected employee: none"));

                Method refresh = ManagerDashboard.class.getDeclaredMethod("refreshAssignmentTable");
                refresh.setAccessible(true);
                refresh.invoke(dash);

                Method assign = ManagerDashboard.class.getDeclaredMethod("assignSelectedProject",
                        javax.swing.JDialog.class);
                assign.setAccessible(true);
                assign.invoke(dash, new JDialog());

                System.out.println("ui-assign-pass");
                dash.dispose();
            } catch (Throwable t) {
                t.printStackTrace();
            }
        });
    }
}
