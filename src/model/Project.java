package model;

public class Project {

    int projectId;
    String projectName;
    String description;

    public Project() {

    }

    public Project(
            int projectId,
            String projectName,
            String description
    ) {

        this.projectId = projectId;
        this.projectName = projectName;
        this.description = description;
    }
}