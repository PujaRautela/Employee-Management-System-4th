package dao;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProjectDAO {

    private final Connection con;

    public ProjectDAO() {

        con = DBConnection.getConnection();
    }

    public ResultSet getProjects() {

        String query = "SELECT project_id, project_name, description, manager_id FROM projects ORDER BY project_id";

        try {
            PreparedStatement pst = con.prepareStatement(query);
            return pst.executeQuery();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch projects.", e);
        }
    }

    public ResultSet getProjectsForEmployee(int empId) {

        String query = "SELECT p.project_id, p.project_name, p.description, ep.assigned_date " +
                "FROM projects p JOIN employee_project ep ON ep.project_id = p.project_id " +
                "WHERE ep.emp_id=? ORDER BY ep.assigned_date DESC";

        try {
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, empId);
            return pst.executeQuery();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch assigned projects.", e);
        }
    }

    public void addProject(String projectName, String description, int managerId) {

        String query = "INSERT INTO projects(project_name, description, manager_id) VALUES (?, ?, ?)";

        try (PreparedStatement pst = con.prepareStatement(query)) {
            pst.setString(1, projectName);
            pst.setString(2, description);
            pst.setInt(3, managerId);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to add project.", e);
        }
    }

    public void assignProject(int empId, int projectId) {

        String existsQuery = "SELECT 1 FROM employee_project WHERE emp_id=? AND project_id=?";
        String insertQuery = "INSERT INTO employee_project(emp_id, project_id, assigned_date) VALUES (?, ?, CURDATE())";

        try (PreparedStatement exists = con.prepareStatement(existsQuery)) {
            exists.setInt(1, empId);
            exists.setInt(2, projectId);

            try (ResultSet rs = exists.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }

            try (PreparedStatement insert = con.prepareStatement(insertQuery)) {
                insert.setInt(1, empId);
                insert.setInt(2, projectId);
                insert.executeUpdate();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to assign project.", e);
        }
    }
}