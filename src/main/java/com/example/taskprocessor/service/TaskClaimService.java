package com.example.taskprocessor.service;

import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskClaimService {

    private final TaskRepository taskRepository;

    @Transactional
    public Optional<Task> claimNextNewTask() {
        return taskRepository.findAndLockNextNewTask()
                .map(this::markInProgress);
    }

    private Task markInProgress(Task task) {
        Instant now = Instant.now();
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setStartedAt(now);
        task.setUpdatedAt(now);
        task.setResult("Task started");
        task.setExecutionToken(UUID.randomUUID().toString());
        Task savedTask = taskRepository.saveAndFlush(task);
        log.info("Claimed task id={} for async execution", savedTask.getId());
        return savedTask;
    }
}
