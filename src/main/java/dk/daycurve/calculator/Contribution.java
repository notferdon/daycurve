package dk.daycurve.calculator;

import java.math.BigDecimal;

public record Contribution(int taskId,
                           String taskName,
                           String subprojectName,
                           int competencyId,
                           String competencyName,
                           BigDecimal hours) {
}
