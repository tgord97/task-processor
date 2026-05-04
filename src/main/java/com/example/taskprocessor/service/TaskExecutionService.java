package com.example.taskprocessor.service;

import com.example.taskprocessor.config.WorkerProperties;
import com.example.taskprocessor.model.Task;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskExecutionService {

    private final TaskUpdateService taskUpdateService;
    private final WorkerProperties workerProperties;

    public void execute(Task task) {
        try {
            long durationMs = task.getDurationMs();
            long intervalMs = Math.max(100L, workerProperties.progressInterval().toMillis());
            long elapsedMs = 0L;

            while (elapsedMs < durationMs) {
                long sleepMs = Math.min(intervalMs, durationMs - elapsedMs);
                Thread.sleep(sleepMs);
                elapsedMs += sleepMs;

                int progress = Math.min(99, (int) ((elapsedMs * 100) / durationMs));
                if (progress < 100) {
                    taskUpdateService.updateProgress(
                            task.getId(),
                            task.getExecutionToken(),
                            progress,
                            "Task is in progress: " + progress + "%"
                    );
                }
            }

            taskUpdateService.complete(task.getId(), task.getExecutionToken(), "Task completed successfully");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            taskUpdateService.fail(task.getId(), task.getExecutionToken(), "Task interrupted");
        } catch (Exception e) {
            log.error("Task execution failed id={}", task.getId(), e);
            taskUpdateService.fail(task.getId(), task.getExecutionToken(), "Task failed: " + e.getMessage());
        }
    }
}
