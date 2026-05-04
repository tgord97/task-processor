package com.example.taskprocessor.controller;

import com.example.taskprocessor.dto.ErrorResponseDto;
import com.example.taskprocessor.dto.TaskResponseDto;
import com.example.taskprocessor.service.TaskQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task status API")
public class TaskController {

    private final TaskQueryService taskQueryService;

    @GetMapping("/{id}")
    @Operation(summary = "Get task status by id")
    @ApiResponse(responseCode = "200", description = "Task found")
    @ApiResponse(
            responseCode = "404",
            description = "Task not found",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
    )
    public TaskResponseDto getTask(@PathVariable @Positive Long id) {
        return taskQueryService.getById(id);
    }
}
