package com.competitor.analysis.backend.task;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.competitor.analysis.backend.common.error.BusinessException;
import com.competitor.analysis.backend.common.error.ErrorCode;
import com.competitor.analysis.backend.entity.TaskStatus;
import com.competitor.analysis.backend.task.dto.CreateTaskRequest;
import com.competitor.analysis.backend.task.dto.TaskResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    @Test
    void createTaskReturnsUnifiedResult() throws Exception {
        UUID taskId = UUID.randomUUID();
        Instant now = Instant.parse("2026-05-14T10:00:00Z");
        CreateTaskRequest request = new CreateTaskRequest(
                "EV competitor analysis",
                "Tesla",
                List.of("BYD", "NIO"),
                "Electric Vehicle",
                "CN",
                "zh-CN",
                "Compare product and pricing",
                Map.of("mock_mode", true)
        );
        TaskResponse response = new TaskResponse(
                taskId,
                request.title(),
                request.targetCompany(),
                request.competitors(),
                request.industry(),
                request.region(),
                request.language(),
                request.objective(),
                TaskStatus.PENDING,
                null,
                request.options(),
                null,
                now,
                now
        );

        when(taskService.createTask(any(CreateTaskRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/tasks")
                        .header("X-Request-Id", "req_test_create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.request_id").value("req_test_create"))
                .andExpect(jsonPath("$.error").value(nullValue()))
                .andExpect(jsonPath("$.data.task_id").value(taskId.toString()))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void startRunningTaskReturnsErrorCode() throws Exception {
        UUID taskId = UUID.randomUUID();
        when(taskService.startTask(eq(taskId))).thenThrow(new BusinessException(ErrorCode.TASK_ALREADY_RUNNING));

        mockMvc.perform(post("/api/tasks/{id}/start", taskId)
                        .header("X-Request-Id", "req_test_running"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.request_id").value("req_test_running"))
                .andExpect(jsonPath("$.data").value(nullValue()))
                .andExpect(jsonPath("$.error.error_code").value("TASK_ALREADY_RUNNING"));
    }
}
