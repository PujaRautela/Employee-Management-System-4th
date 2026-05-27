import dao.ProjectDAO;
import java.sql.ResultSet;

public class tmp_dao_check {
    public static void main(String[] args) {
        try {
            ProjectDAO dao = new ProjectDAO();
            for (int i = 0; i < 5; i++) {
                try (ResultSet rs = dao.getProjects()) {
                    while (rs.next()) {
                        int id = rs.getInt("project_id");
                        String name = rs.getString("project_name");
                    }
                }
                for (int empId : new int[]{4,5,6,7,8}) {
                    try (ResultSet rs = dao.getProjectsForEmployee(empId)) {
                        while (rs.next()) {
                            int projectId = rs.getInt("project_id");
                            String projectName = rs.getString("project_name");
                        }
                    }
                }
                dao.assignProject(7, 3);
            }
            System.out.println("dao-check-pass");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
