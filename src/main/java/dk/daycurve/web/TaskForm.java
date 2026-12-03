package dk.daycurve.web;

import dk.daycurve.model.Task;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TaskForm {

    private String name;
    private Integer competencyId;
    private BigDecimal estimatedHours;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    public static TaskForm of(Task task) {
        TaskForm form = new TaskForm();
        form.name = task.getName();
        form.competencyId = task.getCompetencyId();
        form.estimatedHours = task.getEstimatedHours();
        form.startDate = task.getStartDate();
        form.endDate = task.getEndDate();
        return form;
    }

    public Task toTask(int id, int subprojectId) {
        return new Task(id, subprojectId, competencyId, name == null ? null : name.strip(),
                estimatedHours, startDate, endDate);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCompetencyId() {
        return competencyId;
    }

    public void setCompetencyId(Integer competencyId) {
        this.competencyId = competencyId;
    }

    public BigDecimal getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(BigDecimal estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
