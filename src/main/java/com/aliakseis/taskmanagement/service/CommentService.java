package com.aliakseis.taskmanagement.service;

import com.aliakseis.taskmanagement.dto.comment.CommentRequestDto;
import com.aliakseis.taskmanagement.dto.comment.CommentResponseDto;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface CommentService {
    CommentResponseDto create(String email, CommentRequestDto requestDto);

    List<CommentResponseDto> getAllByTask(String email, Long taskId, Pageable pageable);

    void delete(String email, Long id);
}
