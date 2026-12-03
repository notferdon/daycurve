package dk.daycurve.service;

import dk.daycurve.calculator.Forecast;
import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record Workspace(Project project,
                        List<Subproject> subprojects,
                        Map<Integer, List<Task>> tasksBySubproject,
                        List<Competency> competencies,
                        Map<Integer, BigDecimal> capacities,
                        Forecast forecast) {

    public String competencyName(Integer competencyId) {
        return competencies.stream()
                .filter(competency -> Integer.valueOf(competency.getId()).equals(competencyId))
                .map(Competency::getName)
                .findFirst()
                .orElse("");
    }
}
