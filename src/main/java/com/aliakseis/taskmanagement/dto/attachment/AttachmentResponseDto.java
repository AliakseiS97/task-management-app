package com.aliakseis.taskmanagement.dto.attachment;

import java.time.LocalDateTime;

public record AttachmentResponseDto(
        Long id,
        Long taskId,
        String filename,
        String contentType,
        Long size,
        LocalDateTime uploadDate
) {
}
