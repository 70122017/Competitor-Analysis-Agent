package com.competitor.analysis.backend.internal;

import com.competitor.analysis.backend.common.api.Result;
import com.competitor.analysis.backend.common.web.RequestIds;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.CallbackResponse;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.ChunksCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.CitationsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.FactsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.LogsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.ReportsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.SnapshotsCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.SourcesCallbackRequest;
import com.competitor.analysis.backend.internal.dto.InternalCallbackDtos.StatusCallbackRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/tasks/{task_id}")
@RequiredArgsConstructor
public class InternalCallbackController {

    private final InternalCallbackService internalCallbackService;

    @PostMapping("/status")
    public Result<CallbackResponse> updateStatus(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody StatusCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.updateStatus(taskId, requestBody));
    }

    @PostMapping("/logs")
    public Result<CallbackResponse> writeLogs(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody LogsCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.writeLogs(taskId, requestBody));
    }

    @PostMapping("/sources")
    public Result<CallbackResponse> writeSources(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody SourcesCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.upsertSources(taskId, requestBody));
    }

    @PostMapping("/chunks")
    public Result<CallbackResponse> writeChunks(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody ChunksCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.upsertChunks(taskId, requestBody));
    }

    @PostMapping("/facts")
    public Result<CallbackResponse> writeFacts(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody FactsCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.writeFacts(taskId, requestBody));
    }

    @PostMapping("/reports")
    public Result<CallbackResponse> writeReports(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody ReportsCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.upsertReports(taskId, requestBody));
    }

    @PostMapping("/citations")
    public Result<CallbackResponse> writeCitations(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody CitationsCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.writeCitations(taskId, requestBody));
    }

    @PostMapping("/snapshots")
    public Result<CallbackResponse> writeSnapshots(
            @PathVariable("task_id") UUID taskId,
            @Valid @RequestBody SnapshotsCallbackRequest requestBody,
            HttpServletRequest request
    ) {
        return Result.ok(RequestIds.current(request), internalCallbackService.writeSnapshots(taskId, requestBody));
    }
}
