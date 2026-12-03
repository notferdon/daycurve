package dk.daycurve.calculator;

import java.math.BigDecimal;

public record CompetencyOverload(String name, int overloadedDays, BigDecimal deficitHours) {

    CompetencyOverload plus(CompetencyOverload other) {
        return new CompetencyOverload(name, overloadedDays + other.overloadedDays,
                deficitHours.add(other.deficitHours));
    }
}
