package com.aliakseis.taskmanagement.mapper;

import com.aliakseis.taskmanagement.dto.attachment.AttachmentResponseDto;
import com.aliakseis.taskmanagement.model.Attachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AttachmentMapper {
    @Mapping(target = "taskId", source = "task.id")
    AttachmentResponseDto toDto(Attachment attachment);
}
