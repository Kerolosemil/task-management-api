package com.kerolos.task_management_api.service;

import com.kerolos.task_management_api.dto.TaskMapper;
import com.kerolos.task_management_api.dto.TaskRequest;
import com.kerolos.task_management_api.dto.TaskResponse;
import com.kerolos.task_management_api.entity.Task;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.kerolos.task_management_api.repository.TaskRepository;
import com.kerolos.task_management_api.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.kerolos.task_management_api.entity.User;
import com.kerolos.task_management_api.exception.ResourceNotFoundException;
import com.kerolos.task_management_api.repository.UserRepository;

import org.springframework.stereotype.Service;



@Service




public class TaskService {


    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    private User getUserByEmail(String email) {
    return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException("User not found"));
}

 public Page<TaskResponse> getAllTasks(
        String email, Pageable pageable) {

    return taskRepository
            .findAllByUser_Email(email, pageable)
            .map(TaskMapper::toResponse);
}

public TaskResponse getTaskById(Long id, String email) {

    Task task = taskRepository
            .findByIdAndUser_Email(id, email)
            .orElseThrow(() ->
                new ResourceNotFoundException("Task not found"));

    return TaskMapper.toResponse(task);
}

public TaskResponse createTask(
        TaskRequest request, String email) {

    User user = getUserByEmail(email);

    Task task = TaskMapper.toEntity(request);
    task.setUser(user);

    Task savedTask = taskRepository.save(task);

    return TaskMapper.toResponse(savedTask);
}

public TaskResponse updateTask(
        Long id, TaskRequest request, String email) {

    Task existingTask = taskRepository
            .findByIdAndUser_Email(id, email)
            .orElseThrow(() ->
                new ResourceNotFoundException("Task not found"));

    existingTask.setTitle(request.getTitle());
    existingTask.setDescription(request.getDescription());
    existingTask.setCompleted(request.isCompleted());

    return TaskMapper.toResponse(
            taskRepository.save(existingTask));
}

public void deleteTask(Long id, String email) {

    Task task = taskRepository
            .findByIdAndUser_Email(id, email)
            .orElseThrow(() ->
                new ResourceNotFoundException("Task not found"));

    taskRepository.delete(task);
}
}
