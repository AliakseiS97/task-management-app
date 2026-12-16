package com.aliakseis.taskmanagement.notification;

import com.aliakseis.taskmanagement.model.Comment;
import com.aliakseis.taskmanagement.model.Task;

public record CommentAddedEvent(
        String recipientEmail,
        String recipientFirstName,
        Long taskId,
        String taskName,
        String projectName,
        String authorEmail,
        String text
) {
    public static CommentAddedEvent of(Comment comment) {
        Task task = comment.getTask();
        return new CommentAddedEvent(
                task.getAssignee().getEmail(),
                task.getAssignee().getFirstName(),
                task.getId(),
                task.getName(),
                task.getProject().getName(),
                comment.getUser().getEmail(),
                comment.getText()
        );
    }
}
