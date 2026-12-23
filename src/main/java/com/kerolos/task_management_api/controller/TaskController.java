
package com.kerolos.task_management_api.controller;

import com.kerolos.task_management_api.dto.TaskRequest;
import com.kerolos.task_management_api.dto.TaskResponse;
import com.kerolos.task_management_api.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public Page<TaskResponse> getAllTasks(
            Pageable pageable,
            Principal principal) {

        return taskService.getAllTasks(
                principal.getName(), pageable);
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(
            @PathVariable Long id,
            Principal principal) {

        return taskService.getTaskById(
                id, principal.getName());
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request,
            Principal principal) {

        TaskResponse createdTask = taskService.createTask(
                request, principal.getName());

        URI location = URI.create(
                "/api/tasks/" + createdTask.getId());

        return ResponseEntity.created(location)
                .body(createdTask);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request,
            Principal principal) {

        return taskService.updateTask(
                id, request, principal.getName());
    }

        @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            Principal principal) {

        taskService.deleteTask(
                id, principal.getName());

        return ResponseEntity.noContent().build();
    }

}
