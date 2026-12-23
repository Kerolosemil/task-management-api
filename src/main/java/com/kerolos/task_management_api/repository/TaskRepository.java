package com.kerolos.task_management_api.repository;

import com.kerolos.task_management_api.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findAllByUser_Email(String email, Pageable pageable);

    Optional<Task> findByIdAndUser_Email(Long id, String email);
}