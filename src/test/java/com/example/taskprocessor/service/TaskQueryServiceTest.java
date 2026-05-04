package com.example.taskprocessor.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.taskprocessor.dto.TaskResponseDto;
import com.example.taskprocessor.exception.TaskNotFoundException;
import com.example.taskprocessor.mapper.TaskMapper;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.repository.TaskRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskQueryServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Spy
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskQueryService taskQueryService;

    @Test
    void getByIdReturnsMappedTask() {
        Task task = new Task();
        task.setId(1L);
        task.setName("demo");
        task.setDurationMs(1000L);
        task.setStatus(TaskStatus.NEW);
        task.setProgress(0);
        task.setRetryCount(0);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponseDto response = taskQueryService.getById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("demo");
        assertThat(response.status()).isEqualTo(TaskStatus.NEW);
    }

    @Test
    void getByIdThrowsWhenTaskMissing() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskQueryService.getById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with id 99 was not found");
    }
}
