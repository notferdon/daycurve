package dk.daycurve.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Task {

    private final int id;
    private final int subprojectId;
    private final Integer competencyId;
    private final String name;
    private final BigDecimal estimatedHours;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Task(int id, int subprojectId, Integer competencyId, String name,
                BigDecimal estimatedHours, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.subprojectId = subprojectId;
        this.competencyId = competencyId;
        this.name = name;
        this.estimatedHours = estimatedHours;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() {
        return id;
    }

    public int getSubprojectId() {
        return subprojectId;
    }

    public Integer getCompetencyId() {
        return competencyId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}
