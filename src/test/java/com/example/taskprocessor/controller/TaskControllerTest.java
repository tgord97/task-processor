package com.example.taskprocessor.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskprocessor.dto.TaskResponseDto;
import com.example.taskprocessor.exception.TaskNotFoundException;
import com.example.taskprocessor.model.TaskStatus;
import com.example.taskprocessor.service.TaskQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskQueryService taskQueryService;

    @Test
    void getTaskReturnsTask() throws Exception {
        when(taskQueryService.getById(1L)).thenReturn(new TaskResponseDto(
                1L,
                "demo",
                1000L,
                TaskStatus.NEW,
                0,
                null,
                0,
                null,
                null,
                null,
                null
        ));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("demo"))
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    void getTaskReturnsNotFoundForMissingTask() throws Exception {
        when(taskQueryService.getById(99L)).thenThrow(new TaskNotFoundException(99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Task with id 99 was not found"))
                .andExpect(jsonPath("$.path").value("/api/tasks/99"));
    }

    @Test
    void getTaskRejectsNonPositiveId() throws Exception {
        mockMvc.perform(get("/api/tasks/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}
