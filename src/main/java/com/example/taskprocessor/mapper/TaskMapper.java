package com.example.taskprocessor.mapper;

import com.example.taskprocessor.dto.TaskRequestDto;
import com.example.taskprocessor.dto.TaskResponseDto;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.model.TaskStatus;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toEntity(TaskRequestDto dto) {
        Instant now = Instant.now();
        Task task = new Task();
        task.setName(dto.name());
        task.setDurationMs(dto.durationMs());
        task.setStatus(TaskStatus.NEW);
        task.setProgress(0);
        task.setRetryCount(0);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        return task;
    }

    public TaskResponseDto toResponse(Task task) {
        return new TaskResponseDto(
                task.getId(),
                task.getName(),
                task.getDurationMs(),
                task.getStatus(),
                task.getProgress(),
                task.getResult(),
                task.getRetryCount(),
                task.getCreatedAt(),
                task.getStartedAt(),
                task.getFinishedAt(),
                task.getUpdatedAt()
        );
    }
}
