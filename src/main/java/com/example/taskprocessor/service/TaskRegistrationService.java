package com.example.taskprocessor.service;

import com.example.taskprocessor.dto.TaskRequestDto;
import com.example.taskprocessor.mapper.TaskMapper;
import com.example.taskprocessor.metrics.TaskMetrics;
import com.example.taskprocessor.model.Task;
import com.example.taskprocessor.repository.TaskRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Slf4j
@Validated
@Service
@RequiredArgsConstructor
public class TaskRegistrationService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final TaskMetrics taskMetrics;

    @Transactional
    public Task register(@Valid TaskRequestDto request) {
        Task task = taskRepository.save(taskMapper.toEntity(request));
        taskMetrics.recordRegistered();
        log.info("Registered task id={} name={}", task.getId(), task.getName());
        return task;
    }
}
