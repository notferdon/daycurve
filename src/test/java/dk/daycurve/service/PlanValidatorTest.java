package dk.daycurve.service;

import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanValidatorTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 2);
    private static final LocalDate END = LocalDate.of(2026, 3, 13);

    private final PlanValidator validator = new PlanValidator();
    private final List<Competency> competencies = List.of(new Competency(1, "Backend"));
    private final Project project = new Project(1, "Project", START, END);
    private final Subproject subproject = new Subproject(1, 1, "Subproject", START, END);

    @Test
    void validProjectSubprojectAndTaskPass() {
        assertDoesNotThrow(() -> validator.validateProject(project, capacity("8"), competencies,
                List.of(subproject)));
        assertDoesNotThrow(() -> validator.validateSubproject(subproject, project,
                List.of(task("10", START, END))));
        assertDoesNotThrow(() -> validator.validateTask(task("0.01", START, START), subproject,
                competencies));
    }

    @Test
    void nameIsRequiredAndLimited() {
        assertRejected("Name is required",
                () -> validator.validateProject(new Project(1, "  ", START, END), capacity("8"),
                        competencies, List.of()));
        assertRejected("at most 100",
                () -> validator.validateProject(new Project(1, "x".repeat(101), START, END),
                        capacity("8"), competencies, List.of()));
    }

    @Test
    void datesAreRequiredAndInOrder() {
        assertRejected("required",
                () -> validator.validateTask(task("1", null, END), subproject, competencies));
        assertRejected("before start date",
                () -> validator.validateTask(task("1", END, START), subproject, competencies));
    }

    @Test
    void projectWindowIsLimited() {
        Project tooLong = new Project(1, "Long", START, START.plusYears(6));

        assertRejected("at most 5 years", () -> validator.validateProject(tooLong, capacity("8"),
                competencies, List.of()));
    }

    @Test
    void hoursMustBePositiveWithAtMostTwoDecimals() {
        assertRejected("greater than 0",
                () -> validator.validateTask(task("0", START, END), subproject, competencies));
        assertRejected("greater than 0",
                () -> validator.validateTask(task("-1", START, END), subproject, competencies));
        assertRejected("at most 2 decimals",
                () -> validator.validateTask(task("1.001", START, END), subproject, competencies));
        assertRejected("at most 999999.99",
                () -> validator.validateTask(task("1000000", START, END), subproject, competencies));
    }

    @Test
    void capacityIsRequiredAndPositive() {
        assertRejected("at least one competency",
                () -> validator.validateProject(project, Map.of(), competencies, List.of()));
        assertRejected("greater than 0",
                () -> validator.validateProject(project, capacity("0"), competencies, List.of()));
        assertRejected("from the list",
                () -> validator.validateProject(project, Map.of(99, BigDecimal.ONE), competencies,
                        List.of()));
    }

    @Test
    void taskNeedsAKnownCompetency() {
        Task unknown = new Task(1, 1, null, "Task", BigDecimal.ONE, START, END);

        assertRejected("from the list",
                () -> validator.validateTask(unknown, subproject, competencies));
    }

    @Test
    void taskNeedsAWorkingDay() {
        LocalDate saturday = LocalDate.of(2026, 3, 7);

        assertRejected("no Monday–Friday working day", () -> validator.validateTask(
                task("1", saturday, saturday.plusDays(1)), subproject, competencies));
    }

    @Test
    void taskMustLieInsideItsSubprojectAndNamesBothDates() {
        Task late = task("1", START, END.plusDays(7));

        assertRejected("Task ends 20 Mar 2026, after its subproject ends 13 Mar 2026.",
                () -> validator.validateTask(late, subproject, competencies));
        assertRejected("before its subproject starts", () -> validator.validateTask(
                task("1", START.minusDays(1), END), subproject, competencies));
    }

    @Test
    void subprojectMustLieInsideItsProject() {
        Subproject early = new Subproject(1, 1, "Early", START.minusDays(3), END);

        assertRejected("before its project starts",
                () -> validator.validateSubproject(early, project, List.of()));
    }

    @Test
    void shrinkingAParentMayNotStrandAChild() {
        Project shorter = new Project(1, "Project", START, START.plusDays(4));
        Subproject shorterSub = new Subproject(1, 1, "Subproject", START, START.plusDays(4));

        assertRejected("Subproject", () -> validator.validateProject(shorter, capacity("8"),
                competencies, List.of(subproject)));
        assertRejected("Task", () -> validator.validateSubproject(shorterSub, project,
                List.of(task("1", START, END))));
    }

    private Task task(String hours, LocalDate start, LocalDate end) {
        return new Task(1, 1, 1, "Task", new BigDecimal(hours), start, end);
    }

    private Map<Integer, BigDecimal> capacity(String hours) {
        return Map.of(1, new BigDecimal(hours));
    }

    private void assertRejected(String expectedPart, Executable action) {
        RuleViolationException exception = assertThrows(RuleViolationException.class, action);
        assertTrue(exception.getMessage().contains(expectedPart), exception.getMessage());
    }
}
