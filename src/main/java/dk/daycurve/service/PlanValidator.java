package dk.daycurve.service;

import dk.daycurve.calculator.WorkingDays;
import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class PlanValidator {

    static final int MAX_NAME_LENGTH = 100;
    static final int MAX_PROJECT_YEARS = 5;
    static final LocalDate EARLIEST_DATE = LocalDate.of(2000, 1, 1);
    static final LocalDate LATEST_DATE = LocalDate.of(2100, 12, 31);
    static final BigDecimal MAX_TASK_HOURS = new BigDecimal("999999.99");
    static final BigDecimal MAX_CAPACITY = new BigDecimal("9999.99");

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    public void validateProject(Project project,
                                Map<Integer, BigDecimal> capacities,
                                List<Competency> competencies,
                                List<Subproject> existingSubprojects) {
        requireName(project.getName());
        requireWindow(project.getStartDate(), project.getEndDate());
        if (project.getEndDate().isAfter(project.getStartDate().plusYears(MAX_PROJECT_YEARS))) {
            throw new RuleViolationException(
                    "A project can span at most " + MAX_PROJECT_YEARS + " years.");
        }

        if (capacities.isEmpty()) {
            throw new RuleViolationException("Enter hours per working day for at least one competency.");
        }
        for (Map.Entry<Integer, BigDecimal> entry : capacities.entrySet()) {
            requireKnownCompetency(entry.getKey(), competencies);
            requireHours(entry.getValue(), "Hours per working day", MAX_CAPACITY);
        }

        List<String> outside = new ArrayList<>();
        for (Subproject subproject : existingSubprojects) {
            if (isOutside(subproject.getStartDate(), subproject.getEndDate(),
                    project.getStartDate(), project.getEndDate())) {
                outside.add(subproject.getName());
            }
        }
        if (!outside.isEmpty()) {
            throw new RuleViolationException("These subprojects would fall outside the project window: "
                    + String.join(", ", outside) + ".");
        }
    }

    public void validateSubproject(Subproject subproject, Project parent, List<Task> existingTasks) {
        requireName(subproject.getName());
        requireWindow(subproject.getStartDate(), subproject.getEndDate());
        requireInside("Subproject", subproject.getStartDate(), subproject.getEndDate(),
                "project", parent.getStartDate(), parent.getEndDate());

        List<String> outside = new ArrayList<>();
        for (Task task : existingTasks) {
            if (isOutside(task.getStartDate(), task.getEndDate(),
                    subproject.getStartDate(), subproject.getEndDate())) {
                outside.add(task.getName());
            }
        }
        if (!outside.isEmpty()) {
            throw new RuleViolationException("These tasks would fall outside the subproject window: "
                    + String.join(", ", outside) + ".");
        }
    }

    public void validateTask(Task task, Subproject parent, List<Competency> competencies) {
        requireName(task.getName());
        requireHours(task.getEstimatedHours(), "Estimated hours", MAX_TASK_HOURS);
        requireKnownCompetency(task.getCompetencyId(), competencies);
        requireWindow(task.getStartDate(), task.getEndDate());
        requireInside("Task", task.getStartDate(), task.getEndDate(),
                "subproject", parent.getStartDate(), parent.getEndDate());
        if (WorkingDays.between(task.getStartDate(), task.getEndDate()).isEmpty()) {
            throw new RuleViolationException("The task period " + format(task.getStartDate()) + " to "
                    + format(task.getEndDate()) + " contains no Monday–Friday working day.");
        }
    }

    private void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new RuleViolationException("Name is required.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new RuleViolationException(
                    "Name can be at most " + MAX_NAME_LENGTH + " characters.");
        }
    }

    private void requireWindow(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new RuleViolationException("Start date and end date are required.");
        }
        if (start.isBefore(EARLIEST_DATE) || end.isAfter(LATEST_DATE)) {
            throw new RuleViolationException("Dates must be between " + format(EARLIEST_DATE)
                    + " and " + format(LATEST_DATE) + ".");
        }
        if (end.isBefore(start)) {
            throw new RuleViolationException("End date " + format(end)
                    + " is before start date " + format(start) + ".");
        }
    }

    private void requireHours(BigDecimal hours, String label, BigDecimal maximum) {
        if (hours == null) {
            throw new RuleViolationException(label + " is required.");
        }
        if (hours.signum() <= 0) {
            throw new RuleViolationException(label + " must be greater than 0.");
        }
        if (hours.stripTrailingZeros().scale() > 2) {
            throw new RuleViolationException(label + " can have at most 2 decimals.");
        }
        if (hours.compareTo(maximum) > 0) {
            throw new RuleViolationException(label + " can be at most " + maximum + ".");
        }
    }

    private void requireKnownCompetency(Integer competencyId, List<Competency> competencies) {
        boolean known = competencies.stream()
                .anyMatch(competency -> Integer.valueOf(competency.getId()).equals(competencyId));
        if (!known) {
            throw new RuleViolationException("Choose a competency from the list.");
        }
    }

    private void requireInside(String child, LocalDate start, LocalDate end,
                               String parent, LocalDate parentStart, LocalDate parentEnd) {
        if (start.isBefore(parentStart)) {
            throw new RuleViolationException(child + " starts " + format(start) + ", before its "
                    + parent + " starts " + format(parentStart) + ".");
        }
        if (end.isAfter(parentEnd)) {
            throw new RuleViolationException(child + " ends " + format(end) + ", after its "
                    + parent + " ends " + format(parentEnd) + ".");
        }
    }

    private boolean isOutside(LocalDate start, LocalDate end, LocalDate parentStart, LocalDate parentEnd) {
        return start.isBefore(parentStart) || end.isAfter(parentEnd);
    }

    private String format(LocalDate date) {
        return DATE.format(date);
    }
}
