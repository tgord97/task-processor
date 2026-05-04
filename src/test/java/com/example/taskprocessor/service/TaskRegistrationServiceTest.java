package com.example.taskprocessor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.taskprocessor.dto.TaskRequestDto;
import com.example.taskprocessor.mapper.TaskMapper;
import com.example.taskprocessor.metrics.TaskMetrics;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskRegistrationServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Spy
    private TaskMapper taskMapper;

    @Mock
    private TaskMetrics taskMetrics;

    @InjectMocks
    private TaskRegistrationService taskRegistrationService;

    @Test
    void registerSavesNewTaskAndRecordsMetric() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(1L);
            return task;
        });

        Task task = taskRegistrationService.register(new TaskRequestDto("demo", 1000L));

        assertThat(task.getId()).isEqualTo(1L);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.NEW);
        verify(taskRepository).save(any(Task.class));
        verify(taskMetrics).recordRegistered();
    }
}
