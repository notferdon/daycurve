package dk.daycurve.calculator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DayForecast(LocalDate date,
                          BigDecimal demand,
                          BigDecimal capacity,
                          BigDecimal difference,
                          boolean overloaded,
                          List<Contribution> contributions,
                          List<CompetencyLoad> competencies,
                          int barPercent) {

    DayForecast withBarPercent(int percent) {
        return new DayForecast(date, demand, capacity, difference, overloaded, contributions,
                competencies, percent);
    }
}
