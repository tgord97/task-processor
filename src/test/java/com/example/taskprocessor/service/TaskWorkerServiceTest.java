package com.example.taskprocessor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.taskprocessor.config.WorkerProperties;
import com.example.taskprocessor.metrics.TaskMetrics;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskWorkerServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskClaimService taskClaimService;

    @Mock
    private TaskExecutionService taskExecutionService;

    @Mock
    private ExecutorService taskExecutor;

    @Mock
    private TaskMetrics taskMetrics;

    private final WorkerProperties workerProperties = new WorkerProperties(
            2,
            2,
            3,
            Duration.ofMillis(100),
            Duration.ofMillis(100),
            Duration.ofMillis(100),
            Duration.ofMinutes(15)
    );

    private TaskWorkerService taskWorkerService;

    @BeforeEach
    void setUp() {
        taskWorkerService = new TaskWorkerService(
                taskRepository,
                taskClaimService,
                taskExecutionService,
                taskExecutor,
                workerProperties,
                taskMetrics
        );
    }

    @Test
    void pickAndSubmitNextTaskSubmitsClaimedTask() {
        Task task = new Task();
        task.setId(1L);
        when(taskClaimService.claimNextNewTask()).thenReturn(Optional.of(task));
        when(taskExecutor.submit(any(Runnable.class))).thenReturn(CompletableFuture.completedFuture(null));

        boolean submitted = taskWorkerService.pickAndSubmitNextTask();

        assertThat(submitted).isTrue();
        verify(taskExecutor).submit(any(Runnable.class));
        verify(taskMetrics).recordStarted();
    }

    @Test
    void pickAndSubmitNextTaskReturnsFalseWhenNoTaskClaimed() {
        when(taskClaimService.claimNextNewTask()).thenReturn(Optional.empty());

        boolean submitted = taskWorkerService.pickAndSubmitNextTask();

        assertThat(submitted).isFalse();
        verifyNoInteractions(taskExecutor, taskExecutionService);
    }

    @Test
    void retryFailedTasksRecordsMetricWhenRowsUpdated() {
        when(taskRepository.scheduleFailedTasksForRetry(
                any(),
                any(),
                any(Integer.class),
                any(),
                any()
        )).thenReturn(2);

        taskWorkerService.retryFailedTasks();

        verify(taskRepository).scheduleFailedTasksForRetry(
                any(),
                any(),
                any(Integer.class),
                any(),
                any()
        );
        verify(taskMetrics).recordFailedRetry(2);
    }

    @Test
    void recoverStaleTasksRecordsMetricWhenRowsUpdated() {
        when(taskRepository.retryStaleTasks(
                any(TaskStatus.class),
                any(TaskStatus.class),
                any(),
                any(Integer.class),
                any(),
                any()
        )).thenReturn(1);
        when(taskRepository.failStaleTasks(
                any(TaskStatus.class),
                any(TaskStatus.class),
                any(),
                any(Integer.class),
                any(),
                any(),
                any()
        )).thenReturn(1);

        taskWorkerService.recoverStaleTasks();

        verify(taskMetrics).recordStaleRecovery(1, 1);
    }
}
