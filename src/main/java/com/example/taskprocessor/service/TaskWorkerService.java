package com.example.taskprocessor.service;

import com.example.taskprocessor.config.WorkerProperties;
import com.example.taskprocessor.metrics.TaskMetrics;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskWorkerService {

    private final TaskRepository taskRepository;
    private final TaskClaimService taskClaimService;
    private final TaskExecutionService taskExecutionService;
    private final ExecutorService taskExecutor;
    private final WorkerProperties workerProperties;
    private final TaskMetrics taskMetrics;

    @Scheduled(fixedDelayString = "${app.worker.poll-delay}")
    public void processNewTasks() {
        for (int i = 0; i < workerProperties.batchSize(); i++) {
            boolean taskSubmitted = pickAndSubmitNextTask();
            if (!taskSubmitted) {
                return;
            }
        }
    }

    public boolean pickAndSubmitNextTask() {
        return taskClaimService.claimNextNewTask()
                .map(task -> {
                    taskExecutor.submit(() -> taskExecutionService.execute(task));
                    taskMetrics.recordStarted();
                    return true;
                })
                .orElse(false);
    }

    @Scheduled(fixedDelayString = "${app.worker.stale-timeout}")
    @Transactional
    public void recoverStaleTasks() {
        Instant now = Instant.now();
        Instant staleBefore = now.minus(workerProperties.staleTimeout());
        int retried = taskRepository.retryStaleTasks(
                TaskStatus.IN_PROGRESS,
                TaskStatus.NEW,
                staleBefore,
                workerProperties.maxRetries(),
                "Task timed out and was scheduled for retry",
                now
        );
        int failed = taskRepository.failStaleTasks(
                TaskStatus.IN_PROGRESS,
                TaskStatus.FAILED,
                staleBefore,
                workerProperties.maxRetries(),
                "Task execution timed out",
                now,
                now
        );
        if (retried > 0 || failed > 0) {
            taskMetrics.recordStaleRecovery(retried, failed);
            log.warn("Recovered stale tasks retryCount={} failedCount={}", retried, failed);
        }
    }

    @Scheduled(fixedDelayString = "${app.worker.retry-delay}")
    @Transactional
    public void retryFailedTasks() {
        int updated = taskRepository.scheduleFailedTasksForRetry(
                TaskStatus.FAILED,
                TaskStatus.NEW,
                workerProperties.maxRetries(),
                "Task scheduled for retry",
                Instant.now()
        );
        if (updated > 0) {
            taskMetrics.recordFailedRetry(updated);
            log.info("Scheduled failed tasks for retry count={}", updated);
        }
    }

}
