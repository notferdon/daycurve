package dk.daycurve.web;

import dk.daycurve.model.Project;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProjectForm {

    private String name;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private Map<Integer, BigDecimal> capacities = new LinkedHashMap<>();

    public static ProjectForm of(Project project, Map<Integer, BigDecimal> capacities) {
        ProjectForm form = new ProjectForm();
        form.name = project.getName();
        form.startDate = project.getStartDate();
        form.endDate = project.getEndDate();
        form.capacities.putAll(capacities);
        return form;
    }

    public Project toProject(int id) {
        return new Project(id, name == null ? null : name.strip(), startDate, endDate);
    }

    public Map<Integer, BigDecimal> enteredCapacities() {
        Map<Integer, BigDecimal> entered = new LinkedHashMap<>();
        capacities.forEach((competencyId, hours) -> {
            if (hours != null) {
                entered.put(competencyId, hours);
            }
        });
        return entered;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Map<Integer, BigDecimal> getCapacities() {
        return capacities;
    }

    public void setCapacities(Map<Integer, BigDecimal> capacities) {
        this.capacities = capacities;
    }
}
