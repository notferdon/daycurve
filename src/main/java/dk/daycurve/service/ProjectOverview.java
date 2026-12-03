package dk.daycurve.service;

import dk.daycurve.calculator.Forecast;
import dk.daycurve.model.Project;

public record ProjectOverview(Project project, Forecast forecast) {
}
