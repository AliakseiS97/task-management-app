package com.aliakseis.taskmanagement.notification;

import com.aliakseis.taskmanagement.model.Task;
import java.time.LocalDate;

public record TaskAssignedEvent(
        String assigneeEmail,
        String assigneeFirstName,
        Long taskId,
        String taskName,
        String projectName,
        Task.Priority priority,
        LocalDate dueDate,
        String assignedBy
) {
    public static TaskAssignedEvent of(Task task, String assignedBy) {
        return new TaskAssignedEvent(
                task.getAssignee().getEmail(),
                task.getAssignee().getFirstName(),
                task.getId(),
                task.getName(),
                task.getProject().getName(),
                task.getPriority(),
                task.getDueDate(),
                assignedBy
        );
    }
}
