package dk.daycurve.service;

import dk.daycurve.model.Competency;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import dk.daycurve.repository.CompetencyRepository;
import dk.daycurve.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final CompetencyRepository competencyRepository;
    private final SubprojectService subprojectService;
    private final PlanValidator validator;

    public TaskService(TaskRepository taskRepository,
                       CompetencyRepository competencyRepository,
                       SubprojectService subprojectService,
                       PlanValidator validator) {
        this.taskRepository = taskRepository;
        this.competencyRepository = competencyRepository;
        this.subprojectService = subprojectService;
        this.validator = validator;
    }

    public Subproject parent(int projectId, int subprojectId) {
        return subprojectService.find(projectId, subprojectId);
    }

    public List<Competency> competencies() {
        return competencyRepository.findAll();
    }

    public Task find(int projectId, int subprojectId, int taskId) {
        parent(projectId, subprojectId);
        return taskRepository.findById(taskId)
                .filter(task -> task.getSubprojectId() == subprojectId)
                .orElseThrow(() -> new NotFoundException(
                        "Task " + taskId + " does not exist in subproject " + subprojectId + "."));
    }

    public void create(int projectId, Task task) {
        Subproject parent = parent(projectId, task.getSubprojectId());
        validator.validateTask(task, parent, competencies());
        taskRepository.insert(task);
    }

    public void update(int projectId, Task task) {
        find(projectId, task.getSubprojectId(), task.getId());
        Subproject parent = parent(projectId, task.getSubprojectId());
        validator.validateTask(task, parent, competencies());
        taskRepository.update(task);
    }

    public void delete(int projectId, int subprojectId, int taskId) {
        find(projectId, subprojectId, taskId);
        taskRepository.delete(taskId);
    }
}
