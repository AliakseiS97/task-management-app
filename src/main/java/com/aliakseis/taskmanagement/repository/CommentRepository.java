package com.aliakseis.taskmanagement.repository;

import com.aliakseis.taskmanagement.model.Comment;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findAllByTaskId(Long taskId, Pageable pageable);

    Optional<Comment> findByIdAndUserEmail(Long id, String email);
}
