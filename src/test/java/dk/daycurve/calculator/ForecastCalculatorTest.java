package dk.daycurve.calculator;

import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForecastCalculatorTest {

    private static final int BACKEND = 1;
    private static final int FRONTEND = 2;

    private static final LocalDate MON = LocalDate.of(2026, 1, 5);
    private static final LocalDate FRI = LocalDate.of(2026, 1, 9);
    private static final LocalDate NEXT_FRI = LocalDate.of(2026, 1, 16);

    private final ForecastCalculator calculator = new ForecastCalculator();
    private final List<Competency> competencies =
            List.of(new Competency(BACKEND, "Backend"), new Competency(FRONTEND, "Frontend"));

    @Test
    void seedExampleGivesTenThenFourHoursPerDay() {
        Forecast forecast = forecast(MON, NEXT_FRI, "8",
                task(1, "30", MON, FRI), task(2, "40", MON, NEXT_FRI));

        assertEquals(10, forecast.days().size());
        assertDemand(forecast, 0, 5, "10.00");
        assertDemand(forecast, 5, 10, "4.00");
        assertEquals(new BigDecimal("70.00"), forecast.totalHours());
        assertEquals(5, forecast.overloadedDays());
        assertEquals(new BigDecimal("10.00"), forecast.deficitHours());
        assertEquals(new BigDecimal("10.00"), forecast.peakDemand());
        assertEquals(MON, forecast.peakDate(), "earliest date wins a tie");
        assertEquals(ForecastStatus.OVERLOADED, forecast.status());
    }

    @Test
    void twentyExtraHoursOnTheLongTaskMoveEveryDay() {
        Forecast forecast = forecast(MON, NEXT_FRI, "8",
                task(1, "30", MON, FRI), task(2, "60", MON, NEXT_FRI));

        assertDemand(forecast, 0, 5, "12.00");
        assertDemand(forecast, 5, 10, "6.00");
    }

    @Test
    void oneDayTaskPutsAllHoursOnThatDay() {
        Forecast forecast = forecast(MON, MON, "8", task(1, "7.5", MON, MON));

        assertEquals(1, forecast.days().size());
        assertEquals(new BigDecimal("7.50"), forecast.days().get(0).demand());
    }

    @Test
    void saturdayToTuesdayCountsTwoWorkingDays() {
        LocalDate saturday = LocalDate.of(2026, 1, 10);
        LocalDate tuesday = LocalDate.of(2026, 1, 13);

        Forecast forecast = forecast(saturday, tuesday, "8", task(1, "10", saturday, tuesday));

        assertEquals(2, forecast.days().size());
        assertDemand(forecast, 0, 2, "5.00");
    }

    @Test
    void taskWithoutAWorkingDayIsRefused() {
        LocalDate saturday = LocalDate.of(2026, 1, 10);
        LocalDate sunday = LocalDate.of(2026, 1, 11);
        Task weekend = task(1, "10", saturday, sunday);

        assertThrows(IllegalArgumentException.class,
                () -> forecast(MON, NEXT_FRI, "8", weekend));
    }

    @Test
    void taskOutsideTheProjectWindowIsRefused() {
        Task tooLong = task(1, "10", MON, NEXT_FRI);

        assertThrows(IllegalArgumentException.class, () -> forecast(MON, FRI, "8", tooLong));
    }

    @Test
    void remainderGoesToTheLastDay() {
        LocalDate wednesday = MON.plusDays(2);

        assertShares(forecast(MON, wednesday, "8", task(1, "10", MON, wednesday)),
                "3.33", "3.33", "3.34");
        assertShares(forecast(MON, wednesday, "8", task(1, "20", MON, wednesday)),
                "6.66", "6.66", "6.68");
    }

    @Test
    void exactlyAtCapacityIsWithin() {
        Forecast forecast = forecast(MON, MON, "8", task(1, "8.00", MON, MON));

        assertFalse(forecast.days().get(0).overloaded());
        assertEquals(ForecastStatus.WITHIN_CAPACITY, forecast.status());
        assertEquals(new BigDecimal("0.00"), forecast.deficitHours());
    }

    @Test
    void oneHundredthOverCapacityIsOverloaded() {
        Forecast forecast = forecast(MON, MON, "8", task(1, "8.01", MON, MON));

        assertTrue(forecast.days().get(0).overloaded());
        assertEquals(new BigDecimal("0.01"), forecast.deficitHours());
    }

    @Test
    void demandAlwaysEqualsTheSumOfTheContributions() {
        Forecast forecast = forecast(MON, NEXT_FRI, "8",
                task(1, "10", MON, MON.plusDays(2)), task(2, "20", MON.plusDays(1), NEXT_FRI));

        for (DayForecast day : forecast.days()) {
            BigDecimal sum = day.contributions().stream()
                    .map(Contribution::hours)
                    .reduce(new BigDecimal("0.00"), BigDecimal::add);
            assertEquals(day.demand(), sum, day.date().toString());
        }
        BigDecimal allDays = forecast.days().stream()
                .map(DayForecast::demand)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(new BigDecimal("30.00"), allDays, "shares add back to the estimates");
    }

    @Test
    void windowAcrossNewYearIsSplitIntoWeeks() {
        LocalDate start = LocalDate.of(2025, 12, 29);
        LocalDate end = LocalDate.of(2026, 1, 6);

        Forecast forecast = forecast(start, end, "8", task(1, "14", start, end));

        assertEquals(7, forecast.days().size());
        assertDemand(forecast, 0, 7, "2.00");
        assertEquals(2, forecast.weeks().size());
        assertEquals(2026, forecast.weeks().get(0).year());
        assertEquals(1, forecast.weeks().get(0).number());
        assertEquals(5, forecast.weeks().get(0).days().size());
    }

    @Test
    void projectWithoutTasksHasNoWorkPlanned() {
        Forecast forecast = forecast(MON, FRI, "8");

        assertEquals(ForecastStatus.NO_WORK_PLANNED, forecast.status());
        assertEquals(5, forecast.days().size(), "days without demand are still shown");
        assertEquals(new BigDecimal("0.00"), forecast.totalHours());
        assertNull(forecast.peakDate());
    }

    @Test
    void subprojectTotalsAddUpToTheProjectTotal() {
        List<Subproject> subprojects = List.of(
                new Subproject(1, 1, "One", MON, FRI), new Subproject(2, 1, "Two", MON, FRI));

        Forecast forecast = calculator.calculate(project(MON, FRI), subprojects,
                List.of(new Task(1, 1, BACKEND, "a", new BigDecimal("10"), MON, FRI),
                        new Task(2, 2, BACKEND, "b", new BigDecimal("5.5"), MON, FRI)),
                competencies, Map.of(BACKEND, new BigDecimal("8")));

        assertEquals(new BigDecimal("10.00"), forecast.subprojectTotals().get(1));
        assertEquals(new BigDecimal("5.50"), forecast.subprojectTotals().get(2));
        assertEquals(new BigDecimal("15.50"), forecast.totalHours());
    }

    @Test
    void oneCompetencyCanBeOverWhileTheProjectIsWithin() {
        Task backendTask = new Task(1, 1, BACKEND, "Catalogue", new BigDecimal("4"), MON, MON);

        Forecast forecast = calculator.calculate(project(MON, MON),
                List.of(new Subproject(1, 1, "One", MON, MON)), List.of(backendTask), competencies,
                Map.of(BACKEND, new BigDecimal("3"), FRONTEND, new BigDecimal("5")));

        assertEquals(new BigDecimal("8.00"), forecast.capacityPerDay(), "sum of the competencies");
        assertEquals(ForecastStatus.WITHIN_CAPACITY, forecast.status());
        assertEquals(1, forecast.competencyOverloads().size());
        assertEquals("Backend", forecast.competencyOverloads().get(0).name());
        assertEquals(new BigDecimal("1.00"), forecast.competencyOverloads().get(0).deficitHours());
    }

    @Test
    void competencyWithoutACapacityRowCountsAsZero() {
        Task frontendTask = new Task(1, 1, FRONTEND, "Page", new BigDecimal("2"), MON, MON);

        Forecast forecast = calculator.calculate(project(MON, MON),
                List.of(new Subproject(1, 1, "One", MON, MON)), List.of(frontendTask), competencies,
                Map.of(BACKEND, new BigDecimal("8")));

        CompetencyLoad frontend = forecast.days().get(0).competencies().get(1);
        assertEquals(new BigDecimal("0.00"), frontend.capacity());
        assertTrue(frontend.overloaded());
    }

    private Project project(LocalDate start, LocalDate end) {
        return new Project(1, "Project", start, end);
    }

    private Task task(int id, String hours, LocalDate start, LocalDate end) {
        return new Task(id, 1, BACKEND, "Task " + id, new BigDecimal(hours), start, end);
    }

    private Forecast forecast(LocalDate start, LocalDate end, String capacity, Task... tasks) {
        return calculator.calculate(project(start, end),
                List.of(new Subproject(1, 1, "Subproject", start, end)), List.of(tasks),
                competencies, Map.of(BACKEND, new BigDecimal(capacity)));
    }

    private void assertDemand(Forecast forecast, int from, int to, String expected) {
        for (DayForecast day : forecast.days().subList(from, to)) {
            assertEquals(new BigDecimal(expected), day.demand(), day.date().toString());
        }
    }

    private void assertShares(Forecast forecast, String... expected) {
        for (int i = 0; i < expected.length; i++) {
            assertEquals(new BigDecimal(expected[i]), forecast.days().get(i).demand());
        }
    }
}
