package com.example.taskprocessor.service;

import com.example.taskprocessor.dto.TaskResponseDto;
import com.example.taskprocessor.exception.TaskNotFoundException;
import com.example.taskprocessor.mapper.TaskMapper;
import com.example.taskprocessor.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskQueryService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public TaskResponseDto getById(Long id) {
        return taskRepository.findById(id)
                .map(taskMapper::toResponse)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
