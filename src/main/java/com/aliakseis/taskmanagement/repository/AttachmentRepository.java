package com.aliakseis.taskmanagement.repository;

import com.aliakseis.taskmanagement.model.Attachment;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    Page<Attachment> findAllByTaskId(Long taskId, Pageable pageable);

    Optional<Attachment> findByIdAndTaskProjectOwnerEmail(Long id, String email);
}
