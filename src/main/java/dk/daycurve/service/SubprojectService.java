package dk.daycurve.service;

import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.repository.ProjectRepository;
import dk.daycurve.repository.SubprojectRepository;
import dk.daycurve.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubprojectService {

    private final ProjectRepository projectRepository;
    private final SubprojectRepository subprojectRepository;
    private final TaskRepository taskRepository;
    private final PlanValidator validator;

    public SubprojectService(ProjectRepository projectRepository,
                             SubprojectRepository subprojectRepository,
                             TaskRepository taskRepository,
                             PlanValidator validator) {
        this.projectRepository = projectRepository;
        this.subprojectRepository = subprojectRepository;
        this.taskRepository = taskRepository;
        this.validator = validator;
    }

    public Project parent(int projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " does not exist."));
    }

    public Subproject find(int projectId, int subprojectId) {
        return subprojectRepository.findById(subprojectId)
                .filter(subproject -> subproject.getProjectId() == projectId)
                .orElseThrow(() -> new NotFoundException(
                        "Subproject " + subprojectId + " does not exist in project " + projectId + "."));
    }

    public void create(Subproject subproject) {
        validator.validateSubproject(subproject, parent(subproject.getProjectId()), List.of());
        subprojectRepository.insert(subproject);
    }

    public void update(Subproject subproject) {
        find(subproject.getProjectId(), subproject.getId());
        validator.validateSubproject(subproject, parent(subproject.getProjectId()),
                taskRepository.findBySubprojectId(subproject.getId()));
        subprojectRepository.update(subproject);
    }

    public void delete(int projectId, int subprojectId) {
        find(projectId, subprojectId);
        int count = taskRepository.findBySubprojectId(subprojectId).size();
        if (count > 0) {
            throw new RuleViolationException("Subproject has " + count
                    + (count == 1 ? " task" : " tasks") + "; delete "
                    + (count == 1 ? "it" : "them") + " first.");
        }
        subprojectRepository.delete(subprojectId);
    }
}
