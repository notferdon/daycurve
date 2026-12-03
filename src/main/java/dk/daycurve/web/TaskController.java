package dk.daycurve.web;

import dk.daycurve.service.RuleViolationException;
import dk.daycurve.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/projects/{projectId}/subprojects/{subprojectId}/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/new")
    public String newForm(@PathVariable int projectId, @PathVariable int subprojectId, Model model) {
        model.addAttribute("form", new TaskForm());
        return showNewForm(projectId, subprojectId, model);
    }

    @PostMapping
    public String create(@PathVariable int projectId, @PathVariable int subprojectId,
                         @ModelAttribute("form") TaskForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("error", ProjectController.INPUT_ERROR);
            return showNewForm(projectId, subprojectId, model);
        }
        try {
            taskService.create(projectId, form.toTask(0, subprojectId));
            redirect.addFlashAttribute("message", "Task created.");
            return "redirect:/projects/" + projectId;
        } catch (RuleViolationException exception) {
            model.addAttribute("error", exception.getMessage());
            return showNewForm(projectId, subprojectId, model);
        }
    }

    @GetMapping("/{taskId}/edit")
    public String editForm(@PathVariable int projectId, @PathVariable int subprojectId,
                           @PathVariable int taskId, Model model) {
        model.addAttribute("form",
                TaskForm.of(taskService.find(projectId, subprojectId, taskId)));
        return showEditForm(projectId, subprojectId, taskId, model);
    }

    @PostMapping("/{taskId}")
    public String update(@PathVariable int projectId, @PathVariable int subprojectId,
                         @PathVariable int taskId,
                         @ModelAttribute("form") TaskForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        taskService.find(projectId, subprojectId, taskId);
        if (binding.hasErrors()) {
            model.addAttribute("error", ProjectController.INPUT_ERROR);
            return showEditForm(projectId, subprojectId, taskId, model);
        }
        try {
            taskService.update(projectId, form.toTask(taskId, subprojectId));
            redirect.addFlashAttribute("message", "Task saved.");
            return "redirect:/projects/" + projectId;
        } catch (RuleViolationException exception) {
            model.addAttribute("error", exception.getMessage());
            return showEditForm(projectId, subprojectId, taskId, model);
        }
    }

    @PostMapping("/{taskId}/delete")
    public String delete(@PathVariable int projectId, @PathVariable int subprojectId,
                         @PathVariable int taskId, RedirectAttributes redirect) {
        taskService.delete(projectId, subprojectId, taskId);
        redirect.addFlashAttribute("message", "Task deleted.");
        return "redirect:/projects/" + projectId;
    }

    private String showNewForm(int projectId, int subprojectId, Model model) {
        return showForm(projectId, subprojectId, model, "New task",
                "/projects/" + projectId + "/subprojects/" + subprojectId + "/tasks");
    }

    private String showEditForm(int projectId, int subprojectId, int taskId, Model model) {
        return showForm(projectId, subprojectId, model, "Edit task",
                "/projects/" + projectId + "/subprojects/" + subprojectId + "/tasks/" + taskId);
    }

    private String showForm(int projectId, int subprojectId, Model model, String title, String action) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
        model.addAttribute("projectId", projectId);
        model.addAttribute("parent", taskService.parent(projectId, subprojectId));
        model.addAttribute("competencies", taskService.competencies());
        return "tasks/form";
    }
}
