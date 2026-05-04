package com.example.taskprocessor.config;

import jakarta.validation.constraints.Min;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.worker")
public record WorkerProperties(
        @Min(1) int poolSize,
        @Min(1) int batchSize,
        @Min(0) int maxRetries,
        Duration pollDelay,
        Duration retryDelay,
        Duration progressInterval,
        Duration staleTimeout
) {
}
