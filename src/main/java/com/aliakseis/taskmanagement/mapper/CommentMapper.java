package com.aliakseis.taskmanagement.mapper;

import com.aliakseis.taskmanagement.dto.comment.CommentRequestDto;
import com.aliakseis.taskmanagement.dto.comment.CommentResponseDto;
import com.aliakseis.taskmanagement.model.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CommentMapper {
    @Mapping(target = "taskId", source = "task.id")
    @Mapping(target = "userId", source = "user.id")
    CommentResponseDto toDto(Comment comment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "timestamp", ignore = true)
    @Mapping(target = "task", ignore = true)
    @Mapping(target = "user", ignore = true)
    Comment toModel(CommentRequestDto requestDto);
}
