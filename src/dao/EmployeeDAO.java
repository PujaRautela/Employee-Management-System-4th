package dao;

import database.DBConnection;
import model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    private final Connection con;

    public EmployeeDAO() {

        con = DBConnection.getConnection();
    }

    private Employee mapEmployee(ResultSet rs) throws SQLException {

        Employee employee = new Employee();
        employee.setEmpId(rs.getInt("emp_id"));
        employee.setName(rs.getString("name"));
        employee.setEmail(rs.getString("email"));
        employee.setRole(rs.getString("role"));
        employee.setUsername(rs.getString("username"));
        employee.setPassword(rs.getString("password"));
        employee.setSalary(rs.getDouble("salary"));
        return employee;
    }

    public Employee login(String username, String password) {

        String query = "SELECT * FROM employees WHERE username=? AND password=?";

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, username);
            pst.setString(2, password);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapEmployee(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to authenticate user.", e);
        }

        return null;
    }

    public List<Employee> getAllEmployees() {

        String query = "SELECT emp_id, name, email, role, username, password, salary FROM employees ORDER BY emp_id";
        List<Employee> employees = new ArrayList<>();

        try (PreparedStatement pst = con.prepareStatement(query);
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                employees.add(mapEmployee(rs));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch employees.", e);
        }

        return employees;
    }

    public void addEmployee(
            String name,
            String email,
            String role,
            String username,
            String password,
            double salary) {

        String query = "INSERT INTO employees(name,email,role,username,password,salary) VALUES(?,?,?,?,?,?)";

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, role);
            pst.setString(4, username);
            pst.setString(5, password);
            pst.setDouble(6, salary);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to add employee.", e);
        }
    }

    public void deleteEmployee(int empId) {

        String query = "DELETE FROM employees WHERE emp_id=?";

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, empId);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete employee.", e);
        }
    }

    public void updateSalary(int empId, double salary) {

        String query = "UPDATE employees SET salary=? WHERE emp_id=?";

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setDouble(1, salary);
            pst.setInt(2, empId);
            pst.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update salary.", e);
        }
    }
}