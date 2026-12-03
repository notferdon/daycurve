package dk.daycurve.service;

import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import dk.daycurve.repository.CompetencyRepository;
import dk.daycurve.repository.ProjectRepository;
import dk.daycurve.repository.SubprojectRepository;
import dk.daycurve.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteAndOwnershipTest {

    private static final LocalDate START = LocalDate.of(2026, 3, 2);
    private static final LocalDate END = LocalDate.of(2026, 3, 13);

    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private SubprojectRepository subprojectRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private CompetencyRepository competencyRepository;

    private final Subproject subproject = new Subproject(5, 1, "Subproject", START, END);
    private final Task task = new Task(9, 5, 1, "Task", BigDecimal.TEN, START, END);

    private SubprojectService subprojectService() {
        return new SubprojectService(projectRepository, subprojectRepository, taskRepository,
                new PlanValidator());
    }

    private TaskService taskService() {
        return new TaskService(taskRepository, competencyRepository, subprojectService(),
                new PlanValidator());
    }

    @Test
    void subprojectWithTasksCannotBeDeletedAndTheMessageCountsThem() {
        when(subprojectRepository.findById(5)).thenReturn(Optional.of(subproject));
        when(taskRepository.findBySubprojectId(5)).thenReturn(List.of(task, task, task));

        RuleViolationException exception = assertThrows(RuleViolationException.class,
                () -> subprojectService().delete(1, 5));

        assertEquals("Subproject has 3 tasks; delete them first.", exception.getMessage());
        verify(subprojectRepository, never()).delete(anyInt());
    }

    @Test
    void emptySubprojectIsDeleted() {
        when(subprojectRepository.findById(5)).thenReturn(Optional.of(subproject));
        when(taskRepository.findBySubprojectId(5)).thenReturn(List.of());

        subprojectService().delete(1, 5);

        verify(subprojectRepository).delete(5);
    }

    @Test
    void subprojectOfAnotherProjectIsNotFound() {
        when(subprojectRepository.findById(5)).thenReturn(Optional.of(subproject));

        assertThrows(NotFoundException.class, () -> subprojectService().delete(2, 5));
        verify(subprojectRepository, never()).delete(anyInt());
    }

    @Test
    void taskOfAnotherSubprojectIsNotFound() {
        Task elsewhere = new Task(9, 6, 1, "Task", BigDecimal.TEN, START, END);
        when(subprojectRepository.findById(5)).thenReturn(Optional.of(subproject));
        when(taskRepository.findById(9)).thenReturn(Optional.of(elsewhere));

        assertThrows(NotFoundException.class, () -> taskService().delete(1, 5, 9));
        verify(taskRepository, never()).delete(anyInt());
    }

    @Test
    void invalidTaskIsNeverSaved() {
        when(subprojectRepository.findById(5)).thenReturn(Optional.of(subproject));
        when(competencyRepository.findAll()).thenReturn(List.of(new Competency(1, "Backend")));
        Task tooLate = new Task(0, 5, 1, "Task", BigDecimal.TEN, START, END.plusDays(3));

        assertThrows(RuleViolationException.class, () -> taskService().create(1, tooLate));
        verify(taskRepository, never()).insert(any());
    }

    @Test
    void validTaskIsSaved() {
        when(subprojectRepository.findById(5)).thenReturn(Optional.of(subproject));
        when(competencyRepository.findAll()).thenReturn(List.of(new Competency(1, "Backend")));

        taskService().create(1, task);

        verify(taskRepository).insert(task);
    }

    @Test
    void subprojectOutsideItsProjectIsNeverSaved() {
        when(projectRepository.findById(1))
                .thenReturn(Optional.of(new Project(1, "Project", START, START.plusDays(4))));

        assertThrows(RuleViolationException.class, () -> subprojectService().create(subproject));
        verify(subprojectRepository, never()).insert(any());
    }
}
