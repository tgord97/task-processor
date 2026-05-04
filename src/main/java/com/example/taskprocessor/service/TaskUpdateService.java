package com.example.taskprocessor.service;

import com.example.taskprocessor.exception.TaskNotFoundException;
import com.example.taskprocessor.metrics.TaskMetrics;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskUpdateService {

    private final TaskRepository taskRepository;
    private final TaskMetrics taskMetrics;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProgress(Long taskId, String executionToken, int progress, String result) {
        Task task = findActiveTask(taskId, executionToken);
        if (task == null) {
            return;
        }
        task.setProgress(progress);
        task.setResult(result);
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
        taskMetrics.recordProgressUpdate();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(Long taskId, String executionToken, String result) {
        Task task = findActiveTask(taskId, executionToken);
        if (task == null) {
            return;
        }
        Instant now = Instant.now();
        task.setStatus(TaskStatus.COMPLETED);
        task.setProgress(100);
        task.setResult(result);
        task.setFinishedAt(now);
        task.setExecutionToken(null);
        task.setUpdatedAt(now);
        taskRepository.save(task);
        taskMetrics.recordCompleted(Duration.between(task.getStartedAt(), now));
        log.info("Completed task id={}", taskId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(Long taskId, String executionToken, String result) {
        Task task = findActiveTask(taskId, executionToken);
        if (task == null) {
            return;
        }
        Instant now = Instant.now();
        task.setStatus(TaskStatus.FAILED);
        task.setResult(result);
        task.setRetryCount(task.getRetryCount() + 1);
        task.setFinishedAt(now);
        task.setExecutionToken(null);
        task.setUpdatedAt(now);
        taskRepository.save(task);
        taskMetrics.recordFailed(Duration.between(task.getStartedAt(), now));
        log.warn("Failed task id={} result={}", taskId, result);
    }

    private Task findActiveTask(Long taskId, String executionToken) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        if (task.getStatus() != TaskStatus.IN_PROGRESS || !executionToken.equals(task.getExecutionToken())) {
            taskMetrics.recordStaleUpdateSkip();
            log.warn("Skipping stale update for task id={}", taskId);
            return null;
        }
        return task;
    }
}
