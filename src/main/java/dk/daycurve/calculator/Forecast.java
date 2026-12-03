package dk.daycurve.calculator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record Forecast(List<DayForecast> days,
                       BigDecimal totalHours,
                       BigDecimal capacityPerDay,
                       BigDecimal peakDemand,
                       LocalDate peakDate,
                       int overloadedDays,
                       BigDecimal deficitHours,
                       ForecastStatus status,
                       Map<Integer, BigDecimal> subprojectTotals,
                       Map<Integer, DailyShare> taskShares,
                       List<CompetencyOverload> competencyOverloads) {

    public List<Week> weeks() {
        List<Week> weeks = new ArrayList<>();
        Week current = null;
        for (DayForecast day : days) {
            int year = day.date().get(IsoFields.WEEK_BASED_YEAR);
            int number = day.date().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            if (current == null || current.year() != year || current.number() != number) {
                current = new Week(year, number, new ArrayList<>());
                weeks.add(current);
            }
            current.days().add(day);
        }
        return weeks;
    }
}
