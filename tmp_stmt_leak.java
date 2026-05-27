import dao.ProjectDAO;
import java.sql.ResultSet;

public class tmp_stmt_leak {
    public static void main(String[] args) throws Exception {
        ProjectDAO dao = new ProjectDAO();
        for (int i = 0; i < 100; i++) {
            try (ResultSet rs = dao.getProjectsForEmployee(4)) {
                while (rs.next()) {
                    rs.getString("project_name");
                }
            }
        }
        System.out.println("done");
    }
}
