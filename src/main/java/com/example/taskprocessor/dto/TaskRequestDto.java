package com.example.taskprocessor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Task payload consumed from Kafka")
public record TaskRequestDto(
        @Schema(description = "Task name", example = "Generate report")
        @NotBlank(message = "Task name is required")
        @Size(max = 255, message = "Task name must be at most 255 characters")
        String name,

        @Schema(description = "Worker execution duration in milliseconds", example = "5000")
        @NotNull(message = "Duration is required")
        @Positive(message = "Duration must be positive")
        Long durationMs
) {
}
