package com.competitor.analysis.backend.task;

import com.competitor.analysis.backend.common.api.Result;
import com.competitor.analysis.backend.common.web.RequestIds;
import com.competitor.analysis.backend.task.dto.AgentLogResponse;
import com.competitor.analysis.backend.task.dto.CitationResponse;
import com.competitor.analysis.backend.task.dto.CreateTaskRequest;
import com.competitor.analysis.backend.task.dto.ManualSourceRequest;
import com.competitor.analysis.backend.task.dto.ManualSourceResponse;
import com.competitor.analysis.backend.task.dto.ReportResponse;
import com.competitor.analysis.backend.task.dto.SourceDocumentResponse;
import com.competitor.analysis.backend.task.dto.TaskListResponse;
import com.competitor.analysis.backend.task.dto.TaskResponse;
import com.competitor.analysis.backend.task.dto.TaskRunResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tasks")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "Create analysis task")
    @PostMapping
    public Result<TaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), taskService.createTask(requestBody));
    }

    @Operation(summary = "List analysis tasks")
    @GetMapping
    public Result<TaskListResponse> listTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(name = "page_size", defaultValue = "20") int pageSize,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), taskService.listTasks(page, pageSize));
    }

    @Operation(summary = "Get analysis task detail")
    @GetMapping("/{id}")
    public Result<TaskResponse> getTask(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.getTask(id));
    }

    @Operation(summary = "Start task with mock agent client")
    @PostMapping("/{id}/start")
    public Result<TaskRunResponse> startTask(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.startTask(id));
    }

    @Operation(summary = "Retry failed task with mock agent client")
    @PostMapping("/{id}/retry")
    public Result<TaskRunResponse> retryTask(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.retryTask(id));
    }

    @Operation(summary = "Get task agent timeline")
    @GetMapping("/{id}/logs")
    public Result<AgentLogResponse> getLogs(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.getLogs(id));
    }

    @Operation(summary = "Get task source documents")
    @GetMapping("/{id}/sources")
    public Result<SourceDocumentResponse> getSources(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.getSources(id));
    }

    @Operation(summary = "Get current active report")
    @GetMapping("/{id}/report")
    public Result<ReportResponse> getReport(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.getActiveReport(id));
    }

    @Operation(summary = "Get current active report citations")
    @GetMapping("/{id}/citations")
    public Result<CitationResponse> getCitations(@PathVariable UUID id, HttpServletRequest request) {
        return Result.ok(RequestIds.current(request), taskService.getCitations(id));
    }

    @Operation(summary = "Submit manual source")
    @PostMapping("/{id}/sources/manual")
    public Result<ManualSourceResponse> addManualSource(
            @PathVariable UUID id,
            @Valid @RequestBody ManualSourceRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), taskService.addManualSource(id, requestBody));
    }
}
