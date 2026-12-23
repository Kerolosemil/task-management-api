
package com.kerolos.task_management_api.repository;

import com.kerolos.task_management_api.entity.Task;
import com.kerolos.task_management_api.entity.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void repository_shouldLoadSuccessfully() {
        assertThat(taskRepository).isNotNull();
    }

    @Test
    void saveTask_shouldSaveAndRetrieveTask() {

        User user = new User();
        user.setUsername("testuser");
        user.setEmail("save_" + UUID.randomUUID() + "@example.com");
        user.setPassword("password123");

        User savedUser = userRepository.save(user);

        Task task = new Task();
        task.setTitle("Learn Repository Testing");
        task.setDescription("Testing database operations");
        task.setCompleted(false);
        task.setUser(savedUser);

        Task savedTask = taskRepository.save(task);

        Optional<Task> foundTask =
                taskRepository.findById(savedTask.getId());

        assertThat(foundTask).isPresent();
        assertThat(foundTask.get().getTitle())
                .isEqualTo("Learn Repository Testing");
        assertThat(foundTask.get().isCompleted()).isFalse();
    }

    @Test
    void findAllByUserEmail_shouldReturnOnlyUserTasks() {

        String user1Email =
                "user1_" + UUID.randomUUID() + "@example.com";

        String user2Email =
                "user2_" + UUID.randomUUID() + "@example.com";

        User user1 = new User();
        user1.setUsername("user1");
        user1.setEmail(user1Email);
        user1.setPassword("password123");

        User user2 = new User();
        user2.setUsername("user2");
        user2.setEmail(user2Email);
        user2.setPassword("password123");

        User savedUser1 = userRepository.save(user1);
        User savedUser2 = userRepository.save(user2);

        Task task1 = new Task();
        task1.setTitle("User 1 Task");
        task1.setUser(savedUser1);
        taskRepository.save(task1);

        Task task2 = new Task();
        task2.setTitle("User 2 Task");
        task2.setUser(savedUser2);
        taskRepository.save(task2);

        Page<Task> result = taskRepository.findAllByUser_Email(
                user1Email,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle())
                .isEqualTo("User 1 Task");
    }
    @Test
void findByIdAndUserEmail_shouldReturnTaskOnlyForOwner() {

    User user1 = new User();
    user1.setUsername("owner");
    user1.setEmail("owner_" + UUID.randomUUID() + "@example.com");
    user1.setPassword("password123");

    User user2 = new User();
    user2.setUsername("other");
    user2.setEmail("other_" + UUID.randomUUID() + "@example.com");
    user2.setPassword("password123");

    User savedUser1 = userRepository.save(user1);
    User savedUser2 = userRepository.save(user2);

    Task task = new Task();
    task.setTitle("Private Task");
    task.setUser(savedUser1);

    Task savedTask = taskRepository.save(task);

    Optional<Task> ownerResult =
            taskRepository.findByIdAndUser_Email(
                    savedTask.getId(),
                    savedUser1.getEmail()
            );

    Optional<Task> otherUserResult =
            taskRepository.findByIdAndUser_Email(
                    savedTask.getId(),
                    savedUser2.getEmail()
            );

    assertThat(ownerResult).isPresent();
    assertThat(ownerResult.get().getTitle()).isEqualTo("Private Task");

    assertThat(otherUserResult).isEmpty();
}
}
