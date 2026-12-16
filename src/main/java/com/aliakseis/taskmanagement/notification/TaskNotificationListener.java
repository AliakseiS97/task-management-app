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
}
