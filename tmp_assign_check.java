import dao.ProjectDAO;

public class tmp_assign_check {
    public static void main(String[] args) {
        try {
            ProjectDAO dao = new ProjectDAO();
            dao.assignProject(7, 3);
            System.out.println("assigned");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
