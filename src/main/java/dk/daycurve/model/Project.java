package dk.daycurve.model;

import java.time.LocalDate;

public class Project {

    private final int id;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Project(int id, String name, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}
