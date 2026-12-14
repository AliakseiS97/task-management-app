package com.aliakseis.taskmanagement.dto.attachment;

public record AttachmentFileDto(
        String filename,
        String contentType,
        byte[] content
) {
}
