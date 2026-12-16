package com.aliakseis.taskmanagement.notification;

import com.aliakseis.taskmanagement.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TaskNotificationListener {
    private final EmailService emailService;

    @TransactionalEventListener
    public void onTaskAssigned(TaskAssignedEvent event) {
        String subject = "New task assigned: " + event.taskName();
        String text = """
                Hello, %s!

                You have been assigned a task.

                Task: %s (#%d)
                Project: %s
                Priority: %s
                Due date: %s
                Assigned by: %s
                """.formatted(
                event.assigneeFirstName(),
                event.taskName(),
                event.taskId(),
                event.projectName(),
                event.priority(),
                event.dueDate() == null ? "not set" : event.dueDate(),
                event.assignedBy()
        );
        emailService.send(event.assigneeEmail(), subject, text);
    }

    @TransactionalEventListener
    public void onCommentAdded(CommentAddedEvent event) {
        String subject = "New comment on task: " + event.taskName();
        String text = """
                Hello, %s!

                %s commented on your task.

                Task: %s (#%d)
                Project: %s

                Comment:
                %s
                """.formatted(
                event.recipientFirstName(),
                event.authorEmail(),
                event.taskName(),
                event.taskId(),
                event.projectName(),
                event.text()
        );
        emailService.send(event.recipientEmail(), subject, text);
    }
}
