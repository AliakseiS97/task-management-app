package com.aliakseis.taskmanagement.service.impl;

import com.aliakseis.taskmanagement.dto.comment.CommentRequestDto;
import com.aliakseis.taskmanagement.dto.comment.CommentResponseDto;
import com.aliakseis.taskmanagement.exception.EntityNotFoundException;
import com.aliakseis.taskmanagement.mapper.CommentMapper;
import com.aliakseis.taskmanagement.model.Comment;
import com.aliakseis.taskmanagement.model.Task;
import com.aliakseis.taskmanagement.model.User;
import com.aliakseis.taskmanagement.notification.CommentAddedEvent;
import com.aliakseis.taskmanagement.repository.CommentRepository;
import com.aliakseis.taskmanagement.repository.TaskRepository;
import com.aliakseis.taskmanagement.repository.UserRepository;
import com.aliakseis.taskmanagement.service.CommentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public CommentResponseDto create(String email, CommentRequestDto requestDto) {
        Task task = taskRepository.findByIdAndProjectOwnerEmail(requestDto.taskId(), email)
                .orElseThrow(() -> taskNotFound(requestDto.taskId()));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with email: " + email));
        Comment comment = commentMapper.toModel(requestDto);
        comment.setTask(task);
        comment.setUser(user);
        Comment savedComment = commentRepository.save(comment);
        User assignee = task.getAssignee();
        if (assignee != null && !assignee.getId().equals(user.getId())) {
            eventPublisher.publishEvent(CommentAddedEvent.of(savedComment));
        }
        return commentMapper.toDto(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDto> getAllByTask(String email, Long taskId, Pageable pageable) {
        if (!taskRepository.existsByIdAndProjectOwnerEmail(taskId, email)) {
            throw taskNotFound(taskId);
        }
        return commentRepository.findAllByTaskId(taskId, pageable).stream()
                .map(commentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void delete(String email, Long id) {
        Comment comment = commentRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Comment not found with id: " + id));
        commentRepository.delete(comment);
    }

    private EntityNotFoundException taskNotFound(Long taskId) {
        return new EntityNotFoundException("Task not found with id: " + taskId);
    }
}
