
package com.kerolos.task_management_api.service;

import com.kerolos.task_management_api.dto.TaskRequest;
import com.kerolos.task_management_api.dto.TaskResponse;
import com.kerolos.task_management_api.entity.Task;
import com.kerolos.task_management_api.entity.User;
import com.kerolos.task_management_api.repository.TaskRepository;
import com.kerolos.task_management_api.repository.UserRepository;
import com.kerolos.task_management_api.exception.ResourceNotFoundException;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;



@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;


    @Test
void createTask_shouldSaveTaskWithCorrectUser() {
    // Arrange
    String email = "kerolos@example.com";
    User user = new User();

    TaskRequest request = new TaskRequest();
    request.setTitle("Learn Unit Testing");
    request.setDescription("Practice Mockito with Spring Boot");
    request.setCompleted(false);

    when(userRepository.findByEmail(email))
            .thenReturn(Optional.of(user));

    when(taskRepository.save(any(Task.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    TaskResponse response = taskService.createTask(request, email);

    // Assert
    ArgumentCaptor<Task> taskCaptor =
            ArgumentCaptor.forClass(Task.class);

    verify(taskRepository).save(taskCaptor.capture());

    Task savedTask = taskCaptor.getValue();

    assertSame(user, savedTask.getUser());
    assertEquals("Learn Unit Testing", savedTask.getTitle());
    assertNotNull(response);
}

    @Test
    void deleteTask_shouldDeleteTask_whenTaskBelongsToUser() {

        // Arrange
        Long taskId = 2L;
        String email = "kerolos@example.com";

        Task task = new Task();

        when(taskRepository.findByIdAndUser_Email(taskId, email))
                .thenReturn(Optional.of(task));

        // Act
        taskService.deleteTask(taskId, email);

        // Assert
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_shouldThrowException_whenTaskDoesNotBelongToUser() {

        // Arrange
        Long taskId = 2L;
        String email = "testuser@example.com";

        when(taskRepository.findByIdAndUser_Email(taskId, email))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(taskId, email)
        );

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
void updateTask_shouldThrowException_whenTaskDoesNotBelongToUser() {

    Long taskId = 2L;
    String email = "testuser@example.com";

    TaskRequest request = new TaskRequest();
    request.setTitle("Hacked Title");
    request.setDescription("Trying to update another user's task");
    request.setCompleted(true);

    when(taskRepository.findByIdAndUser_Email(taskId, email))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> taskService.updateTask(taskId, request, email)
    );

    verify(taskRepository, never()).save(any(Task.class));
}
@Test
void updateTask_shouldUpdateTask_whenTaskBelongsToUser() {

    Long taskId = 2L;
    String email = "kerolos@example.com";

    Task existingTask = new Task();
    existingTask.setTitle("Old Title");
    existingTask.setDescription("Old Description");
    existingTask.setCompleted(false);

    TaskRequest request = new TaskRequest();
    request.setTitle("Updated Title");
    request.setDescription("Updated Description");
    request.setCompleted(true);

    when(taskRepository.findByIdAndUser_Email(taskId, email))
            .thenReturn(Optional.of(existingTask));

    when(taskRepository.save(existingTask))
            .thenReturn(existingTask);

    TaskResponse response =
            taskService.updateTask(taskId, request, email);

    assertEquals("Updated Title", existingTask.getTitle());
    assertEquals("Updated Description", existingTask.getDescription());
    assertTrue(existingTask.isCompleted());
    assertNotNull(response);

    verify(taskRepository).save(existingTask);
}
@Test
void getTaskById_shouldReturnTask_whenTaskBelongsToUser() {

    // Arrange
    Long taskId = 2L;
    String email = "kerolos@example.com";

    Task task = new Task();
    task.setTitle("Learn Spring Boot");
    task.setDescription("Practice Unit Testing");
    task.setCompleted(false);

    when(taskRepository.findByIdAndUser_Email(taskId, email))
            .thenReturn(Optional.of(task));

    // Act
    TaskResponse response = taskService.getTaskById(taskId, email);

    // Assert
    assertNotNull(response);
    assertEquals("Learn Spring Boot", response.getTitle());

    verify(taskRepository).findByIdAndUser_Email(taskId, email);
}
@Test
void getTaskById_shouldThrowException_whenTaskDoesNotBelongToUser() {

    Long taskId = 2L;
    String email = "testuser@example.com";

    when(taskRepository.findByIdAndUser_Email(taskId, email))
            .thenReturn(Optional.empty());

    assertThrows(
            ResourceNotFoundException.class,
            () -> taskService.getTaskById(taskId, email)
    );
}
@Test
void getAllTasks_shouldReturnUserTasks() {

    // Arrange
    String email = "kerolos@example.com";

    Pageable pageable = PageRequest.of(0, 5);

    Task task = new Task();
    task.setTitle("Learn Spring Boot");
    task.setDescription("Practice Testing");

    Page<Task> taskPage = new PageImpl<>(List.of(task));

    when(taskRepository.findAllByUser_Email(email, pageable))
            .thenReturn(taskPage);

    // Act
    Page<TaskResponse> response =
            taskService.getAllTasks(email, pageable);

    // Assert
    assertNotNull(response);
    assertEquals(1, response.getTotalElements());
    assertEquals("Learn Spring Boot",
            response.getContent().get(0).getTitle());

    verify(taskRepository).findAllByUser_Email(email, pageable);
}

}
