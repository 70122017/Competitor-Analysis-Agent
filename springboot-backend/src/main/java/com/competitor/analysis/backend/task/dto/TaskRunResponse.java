package com.competitor.analysis.backend.task.dto;

import com.competitor.analysis.backend.entity.RunStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record TaskRunResponse(
        @JsonProperty("task_id") UUID taskId,
        @JsonProperty("run_id") UUID runId,
        @JsonProperty("trace_id") String traceId,
        @JsonProperty("attempt_no") int attemptNo,
        RunStatus status
) {
}
