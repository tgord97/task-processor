package com.example.taskprocessor.config;

import jakarta.validation.constraints.Min;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.worker")
public record WorkerProperties(
        @Min(1) int poolSize,
        @Min(1) int batchSize,
        @Min(0) int maxRetries,
        @DurationUnit(ChronoUnit.MILLIS)
        Duration pollDelay,
        @DurationUnit(ChronoUnit.MILLIS)
        Duration retryDelay,
        @DurationUnit(ChronoUnit.MILLIS)
        Duration progressInterval,
        @DurationUnit(ChronoUnit.MILLIS)
        Duration staleTimeout
) {
}
