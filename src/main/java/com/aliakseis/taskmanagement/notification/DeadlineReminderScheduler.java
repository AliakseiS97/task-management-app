package com.aliakseis.taskmanagement.notification;

import com.aliakseis.taskmanagement.model.Task;
import com.aliakseis.taskmanagement.model.User;
import com.aliakseis.taskmanagement.repository.TaskRepository;
import com.aliakseis.taskmanagement.service.EmailService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeadlineReminderScheduler {
    private final TaskRepository taskRepository;
    private final EmailService emailService;

    @Scheduled(cron = "${app.notifications.deadline-cron}")
    @Transactional(readOnly = true)
    public void sendDeadlineReminders() {
        LocalDate today = LocalDate.now();
        List<Task> tasks = taskRepository.findAllByDueDateBetweenAndStatusNotAndAssigneeIsNotNull(
                today, today.plusDays(1), Task.Status.COMPLETED);
        Map<User, List<Task>> tasksByAssignee = tasks.stream()
                .sorted(Comparator.comparing(Task::getDueDate).thenComparing(Task::getId))
                .collect(Collectors.groupingBy(
                        Task::getAssignee, LinkedHashMap::new, Collectors.toList()));
        tasksByAssignee.forEach((assignee, assigneeTasks) ->
                sendReminder(assignee, assigneeTasks, today));
        log.info("Deadline reminders: {} task(s), {} assignee(s)",
                tasks.size(), tasksByAssignee.size());
    }

    private void sendReminder(User assignee, List<Task> tasks, LocalDate today) {
        String taskLines = tasks.stream()
                .map(task -> "- %s (#%d), project %s, priority %s, due %s (%s)".formatted(
                        task.getName(),
                        task.getId(),
                        task.getProject().getName(),
                        task.getPriority(),
                        task.getDueDate(),
                        task.getDueDate().equals(today) ? "today" : "tomorrow"))
                .collect(Collectors.joining(System.lineSeparator()));
        String subject = "Task deadlines: %d task(s) due soon".formatted(tasks.size());
        String text = """
                Hello, %s!

                These tasks assigned to you are due soon:

                %s
                """.formatted(assignee.getFirstName(), taskLines);
        emailService.send(assignee.getEmail(), subject, text);
    }
}
