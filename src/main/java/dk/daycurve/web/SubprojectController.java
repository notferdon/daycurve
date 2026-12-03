package dk.daycurve.web;

import dk.daycurve.service.RuleViolationException;
import dk.daycurve.service.SubprojectService;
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
@RequestMapping("/projects/{projectId}/subprojects")
public class SubprojectController {

    private final SubprojectService subprojectService;

    public SubprojectController(SubprojectService subprojectService) {
        this.subprojectService = subprojectService;
    }

    @GetMapping("/new")
    public String newForm(@PathVariable int projectId, Model model) {
        model.addAttribute("form", new SubprojectForm());
        return showNewForm(projectId, model);
    }

    @PostMapping
    public String create(@PathVariable int projectId,
                         @ModelAttribute("form") SubprojectForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("error", ProjectController.INPUT_ERROR);
            return showNewForm(projectId, model);
        }
        try {
            subprojectService.create(form.toSubproject(0, projectId));
            redirect.addFlashAttribute("message", "Subproject created.");
            return "redirect:/projects/" + projectId;
        } catch (RuleViolationException exception) {
            model.addAttribute("error", exception.getMessage());
            return showNewForm(projectId, model);
        }
    }

    @GetMapping("/{subprojectId}/edit")
    public String editForm(@PathVariable int projectId, @PathVariable int subprojectId, Model model) {
        model.addAttribute("form",
                SubprojectForm.of(subprojectService.find(projectId, subprojectId)));
        return showEditForm(projectId, subprojectId, model);
    }

    @PostMapping("/{subprojectId}")
    public String update(@PathVariable int projectId, @PathVariable int subprojectId,
                         @ModelAttribute("form") SubprojectForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        subprojectService.find(projectId, subprojectId);
        if (binding.hasErrors()) {
            model.addAttribute("error", ProjectController.INPUT_ERROR);
            return showEditForm(projectId, subprojectId, model);
        }
        try {
            subprojectService.update(form.toSubproject(subprojectId, projectId));
            redirect.addFlashAttribute("message", "Subproject saved.");
            return "redirect:/projects/" + projectId;
        } catch (RuleViolationException exception) {
            model.addAttribute("error", exception.getMessage());
            return showEditForm(projectId, subprojectId, model);
        }
    }

    @PostMapping("/{subprojectId}/delete")
    public String delete(@PathVariable int projectId, @PathVariable int subprojectId,
                         RedirectAttributes redirect) {
        try {
            subprojectService.delete(projectId, subprojectId);
            redirect.addFlashAttribute("message", "Subproject deleted.");
        } catch (RuleViolationException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    private String showNewForm(int projectId, Model model) {
        return showForm(projectId, model, "New subproject",
                "/projects/" + projectId + "/subprojects");
    }

    private String showEditForm(int projectId, int subprojectId, Model model) {
        return showForm(projectId, model, "Edit subproject",
                "/projects/" + projectId + "/subprojects/" + subprojectId);
    }

    private String showForm(int projectId, Model model, String title, String action) {
        model.addAttribute("title", title);
        model.addAttribute("action", action);
        model.addAttribute("parent", subprojectService.parent(projectId));
        return "subprojects/form";
    }
}
