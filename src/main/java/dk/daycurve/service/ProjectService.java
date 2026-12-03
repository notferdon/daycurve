package dk.daycurve.service;

import dk.daycurve.calculator.Forecast;
import dk.daycurve.calculator.ForecastCalculator;
import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import dk.daycurve.repository.CapacityRepository;
import dk.daycurve.repository.CompetencyRepository;
import dk.daycurve.repository.ProjectRepository;
import dk.daycurve.repository.SubprojectRepository;
import dk.daycurve.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final SubprojectRepository subprojectRepository;
    private final TaskRepository taskRepository;
    private final CompetencyRepository competencyRepository;
    private final CapacityRepository capacityRepository;
    private final PlanValidator validator;
    private final ForecastCalculator calculator = new ForecastCalculator();

    public ProjectService(ProjectRepository projectRepository,
                          SubprojectRepository subprojectRepository,
                          TaskRepository taskRepository,
                          CompetencyRepository competencyRepository,
                          CapacityRepository capacityRepository,
                          PlanValidator validator) {
        this.projectRepository = projectRepository;
        this.subprojectRepository = subprojectRepository;
        this.taskRepository = taskRepository;
        this.competencyRepository = competencyRepository;
        this.capacityRepository = capacityRepository;
        this.validator = validator;
    }

    public List<ProjectOverview> overview() {
        List<Competency> competencies = competencyRepository.findAll();
        List<ProjectOverview> rows = new ArrayList<>();
        for (Project project : projectRepository.findAll()) {
            Forecast forecast = calculator.calculate(project,
                    subprojectRepository.findByProjectId(project.getId()),
                    taskRepository.findByProjectId(project.getId()),
                    competencies,
                    capacityRepository.findByProjectId(project.getId()));
            rows.add(new ProjectOverview(project, forecast));
        }
        return rows;
    }

    public Workspace workspace(int projectId) {
        Project project = find(projectId);
        List<Subproject> subprojects = subprojectRepository.findByProjectId(projectId);
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        List<Competency> competencies = competencyRepository.findAll();
        Map<Integer, BigDecimal> capacities = capacityRepository.findByProjectId(projectId);

        Map<Integer, List<Task>> tasksBySubproject = new LinkedHashMap<>();
        for (Subproject subproject : subprojects) {
            tasksBySubproject.put(subproject.getId(), new ArrayList<>());
        }
        for (Task task : tasks) {
            tasksBySubproject.get(task.getSubprojectId()).add(task);
        }

        Forecast forecast = calculator.calculate(project, subprojects, tasks, competencies, capacities);
        return new Workspace(project, subprojects, tasksBySubproject, competencies, capacities, forecast);
    }

    public Project find(int projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " does not exist."));
    }

    public List<Competency> competencies() {
        return competencyRepository.findAll();
    }

    public Map<Integer, BigDecimal> capacities(int projectId) {
        return capacityRepository.findByProjectId(projectId);
    }

    @Transactional
    public int create(Project project, Map<Integer, BigDecimal> capacities) {
        validator.validateProject(project, capacities, competencyRepository.findAll(), List.of());
        int id = projectRepository.insert(project);
        saveCapacities(id, capacities);
        return id;
    }

    @Transactional
    public void update(Project project, Map<Integer, BigDecimal> capacities) {
        find(project.getId());
        validator.validateProject(project, capacities, competencyRepository.findAll(),
                subprojectRepository.findByProjectId(project.getId()));
        projectRepository.update(project);
        capacityRepository.deleteByProjectId(project.getId());
        saveCapacities(project.getId(), capacities);
    }

    @Transactional
    public void delete(int projectId) {
        find(projectId);
        int count = subprojectRepository.findByProjectId(projectId).size();
        if (count > 0) {
            throw new RuleViolationException("Project has " + count
                    + (count == 1 ? " subproject" : " subprojects") + "; delete "
                    + (count == 1 ? "it" : "them") + " first.");
        }
        capacityRepository.deleteByProjectId(projectId);
        projectRepository.delete(projectId);
    }

    private void saveCapacities(int projectId, Map<Integer, BigDecimal> capacities) {
        capacities.forEach((competencyId, hours) ->
                capacityRepository.insert(projectId, competencyId, hours));
    }
}
