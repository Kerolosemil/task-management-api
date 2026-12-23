
package com.kerolos.task_management_api.controller;

import com.kerolos.task_management_api.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.kerolos.task_management_api.service.JwtService;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.kerolos.task_management_api.dto.TaskResponse;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.kerolos.task_management_api.dto.TaskRequest;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@EnableSpringDataWebSupport
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
private TaskService taskService;

@MockitoBean
private JwtService jwtService;

@MockitoBean
private UserDetailsService userDetailsService;

    @Test
    void getAllTasks_shouldReturn200() throws Exception {

        when(taskService.getAllTasks(
                "kerolos@example.com",
                PageRequest.of(0, 20)
        )).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/tasks")
                .principal(() -> "kerolos@example.com"))
                .andExpect(status().isOk());
    }
    @Test
void getTaskById_shouldReturn200() throws Exception {

    TaskResponse response = new TaskResponse();
    response.setId(1L);
    response.setTitle("Learn Spring Boot");
    response.setDescription("Practice Controller Testing");
    response.setCompleted(false);

    when(taskService.getTaskById(1L, "kerolos@example.com"))
            .thenReturn(response);

    mockMvc.perform(get("/api/tasks/1")
            .principal(() -> "kerolos@example.com"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Learn Spring Boot"));

    verify(taskService).getTaskById(1L, "kerolos@example.com");
}

@Test
void createTask_shouldReturn201() throws Exception {

    TaskResponse response = new TaskResponse();
    response.setId(10L);
    response.setTitle("Learn Spring Boot");
    response.setDescription("Practice POST endpoint");
    response.setCompleted(false);

    when(taskService.createTask(any(TaskRequest.class), eq("kerolos@example.com")))
            .thenReturn(response);

    mockMvc.perform(post("/api/tasks")
            .principal(() -> "kerolos@example.com")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {
                        "title": "Learn Spring Boot",
                        "description": "Practice POST endpoint",
                        "completed": false
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
}
@Test
void updateTask_shouldReturn200() throws Exception {

    TaskResponse response = new TaskResponse();
    response.setId(1L);
    response.setTitle("Updated Task");
    response.setDescription("Updated Description");
    response.setCompleted(true);

    when(taskService.updateTask(
            eq(1L),
            any(TaskRequest.class),
            eq("kerolos@example.com")
    )).thenReturn(response);

    mockMvc.perform(put("/api/tasks/1")
            .principal(() -> "kerolos@example.com")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {
                        "title": "Updated Task",
                        "description": "Updated Description",
                        "completed": true
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Updated Task"))
            .andExpect(jsonPath("$.completed").value(true));
}

@Test
void deleteTask_shouldReturn204() throws Exception {

    mockMvc.perform(delete("/api/tasks/1")
            .principal(() -> "kerolos@example.com"))
            .andExpect(status().isNoContent());

    verify(taskService).deleteTask(1L, "kerolos@example.com");
}
}
