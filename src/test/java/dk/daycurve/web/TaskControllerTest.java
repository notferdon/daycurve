package dk.daycurve.web;

import dk.daycurve.model.Competency;
import dk.daycurve.model.Role;
import dk.daycurve.model.Subproject;
import dk.daycurve.service.NotFoundException;
import dk.daycurve.service.RuleViolationException;
import dk.daycurve.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @BeforeEach
    void parentAndCompetenciesExist() {
        when(taskService.parent(1, 5)).thenReturn(new Subproject(5, 1, "Checkout",
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 9)));
        when(taskService.competencies()).thenReturn(List.of(new Competency(1, "Backend")));
    }

    @Test
    void validPostSavesAndRedirects() throws Exception {
        mockMvc.perform(taskPost("30"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1"));

        verify(taskService).create(anyInt(), any());
    }

    @Test
    void brokenRuleShowsTheFormAgainWithTheMessage() throws Exception {
        doThrow(new RuleViolationException("Task ends too late."))
                .when(taskService).create(anyInt(), any());

        mockMvc.perform(taskPost("30"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/form"))
                .andExpect(content().string(containsString("Task ends too late.")))
                .andExpect(content().string(containsString("value=\"Payment\"")));
    }

    @Test
    void unreadableNumberShowsTheFormAgainWithoutSaving() throws Exception {
        mockMvc.perform(taskPost("thirty"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/form"));

        verify(taskService, never()).create(anyInt(), any());
    }

    @Test
    void unknownIdShowsTheErrorPage() throws Exception {
        when(taskService.find(1, 5, 99)).thenThrow(new NotFoundException("Task 99 does not exist."));

        mockMvc.perform(get("/projects/1/subprojects/5/tasks/99/edit")
                        .sessionAttr(SessionKeys.ROLE, Role.EDITOR))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("Task 99 does not exist.")));
    }

    private MockHttpServletRequestBuilder taskPost(String hours) {
        return post("/projects/1/subprojects/5/tasks")
                .sessionAttr(SessionKeys.ROLE, Role.EDITOR)
                .param("name", "Payment")
                .param("competencyId", "1")
                .param("estimatedHours", hours)
                .param("startDate", "2026-01-05")
                .param("endDate", "2026-01-09");
    }
}
