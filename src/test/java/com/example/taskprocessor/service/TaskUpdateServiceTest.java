package com.example.taskprocessor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.taskprocessor.metrics.TaskMetrics;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskUpdateServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMetrics taskMetrics;

    @InjectMocks
    private TaskUpdateService taskUpdateService;

    @Test
    void updateProgressUpdatesActiveTask() {
        Task task = activeTask();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskUpdateService.updateProgress(1L, "token", 50, "half done");

        assertThat(task.getProgress()).isEqualTo(50);
        assertThat(task.getResult()).isEqualTo("half done");
        verify(taskRepository).save(task);
        verify(taskMetrics).recordProgressUpdate();
    }

    @Test
    void completeFinishesActiveTask() {
        Task task = activeTask();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskUpdateService.complete(1L, "token", "done");

        assertThat(task.getStatus()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(task.getProgress()).isEqualTo(100);
        assertThat(task.getResult()).isEqualTo("done");
        assertThat(task.getExecutionToken()).isNull();
        assertThat(task.getFinishedAt()).isNotNull();
        verify(taskRepository).save(task);
        verify(taskMetrics).recordCompleted(any());
    }

    @Test
    void failMarksActiveTaskAsFailedAndIncrementsRetryCount() {
        Task task = activeTask();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskUpdateService.fail(1L, "token", "failed");

        assertThat(task.getStatus()).isEqualTo(TaskStatus.FAILED);
        assertThat(task.getResult()).isEqualTo("failed");
        assertThat(task.getRetryCount()).isEqualTo(1);
        assertThat(task.getExecutionToken()).isNull();
        verify(taskRepository).save(task);
        verify(taskMetrics).recordFailed(any());
    }

    @Test
    void staleUpdateIsSkippedWhenExecutionTokenDoesNotMatch() {
        Task task = activeTask();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskUpdateService.updateProgress(1L, "old-token", 50, "stale");

        verify(taskRepository, never()).save(any());
        verify(taskMetrics).recordStaleUpdateSkip();
    }

    private static Task activeTask() {
        Task task = new Task();
        task.setId(1L);
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setProgress(0);
        task.setRetryCount(0);
        task.setStartedAt(Instant.now().minusSeconds(1));
        task.setExecutionToken("token");
        return task;
    }
}
