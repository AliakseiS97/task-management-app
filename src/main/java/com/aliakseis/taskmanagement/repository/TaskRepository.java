package com.aliakseis.taskmanagement.repository;

import com.aliakseis.taskmanagement.model.Task;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findAllByProjectId(Long projectId, Pageable pageable);

    Optional<Task> findByIdAndProjectOwnerEmail(Long id, String email);

    boolean existsByIdAndProjectOwnerEmail(Long id, String email);

    @EntityGraph(attributePaths = {"assignee", "project"})
    List<Task> findAllByDueDateBetweenAndStatusNotAndAssigneeIsNotNull(
            LocalDate from,
            LocalDate to,
            Task.Status status
    );
}
