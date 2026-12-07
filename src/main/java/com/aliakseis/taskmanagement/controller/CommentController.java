package com.aliakseis.taskmanagement.controller;

import com.aliakseis.taskmanagement.dto.comment.CommentRequestDto;
import com.aliakseis.taskmanagement.dto.comment.CommentResponseDto;
import com.aliakseis.taskmanagement.service.CommentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDto create(
            Authentication authentication,
            @RequestBody @Valid CommentRequestDto requestDto
    ) {
        return commentService.create(authentication.getName(), requestDto);
    }

    @GetMapping
    public List<CommentResponseDto> getAllByTask(
            Authentication authentication,
            @RequestParam Long taskId,
            @PageableDefault(size = 20, sort = "timestamp") Pageable pageable
    ) {
        return commentService.getAllByTask(authentication.getName(), taskId, pageable);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        commentService.delete(authentication.getName(), id);
    }
}
