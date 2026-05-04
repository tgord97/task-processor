package com.example.taskprocessor.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskMetrics {

    private final MeterRegistry meterRegistry;
    private final ExecutorService taskExecutor;

    private Counter registeredTasks;
    private Counter startedTasks;
    private Counter completedTasks;
    private Counter failedTasks;
    private Counter progressUpdates;
    private Counter staleRetriedTasks;
    private Counter staleFailedTasks;
    private Counter failedRetriedTasks;
    private Counter staleUpdateSkips;
    private Timer executionTimer;

    @PostConstruct
    void init() {
        registeredTasks = counter("task.registered", "Registered tasks");
        startedTasks = counter("task.started", "Tasks submitted to workers");
        completedTasks = counter("task.completed", "Successfully completed tasks");
        failedTasks = counter("task.failed", "Failed tasks");
        progressUpdates = counter("task.progress.updated", "Task progress updates");
        staleRetriedTasks = counter("task.stale.retried", "Stale tasks returned to NEW");
        staleFailedTasks = counter("task.stale.failed", "Stale tasks marked as FAILED");
        failedRetriedTasks = counter("task.retry.scheduled", "FAILED tasks returned to NEW");
        staleUpdateSkips = counter("task.stale.update.skipped", "Ignored updates from stale workers");
        executionTimer = Timer.builder("task.execution.duration")
                .description("Task execution duration")
                .register(meterRegistry);

        if (taskExecutor instanceof ThreadPoolExecutor executor) {
            meterRegistry.gauge("task.worker.pool.active", executor, ThreadPoolExecutor::getActiveCount);
            meterRegistry.gauge("task.worker.pool.size", executor, ThreadPoolExecutor::getPoolSize);
            meterRegistry.gauge("task.worker.pool.queue.size", executor, value -> value.getQueue().size());
            meterRegistry.gauge("task.worker.pool.completed", executor, ThreadPoolExecutor::getCompletedTaskCount);
        }
    }

    public void recordRegistered() {
        registeredTasks.increment();
    }

    public void recordStarted() {
        startedTasks.increment();
    }

    public void recordCompleted(Duration duration) {
        completedTasks.increment();
        executionTimer.record(duration);
    }

    public void recordFailed(Duration duration) {
        failedTasks.increment();
        executionTimer.record(duration);
    }

    public void recordProgressUpdate() {
        progressUpdates.increment();
    }

    public void recordStaleRecovery(int retried, int failed) {
        staleRetriedTasks.increment(retried);
        staleFailedTasks.increment(failed);
    }

    public void recordFailedRetry(int count) {
        failedRetriedTasks.increment(count);
    }

    public void recordStaleUpdateSkip() {
        staleUpdateSkips.increment();
    }

    private Counter counter(String name, String description) {
        return Counter.builder(name)
                .description(description)
                .register(meterRegistry);
    }
}
