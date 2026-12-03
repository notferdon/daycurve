package dk.daycurve.web;

import dk.daycurve.service.ProjectService;
import dk.daycurve.service.RuleViolationException;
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
@RequestMapping("/projects")
public class ProjectController {

    static final String INPUT_ERROR =
            "Check the highlighted fields: use a valid date, and numbers written like 7.5.";

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("rows", projectService.overview());
        return "projects/list";
    }

    @GetMapping("/{projectId}")
    public String workspace(@PathVariable int projectId, Model model) {
        model.addAttribute("workspace", projectService.workspace(projectId));
        return "projects/workspace";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ProjectForm());
        return showForm(model, "New project", "/projects", "/projects");
    }

    @PostMapping
    public String create(@ModelAttribute("form") ProjectForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("error", INPUT_ERROR);
            return showForm(model, "New project", "/projects", "/projects");
        }
        try {
            int id = projectService.create(form.toProject(0), form.enteredCapacities());
            redirect.addFlashAttribute("message", "Project created.");
            return "redirect:/projects/" + id;
        } catch (RuleViolationException exception) {
            model.addAttribute("error", exception.getMessage());
            return showForm(model, "New project", "/projects", "/projects");
        }
    }

    @GetMapping("/{projectId}/edit")
    public String editForm(@PathVariable int projectId, Model model) {
        model.addAttribute("form", ProjectForm.of(
                projectService.find(projectId), projectService.capacities(projectId)));
        return showEditForm(projectId, model);
    }

    @PostMapping("/{projectId}")
    public String update(@PathVariable int projectId,
                         @ModelAttribute("form") ProjectForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        projectService.find(projectId);
        if (binding.hasErrors()) {
            model.addAttribute("error", INPUT_ERROR);
            return showEditForm(projectId, model);
        }
        try {
            projectService.update(form.toProject(projectId), form.enteredCapacities());
            redirect.addFlashAttribute("message", "Project saved.");
            return "redirect:/projects/" + projectId;
        } catch (RuleViolationException exception) {
            model.addAttribute("error", exception.getMessage());
            return showEditForm(projectId, model);
        }
    }

    @PostMapping("/{projectId}/delete")
    public String delete(@PathVariable int projectId, RedirectAttributes redirect) {
        try {
            projectService.delete(projectId);
            redirect.addFlashAttribute("message", "Project deleted.");
            return "redirect:/projects";
        } catch (RuleViolationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
            return "redirect:/projects/" + projectId;
        }
    }

    private String showEditForm(int projectId, Model model) {
        return showForm(model, "Edit project", "/projects/" + projectId, "/projects/" + projectId);
    }

    private String showForm(Model model, String title, String action, String cancel) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
        model.addAttribute("cancel", cancel);
        model.addAttribute("competencies", projectService.competencies());
        return "projects/form";
    }
}
