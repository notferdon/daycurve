package dk.daycurve.model;

import java.time.LocalDate;

public class Subproject {

    private final int id;
    private final int projectId;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Subproject(int id, int projectId, String name, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.projectId = projectId;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() {
        return id;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}
