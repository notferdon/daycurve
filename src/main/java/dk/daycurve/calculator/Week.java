package dk.daycurve.calculator;

import java.util.List;

public record Week(int year, int number, List<DayForecast> days) {
}
