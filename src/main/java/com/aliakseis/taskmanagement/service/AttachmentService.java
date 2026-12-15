package com.aliakseis.taskmanagement.service;

import com.aliakseis.taskmanagement.dto.attachment.AttachmentFileDto;
import com.aliakseis.taskmanagement.dto.attachment.AttachmentResponseDto;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface AttachmentService {
    AttachmentResponseDto upload(String email, Long taskId, MultipartFile file);

    List<AttachmentResponseDto> getAllByTask(String email, Long taskId, Pageable pageable);

    AttachmentFileDto download(String email, Long id);

    void delete(String email, Long id);
}
