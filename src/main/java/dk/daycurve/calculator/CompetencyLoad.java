package dk.daycurve.calculator;

import java.math.BigDecimal;

public record CompetencyLoad(String name, BigDecimal demand, BigDecimal capacity, boolean overloaded) {
}
