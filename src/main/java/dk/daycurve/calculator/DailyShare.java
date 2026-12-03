package dk.daycurve.calculator;

import java.math.BigDecimal;

public record DailyShare(BigDecimal perDay, BigDecimal lastDay, int workingDays) {
}
