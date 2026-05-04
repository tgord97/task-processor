package com.example.taskprocessor.dto;

import com.example.taskprocessor.model.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Task state and execution result")
public record TaskResponseDto(
        Long id,
        String name,
        Long durationMs,
        TaskStatus status,
        Integer progress,
        String result,
        Integer retryCount,
        Instant createdAt,
        Instant startedAt,
        Instant finishedAt,
        Instant updatedAt
) {
}
