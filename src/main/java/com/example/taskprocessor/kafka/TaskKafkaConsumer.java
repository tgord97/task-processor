package com.example.taskprocessor.kafka;

import com.example.taskprocessor.dto.TaskRequestDto;
import com.example.taskprocessor.service.TaskRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Component
@RequiredArgsConstructor
public class TaskKafkaConsumer {

    private final TaskRegistrationService taskRegistrationService;

    @KafkaListener(
            topics = "${app.kafka.task-topic}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "taskKafkaListenerContainerFactory"
    )
    public void consume(@Valid @Payload TaskRequestDto request) {
        taskRegistrationService.register(request);
    }
}
