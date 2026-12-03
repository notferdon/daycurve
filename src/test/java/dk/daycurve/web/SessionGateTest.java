package dk.daycurve.web;

import dk.daycurve.calculator.ForecastCalculator;
import dk.daycurve.model.Competency;
import dk.daycurve.model.Project;
import dk.daycurve.model.Role;
import dk.daycurve.model.Subproject;
import dk.daycurve.model.Task;
import dk.daycurve.model.User;
import dk.daycurve.service.AuthService;
import dk.daycurve.service.ProjectService;
import dk.daycurve.service.Workspace;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest({ProjectController.class, LoginController.class})
class SessionGateTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private AuthService authService;

    @Test
    void withoutASessionYouAreSentToLogin() throws Exception {
        mockMvc.perform(get("/projects"))
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(post("/projects/1/delete"))
                .andExpect(redirectedUrl("/login"));

        verify(projectService, never()).delete(anyInt());
    }

    @Test
    void viewerCannotPostAChange() throws Exception {
        mockMvc.perform(post("/projects/1/delete").sessionAttr(SessionKeys.ROLE, Role.VIEWER))
                .andExpect(status().isForbidden());

        verify(projectService, never()).delete(anyInt());
    }

    @Test
    void editorCanPostAChange() throws Exception {
        mockMvc.perform(post("/projects/1/delete").sessionAttr(SessionKeys.ROLE, Role.EDITOR))
                .andExpect(redirectedUrl("/projects"));

        verify(projectService).delete(1);
    }

    @Test
    void viewerCanLogOut() throws Exception {
        mockMvc.perform(post("/logout").sessionAttr(SessionKeys.ROLE, Role.VIEWER))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void viewerSeesTheWorkspaceWithoutEditingControls() throws Exception {
        when(projectService.workspace(1)).thenReturn(workspace());

        mockMvc.perform(get("/projects/1").sessionAttr(SessionKeys.ROLE, Role.VIEWER))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Overloaded")))
                .andExpect(content().string(containsString("Payment 10.00")))
                .andExpect(content().string(not(containsString("Delete project"))))
                .andExpect(content().string(not(containsString("New task"))));
    }

    @Test
    void editorSeesTheEditingControls() throws Exception {
        when(projectService.workspace(1)).thenReturn(workspace());

        mockMvc.perform(get("/projects/1").sessionAttr(SessionKeys.ROLE, Role.EDITOR))
                .andExpect(content().string(containsString("Delete project")))
                .andExpect(content().string(containsString("New task")));
    }

    @Test
    void wrongPasswordStaysOnTheLoginPage() throws Exception {
        when(authService.authenticate("editor", "wrong")).thenReturn(Optional.empty());

        mockMvc.perform(post("/login").param("username", "editor").param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("Wrong username or password.")))
                .andExpect(request().sessionAttributeDoesNotExist(SessionKeys.ROLE));
    }

    @Test
    void loginStoresOnlyIdAndRoleInAFreshSession() throws Exception {
        when(authService.authenticate("viewer", "right"))
                .thenReturn(Optional.of(new User(2, "viewer", "hash", Role.VIEWER)));
        MockHttpSession before = new MockHttpSession();

        MockHttpSession after = (MockHttpSession) mockMvc
                .perform(post("/login").session(before)
                        .param("username", "viewer").param("password", "right"))
                .andExpect(redirectedUrl("/projects"))
                .andReturn().getRequest().getSession(false);

        assertNotNull(after);
        assertEquals(true, before.isInvalid(), "the old session is thrown away");
        assertEquals(2, after.getAttribute(SessionKeys.USER_ID));
        assertEquals(Role.VIEWER, after.getAttribute(SessionKeys.ROLE));
        assertEquals(2, java.util.Collections.list(after.getAttributeNames()).size());
    }

    private Workspace workspace() {
        LocalDate day = LocalDate.of(2026, 1, 5);
        Project project = new Project(1, "Webshop", day, day);
        Subproject subproject = new Subproject(1, 1, "Checkout", day, day);
        Task task = new Task(1, 1, 1, "Payment", new BigDecimal("10.00"), day, day);
        List<Competency> competencies = List.of(new Competency(1, "Backend"));
        Map<Integer, BigDecimal> capacities = Map.of(1, new BigDecimal("8.00"));
        return new Workspace(project, List.of(subproject), Map.of(1, List.of(task)), competencies,
                capacities, new ForecastCalculator().calculate(project, List.of(subproject),
                        List.of(task), competencies, capacities));
    }
}
