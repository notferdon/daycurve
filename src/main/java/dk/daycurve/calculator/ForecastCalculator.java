package dk.daycurve.calculator;

import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ForecastCalculator {

    private static final BigDecimal ZERO = new BigDecimal("0.00");

    public Forecast calculate(Project project,
                              List<Subproject> subprojects,
                              List<Task> tasks,
                              List<Competency> competencies,
                              Map<Integer, BigDecimal> capacityByCompetency) {

        Map<Integer, Subproject> subprojectById = new HashMap<>();
        Map<Integer, BigDecimal> subprojectTotals = new LinkedHashMap<>();
        for (Subproject subproject : subprojects) {
            subprojectById.put(subproject.getId(), subproject);
            subprojectTotals.put(subproject.getId(), ZERO);
        }

        Map<Integer, Competency> competencyById = new HashMap<>();
        for (Competency competency : competencies) {
            competencyById.put(competency.getId(), competency);
        }

        Map<LocalDate, List<Contribution>> contributionsByDate = new HashMap<>();
        Map<Integer, DailyShare> taskShares = new LinkedHashMap<>();
        for (Task task : tasks) {
            Subproject subproject = subprojectById.get(task.getSubprojectId());
            Competency competency = competencyById.get(task.getCompetencyId());
            if (subproject == null || competency == null) {
                throw new IllegalArgumentException(
                        "Task '" + task.getName() + "' refers to an unknown subproject or competency");
            }
            if (task.getStartDate().isBefore(project.getStartDate())
                    || task.getEndDate().isAfter(project.getEndDate())) {
                throw new IllegalArgumentException(
                        "Task '" + task.getName() + "' lies outside the project window");
            }
            List<LocalDate> days = WorkingDays.between(task.getStartDate(), task.getEndDate());
            if (days.isEmpty()) {
                throw new IllegalArgumentException("Task '" + task.getName() + "' has no working day");
            }

            DailyShare share = split(task.getEstimatedHours(), days.size());
            taskShares.put(task.getId(), share);
            subprojectTotals.merge(subproject.getId(), task.getEstimatedHours().setScale(2), BigDecimal::add);

            for (int i = 0; i < days.size(); i++) {
                boolean lastDay = i == days.size() - 1;
                BigDecimal hours = lastDay ? share.lastDay() : share.perDay();
                contributionsByDate
                        .computeIfAbsent(days.get(i), date -> new ArrayList<>())
                        .add(new Contribution(task.getId(), task.getName(), subproject.getName(),
                                competency.getId(), competency.getName(), hours));
            }
        }

        BigDecimal capacityPerDay = ZERO;
        for (BigDecimal capacity : capacityByCompetency.values()) {
            capacityPerDay = capacityPerDay.add(capacity.setScale(2));
        }

        List<DayForecast> days = new ArrayList<>();
        Map<String, CompetencyOverload> competencyOverloads = new LinkedHashMap<>();
        BigDecimal peakDemand = ZERO;
        LocalDate peakDate = null;
        int overloadedDays = 0;
        BigDecimal deficitHours = ZERO;

        for (LocalDate date : WorkingDays.between(project.getStartDate(), project.getEndDate())) {
            List<Contribution> contributions = contributionsByDate.getOrDefault(date, List.of());
            BigDecimal demand = sum(contributions);
            boolean overloaded = demand.compareTo(capacityPerDay) > 0;
            if (overloaded) {
                overloadedDays++;
                deficitHours = deficitHours.add(demand.subtract(capacityPerDay));
            }
            if (demand.compareTo(peakDemand) > 0) {
                peakDemand = demand;
                peakDate = date;
            }

            List<CompetencyLoad> loads =
                    competencyLoads(contributions, competencies, capacityByCompetency);
            for (CompetencyLoad load : loads) {
                if (load.overloaded()) {
                    BigDecimal excess = load.demand().subtract(load.capacity());
                    competencyOverloads.merge(load.name(),
                            new CompetencyOverload(load.name(), 1, excess),
                            CompetencyOverload::plus);
                }
            }

            days.add(new DayForecast(date, demand, capacityPerDay, demand.subtract(capacityPerDay),
                    overloaded, contributions, loads, 0));
        }

        ForecastStatus status;
        if (tasks.isEmpty()) {
            status = ForecastStatus.NO_WORK_PLANNED;
        } else if (overloadedDays > 0) {
            status = ForecastStatus.OVERLOADED;
        } else {
            status = ForecastStatus.WITHIN_CAPACITY;
        }

        BigDecimal totalHours = ZERO;
        for (BigDecimal subtotal : subprojectTotals.values()) {
            totalHours = totalHours.add(subtotal);
        }

        return new Forecast(withBars(days, peakDemand.max(capacityPerDay)), totalHours, capacityPerDay,
                peakDemand, peakDate, overloadedDays, deficitHours, status, subprojectTotals, taskShares,
                new ArrayList<>(competencyOverloads.values()));
    }

    private DailyShare split(BigDecimal hours, int workingDays) {
        BigDecimal perDay = hours.divide(BigDecimal.valueOf(workingDays), 2, RoundingMode.DOWN);
        BigDecimal allButLast = perDay.multiply(BigDecimal.valueOf(workingDays - 1L));
        BigDecimal lastDay = hours.subtract(allButLast).setScale(2);
        return new DailyShare(perDay, lastDay, workingDays);
    }

    private BigDecimal sum(List<Contribution> contributions) {
        BigDecimal total = ZERO;
        for (Contribution contribution : contributions) {
            total = total.add(contribution.hours());
        }
        return total;
    }

    private List<CompetencyLoad> competencyLoads(List<Contribution> contributions,
                                                 List<Competency> competencies,
                                                 Map<Integer, BigDecimal> capacityByCompetency) {
        Map<Integer, BigDecimal> demandById = new HashMap<>();
        for (Contribution contribution : contributions) {
            demandById.merge(contribution.competencyId(), contribution.hours(), BigDecimal::add);
        }
        List<CompetencyLoad> loads = new ArrayList<>();
        for (Competency competency : competencies) {
            BigDecimal demand = demandById.getOrDefault(competency.getId(), ZERO);
            BigDecimal capacity = capacityByCompetency.getOrDefault(competency.getId(), ZERO).setScale(2);
            if (demand.signum() == 0 && capacity.signum() == 0) {
                continue;
            }
            loads.add(new CompetencyLoad(competency.getName(), demand, capacity,
                    demand.compareTo(capacity) > 0));
        }
        return loads;
    }

    private List<DayForecast> withBars(List<DayForecast> days, BigDecimal fullWidth) {
        List<DayForecast> result = new ArrayList<>();
        for (DayForecast day : days) {
            int percent = fullWidth.signum() == 0 ? 0
                    : day.demand().multiply(BigDecimal.valueOf(100))
                    .divide(fullWidth, 0, RoundingMode.HALF_UP).intValue();
            result.add(day.withBarPercent(percent));
        }
        return result;
    }
}
