package com.example.taskprocessor.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.taskprocessor.dto.TaskRequestDto;
import com.example.taskprocessor.dto.TaskResponseDto;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import org.junit.jupiter.api.Test;

class TaskMapperTest {

    private final TaskMapper taskMapper = new TaskMapper();

    @Test
    void toEntityCreatesNewTaskWithInitialState() {
        Task task = taskMapper.toEntity(new TaskRequestDto("demo", 1000L));

        assertThat(task.getName()).isEqualTo("demo");
        assertThat(task.getDurationMs()).isEqualTo(1000L);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.NEW);
        assertThat(task.getProgress()).isZero();
        assertThat(task.getRetryCount()).isZero();
        assertThat(task.getCreatedAt()).isNotNull();
        assertThat(task.getUpdatedAt()).isNotNull();
    }

    @Test
    void toResponseMapsTaskFields() {
        Task task = new Task();
        task.setId(42L);
        task.setName("demo");
        task.setDurationMs(1000L);
        task.setStatus(TaskStatus.COMPLETED);
        task.setProgress(100);
        task.setResult("done");
        task.setRetryCount(1);

        TaskResponseDto response = taskMapper.toResponse(task);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.name()).isEqualTo("demo");
        assertThat(response.durationMs()).isEqualTo(1000L);
        assertThat(response.status()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(response.progress()).isEqualTo(100);
        assertThat(response.result()).isEqualTo("done");
        assertThat(response.retryCount()).isEqualTo(1);
    }
}
